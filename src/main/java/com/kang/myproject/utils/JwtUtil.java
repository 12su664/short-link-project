package com.kang.myproject.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class JwtUtil {
    //从yml中读取密钥
    @Value("${jwt.secret}")
    private String secret;

    //读取过期时间
    @Value("${jwt.expiration}")
    private Long expiration;

    /**
     * 生成Token
     * 1.设置用户名
     * 2.设置签发时间
     * 3.设置过期时间
     * 4.用密钥签名
     * @param username
     * @param userId
     * @return
     */
    public String generateToken(String username, Long userId){
        //1.当前时间
        Date now = new Date();
        //2.过期时间
        Date expireDate = new Date(now.getTime() + expiration);
        //3.开始构建JWT
        return Jwts.builder()
                .setSubject(username)
                .claim("userId", userId)
                .setIssuedAt(now)
                .setExpiration(expireDate)
                .signWith(SignatureAlgorithm.HS256,secret)
                .compact();
    }

    //从Token获取用户名
    public String getUsernameFromToken(String token){
        Claims claims = Jwts.parser()
                .setSigningKey(secret)
                .parseClaimsJws(token)
                .getBody();
        return claims.getSubject();
    }


    // 校验Token是否合法
    public boolean validateToken(String token) {
        try {
            Jwts.parser().setSigningKey(secret).parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    //从Token中获取到userId
    public Long extractUserId(String token) {
        Claims claims = Jwts.parser()
                .setSigningKey(secret)
                .parseClaimsJws(token)
                .getBody();
        return claims.get("userId", Long.class);  // 从 claims 中取出 userId
    }

}
