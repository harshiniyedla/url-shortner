package com.linkvault.controller;

import com.linkvault.dto.CreateUrlRequest;
import com.linkvault.dto.UrlResponse;
import com.linkvault.service.UrlService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/urls")
@Tag(name = "URL Management", description = "Operations for creating shortened URLs.")
public class UrlController {

    private final UrlService urlService;

    public UrlController(UrlService urlService) {
        this.urlService = urlService;
    }

    @PostMapping
    @Operation(
            summary = "Create a short URL.",
            description = "Creates a shortened URL from the original URL.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = CreateUrlRequest.class),
                            examples = @ExampleObject(
                                    name = "Create URL",
                                    value = "{\"originalUrl\":\"https://example.com/articles/linkvault\",\"expireAt\":\"2026-12-31T23:59:59\"}"
                            )
                    )
            )
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Short URL created successfully.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = UrlResponse.class),
                            examples = @ExampleObject(
                                    name = "Created URL",
                                    value = "{\"id\":1,\"originalUrl\":\"https://example.com/articles/linkvault\",\"shortCode\":\"aB3xYz9\",\"shortUrl\":\"http://localhost:8080/aB3xYz9\",\"active\":true,\"status\":\"ACTIVE\",\"clickCount\":0,\"createdAt\":\"2026-12-05T10:00:00\",\"updatedAt\":\"2026-12-05T10:00:00\",\"expiresAt\":\"2026-12-31T23:59:59\",\"lastAccessedAt\":null}"
                            )
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Malformed or invalid request body.", content = @Content)
    })
    public ResponseEntity<UrlResponse> createShortUrl(@Valid @RequestBody CreateUrlRequest request) {
        UrlResponse created = urlService.createShortUrl(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // @GetMapping
    // public ResponseEntity<Page<UrlResponse>> listUrls(
    //         @RequestParam(required = false) String search,
    //         @RequestParam(defaultValue = "0") int page,
    //         @RequestParam(defaultValue = "10") int size,
    //         @RequestParam(defaultValue = "createdAt") String sortBy,
    //         @RequestParam(defaultValue = "desc") String sortDir
    // ) {
    //     return ResponseEntity.ok(urlService.listUrls(search, page, size, sortBy, sortDir));
    // }

    // @GetMapping("/{id}")
    // public ResponseEntity<UrlResponse> getUrlById(@PathVariable Long id) {
    //     return ResponseEntity.ok(urlService.getUrlById(id));
    // }

    // @GetMapping("/code/{shortCode}")
    // public ResponseEntity<UrlResponse> getUrlByShortCode(@PathVariable String shortCode) {
    //     return ResponseEntity.ok(urlService.getUrlByShortCode(shortCode));
    // }

    // @PutMapping("/{id}")
    // public ResponseEntity<UrlResponse> updateUrl(
    //         @PathVariable Long id,
    //         @Valid @RequestBody UpdateUrlRequest request
    // ) {
    //     return ResponseEntity.ok(urlService.updateUrl(id, request));
    // }

    // @PatchMapping("/{id}")
    // public ResponseEntity<UrlResponse> patchUrl(
    //         @PathVariable Long id,
    //         @Valid @RequestBody UpdateUrlRequest request
    // ) {
    //     return ResponseEntity.ok(urlService.updateUrl(id, request));
    // }

    // @DeleteMapping("/{id}")
    // public ResponseEntity<Void> deleteUrl(@PathVariable Long id) {
    //     urlService.deleteUrl(id);
    //     return ResponseEntity.noContent().build();
    // }
}
