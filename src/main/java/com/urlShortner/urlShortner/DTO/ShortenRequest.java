package com.urlShortner.urlShortner.DTO;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class ShortenRequest {

    @NotBlank(message = "URL is required")
    @Pattern(regexp = "^https?://.*", message = "URL must start with http:// or https://")
    private String url;


    @Pattern(
            regexp = "^[a-zA-Z0-9]{4,10}$",
            message = "Custom code must be 4-10 alphanumeric characters"
    )
    private String customCode;


    @Min(value = 1, message = "Expiration must be at least 1 day")
    @Max(value = 365, message = "Expiration cannot exceed 365 days")
    private Integer expiresInDays;

    // Constructor
    public ShortenRequest() {
    }

    // Getters and Setters
    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}