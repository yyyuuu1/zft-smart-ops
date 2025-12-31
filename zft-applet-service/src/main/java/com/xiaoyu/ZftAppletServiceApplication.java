package com.xiaoyu;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@MapperScan("com.xiaoyu.mapper")
@SpringBootApplication
public class ZftAppletServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ZftAppletServiceApplication.class, args);
    }
}
