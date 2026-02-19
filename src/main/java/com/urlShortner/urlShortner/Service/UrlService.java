package com.urlShortner.urlShortner.Service;

import com.urlShortner.urlShortner.DTO.StatsResponse;
import com.urlShortner.urlShortner.Entity.Url;
import com.urlShortner.urlShortner.Repository.UrlRepository;
import com.urlShortner.urlShortner.DTO.ShortenRequest;
import com.urlShortner.urlShortner.DTO.ShortenResponse;
import com.urlShortner.urlShortner.exception.UrlNotFoundException;
import com.urlShortner.urlShortner.util.ShortCodeGenerator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class UrlService {

    private final UrlRepository urlRepository;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    // Constructor injection
    public UrlService(UrlRepository urlRepository) {
        this.urlRepository = urlRepository;
    }

    @Transactional
    public ShortenResponse shortenUrl(ShortenRequest request) {
        String originalUrl = request.getUrl();

        // Check if URL already exists (only if no custom code or expiration requested)
        if (request.getCustomCode() == null && request.getExpiresInDays() == null) {
            Optional<Url> existingUrl = urlRepository.findByOriginalUrl(originalUrl);
            if (existingUrl.isPresent()) {
                String shortCode = existingUrl.get().getShortCode();
                return new ShortenResponse(baseUrl + "/" + shortCode);
            }
        }



        // Determine short code (custom or generated)
        String shortCode;
        if (request.getCustomCode() != null && !request.getCustomCode().isEmpty()) {
            // Use custom code
            shortCode = request.getCustomCode();

            validateCustomCode(shortCode);

            // Check if custom code is already taken
            if (urlRepository.existsByShortCode(shortCode)) {
                throw new IllegalArgumentException("Custom code '" + shortCode + "' is already taken");
            }
        } else {
            // Generate random code
            shortCode = generateUniqueShortCode();
        }

        // Calculate expiration date if provided
        LocalDateTime expiresAt = null;
        if (request.getExpiresInDays() != null) {
            expiresAt = LocalDateTime.now().plusDays(request.getExpiresInDays());
        }

        // Create and save new URL
        Url url = new Url();
        url.setShortCode(shortCode);
        url.setOriginalUrl(originalUrl);
        url.setClickCount(0);
        url.setExpiresAt(expiresAt);

        urlRepository.save(url);

        return new ShortenResponse(baseUrl + "/" + shortCode);
    }

    private String generateUniqueShortCode() {
        String shortCode;
        int attempts = 0;
        int maxAttempts = 10;

        do {
            shortCode = ShortCodeGenerator.generate();
            attempts++;

            if (attempts > maxAttempts) {
                throw new RuntimeException("Failed to generate unique short code after " + maxAttempts + " attempts");
            }
        } while (urlRepository.existsByShortCode(shortCode));

        return shortCode;
    }


    @Transactional
    public String getOriginalUrlAndIncrementCount(String shortCode) {
        // Find URL by short code
        Url url = urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException("Short URL not found: " + shortCode));

        // EXPIRATION CHECK
        if (url.getExpiresAt() != null && url.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("This short URL has expired");
        }

        // Increment click count
        url.setClickCount(url.getClickCount() + 1);
        urlRepository.save(url);

        // Return original URL
        return url.getOriginalUrl();
    }


    public StatsResponse getStats(String shortCode) {
        Url url = urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException("Short URL not found: " + shortCode));

        // ADD THESE DEBUG LINES
        System.out.println("=== DEBUG INFO ===");
        System.out.println("Short Code: " + url.getShortCode());
        System.out.println("Original URL: " + url.getOriginalUrl());
        System.out.println("Created At: " + url.getCreatedAt());
        System.out.println("Click Count: " + url.getClickCount());
        System.out.println("Expires At: " + url.getExpiresAt());
        System.out.println("Expires At is null? " + (url.getExpiresAt() == null));
        System.out.println("==================");




        return new StatsResponse(
                url.getShortCode(),
                url.getOriginalUrl(),
                url.getCreatedAt(),
                url.getClickCount(),
                url.getExpiresAt()
        );
    }


    private void validateCustomCode(String customCode) {
        // Check for reserved words
        String[] reservedWords = {"api", "health", "stats", "admin", "login"};
        for (String reserved : reservedWords) {
            if (customCode.equalsIgnoreCase(reserved)) {
                throw new IllegalArgumentException("Custom code '" + customCode + "' is reserved");
            }
        }
    }
}