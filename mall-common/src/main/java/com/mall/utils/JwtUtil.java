package com.mall.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Date;
import java.util.Map;

/**
 * 基于 JJWT 0.12.x 的令牌签发与解析工具类
 * <p>升级说明：适配 JDK 17/21 与 JJWT 0.12 新 API，自动对配置密钥做 SHA-256 摘要派生 256-bit HMAC-SHA256 密钥，避免因配置文件短密钥触发 WeakKeyException。</p>
 */
public final class JwtUtil {

    private JwtUtil() {
    }

    /**
     * 生成 JWT 令牌
     *
     * @param secretKey 配置的签名密钥原文
     * @param ttlMillis 有效时长（毫秒）
     * @param claims    自定义业务载荷（如 merchantId / userId）
     * @return 签名后的 JWT 字符串
     */
    public static String createJWT(String secretKey, long ttlMillis, Map<String, Object> claims) {
        long expMillis = System.currentTimeMillis() + ttlMillis;
        Date expiration = new Date(expMillis);

        return Jwts.builder()
                .claims(claims)
                .expiration(expiration)
                .signWith(deriveSecretKey(secretKey))
                .compact();
    }

    /**
     * 校验并解析 JWT 令牌
     *
     * @param secretKey 配置的签名密钥原文
     * @param token     客户端携带的 JWT 字符串
     * @return 解析得到的 Claims 载荷对象
     */
    public static Claims parseJWT(String secretKey, String token) {
        return Jwts.parser()
                .verifyWith(deriveSecretKey(secretKey))
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * 将任意长度字符串安全派生为 256 位对称密钥
     */
    private static SecretKey deriveSecretKey(String secretKey) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] keyBytes = digest.digest(secretKey.getBytes(StandardCharsets.UTF_8));
            return Keys.hmacShaKeyFor(keyBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("初始化 JWT 签名密钥失败", e);
        }
    }
}
