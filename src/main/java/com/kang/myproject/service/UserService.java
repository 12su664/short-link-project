package com.kang.myproject.service;

import com.kang.myproject.entity.User;
import com.kang.myproject.entity.UserProfile;
import com.kang.myproject.repository.UserRepository;
import com.kang.myproject.utils.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Slf4j
//引入该注解，被Spring管理
@Service
public class UserService {
    //注入UserRepository仓库，来代替Dao层对数据库的操作
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final RedisTemplate redisTemplate;

    public UserService(UserRepository userRepository, JwtUtil jwtUtil, BCryptPasswordEncoder bCryptPasswordEncoder, @Qualifier("redisTemplate") RedisTemplate redisTemplate) {
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
        this.redisTemplate = redisTemplate;
    }

    private final BCryptPasswordEncoder bCryptPasswordEncoder;

    //注册
    public void register(String username,String password) {
        //1.判断用户名是否存在
        boolean exist = userRepository.existsByUsername(username);
        //2.如果存在，则直接报出异常，不让注册
        if(exist){
            throw new RuntimeException("该用户名已被注册");
        }
        //3.如果不存在，则把用户输入的密码加密
        String encodePassword = bCryptPasswordEncoder.encode(password);
        //4.把前端传过来的用户名以及加密过后的密码存入User实体类中，最后存入数据库
        User user = new User();
        user.setUsername(username);
        user.setPassword(encodePassword);
        //5.存入数据库
        userRepository.save(user);
    }

    //登录
    public String login(String username,String password) throws InterruptedException {
        //1.判断该用户是否在数据库中已存在
        Optional<User> optionalUser = userRepository.findByUsername(username);
        //2.如果不存在，则直接抛出异常
        if(optionalUser.isEmpty()){
            throw new RuntimeException("用户名或密码错误");
        }
        //3.如果存在，则取出该用户加密后的密码与当前密码相比是否相等，相等则登录成功
        //3.1获取到用户对象
        User user = optionalUser.get();
        //3.2校验密码（明文 、 密文）
        boolean passwordRight = bCryptPasswordEncoder.matches(password,user.getPassword());
        //3.3如果密码不正确，直接排除异常
        if(!passwordRight){
            throw new RuntimeException("用户名或密码错误");
        }
        //4.密码正确，生成jwt Token（包含 userId）
        String token = jwtUtil.generateToken(user.getUsername(), user.getId());
        //5.返回Token
        return token;
    }

    //缓存逻辑
    public UserProfile getUserProfile(String username) throws InterruptedException {
        //1.拼缓存key
        String cacheKey = "user:profile:" + username;
        log.info("缓存 key = " + cacheKey);       // 看 key 是否一样

        //2.先查redis
        UserProfile profile = (UserProfile) redisTemplate.opsForValue().get(cacheKey);
        log.info("从redis中取出：" + profile);

        //3.redis命中，直接返回
        if(profile != null){
            return profile;
        }

        //4.缓存没命中，查数据库
        log.info("---------查询数据库--------");
        Optional<User> optional = userRepository.findByUsername(username);

        //5.数据库中没有查到，做防缓存穿透处理
        if(optional.isEmpty()){
            log.info("用户不存在，缓存空值，防止穿透");
            UserProfile userProfile = new UserProfile();
            userProfile.setId(null);
            //写回redis
            redisTemplate.opsForValue().set(cacheKey,userProfile,10,TimeUnit.MINUTES);
            return null;
        }

        //6.数据库存在，封装对象
        User user = optional.get();
        profile = new UserProfile();
        profile.setId(user.getId());
        profile.setUsername(user.getUsername());
        profile.setUsername(String.valueOf(user.getCreatedAt()));
        //8.存入redis，缓存10分钟
        redisTemplate.opsForValue().set(cacheKey,profile,10, TimeUnit.MINUTES);
        Thread.sleep(2000);
        return profile;
    }
}
