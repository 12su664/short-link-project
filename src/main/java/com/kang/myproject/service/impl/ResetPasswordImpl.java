package com.kang.myproject.service.impl;

import com.kang.myproject.dto.ForgetPasswordRequest;
import com.kang.myproject.entity.User;
import com.kang.myproject.repository.UserRepository;
import com.kang.myproject.service.ResetPasswordService;
import com.kang.myproject.utils.SnowflakeIdUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Scanner;

@Service
public class ResetPasswordImpl implements ResetPasswordService {

    @Autowired
    public UserRepository userRepository;
    @Autowired
    public BCryptPasswordEncoder bCryptPasswordEncoder;
    @Override
    public void resetPassword(ForgetPasswordRequest forgetPasswordRequest) {
        String username = forgetPasswordRequest.getUsername();
        String newPassword = forgetPasswordRequest.getNewPassword();
        String confirmPassword = forgetPasswordRequest.getConfirmPassword();
        String code = forgetPasswordRequest.getCode();

        //1.根据用户名查询是否有该用户
        Optional<User> optionalUser = userRepository.findByUsername(username);
        if(optionalUser.isEmpty()){
            throw new RuntimeException("该用户不存在!");
        }
        //2.存在获取该用户
        User user = optionalUser.get();
        //3.判断新密码与旧密码是否一致
        if(!newPassword.equals(confirmPassword)){
            throw new RuntimeException("两次输入的密码不一致，请重新输入！");
        }
        //4.判断验证码是否一致（此处写死为123456）
        if(!code.equals("123456")){
            throw new RuntimeException("验证码错误！");
        }
        //5.上述校验都没问题，将密码加密并存入数据库中
        String encodePassword = bCryptPasswordEncoder.encode(confirmPassword);
        user.setPassword(encodePassword);
        userRepository.save(user);
    }
}
