package io.github.sai359.teacher.crypto;

import java.util.UUID;

/**
 * Creates and unwraps per-user data keys (envelope encryption).
 * The master key that wraps them never leaves the provider (AWS KMS in production).
 */
public interface DataKeyProvider {

    /** "kms" or "local". Stored with each wrapped key so we always know how to unwrap it. */
    String name();

    /** Which master key wraps the data keys (KMS key ARN/alias, or "local-dev"). */
    String masterKeyId();

    /** A fresh random AES-256 key, in plaintext (use, never store) and wrapped (store). */
    GeneratedDataKey generate(UUID userId);

    /** Wrapped key from the database -> plaintext key bytes. Bound to the user: another user's id fails. */
    byte[] unwrap(UUID userId, byte[] wrappedKey);

    record GeneratedDataKey(byte[] plaintext, byte[] wrapped) {}
}
