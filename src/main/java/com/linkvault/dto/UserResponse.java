package com.linkvault.dto;

import java.time.LocalDateTime;

import com.linkvault.enums.UserStatus;

public class UserResponse {

    private Long id;
    private String username;
    private UserStatus status;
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