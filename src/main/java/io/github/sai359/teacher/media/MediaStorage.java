package io.github.sai359.teacher.media;

import java.net.URI;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;

/** Where media files live. S3 in production; tests replace it with a mock. */
public interface MediaStorage {

    /** A one-time, short-lived link the browser uses to PUT exactly one file of exactly this type and size. */
    PresignedUpload presignUpload(String key, String contentType, long sizeBytes);

    /** A short-lived link to view a private file. */
    URI presignView(String key);

    /** What actually arrived in storage, or empty if nothing did. */
    Optional<ObjectInfo> head(String key);

    void delete(String key);

    record PresignedUpload(String url, Instant expiresAt, Map<String, String> headers) {}

    record ObjectInfo(long sizeBytes, String contentType) {}
}
