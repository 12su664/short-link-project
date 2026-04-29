package com.kang.myproject.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ShortLinkRequest {
    private String longUrl;
    private LocalDateTime expireTime;
    private Long userId;
    private String customShortCode;
}
