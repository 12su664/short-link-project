package com.kang.myproject.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;

@Data
@Entity //告诉Spring这是实体类
@Table(name = "user") //对应数据库中的表名
public class User {
    @Id //标记为主键
    @GeneratedValue(strategy = GenerationType.IDENTITY) //自增
    private Long id;
    @Column(nullable = false,unique = true) //字段不能为空
    private String username;
    @Column(nullable = false)
    private String password;
    private LocalDateTime createdAt;
}
