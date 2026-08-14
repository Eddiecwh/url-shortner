package com.eddiecwh.url_shortner.controller;

import com.eddiecwh.url_shortner.dto.PopularUrlDTO;
import com.eddiecwh.url_shortner.dto.VisitHistoryDTO;
import com.eddiecwh.url_shortner.entity.Url;
import com.eddiecwh.url_shortner.entity.Visits;
import com.eddiecwh.url_shortner.model.UrlRequestBody;
import com.eddiecwh.url_shortner.service.UrlService;
import com.eddiecwh.url_shortner.service.VisitsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/urls")
@RequiredArgsConstructor
public class UrlController {
    private final UrlService urlService;
    private final VisitsService visitsService;

    @PostMapping("")
    public ResponseEntity<Url> postOriginalUrl(@RequestBody UrlRequestBody urlRequestBody) {
        return new ResponseEntity<>(urlService.createShortUrl(urlRequestBody.getOriginalUrl(), urlRequestBody.getCustomCode()), HttpStatus.OK);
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

    @GetMapping("/id/{urlId}")
    public ResponseEntity<Url> getUrlById(@PathVariable Long urlId) {
        return new ResponseEntity<>(urlService.getUrlById(urlId), HttpStatus.OK);
    }

    @GetMapping("id/{urlId}/visits")
    public ResponseEntity<List<Visits>> getAllVisitsByUrlId(@PathVariable Long urlId) {
        return new ResponseEntity<>(visitsService.getAllVisitsByUrlId(urlId), HttpStatus.OK);
    }

    @GetMapping("id/{urlId}/visitCount")
    public ResponseEntity<Long> getVisitCountByUrlId(@PathVariable Long urlId) {
        return new ResponseEntity<>(visitsService.getVisitCountByUrlId(urlId), HttpStatus.OK);
    }

    @GetMapping("id/{urlId}/analytics")
    public ResponseEntity<List<VisitHistoryDTO>> getVisitHistoryByUrlId(@PathVariable Long urlId,
                                                                        @RequestParam(required = false) LocalDate startDate,
                                                                        @RequestParam(required = false) LocalDate endDate) {
        return new ResponseEntity<>(visitsService.getVisitHistoryByUrlId(urlId, startDate, endDate), HttpStatus.OK);
    }

    @GetMapping("/analytics/mostVisited")
    public ResponseEntity<List<PopularUrlDTO>> getMostVisitedUrls(@RequestParam(required = false) LocalDate startDate,
                                                                  @RequestParam(required = false) LocalDate endDate,
                                                                  @RequestParam(required = false) Integer limit) {
        return new ResponseEntity<>(visitsService.getMostVisitedUrls(startDate, endDate, limit), HttpStatus.OK);
    }
}
