package com.eddiecwh.url_shortner.service;

import com.eddiecwh.url_shortner.entity.Url;
import com.eddiecwh.url_shortner.exception.InvalidCustomCodeException;
import com.eddiecwh.url_shortner.exception.ShortCodeInUseException;
import com.eddiecwh.url_shortner.exception.UrlExpiredException;
import com.eddiecwh.url_shortner.exception.UrlNotFoundException;
import com.eddiecwh.url_shortner.repository.UrlRepository;
import com.eddiecwh.url_shortner.utility.Base62Encoder;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Service
@AllArgsConstructor
@Slf4j
public class UrlService {
    @Autowired
    private RedisTemplate<String, Url> redisTemplate;

    private final UrlRepository urlRepository;

    public Url getUrlByOriginalUrl(String originalUrl) {
        return urlRepository.findByOriginalUrl(originalUrl).orElseThrow(() -> new UrlNotFoundException("Original URL not found"));
    }

    public Url getUrlById(Long urlId) {
        return urlRepository.findById(urlId).orElseThrow(() -> new UrlNotFoundException("URL id not found"));
    }

    @Transactional
    public Url getUrlByShortCode(String shortCode) {
        Url cached = redisTemplate.opsForValue().get("urls::" + shortCode);
        if (cached != null) {
            log.info("Returning cached value for {}", cached);
            return cached;
        }

        Url url = urlRepository.findByShortCode(shortCode).orElseThrow(() -> new UrlNotFoundException("Short code not found"));

        if (url.getExpiresAt().isAfter(LocalDateTime.now())) {
            url.setExpiresAt(url.getExpiresAt().plusDays(7));
            redisTemplate.opsForValue().set("urls::" + shortCode, url, 5, TimeUnit.DAYS);
            return urlRepository.save(url);
        } else {
            throw new UrlExpiredException("Url has expired");
        }
    }

    @Transactional
    public Url createShortUrl(String originalUrl, String customCode) {
        Optional<Url> existingUrl = urlRepository.findByOriginalUrl(originalUrl);

        if (existingUrl.isPresent()) {
            return existingUrl.get();
        }

        Url url = new Url();

        url.setCreatedDt(LocalDateTime.now());
        url.setUpdateDt(LocalDateTime.now());
        url.setOriginalUrl(originalUrl);
        url.setExpiresAt(LocalDateTime.now().plusDays(7));

        validateCustomCode(customCode);

        if (customCode != null && !customCode.isEmpty()) {
            url.setShortCode(customCode);
            return urlRepository.save(url);
        } else {
            Url savedUrl = urlRepository.save(url);
            String shortCode = Base62Encoder.encode(savedUrl.getId());
            savedUrl.setShortCode(shortCode);
            return urlRepository.save(savedUrl);
        }
    }

    private void validateCustomCode(String customCode) {
        if (customCode == null || customCode.isEmpty()) return;

        if (!customCode.matches("^[a-zA-Z0-9]{3,6}$")) {
            throw new InvalidCustomCodeException("Custom code must be alphanumeric, min 3 characters, max 6 characters long");
        }

        if (urlRepository.findByShortCode(customCode).isPresent()) {
            throw new ShortCodeInUseException("The supplied code is already in use");
        }
    }
}
