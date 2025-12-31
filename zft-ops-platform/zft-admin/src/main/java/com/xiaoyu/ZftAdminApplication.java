package com.xiaoyu;

import org.dromara.x.file.storage.spring.EnableFileStorage;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 启动程序
 *
 * @author xiaoyu
 */
@EnableFileStorage
@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
@EnableScheduling // 开启定时任务
public class ZftAdminApplication {
    public static void main(String[] args) {
        SpringApplication.run(ZftAdminApplication.class, args);
    }
}