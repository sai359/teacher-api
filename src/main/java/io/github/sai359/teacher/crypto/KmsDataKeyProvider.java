package io.github.sai359.teacher.crypto;

import java.util.Map;
import java.util.UUID;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.services.kms.KmsClient;
import software.amazon.awssdk.services.kms.model.DataKeySpec;

/**
 * Production provider. KMS generates each user's data key and returns it twice: plaintext (kept only in memory)
 * and encrypted under the master key (stored in Postgres). The encryption context binds every key to its user,
 * and every unwrap is logged in AWS CloudTrail.
 */
@Component
@ConditionalOnProperty(name = "teacher.crypto.provider", havingValue = "kms", matchIfMissing = true)
public class KmsDataKeyProvider implements DataKeyProvider {

    private final KmsClient kms;
    private final String keyId;

    public KmsDataKeyProvider(KmsClient kms, CryptoProperties props) {
        this.kms = kms;
        this.keyId = props.kmsKeyId();
    }

    @Override
    public String name() {
        return "kms";
    }

    @Override
    public String masterKeyId() {
        return keyId;
    }

    @Override
    public GeneratedDataKey generate(UUID userId) {
        var res = kms.generateDataKey(r -> r.keyId(keyId).keySpec(DataKeySpec.AES_256).encryptionContext(context(userId)));
        return new GeneratedDataKey(res.plaintext().asByteArray(), res.ciphertextBlob().asByteArray());
    }

    @Override
    public byte[] unwrap(UUID userId, byte[] wrappedKey) {
        return kms.decrypt(r -> r.keyId(keyId).ciphertextBlob(SdkBytes.fromByteArray(wrappedKey))
                .encryptionContext(context(userId))).plaintext().asByteArray();
    }

    private static Map<String, String> context(UUID userId) {
        return Map.of("app", "teacher", "userId", userId.toString());
    }
}
