package com.mall.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 微信小程序登录配置属性
 */
@Component
@ConfigurationProperties(prefix = "mall.wechat")
@Data
public class WeChatProperties {

    /** 小程序 AppID */
    private String appid;
    /** 小程序 AppSecret */
    private String secret;
}
