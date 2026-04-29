package com.kang.myproject.controller;

import com.kang.myproject.dto.ShortLinkRequest;
import com.kang.myproject.entity.ShortLink;
import com.kang.myproject.service.AsyncClickLogService;
import com.kang.myproject.service.ShortLinkService;
import com.kang.myproject.utils.JwtUtil;
import com.kang.myproject.utils.Result;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/link")
public class ShortLinkController {
    @Autowired
    public ShortLinkService shortLinkService;
    @Autowired
    public JwtUtil jwtUtil;
    @Autowired
    public AsyncClickLogService asyncClickLogService;

    @PostMapping("/shortlink")
    public Result getShortLink(@RequestBody ShortLinkRequest shortLinkRequest,
                               @RequestHeader("Authorization") String tokenHeader){
        //1.从请求头中截取Token
        String token = tokenHeader.replace("Bearer ","");
        //2.从JWT解析出userId
        Long userId = jwtUtil.extractUserId(token);
        //将URL、userId等参数传给service
        ShortLink shortLink = shortLinkService.createShortLink(shortLinkRequest.getLongUrl(),shortLinkRequest.getExpireTime(),shortLinkRequest.getCustomShortCode(),userId);
        return Result.success(shortLink);
    }

    //链接跳转
    @GetMapping("/{shortCode}")
    public String jump(@PathVariable String shortCode, HttpServletRequest request){
        //1.调用service查询
        ShortLink shortLink = shortLinkService.findByShortCode(shortCode,request);
        //2.判断是否为空
        if(shortLink == null){
            return "Redirect:/404";
        }else{
            //实现异步处理
            asyncClickLogService.saveClickLog(shortCode,request);
            asyncClickLogService.updateClickCountToDB(shortCode);
            return "Redirect:" + shortLink.getLongUrl();
        }
    }

    //展示分页
    @GetMapping("/my")
    public Result<Page<ShortLink>> myShortLink(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpServletRequest request
    ){
        Page<ShortLink> result = shortLinkService.myShortLink(page,size,request);
        return Result.success(result);
    }
}
