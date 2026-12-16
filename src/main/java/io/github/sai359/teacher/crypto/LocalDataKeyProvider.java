package io.github.sai359.teacher.crypto;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.UUID;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * DEV AND TESTS ONLY. Same envelope scheme as KMS, but the master key comes from config.
 * Never use in production: whoever has the config has every user's keys.
 */
@Component
@ConditionalOnProperty(name = "teacher.crypto.provider", havingValue = "local")
public class LocalDataKeyProvider implements DataKeyProvider {

    private static final Logger log = LoggerFactory.getLogger(LocalDataKeyProvider.class);
    private static final int IV_LEN = 12;

    private final SecretKeySpec master;
    private final SecureRandom random = new SecureRandom();

    public LocalDataKeyProvider(CryptoProperties props) {
        if (props.localMasterKey() == null || props.localMasterKey().isBlank()) {
            throw new IllegalStateException("teacher.crypto.local-master-key must be set when provider=local");
        }
        byte[] key = Base64.getDecoder().decode(props.localMasterKey());
        if (key.length != 32) {
            throw new IllegalStateException("teacher.crypto.local-master-key must be 32 bytes (base64)");
        }
        this.master = new SecretKeySpec(key, "AES");
        log.warn("Using LOCAL data-key provider. This is for development and tests only.");
    }

    @Override
    public String name() {
        return "local";
    }

    @Override
    public String masterKeyId() {
        return "local-dev";
    }

    @Override
    public GeneratedDataKey generate(UUID userId) {
        byte[] dataKey = new byte[32];
        random.nextBytes(dataKey);
        return new GeneratedDataKey(dataKey, wrap(userId, dataKey));
    }

    @Override
    public byte[] unwrap(UUID userId, byte[] wrapped) {
        try {
            var cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, master, new GCMParameterSpec(128, wrapped, 0, IV_LEN));
            cipher.updateAAD(userId.toString().getBytes(StandardCharsets.UTF_8));
            return cipher.doFinal(wrapped, IV_LEN, wrapped.length - IV_LEN);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Could not unwrap data key", e);
        }
    }

    private byte[] wrap(UUID userId, byte[] dataKey) {
        try {
            byte[] iv = new byte[IV_LEN];
            random.nextBytes(iv);
            var cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, master, new GCMParameterSpec(128, iv));
            cipher.updateAAD(userId.toString().getBytes(StandardCharsets.UTF_8));
            byte[] ct = cipher.doFinal(dataKey);
            byte[] out = new byte[IV_LEN + ct.length];
            System.arraycopy(iv, 0, out, 0, IV_LEN);
            System.arraycopy(ct, 0, out, IV_LEN, ct.length);
            return out;
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Could not wrap data key", e);
        }
    }
}
