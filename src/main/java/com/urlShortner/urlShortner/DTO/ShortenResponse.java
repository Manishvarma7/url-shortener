package com.urlShortner.urlShortner.DTO;

public class ShortenResponse {

    private String shortUrl;

    // Constructor
    public ShortenResponse(String shortUrl) {
        this.shortUrl = shortUrl;
    }

    // Getter
    public String getShortUrl() {
        return shortUrl;
    }

    // Setter
    public void setShortUrl(String shortUrl) {
        this.shortUrl = shortUrl;
    }
}