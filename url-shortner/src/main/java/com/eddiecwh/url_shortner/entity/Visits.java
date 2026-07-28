package com.eddiecwh.url_shortner.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
public class Visits {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @ManyToOne
    @JoinColumn(name = "url_id")
    Url url;

    @Column(name = "clicked_dt")
    LocalDateTime clickedDt;
}
