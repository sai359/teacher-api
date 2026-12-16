package io.github.sai359.teacher.crypto;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.stereotype.Service;

/**
 * Encrypts sensitive text fields (memory notes, places) before they reach the database.
 *
 * Format of every ciphertext: [1 byte version = 1][12 byte random IV][AES-256-GCM ciphertext + 16 byte tag]
 * AAD (authenticated, not secret) = "userId|context", e.g. "3f2...|memory:9ab...:note".
 * So a value copied into another user's row, or into another field, fails to decrypt instead of leaking.
 */
@Service
public class FieldCipher {

    private static final byte VERSION = 1;
    private static final int IV_LEN = 12;
    private static final int TAG_BITS = 128;

    private final DataKeyProvider provider;
    private final UserKeyRepository keys;
    private final Clock clock;
    private final Duration ttl;
    private final SecureRandom random = new SecureRandom();
    private final Map<UUID, CachedKey> cache = new ConcurrentHashMap<>();

    public FieldCipher(DataKeyProvider provider, UserKeyRepository keys, Clock clock, CryptoProperties props) {
        this.provider = provider;
        this.keys = keys;
        this.clock = clock;
        this.ttl = props.keyCacheTtl() != null ? props.keyCacheTtl() : Duration.ofMinutes(5);
    }

    public byte[] encrypt(UUID userId, String plaintext, String context) {
        if (plaintext == null) return null;
        try {
            byte[] iv = new byte[IV_LEN];
            random.nextBytes(iv);
            var cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, keyFor(userId), new GCMParameterSpec(TAG_BITS, iv));
            cipher.updateAAD(aad(userId, context));
            byte[] ct = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));
            return ByteBuffer.allocate(1 + IV_LEN + ct.length).put(VERSION).put(iv).put(ct).array();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Encryption failed", e);
        }
    }

    public String decrypt(UUID userId, byte[] blob, String context) {
        if (blob == null) return null;
        if (blob.length < 1 + IV_LEN + TAG_BITS / 8 || blob[0] != VERSION) {
            throw new IllegalStateException("Unknown ciphertext format");
        }
        try {
            var cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, keyFor(userId), new GCMParameterSpec(TAG_BITS, blob, 1, IV_LEN));
            cipher.updateAAD(aad(userId, context));
            return new String(cipher.doFinal(blob, 1 + IV_LEN, blob.length - 1 - IV_LEN), StandardCharsets.UTF_8);
        } catch (GeneralSecurityException e) {
            // wrong user, wrong field, or tampered data: never return anything
            throw new IllegalStateException("Decryption failed", e);
        }
    }

    private SecretKey keyFor(UUID userId) {
        var now = Instant.now(clock);
        var cached = cache.get(userId);
        if (cached != null && cached.expiresAt().isAfter(now)) return cached.key();

        var stored = keys.find(userId).orElseGet(() -> {
            var fresh = provider.generate(userId);
            keys.insertIfAbsent(userId, fresh.wrapped(), provider.name(), provider.masterKeyId());
            return keys.find(userId).orElseThrow();
        });
        if (!provider.name().equals(stored.provider())) {
            throw new IllegalStateException("User key was created by provider '" + stored.provider()
                    + "' but '" + provider.name() + "' is configured");
        }
        var key = new SecretKeySpec(provider.unwrap(userId, stored.wrappedKey()), "AES");
        cache.put(userId, new CachedKey(key, now.plus(ttl)));
        return key;
    }

    private static byte[] aad(UUID userId, String context) {
        return (userId + "|" + context).getBytes(StandardCharsets.UTF_8);
    }

    private record CachedKey(SecretKey key, Instant expiresAt) {}
}
