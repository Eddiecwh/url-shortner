package com.eddiecwh.url_shortner.service;

import com.eddiecwh.url_shortner.entity.Url;
import com.eddiecwh.url_shortner.exception.UrlNotFoundException;
import com.eddiecwh.url_shortner.repository.UrlRepository;
import com.eddiecwh.url_shortner.utility.Base62Encoder;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@AllArgsConstructor
public class UrlService {
    private final UrlRepository urlRepository;

    public Url getUrlByOriginalUrl(String originalUrl) {
        return urlRepository.findByOriginalUrl(originalUrl).orElseThrow(() -> new UrlNotFoundException("Original URL not found"));
    }

    public Url getUrlById(Long urlId) {
        return urlRepository.findById(urlId).orElseThrow(() -> new UrlNotFoundException("URL id not found"));
    }

    public Url getUrlByShortCode(String shortCode) {
        return urlRepository.findByShortCode(shortCode).orElseThrow(() -> new UrlNotFoundException("Short code not found"));
    }

    @Transactional
    public Url createShortUrl(String originalUrl) {
        Optional<Url> existingUrl = urlRepository.findByOriginalUrl(originalUrl);

        if (existingUrl.isPresent()) {
            return existingUrl.get();
        }

        Url url = new Url();

        url.setCreatedDt(LocalDateTime.now());
        url.setUpdateDt(LocalDateTime.now());
        url.setOriginalUrl(originalUrl);
        url.setExpiresAt(LocalDateTime.now().plusDays(7));

        urlRepository.save(url);

        String shortCode = Base62Encoder.encode(url.getId());
        url.setShortCode(shortCode);
        url.setUpdateDt(LocalDateTime.now());
        return urlRepository.save(url);
    }
}
