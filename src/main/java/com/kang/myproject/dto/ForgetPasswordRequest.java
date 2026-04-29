package com.kang.myproject.dto;

import lombok.Data;

@Data
public class ForgetPasswordRequest {
    private String username;
    private String newPassword;
    private String confirmPassword;
    private String code;
}
