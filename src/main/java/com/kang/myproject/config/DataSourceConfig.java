package com.kang.myproject.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

@Configuration
public class DataSourceConfig {
    @Bean
    public DataSource dataSource(){
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:mysql://localhost:3306/shortlink_db");
        config.setUsername("root");
        config.setPassword("123456");
        config.setMaximumPoolSize(2);
        config.setConnectionTimeout(30000);
        return new HikariDataSource(config);
    }
}
