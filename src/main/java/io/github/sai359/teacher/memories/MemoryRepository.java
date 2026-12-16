package io.github.sai359.teacher.memories;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Plain SQL. EVERY query is scoped by user_id: there is no method that reads another user's rows. */
@Repository
public class MemoryRepository {

    private final JdbcClient jdbc;

    public MemoryRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public record MemoryRow(UUID id, UUID userId, OffsetDateTime occurredAt, String area, String mood,
                            byte[] noteCiphertext, byte[] placeCiphertext, OffsetDateTime createdAt) {}

    public record MediaRow(UUID id, UUID memoryId, UUID userId, String s3Key, String kind, String contentType,
                           long sizeBytes, String status) {}

    private static final String MEMORY_COLS =
            "id, user_id, occurred_at, area, mood, note_ciphertext, place_ciphertext, created_at";
    private static final String MEDIA_COLS =
            "id, memory_id, user_id, s3_key, kind, content_type, size_bytes, status";

    public void insert(MemoryRow m) {
        jdbc.sql("""
                insert into teacher.memory (id, user_id, occurred_at, area, mood, note_ciphertext, place_ciphertext)
                values (:id, :user, :occurred, :area, :mood, :note, :place)""")
                .param("id", m.id()).param("user", m.userId()).param("occurred", m.occurredAt())
                .param("area", m.area()).param("mood", m.mood())
                .param("note", m.noteCiphertext()).param("place", m.placeCiphertext())
                .update();
    }

    public Optional<MemoryRow> find(UUID id, UUID userId) {
        return jdbc.sql("select " + MEMORY_COLS + " from teacher.memory where id = :id and user_id = :user")
                .param("id", id).param("user", userId)
                .query(MemoryRow.class).optional();
    }

    /** Newest first, keyset pagination: pass the last occurredAt you saw as `before`. */
    public List<MemoryRow> list(UUID userId, OffsetDateTime before, int limit) {
        return jdbc.sql("select " + MEMORY_COLS + " from teacher.memory where user_id = :user"
                        + " and occurred_at < :before order by occurred_at desc limit :limit")
                .param("user", userId).param("before", before).param("limit", limit)
                .query(MemoryRow.class).list();
    }

    public int delete(UUID id, UUID userId) {
        return jdbc.sql("delete from teacher.memory where id = :id and user_id = :user")
                .param("id", id).param("user", userId).update();
    }

    public void insertMedia(MediaRow m) {
        jdbc.sql("""
                insert into teacher.memory_media (id, memory_id, user_id, s3_key, kind, content_type, size_bytes, status)
                values (:id, :memory, :user, :key, :kind, :type, :size, 'pending')""")
                .param("id", m.id()).param("memory", m.memoryId()).param("user", m.userId())
                .param("key", m.s3Key()).param("kind", m.kind()).param("type", m.contentType()).param("size", m.sizeBytes())
                .update();
    }

    public Optional<MediaRow> findMedia(UUID mediaId, UUID memoryId, UUID userId) {
        return jdbc.sql("select " + MEDIA_COLS + " from teacher.memory_media"
                        + " where id = :id and memory_id = :memory and user_id = :user")
                .param("id", mediaId).param("memory", memoryId).param("user", userId)
                .query(MediaRow.class).optional();
    }

    public List<MediaRow> mediaFor(Collection<UUID> memoryIds, UUID userId) {
        if (memoryIds.isEmpty()) return List.of();
        return jdbc.sql("select " + MEDIA_COLS + " from teacher.memory_media"
                        + " where user_id = :user and memory_id in (:ids) order by created_at")
                .param("user", userId).param("ids", memoryIds)
                .query(MediaRow.class).list();
    }

    public void setMediaStatus(UUID mediaId, UUID userId, String status) {
        jdbc.sql("update teacher.memory_media set status = :status,"
                        + " uploaded_at = case when :status = 'uploaded' then now() else uploaded_at end"
                        + " where id = :id and user_id = :user")
                .param("status", status).param("id", mediaId).param("user", userId).update();
    }
}
