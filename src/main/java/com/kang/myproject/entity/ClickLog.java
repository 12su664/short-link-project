package com.kang.myproject.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "click_log")
public class ClickLog {
    @Id
    @Column(nullable = false)
    private Long id;
    @Column(nullable = false)
    private String shortCode;
    private String ip;
    @Column(nullable = false)
    private LocalDateTime createTime;
}
