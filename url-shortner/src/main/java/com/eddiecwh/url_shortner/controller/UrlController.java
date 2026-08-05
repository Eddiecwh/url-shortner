package com.eddiecwh.url_shortner.controller;

import com.eddiecwh.url_shortner.entity.Url;
import com.eddiecwh.url_shortner.model.UrlRequestBody;
import com.eddiecwh.url_shortner.service.UrlService;
import com.eddiecwh.url_shortner.service.VisitsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@Slf4j
@RestController
@RequestMapping("/")
@RequiredArgsConstructor
public class UrlController {
    private final UrlService urlService;
    private final VisitsService visitsService;

    @PostMapping("urls")
    public ResponseEntity<Url> postOriginalUrl(@RequestBody UrlRequestBody urlRequestBody) {
        return new ResponseEntity<>(urlService.createShortUrl(urlRequestBody.getOriginalUrl()), HttpStatus.OK);
    }

    @GetMapping("/{shortCode}")
    public ResponseEntity<Void> getUrlByShortCode(@PathVariable String shortCode) {
        Url url = urlService.getUrlByShortCode(shortCode);

        try {
            visitsService.createVisit(url);
        } catch (Exception e) {
            log.error("Failed to log visit for shortcode: {}, error: {}", shortCode, e.getMessage());
        }

        return ResponseEntity.status(HttpStatus.FOUND).
                location(URI.create(url.getOriginalUrl()))
                .build();
    }
}
