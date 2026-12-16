package io.github.sai359.teacher.memories;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import com.jayway.jsonpath.JsonPath;

import io.github.sai359.teacher.media.MediaStorage;
import io.github.sai359.teacher.media.MediaStorage.ObjectInfo;
import io.github.sai359.teacher.media.MediaStorage.PresignedUpload;
import io.github.sai359.teacher.support.IntegrationTest;

@IntegrationTest
class MemoryControllerTest {

    @Autowired MockMvc mvc;
    @Autowired JdbcClient jdbc;
    @MockitoBean MediaStorage storage;

    private final UUID alice = UUID.randomUUID();
    private final UUID bob = UUID.randomUUID();

    private static RequestPostProcessor as(UUID user) {
        return jwt().jwt(j -> j.subject(user.toString()));
    }

    private String createMemory(UUID user, String note) throws Exception {
        var body = """
                {"occurredAt":"2026-12-16T12:30:00Z","area":"family","mood":"good","note":"%s","place":"Edinburgh"}
                """.formatted(note);
        var res = mvc.perform(post("/v1/memories").with(as(user)).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(res, "$.id");
    }

    private String upload(UUID user, String memoryId, String type, long size) {
        return """
                {"contentType":"%s","sizeBytes":%d}""".formatted(type, size);
    }

    @Test
    void requestsWithoutATokenAreRejected() throws Exception {
        mvc.perform(get("/v1/memories")).andExpect(status().isUnauthorized());
        mvc.perform(post("/v1/memories").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void noteIsEncryptedInTheDatabaseAndReadableByItsOwner() throws Exception {
        var id = createMemory(alice, "Shared lunch with a man near Waverley");

        byte[] stored = jdbc.sql("select note_ciphertext from teacher.memory where id = :id")
                .param("id", UUID.fromString(id)).query(byte[].class).single();
        assertThat(new String(stored, StandardCharsets.ISO_8859_1)).doesNotContain("Waverley");

        mvc.perform(get("/v1/memories/" + id).with(as(alice)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.note").value("Shared lunch with a man near Waverley"))
                .andExpect(jsonPath("$.place").value("Edinburgh"))
                .andExpect(jsonPath("$.area").value("family"));
    }

    @Test
    void anotherUserCannotSeeOrDeleteIt() throws Exception {
        var id = createMemory(alice, "private");
        mvc.perform(get("/v1/memories/" + id).with(as(bob))).andExpect(status().isNotFound());
        mvc.perform(delete("/v1/memories/" + id).with(as(bob))).andExpect(status().isNotFound());
        mvc.perform(post("/v1/memories/" + id + "/media").with(as(bob)).contentType(MediaType.APPLICATION_JSON)
                .content(upload(bob, id, "image/jpeg", 1000))).andExpect(status().isNotFound());
        mvc.perform(get("/v1/memories").with(as(bob))).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        mvc.perform(get("/v1/memories/" + id).with(as(alice))).andExpect(status().isOk());
    }

    @Test
    void rejectsInvalidMemory() throws Exception {
        mvc.perform(post("/v1/memories").with(as(alice)).contentType(MediaType.APPLICATION_JSON)
                .content("{\"occurredAt\":\"2026-12-16T12:30:00Z\",\"area\":\"crypto-moon\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void issuesAPresignedUploadInTheUsersOwnFolder() throws Exception {
        var id = createMemory(alice, "photo day");
        given(storage.presignUpload(anyString(), eq("image/jpeg"), eq(1000L))).willReturn(
                new PresignedUpload("https://bucket.s3.amazonaws.com/signed", Instant.now().plusSeconds(300),
                        Map.of("content-type", "image/jpeg")));

        mvc.perform(post("/v1/memories/" + id + "/media").with(as(alice)).contentType(MediaType.APPLICATION_JSON)
                        .content(upload(alice, id, "image/jpeg", 1000)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.method").value("PUT"))
                .andExpect(jsonPath("$.url").value("https://bucket.s3.amazonaws.com/signed"));

        var key = ArgumentCaptor.forClass(String.class);
        verify(storage).presignUpload(key.capture(), eq("image/jpeg"), eq(1000L));
        assertThat(key.getValue()).startsWith("users/" + alice + "/memories/" + id + "/").endsWith(".jpg");
    }

    @Test
    void rejectsFileTypesNotOnTheAllowList() throws Exception {
        var id = createMemory(alice, "x");
        mvc.perform(post("/v1/memories/" + id + "/media").with(as(alice)).contentType(MediaType.APPLICATION_JSON)
                .content(upload(alice, id, "application/pdf", 1000))).andExpect(status().isBadRequest());
        mvc.perform(post("/v1/memories/" + id + "/media").with(as(alice)).contentType(MediaType.APPLICATION_JSON)
                .content(upload(alice, id, "text/html", 1000))).andExpect(status().isBadRequest());
    }

    @Test
    void rejectsOversizedFiles() throws Exception {
        var id = createMemory(alice, "x");
        mvc.perform(post("/v1/memories/" + id + "/media").with(as(alice)).contentType(MediaType.APPLICATION_JSON)
                .content(upload(alice, id, "image/jpeg", 30L * 1024 * 1024))).andExpect(status().isBadRequest());
    }

    @Test
    void completeChecksTheFileReallyArrived() throws Exception {
        var id = createMemory(alice, "x");
        given(storage.presignUpload(anyString(), anyString(), anyLong())).willReturn(
                new PresignedUpload("https://signed", Instant.now().plusSeconds(300), Map.of()));
        var ticket = mvc.perform(post("/v1/memories/" + id + "/media").with(as(alice)).contentType(MediaType.APPLICATION_JSON)
                .content(upload(alice, id, "image/jpeg", 1000))).andReturn().getResponse().getContentAsString();
        String mediaId = JsonPath.read(ticket, "$.mediaId");

        given(storage.head(anyString())).willReturn(Optional.empty());
        mvc.perform(post("/v1/memories/" + id + "/media/" + mediaId + "/complete").with(as(alice)))
                .andExpect(status().isConflict());

        given(storage.head(anyString())).willReturn(Optional.of(new ObjectInfo(1000, "image/jpeg")));
        given(storage.presignView(anyString())).willReturn(URI.create("https://signed-view"));
        mvc.perform(post("/v1/memories/" + id + "/media/" + mediaId + "/complete").with(as(alice)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("uploaded"))
                .andExpect(jsonPath("$.viewUrl").value("https://signed-view"));

        mvc.perform(get("/v1/memories/" + id).with(as(alice)))
                .andExpect(jsonPath("$.media[0].status").value("uploaded"));
    }

    @Test
    void mismatchedUploadIsDiscarded() throws Exception {
        var id = createMemory(alice, "x");
        given(storage.presignUpload(anyString(), anyString(), anyLong())).willReturn(
                new PresignedUpload("https://signed", Instant.now().plusSeconds(300), Map.of()));
        var ticket = mvc.perform(post("/v1/memories/" + id + "/media").with(as(alice)).contentType(MediaType.APPLICATION_JSON)
                .content(upload(alice, id, "image/jpeg", 1000))).andReturn().getResponse().getContentAsString();
        String mediaId = JsonPath.read(ticket, "$.mediaId");

        given(storage.head(anyString())).willReturn(Optional.of(new ObjectInfo(999_999, "text/html")));
        mvc.perform(post("/v1/memories/" + id + "/media/" + mediaId + "/complete").with(as(alice)))
                .andExpect(status().isConflict());
        verify(storage).delete(anyString());
    }

    @Test
    void deletingAMemoryDeletesItsFiles() throws Exception {
        var id = createMemory(alice, "x");
        given(storage.presignUpload(anyString(), anyString(), anyLong())).willReturn(
                new PresignedUpload("https://signed", Instant.now().plusSeconds(300), Map.of()));
        mvc.perform(post("/v1/memories/" + id + "/media").with(as(alice)).contentType(MediaType.APPLICATION_JSON)
                .content(upload(alice, id, "image/png", 500)));

        mvc.perform(delete("/v1/memories/" + id).with(as(alice))).andExpect(status().isNoContent());
        verify(storage).delete(org.mockito.ArgumentMatchers.startsWith("users/" + alice + "/memories/" + id));
        mvc.perform(get("/v1/memories/" + id).with(as(alice))).andExpect(status().isNotFound());
    }
}
