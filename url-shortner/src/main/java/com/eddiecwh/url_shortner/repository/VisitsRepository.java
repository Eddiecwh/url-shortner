package com.eddiecwh.url_shortner.repository;

import com.eddiecwh.url_shortner.entity.Visits;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VisitsRepository extends JpaRepository<Visits, Long> {
}
