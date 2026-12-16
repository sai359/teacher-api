package io.github.sai359.teacher.crypto;

import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class UserKeyRepository {

    private final JdbcClient jdbc;

    public UserKeyRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<StoredKey> find(UUID userId) {
        return jdbc.sql("select wrapped_key, key_provider, master_key_id from teacher.user_data_key where user_id = :u")
                .param("u", userId)
                .query((rs, n) -> new StoredKey(rs.getBytes(1), rs.getString(2), rs.getString(3)))
                .optional();
    }

    /** Insert unless one exists (two first requests racing: the first one wins, both then use it). */
    public void insertIfAbsent(UUID userId, byte[] wrapped, String provider, String masterKeyId) {
        jdbc.sql("""
                insert into teacher.user_data_key (user_id, wrapped_key, key_provider, master_key_id)
                values (:u, :k, :p, :m) on conflict (user_id) do nothing""")
                .param("u", userId).param("k", wrapped).param("p", provider).param("m", masterKeyId)
                .update();
    }

    public record StoredKey(byte[] wrappedKey, String provider, String masterKeyId) {}
}
