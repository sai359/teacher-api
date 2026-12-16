package io.github.sai359.teacher.media;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Optional;

import org.springframework.stereotype.Component;

import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.S3Exception;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

/**
 * Private bucket, no public access. Files are encrypted by the bucket's default SSE-KMS setting.
 * The server never handles file bytes: the browser uploads straight to S3 with a presigned URL.
 */
@Component
public class S3MediaStorage implements MediaStorage {

    private final S3Client s3;
    private final S3Presigner presigner;
    private final MediaProperties props;

    public S3MediaStorage(S3Client s3, S3Presigner presigner, MediaProperties props) {
        this.s3 = s3;
        this.presigner = presigner;
        this.props = props;
    }

    @Override
    public PresignedUpload presignUpload(String key, String contentType, long sizeBytes) {
        // Content-Type and Content-Length are part of the signature: a different type or size is rejected by S3.
        var signed = presigner.presignPutObject(p -> p
                .signatureDuration(props.uploadUrlTtl())
                .putObjectRequest(o -> o.bucket(props.bucket()).key(key).contentType(contentType).contentLength(sizeBytes)));
        var headers = new LinkedHashMap<String, String>();
        signed.signedHeaders().forEach((name, values) -> {
            // the browser sets Host and Content-Length itself (and may not set them by hand)
            if (!name.equalsIgnoreCase("host") && !name.equalsIgnoreCase("content-length")) {
                headers.put(name, String.join(",", values));
            }
        });
        return new PresignedUpload(signed.url().toString(), signed.expiration(), headers);
    }

    @Override
    public URI presignView(String key) {
        var signed = presigner.presignGetObject(p -> p
                .signatureDuration(props.viewUrlTtl())
                .getObjectRequest(o -> o.bucket(props.bucket()).key(key)));
        return URI.create(signed.url().toString());
    }

    @Override
    public Optional<ObjectInfo> head(String key) {
        try {
            var res = s3.headObject(r -> r.bucket(props.bucket()).key(key));
            return Optional.of(new ObjectInfo(res.contentLength(), res.contentType()));
        } catch (NoSuchKeyException e) {
            return Optional.empty();
        } catch (S3Exception e) {
            if (e.statusCode() == 404) return Optional.empty();
            throw e;
        }
    }

    @Override
    public void delete(String key) {
        s3.deleteObject(r -> r.bucket(props.bucket()).key(key));
    }
}
