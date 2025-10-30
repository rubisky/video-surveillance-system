package com.videosurveillance;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * 视频侦查系统大模型应用启动类
 * 
 * @author Video Surveillance Team
 * @version 1.0.0
 */
@SpringBootApplication
@MapperScan("com.videosurveillance.mapper")
@EnableTransactionManagement
@EnableAsync
@EnableScheduling
public class VideoSurveillanceApplication {

    public static void main(String[] args) {
        SpringApplication.run(VideoSurveillanceApplication.class, args);
        System.out.println("======================================");
        System.out.println("视频侦查系统大模型启动成功！");
        System.out.println("======================================");
    }
}