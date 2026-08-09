package com.eddiecwh.url_shortner.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;

@Data
public class VisitHistoryDTO {
    LocalDate date;
    Long visits;

    public VisitHistoryDTO(Object date, Long visits) {
        this.date = ((java.sql.Date) date).toLocalDate();
        this.visits = visits;
    }
}
