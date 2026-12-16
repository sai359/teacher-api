package io.github.sai359.teacher.memories;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import io.github.sai359.teacher.common.ConflictException;
import io.github.sai359.teacher.common.NotFoundException;
import io.github.sai359.teacher.crypto.FieldCipher;
import io.github.sai359.teacher.media.AllowedMediaType;
import io.github.sai359.teacher.media.MediaProperties;
import io.github.sai359.teacher.media.MediaStorage;
import io.github.sai359.teacher.memories.MemoryDtos.CreateMemoryRequest;
import io.github.sai359.teacher.memories.MemoryDtos.MediaResponse;
import io.github.sai359.teacher.memories.MemoryDtos.MemoryResponse;
import io.github.sai359.teacher.memories.MemoryDtos.UploadRequest;
import io.github.sai359.teacher.memories.MemoryDtos.UploadTicket;
import io.github.sai359.teacher.memories.MemoryRepository.MediaRow;
import io.github.sai359.teacher.memories.MemoryRepository.MemoryRow;

@Service
public class MemoryService {

    private final MemoryRepository repo;
    private final FieldCipher cipher;
    private final MediaStorage storage;
    private final MediaProperties media;

    public MemoryService(MemoryRepository repo, FieldCipher cipher, MediaStorage storage, MediaProperties media) {
        this.repo = repo;
        this.cipher = cipher;
        this.storage = storage;
        this.media = media;
    }

    @Transactional
    public MemoryResponse create(UUID userId, CreateMemoryRequest req) {
        var id = UUID.randomUUID();
        var row = new MemoryRow(id, userId, req.occurredAt(), req.area(), req.mood(),
                cipher.encrypt(userId, blankToNull(req.note()), field(id, "note")),
                cipher.encrypt(userId, blankToNull(req.place()), field(id, "place")),
                OffsetDateTime.now(ZoneOffset.UTC));
        repo.insert(row);
        return toResponse(row, List.of());
    }

    public MemoryResponse get(UUID userId, UUID id) {
        var row = repo.find(id, userId).orElseThrow(() -> new NotFoundException("Memory"));
        return toResponse(row, repo.mediaFor(List.of(id), userId));
    }

    public List<MemoryResponse> list(UUID userId, OffsetDateTime before, int limit) {
        var rows = repo.list(userId, before != null ? before : OffsetDateTime.now(ZoneOffset.UTC).plusYears(100), limit);
        Map<UUID, List<MediaRow>> byMemory = repo.mediaFor(rows.stream().map(MemoryRow::id).toList(), userId)
                .stream().collect(Collectors.groupingBy(MediaRow::memoryId));
        return rows.stream().map(r -> toResponse(r, byMemory.getOrDefault(r.id(), List.of()))).toList();
    }

    /** Deletes the files first, then the rows: a failure leaves a record we can retry, never an orphaned file. */
    @Transactional
    public void delete(UUID userId, UUID id) {
        repo.find(id, userId).orElseThrow(() -> new NotFoundException("Memory"));
        repo.mediaFor(List.of(id), userId).forEach(m -> storage.delete(m.s3Key()));
        repo.delete(id, userId);
    }

    /** Step 1 of an upload: validate, record it as pending, hand back a short-lived S3 link. */
    @Transactional
    public UploadTicket requestUpload(UUID userId, UUID memoryId, UploadRequest req) {
        repo.find(memoryId, userId).orElseThrow(() -> new NotFoundException("Memory"));
        var type = AllowedMediaType.of(req.contentType())
                .orElseThrow(() -> new IllegalArgumentException("File type not allowed: " + req.contentType()));
        long max = type.kind().equals("video") ? media.maxVideoBytes() : media.maxImageBytes();
        if (req.sizeBytes() > max) {
            throw new IllegalArgumentException("File too large: limit is " + (max / (1024 * 1024)) + " MB for a " + type.kind());
        }
        var mediaId = UUID.randomUUID();
        // unguessable key, namespaced by user: users/<user>/memories/<memory>/<media>.<ext>
        var key = "users/%s/memories/%s/%s.%s".formatted(userId, memoryId, mediaId, type.extension());
        repo.insertMedia(new MediaRow(mediaId, memoryId, userId, key, type.kind(), req.contentType().toLowerCase(),
                req.sizeBytes(), "pending"));
        var signed = storage.presignUpload(key, req.contentType().toLowerCase(), req.sizeBytes());
        return new UploadTicket(mediaId, "PUT", signed.url(), signed.headers(), signed.expiresAt());
    }

    /** Step 2: the browser says it's done. Trust nothing: check S3 for the file, its size and its type. */
    @Transactional
    public MediaResponse completeUpload(UUID userId, UUID memoryId, UUID mediaId) {
        var m = repo.findMedia(mediaId, memoryId, userId).orElseThrow(() -> new NotFoundException("Media"));
        if (!m.status().equals("pending")) return toMedia(m);
        var info = storage.head(m.s3Key());
        if (info.isEmpty()) {
            throw new ConflictException("Upload not found in storage yet. Upload the file, then try again.");
        }
        if (info.get().sizeBytes() != m.sizeBytes() || !m.contentType().equalsIgnoreCase(info.get().contentType())) {
            storage.delete(m.s3Key());
            repo.setMediaStatus(mediaId, userId, "failed");
            throw new ConflictException("Uploaded file does not match what was requested; it was discarded.");
        }
        repo.setMediaStatus(mediaId, userId, "uploaded");
        return toMedia(new MediaRow(m.id(), m.memoryId(), m.userId(), m.s3Key(), m.kind(), m.contentType(),
                m.sizeBytes(), "uploaded"));
    }

    private MemoryResponse toResponse(MemoryRow r, List<MediaRow> mediaRows) {
        return new MemoryResponse(r.id(), r.occurredAt(), r.area(), r.mood(),
                cipher.decrypt(r.userId(), r.noteCiphertext(), field(r.id(), "note")),
                cipher.decrypt(r.userId(), r.placeCiphertext(), field(r.id(), "place")),
                mediaRows.stream().map(this::toMedia).toList(), r.createdAt());
    }

    private MediaResponse toMedia(MediaRow m) {
        boolean viewable = m.status().equals("uploaded") || m.status().equals("ready");
        return new MediaResponse(m.id(), m.kind(), m.contentType(), m.sizeBytes(), m.status(),
                viewable ? storage.presignView(m.s3Key()) : null);
    }

    private static String field(UUID memoryId, String name) {
        return "memory:" + memoryId + ":" + name;
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s;
    }
}
