package com.linkvault.dto;

import java.time.LocalDateTime;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Properties used to create a shortened URL.")
public class CreateUrlRequest {
    
    @Schema(description = "The original URL to shorten.", example = "https://example.com/articles/linkvault")
    private String originalUrl;

    @Schema(description = "Optional expiration timestamp for the shortened URL.", example = "2026-12-31T23:59:59", format = "date-time")
    private LocalDateTime expireAt;

    public CreateUrlRequest(){

    }

    public CreateUrlRequest(String originalUrl, LocalDateTime expireAt){

        this.originalUrl = originalUrl;
        this.expireAt = expireAt;
    }

    public String getOriginalUrl(){
        return originalUrl;
    }

    public void setOriginalUrl(String originalUrl){
        this.originalUrl = originalUrl;
    }

    public LocalDateTime getExpireAt(){
        return expireAt;
    }

    @Schema(hidden = true)
    public void setExpiresAt(LocalDateTime expireAt){
        this.expireAt = expireAt;
    }

    public void setExpireAt(LocalDateTime expireAt) {
        this.expireAt = expireAt;
    }
}
