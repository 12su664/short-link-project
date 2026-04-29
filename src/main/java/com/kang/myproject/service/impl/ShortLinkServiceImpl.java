package com.kang.myproject.service.impl;

import com.kang.myproject.config.RedisConfig;
import com.kang.myproject.entity.ClickLog;
import com.kang.myproject.entity.ShortLink;
import com.kang.myproject.repository.ClickLogRepository;
import com.kang.myproject.repository.ShortLinkRepository;
import com.kang.myproject.service.ShortLinkService;
import com.kang.myproject.utils.JwtUtil;
import com.kang.myproject.utils.ShortCodeUtils;
import com.kang.myproject.utils.SnowflakeIdUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

@Service
public class ShortLinkServiceImpl implements ShortLinkService {

    private static final Logger log = LoggerFactory.getLogger(ShortLinkServiceImpl.class);
    @Autowired
    private ShortLinkRepository shortLinkRepository;
    @Autowired
    private SnowflakeIdUtil snowflakeIdUtil;
    @Qualifier("redisTemplate")
    @Autowired
    private RedisTemplate redisTemplate;
    @Autowired
    private ClickLogRepository clickLogRepository;
    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public ShortLink createShortLink(String longUrl, LocalDateTime expireTime,String customShortCode, Long userId) {
        if(customShortCode == null){
            String shortCode;
            ShortLink exist;
            //重试机制
            do{
                //1.生成短码
                shortCode = ShortCodeUtils.generateShortCode();
                //2.查数据库，有就重新生成，没有则退出来
                exist = shortLinkRepository.findByShortCode(shortCode);
            }while(exist != null);

            //退出来之后把shortLink存入对象
            ShortLink shortLink = new ShortLink();
            //TODO：你自己 set 所有字段：id(雪花)、shortCode、longUrl、userId、expireTime...
            shortLink.setId(snowflakeIdUtil.nextId());
            shortLink.setShortCode(shortCode);
            shortLink.setUserId(userId);
            shortLink.setLongUrl(longUrl);
            shortLink.setExpireTime(expireTime);
            shortLink.setClickCount(0);
            shortLink.setCreateTime(LocalDateTime.now());
            return shortLinkRepository.save(shortLink);
        }
        //如果传进来的自定义短码不为空，则进行校验重复
        ShortLink customShortLink = shortLinkRepository.findByShortCode(customShortCode);
        //重复则抛异常
        if(customShortLink != null){
            throw new RuntimeException("短码已经存在，请重新输入");
        }
        //不重复则使用自定义的，存入表中
        ShortLink shortLink = new ShortLink();
        shortLink.setShortCode(customShortCode);
        shortLink.setId(snowflakeIdUtil.nextId());
        shortLink.setUserId(userId);
        shortLink.setLongUrl(longUrl);
        shortLink.setClickCount(0);
        shortLink.setExpireTime(expireTime);
        shortLink.setCreateTime(LocalDateTime.now());
        return shortLinkRepository.save(shortLink);
    }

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

    public void addClickCountAndLog(ShortLink shortLink,HttpServletRequest request){
        log.info("-----------有缓存，查redis-----------");

        //从DB来更新点击量
        ShortLink dbShortLink = shortLinkRepository.findById(shortLink.getId())
                .orElseThrow(() -> new RuntimeException("短链不存在"));

        //1.点击数量+1
        dbShortLink.setClickCount(shortLink.getClickCount() + 1);
        shortLinkRepository.save(dbShortLink);

        //2.记录访问日志
        String ip = getClientIp(request);
        ClickLog clickLog = new ClickLog();
        clickLog.setId(snowflakeIdUtil.nextId());
        clickLog.setIp(ip);
        clickLog.setShortCode(dbShortLink.getShortCode());
        clickLog.setCreateTime(LocalDateTime.now());
        clickLogRepository.save(clickLog);

        //更新缓存
        String cacheKey = "shortLink:" + dbShortLink.getShortCode();
        long expireSeconds = Duration.between(LocalDateTime.now(),dbShortLink.getExpireTime()).getSeconds();
        redisTemplate.opsForValue().set(
                cacheKey,
                shortLink,
                expireSeconds,
                TimeUnit.SECONDS
        );
    }

    @Override
    public ShortLink findByShortCode(String shortCode, HttpServletRequest request){
        //1.先通过shortCode拼接缓存key
        String cacheKey = "shortLink:" + shortCode;

        //2.通过cacheKey得到value
        ShortLink shortLink = (ShortLink) redisTemplate.opsForValue().get(cacheKey);

        //3.查Redis中有无缓存，如果无缓存，则查DB，存redis
        if(shortLink == null){
            log.info("----------无缓存，查数据库------------");
            //查DB
            shortLink= shortLinkRepository.findByShortCode(shortCode);
            if(shortLink == null){
                //如果数据库没有，则防穿透
                ShortLink emptyShortLink = new ShortLink();
                emptyShortLink.setShortCode(null);
                redisTemplate.opsForValue().set(cacheKey,emptyShortLink,18000,TimeUnit.SECONDS);
                return null;
            }

            log.info("---------数据库查到了，写入缓存-------------");
            //写入缓存
            long expireSeconds = Duration.between(LocalDateTime.now(),shortLink.getExpireTime()).getSeconds();
            if(expireSeconds > 0){
                redisTemplate.opsForValue().set(
                        cacheKey,
                        shortLink,
                        expireSeconds,
                        TimeUnit.SECONDS
                );
            }else{
                redisTemplate.opsForValue().set(cacheKey,shortLink);
            }
        }

//        addClickCountAndLog(shortLink,request);

        //Redis缓存命中
        return shortLink;

    }

    @Override
    public Page<ShortLink> myShortLink(int page, int size, HttpServletRequest request) {
        //==================1.从Token中解析出userId================
        String token = request.getHeader("Authorization");
        if(token == null || !token.startsWith("Bearer ")){
            throw new RuntimeException("未登录");
        }

        //去除Bearer，拿到userId
        String realToken = token.substring(7);
        Long userId = jwtUtil.extractUserId(realToken);

        //====================2.构造分页 + 按时间倒序展示=================
        //排序：按创建时间倒序
        Sort sort = Sort.by(Sort.Direction.DESC,"createTime");

        //构造PageAble（页码从0开始）
        Pageable pageable = PageRequest.of(page,size,sort);

        //====================3.查询 + 数据权限（只能查自己的）===============
        //使用JPA，当userId = 当前用户时
        return shortLinkRepository.findByUserId(userId,pageable);
    }


}
