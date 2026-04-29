package com.kang.myproject.service;

import com.kang.myproject.entity.ShortLink;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

public interface ShortLinkService {
    //创建短链接
    ShortLink createShortLink(String longUrl, LocalDateTime expireTime,String customShortCode,Long userId);
    //通过短码查询短链接信息
    ShortLink findByShortCode(String shortCode, HttpServletRequest request);
    //展示我的短链接页面分页
    Page<ShortLink> myShortLink(int page,int size,HttpServletRequest request);
}
