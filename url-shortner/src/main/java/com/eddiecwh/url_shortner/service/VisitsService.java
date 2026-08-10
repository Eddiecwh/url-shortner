package com.eddiecwh.url_shortner.service;

import com.eddiecwh.url_shortner.dto.PopularUrlDTO;
import com.eddiecwh.url_shortner.dto.VisitHistoryDTO;
import com.eddiecwh.url_shortner.entity.Url;
import com.eddiecwh.url_shortner.entity.Visits;
import com.eddiecwh.url_shortner.exception.DateOutOfBoundsException;
import com.eddiecwh.url_shortner.repository.VisitsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cglib.core.Local;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VisitsService {
    public final VisitsRepository visitsRepository;

    @Transactional(propagation = Propagation.REQUIRED)
    public Visits createVisit(Url url) {
        Visits visit = new Visits();
        visit.setClickedDt(LocalDateTime.now());
        visit.setUrl(url);

        return visitsRepository.save(visit);
    }

    public List<Visits> getAllVisitsByUrlId(Long urlId) {
        return visitsRepository.findAllByUrlId(urlId);
    }

    public Long getVisitCountByUrlId(Long urlId) {
        return visitsRepository.getVisitCountByUrlId(urlId);
    }

    public List<VisitHistoryDTO> getVisitHistoryByUrlId(Long urlId, LocalDate startDate, LocalDate endDate) {
        LocalDate today = LocalDate.now();

        if (startDate == null) startDate = today.minusWeeks(1);
        if (endDate == null) endDate = today;

        if (startDate.isAfter(today)) {
            throw new DateOutOfBoundsException("startDate cannot be in the future");
        }
        if (startDate.isAfter(endDate)) {
            throw new DateOutOfBoundsException("startDate cannot be after endDate");
        }

        if (endDate.isAfter(today)) {
            endDate = today;
        }

        return visitsRepository.getVisitDetailsByStartDateAndEndDate(urlId, startDate, endDate);
    }

    public List<PopularUrlDTO> getMostVisitedUrls(LocalDate startDate, LocalDate endDate, Integer limit) {
        LocalDate today = LocalDate.now();

        if (limit == null) limit = 5;

        if (startDate == null && endDate == null) {
            return visitsRepository.getPopularUrl(PageRequest.of(0, limit));
        }

        if (startDate == null) startDate = today.minusWeeks(1);
        if (endDate == null) endDate = today;

        if (startDate.isAfter(today)) {
            throw new DateOutOfBoundsException("startDate cannot be in the future");
        }
        if (startDate.isAfter(endDate)) {
            throw new DateOutOfBoundsException("startDate cannot be after endDate");
        }
        if (endDate.isAfter(today)) {
            endDate = today;
        }

        return visitsRepository.getPopularUrlByDateRange(startDate, endDate, PageRequest.of(0, limit));
    }
}
