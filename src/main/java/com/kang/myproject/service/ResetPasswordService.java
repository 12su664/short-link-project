package com.kang.myproject.service;

import com.kang.myproject.dto.ForgetPasswordRequest;
import com.kang.myproject.entity.User;

public interface ResetPasswordService {
    void resetPassword(ForgetPasswordRequest forgetPasswordRequest);
}
