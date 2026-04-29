package com.kang.myproject.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserProfile {
    private Long id;
    private String username;
    private LocalDateTime createdAt;
}
