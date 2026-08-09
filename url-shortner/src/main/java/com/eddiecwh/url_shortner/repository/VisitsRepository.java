package com.eddiecwh.url_shortner.repository;
import com.eddiecwh.url_shortner.dto.VisitHistoryDTO;
import com.eddiecwh.url_shortner.entity.Visits;
import org.hibernate.annotations.processing.SQL;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface VisitsRepository extends JpaRepository<Visits, Long> {
    List<Visits> findAllByUrlId(Long urlId);

    @Query("SELECT COUNT(v) from Visits v WHERE v.url.id = :urlId")
    Long getVisitCountByUrlId(Long urlId);

    @Query("SELECT new com.eddiecwh.url_shortner.dto.VisitHistoryDTO(CAST(v.clickedDt AS date), COUNT(v.id)) " +
            "FROM Visits v " +
            "WHERE v.url.id = :urlId " +
            "AND CAST(v.clickedDt AS date) BETWEEN :startDate AND :endDate " +
            "GROUP BY CAST(v.clickedDt AS date) " +
            "ORDER BY CAST(v.clickedDt AS date)")
    List<VisitHistoryDTO> getVisitDetailsByStartDateAndEndDate(@Param("urlId") Long urlId,
                                                               @Param("startDate") LocalDate startDate,
                                                               @Param("endDate") LocalDate endDate);
}
