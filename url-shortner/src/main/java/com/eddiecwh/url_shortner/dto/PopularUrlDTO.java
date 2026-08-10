package com.eddiecwh.url_shortner.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PopularUrlDTO {
    String shortCode;
    String originalUrl;
    Long visits;
}
