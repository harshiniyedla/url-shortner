package com.linkvault.dto;

import java.time.LocalDateTime;

import com.linkvault.enums.UserStatus;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Public user details returned by authentication operations. Passwords and password hashes are never included.")
public class UserResponse {

    @Schema(description = "User identifier.", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @Schema(description = "Username.", example = "harshini", accessMode = Schema.AccessMode.READ_ONLY)
    private String username;

    @Schema(description = "Current account status.", example = "ACTIVE", accessMode = Schema.AccessMode.READ_ONLY)
    private UserStatus status;

    @Schema(description = "Account creation timestamp.", example = "2026-12-05T10:00:00", format = "date-time", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createdAt;

    public UserResponse(Long id, String username, UserStatus status, LocalDateTime createdAt) {
        this.id = id;
        this.username = username;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public UserStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}