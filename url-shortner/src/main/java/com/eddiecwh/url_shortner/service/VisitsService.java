package com.eddiecwh.url_shortner.service;

import com.eddiecwh.url_shortner.entity.Url;
import com.eddiecwh.url_shortner.entity.Visits;
import com.eddiecwh.url_shortner.repository.VisitsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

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
}
