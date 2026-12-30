package com.mall.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.server.standard.ServerEndpointExporter;

/**
 * Jakarta WebSocket 服务端点注册配置
 * <p>扫描并暴露带有 {@code @ServerEndpoint} 注解的 WebSocket 实时推送端点。</p>
 */
@Configuration
public class WebSocketConfiguration {

    @Bean
    public ServerEndpointExporter serverEndpointExporter() {
        return new ServerEndpointExporter();
    }
}
