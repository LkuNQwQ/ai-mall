package com.mall.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 双端（商家端 / 客户端）独立 JWT 配置属性
 */
@Component
@ConfigurationProperties(prefix = "mall.jwt")
@Data
public class JwtProperties {

    /** 商家端 JWT 签名密钥（HS256 至少 32 字节） */
    private String merchantSecretKey;
    /** 商家端 JWT 过期时间（毫秒） */
    private long merchantTtl;
    /** 商家端 HTTP 请求头令牌名称 */
    private String merchantTokenName;

    /** 客户端 JWT 签名密钥（HS256 至少 32 字节） */
    private String userSecretKey;
    /** 客户端 JWT 过期时间（毫秒） */
    private long userTtl;
    /** 客户端 HTTP 请求头令牌名称 */
    private String userTokenName;
}
