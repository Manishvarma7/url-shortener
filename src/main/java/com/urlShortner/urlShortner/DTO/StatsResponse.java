package com.urlShortner.urlShortner.DTO;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;

public class StatsResponse {
    private String shortCode;
    private String originalUrl;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdAt;

    private Integer clicks;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime expiresAt;

    public StatsResponse(String shortCode, String originalUrl,
                         LocalDateTime createdAt, Integer clicks,
                         LocalDateTime expiresAt) {
        this.shortCode = shortCode;
        this.originalUrl = originalUrl;
        this.createdAt = createdAt;
        this.clicks = clicks;
        this.expiresAt = expiresAt;
    }

    // All getters...
    public String getShortCode() {
        return shortCode;
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public Integer getClicks() {
        return clicks;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }
}