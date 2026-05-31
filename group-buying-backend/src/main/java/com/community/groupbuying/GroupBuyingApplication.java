package com.community.groupbuying;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan("com.community.groupbuying.mapper")
@EnableScheduling
public class GroupBuyingApplication {
    public static void main(String[] args) {
        SpringApplication.run(GroupBuyingApplication.class, args);
    }
}
