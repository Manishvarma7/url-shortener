package com.urlShortner.urlShortner.Entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "urls")
@Data
public class Url {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String shortCode;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String originalUrl;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private Integer clickCount = 0;

    @Column
    private LocalDateTime expiresAt;

    // ADD THIS EXPLICIT GETTER TO TEST
    public LocalDateTime getExpiresAt() {
        System.out.println("getExpiresAt() called, returning: " + expiresAt);
        return expiresAt;
    }
}