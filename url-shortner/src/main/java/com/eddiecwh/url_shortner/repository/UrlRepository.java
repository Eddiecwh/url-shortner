package com.eddiecwh.url_shortner.repository;

import com.eddiecwh.url_shortner.entity.Url;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UrlRepository extends JpaRepository<Url, Long> {
    public Optional<Url> findByOriginalUrl(String originalUrl);

    public Optional<Url> findByShortCode(String shortCode);
}
