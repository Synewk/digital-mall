package com.example.mall;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 数码电商商城后端启动类。
 * 启动顺序：先启动 MySQL 并执行 sql/digital_mall.sql，再运行本类。
 */
@SpringBootApplication
@MapperScan("com.example.mall.mapper")
public class MallApplication {

    public static void main(String[] args) {
        SpringApplication.run(MallApplication.class, args);
    }
}
