package com.mall;

import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * AI 智能电商商城启动类
 * <p>技术架构：Spring Boot 3.4 + JDK 17 + MyBatis-Plus 3.5 + Redis/Redisson + Spring Cache + Spring Task + WebSocket + Spring AI 1.0。</p>
 */
@SpringBootApplication
@MapperScan("com.mall.mapper")
@EnableTransactionManagement
@EnableCaching
@EnableScheduling
@Slf4j
public class MallServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(MallServerApplication.class, args);
        log.info("AI 智选电商商城服务启动成功！在线文档地址：http://localhost:8080/doc.html");
    }
}
