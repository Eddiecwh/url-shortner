package com.eddiecwh.url_shortner.controller;

import com.eddiecwh.url_shortner.entity.Url;
import com.eddiecwh.url_shortner.model.UrlRequestBody;
import com.eddiecwh.url_shortner.service.UrlService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/")
@RequiredArgsConstructor
public class UrlController {
    private final UrlService urlService;

    @PostMapping("urls")
    public ResponseEntity<Url> postOriginalUrl(@RequestBody UrlRequestBody urlRequestBody) {
        return new ResponseEntity<>(urlService.createShortUrl(urlRequestBody.getOriginalUrl()), HttpStatus.OK);
    }

    @GetMapping("/{shortCode}")
    public ResponseEntity<Void> getUrlByShortCode(@PathVariable String shortCode) {
        Url url = urlService.getUrlByShortCode(shortCode);

        return ResponseEntity.status(HttpStatus.FOUND).
                location(URI.create(url.getOriginalUrl()))
                .build();
    }
}
