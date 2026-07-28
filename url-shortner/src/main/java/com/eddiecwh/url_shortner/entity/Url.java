package com.eddiecwh.url_shortner.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "urls")
public class Url {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(name = "original_url")
    String originalUrl;

    @Column(name = "short_code")
    String shortCode;

    @Column(name = "expires_at")
    LocalDateTime expiresAt;

    @Column(name = "created_dt")
    LocalDateTime createdDt;

    @Column(name = "update_dt")
    LocalDateTime updateDt;
}
