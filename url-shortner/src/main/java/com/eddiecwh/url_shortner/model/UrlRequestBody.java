package com.eddiecwh.url_shortner.model;

import lombok.Data;

@Data
public class UrlRequestBody {
    String originalUrl;
    String customCode;
}
