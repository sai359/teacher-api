package io.github.sai359.teacher.memories;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.github.sai359.teacher.memories.MemoryDtos.CreateMemoryRequest;
import io.github.sai359.teacher.memories.MemoryDtos.MediaResponse;
import io.github.sai359.teacher.memories.MemoryDtos.MemoryResponse;
import io.github.sai359.teacher.memories.MemoryDtos.UploadRequest;
import io.github.sai359.teacher.memories.MemoryDtos.UploadTicket;
import io.github.sai359.teacher.security.CurrentUser;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 * Upload flow for a photo/video:
 *  1. POST /v1/memories                                 create the memory (note encrypted)
 *  2. POST /v1/memories/{id}/media                      get a 5-minute presigned S3 PUT link
 *  3. browser PUTs the file straight to S3
 *  4. POST /v1/memories/{id}/media/{mediaId}/complete   API verifies the file in S3
 */
@RestController
@RequestMapping("/v1/memories")
public class MemoryController {

    private final MemoryService service;

    public MemoryController(MemoryService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MemoryResponse create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateMemoryRequest req) {
        return service.create(CurrentUser.id(jwt), req);
    }

    @GetMapping
    public List<MemoryResponse> list(@AuthenticationPrincipal Jwt jwt,
                                     @RequestParam(required = false) OffsetDateTime before,
                                     @RequestParam(defaultValue = "20") @Min(1) @Max(50) int limit) {
        return service.list(CurrentUser.id(jwt), before, limit);
    }

    @GetMapping("/{id}")
    public MemoryResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return service.get(CurrentUser.id(jwt), id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        service.delete(CurrentUser.id(jwt), id);
    }

    @PostMapping("/{id}/media")
    @ResponseStatus(HttpStatus.CREATED)
    public UploadTicket requestUpload(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
                                      @Valid @RequestBody UploadRequest req) {
        return service.requestUpload(CurrentUser.id(jwt), id, req);
    }

    @PostMapping("/{id}/media/{mediaId}/complete")
    public MediaResponse completeUpload(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id, @PathVariable UUID mediaId) {
        return service.completeUpload(CurrentUser.id(jwt), id, mediaId);
    }
}
