package com.kang.myproject.service;

import com.kang.myproject.entity.ClickLog;
import com.kang.myproject.entity.ShortLink;
import com.kang.myproject.repository.ClickLogRepository;
import com.kang.myproject.repository.ShortLinkRepository;
import com.kang.myproject.utils.SnowflakeIdUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

@Service
public class AsyncClickLogService {
    //1.注入CLickLogRepository
    @Autowired
    public ClickLogRepository clickLogRepository;
    @Autowired
    public SnowflakeIdUtil snowflakeIdUtil;
    @Autowired
    public ShortLinkRepository shortLinkRepository;
    @Autowired
    public RedisTemplate redisTemplate;

    // ========== 工具方法：获取真实IP ==========
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 多级代理时，取第一个IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    //实现保存日志的方法，并加入异步处理
    @Async
    public void saveClickLog(String shortCode, HttpServletRequest request){
        //1.新建ClickLog对象，用来保存日志
        ClickLog clickLog = new ClickLog();
        //2.实现getClientIp方法，获取ip
        String ip = getClientIp(request);
        //3.调用Set方法，把日志相关的字段存入ClickLog表中
        clickLog.setIp(ip);
        clickLog.setId(snowflakeIdUtil.nextId());
        clickLog.setShortCode(shortCode);
        clickLog.setCreateTime(LocalDateTime.now());
        //4.调用ClickLogRepository方法，将其存入数据库
        clickLogRepository.save(clickLog);

    }

    @Async
    public void updateClickCountToDB(String shortCode){
        //1.根据shortCode查询短链
        ShortLink shortLink = shortLinkRepository.findByShortCode(shortCode);
        if(shortLink == null){
            throw new RuntimeException("短链不存在");
        }
        //2.使点击量+1
        shortLink.setClickCount(shortLink.getClickCount() + 1);
        //3.保存至数据库
        shortLinkRepository.save(shortLink);
        //4.更新至Redis
        String cacheKey = "shortLink:" + shortCode;
        long expireSeconds = Duration.between(LocalDateTime.now(),shortLink.getExpireTime()).getSeconds();
        if(expireSeconds > 0){
            redisTemplate.opsForValue().set(cacheKey,shortLink,expireSeconds, TimeUnit.SECONDS);
        }else{
            redisTemplate.opsForValue().set(cacheKey,shortLink);
        }
    }
}
