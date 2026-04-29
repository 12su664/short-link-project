package com.kang.myproject.controller;

import com.kang.myproject.dto.ForgetPasswordRequest;
import com.kang.myproject.dto.LoginRequest;
import com.kang.myproject.dto.RegisterRequest;
import com.kang.myproject.entity.User;
import com.kang.myproject.entity.UserProfile;
import com.kang.myproject.service.ResetPasswordService;
import com.kang.myproject.service.UserService;
import com.kang.myproject.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController //写接口必须有的
@RequestMapping("/api") //全局路径
public class AuthController {
    //1.注入Service
    private final UserService userService;

    @Autowired
    public ResetPasswordService resetPasswordService;
    public AuthController(UserService userService) {
        this.userService = userService;
    }

    //2.注册接口
    @PostMapping("/register")
    public String register(@RequestBody RegisterRequest request){
        userService.register(request.getUsername(),request.getPassword());
        return "注册成功";
    }

    //3.登录接口
    @CrossOrigin(origins = "http://localhost:5173")
    @PostMapping("/login")
    public String login(@RequestBody LoginRequest request) throws InterruptedException {
        return userService.login(request.getUsername(),request.getPassword());
    }

    //4.得到用户信息接口
    @GetMapping("/user/profile")
    public Result<UserProfile> getUserProfile() throws InterruptedException {
        //从security上下文拿到当前登录用户名
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        UserProfile userProfile = userService.getUserProfile(username);
        return Result.success(userProfile);
    }

    //缓存穿透测试
    @GetMapping("/test/cache")
    public Result<UserProfile> testCache(String username) throws InterruptedException {
        System.out.println("--------------testCache被调用了---------------");
        return Result.success(userService.getUserProfile(username));
    }

    //重置密码接口
    @PostMapping("/user/reset")
    public Result<String> forgetPassword(@RequestBody ForgetPasswordRequest forgetPasswordRequest){
        resetPasswordService.resetPassword(forgetPasswordRequest);
        return Result.success("密码重置成功，请重新登录！");
    }
}
