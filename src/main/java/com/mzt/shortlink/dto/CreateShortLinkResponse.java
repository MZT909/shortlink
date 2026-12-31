package com.mzt.shortlink.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CreateShortLinkResponse {

    private String shortCode;
    private String shortUrl;
    private String originalUrl;
}
