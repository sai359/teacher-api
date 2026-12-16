package io.github.sai359.teacher.media;

import java.util.Map;
import java.util.Optional;

/** Allow-list of accepted file types. Anything else is rejected before a link is issued. */
public record AllowedMediaType(String kind, String extension) {

    private static final Map<String, AllowedMediaType> ALLOWED = Map.of(
            "image/jpeg", new AllowedMediaType("image", "jpg"),
            "image/png", new AllowedMediaType("image", "png"),
            "image/webp", new AllowedMediaType("image", "webp"),
            "image/heic", new AllowedMediaType("image", "heic"),
            "video/mp4", new AllowedMediaType("video", "mp4"),
            "video/quicktime", new AllowedMediaType("video", "mov"));

    public static Optional<AllowedMediaType> of(String contentType) {
        return Optional.ofNullable(contentType == null ? null : ALLOWED.get(contentType.toLowerCase()));
    }
}
