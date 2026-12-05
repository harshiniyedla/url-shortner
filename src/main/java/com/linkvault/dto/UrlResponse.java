
package com.linkvault.dto;

import java.time.LocalDateTime;
import com.linkvault.enums.UrlStatus;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Created shortened URL and its current state.")
public class UrlResponse {

    @Schema(description = "URL record identifier.", example = "1")
    private Long id;

    @Schema(description = "Original destination URL.", example = "https://example.com/articles/linkvault")
    private String originalUrl;

    @Schema(description = "Generated short code.", example = "aB3xYz9")
    private String shortCode;

    @Schema(description = "Complete shortened URL.", example = "http://localhost:8080/aB3xYz9")
    private String shortUrl;

    @Schema(description = "Whether this short URL is active.", example = "true")
    private Boolean active;

    @Schema(description = "Effective short URL status.", example = "ACTIVE")
    private UrlStatus status;

    @Schema(description = "Number of recorded clicks.", example = "0")
    private Long clickCount;

    @Schema(description = "Creation timestamp.", example = "2026-12-05T10:00:00", format = "date-time")
    private LocalDateTime createdAt;

    @Schema(description = "Last update timestamp.", example = "2026-12-05T10:00:00", format = "date-time")
    private LocalDateTime updatedAt;

    @Schema(description = "Expiration timestamp, if configured.", example = "2026-12-31T23:59:59", format = "date-time", nullable = true)
    private LocalDateTime expiresAt;

    @Schema(description = "Last access timestamp, if accessed.", example = "2026-12-05T10:10:00", format = "date-time", nullable = true)
    private LocalDateTime lastAccessedAt;

    public UrlResponse(
            Long id,
            String originalUrl,
            String shortCode,
            String shortUrl,
            Boolean active,
            UrlStatus status,
            Long clickCount,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            LocalDateTime expiresAt,
            LocalDateTime lastAccessedAt) {

        this.id = id;
        this.originalUrl = originalUrl;
        this.shortCode = shortCode;
        this.shortUrl = shortUrl;
        this.active = active;
        this.status = status;
        this.clickCount = clickCount;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.expiresAt = expiresAt;
        this.lastAccessedAt = lastAccessedAt;
    }

    public Long getId() { return id; }
    public String getOriginalUrl() { return originalUrl; }
    public String getShortCode() { return shortCode; }
    public String getShortUrl() { return shortUrl; }
    public Boolean getActive() { return active; }
    public UrlStatus getStatus() { return status; }
    public Long getClickCount() { return clickCount; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public LocalDateTime getLastAccessedAt() { return lastAccessedAt; }
}
