package com.mall.utils;

import lombok.extern.slf4j.Slf4j;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.net.URIBuilder;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * 基于 Apache HttpClient 5 的轻量级 HTTP 客户端工具
 * <p>用于调用微信小程序 jscode2session 等外部 REST 接口。</p>
 */
@Slf4j
public final class HttpClientUtil {

    private HttpClientUtil() {
    }

    /**
     * 发送 HTTP GET 请求并返回 UTF-8 响应文本
     *
     * @param url      目标接口地址
     * @param paramMap 查询参数集合
     * @return 响应体字符串
     */
    public static String doGet(String url, Map<String, String> paramMap) {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            URIBuilder builder = new URIBuilder(url);
            if (paramMap != null) {
                paramMap.forEach(builder::addParameter);
            }
            URI uri = builder.build();
            HttpGet httpGet = new HttpGet(uri);
            return httpClient.execute(httpGet, response -> {
                if (response.getCode() == 200 && response.getEntity() != null) {
                    return EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
                }
                log.warn("HTTP GET 请求返回非 200 状态码：{} -> {}", uri, response.getCode());
                return "";
            });
        } catch (Exception e) {
            log.error("HTTP GET 请求执行异常：{}", url, e);
            return "";
        }
    }
}
