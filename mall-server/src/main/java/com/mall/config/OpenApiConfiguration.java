package com.mall.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Knife4j / SpringDoc OpenAPI 3 在线接口文档配置
 * <p>按「商家端接口」与「客户端接口」自动分组，启动后访问 {@code /doc.html} 查看交互式接口文档。</p>
 */
@Configuration
public class OpenApiConfiguration {

    @Bean
    public OpenAPI mallOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("AI 智选电商商城 API 接口文档")
                        .description("基于 Spring Boot 3.4 + MyBatis-Plus 3.5 + Redisson + Spring AI 1.0 构建的电商商城系统，包含完整商家端与客户端接口。")
                        .version("v1.0.0")
                        .contact(new Contact().name("AI-Mall 架构组")));
    }

    @Bean
    public GroupedOpenApi merchantApiGroup() {
        return GroupedOpenApi.builder()
                .group("1-商家端接口（Merchant）")
                .pathsToMatch("/merchant/**")
                .build();
    }

    @Bean
    public GroupedOpenApi clientApiGroup() {
        return GroupedOpenApi.builder()
                .group("2-客户端接口（Client & Spring AI）")
                .pathsToMatch("/client/**")
                .build();
    }
}
