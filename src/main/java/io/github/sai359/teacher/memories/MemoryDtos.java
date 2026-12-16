package io.github.sai359.teacher.memories;

import java.net.URI;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Request and response shapes for /v1/memories. */
public final class MemoryDtos {

    private MemoryDtos() {}

    public static final String AREAS = "health|career|investments|mental-health|emotional-support|family|spirituality|other";

    public record CreateMemoryRequest(
            @NotNull OffsetDateTime occurredAt,
            @NotNull @Pattern(regexp = AREAS) String area,
            @Pattern(regexp = "good|hard|mixed") String mood,
            @Size(max = 5000) String note,
            @Size(max = 200) String place) {}

    public record MemoryResponse(
            UUID id,
            OffsetDateTime occurredAt,
            String area,
            String mood,
            String note,
            String place,
            List<MediaResponse> media,
            OffsetDateTime createdAt) {}

    public record MediaResponse(UUID id, String kind, String contentType, long sizeBytes, String status, URI viewUrl) {}

    public record UploadRequest(@NotBlank String contentType, @Positive long sizeBytes) {}

    public record UploadTicket(UUID mediaId, String method, String url, Map<String, String> headers, Instant expiresAt) {}
}
