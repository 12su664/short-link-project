package com.kang.myproject.dto;

import lombok.Data;
import org.springframework.context.annotation.Bean;

@Data
public class LoginRequest {
    private String username;
    private String password;
}
