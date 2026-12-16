package io.github.sai359.teacher.crypto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

import io.github.sai359.teacher.support.IntegrationTest;

@IntegrationTest
class FieldCipherTest {

    @Autowired FieldCipher cipher;
    @Autowired JdbcClient jdbc;

    private final UUID alice = UUID.randomUUID();
    private final UUID bob = UUID.randomUUID();

    @Test
    void roundTrips() {
        var blob = cipher.encrypt(alice, "Helped a stranger near Waverley", "memory:1:note");
        assertThat(cipher.decrypt(alice, blob, "memory:1:note")).isEqualTo("Helped a stranger near Waverley");
    }

    @Test
    void ciphertextDoesNotContainThePlaintext() {
        var blob = cipher.encrypt(alice, "Waverley", "memory:1:note");
        assertThat(new String(blob, StandardCharsets.ISO_8859_1)).doesNotContain("Waverley");
    }

    @Test
    void sameTextEncryptsDifferentlyEachTime() {
        assertThat(cipher.encrypt(alice, "same", "c")).isNotEqualTo(cipher.encrypt(alice, "same", "c"));
    }

    @Test
    void anotherUserCannotDecrypt() {
        var blob = cipher.encrypt(alice, "private", "memory:1:note");
        assertThatThrownBy(() -> cipher.decrypt(bob, blob, "memory:1:note")).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void valueMovedToAnotherFieldFails() {
        var blob = cipher.encrypt(alice, "private", "memory:1:note");
        assertThatThrownBy(() -> cipher.decrypt(alice, blob, "memory:2:note")).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void tamperingIsDetected() {
        var blob = cipher.encrypt(alice, "private", "c");
        blob[blob.length - 1] ^= 1;
        assertThatThrownBy(() -> cipher.decrypt(alice, blob, "c")).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void eachUserGetsOneStoredWrappedKey() {
        cipher.encrypt(alice, "a", "c");
        cipher.encrypt(alice, "b", "c");
        cipher.encrypt(bob, "c", "c");
        var count = jdbc.sql("select count(*) from teacher.user_data_key where user_id in (:a, :b)")
                .param("a", alice).param("b", bob).query(Long.class).single();
        assertThat(count).isEqualTo(2);
    }
}
