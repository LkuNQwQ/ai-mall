package com.mall.config;

import com.mall.interceptor.JwtTokenMerchantInterceptor;
import com.mall.interceptor.JwtTokenUserInterceptor;
import com.mall.json.JacksonObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

/**
 * Spring MVC 扩展配置类
 * <p>升级说明：改为实现 {@link WebMvcConfigurer} 而非继承 {@code WebMvcConfigurationSupport}，避免覆盖 Spring Boot 3 默认静态资源映射导致 Knife4j {@code /doc.html} 不可访问。</p>
 */
@Configuration
@RequiredArgsConstructor
@Slf4j
public class WebMvcConfiguration implements WebMvcConfigurer {

    private final JwtTokenMerchantInterceptor jwtTokenMerchantInterceptor;
    private final JwtTokenUserInterceptor jwtTokenUserInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        log.info("注册商家端与客户端双端 JWT 鉴权拦截器...");

        registry.addInterceptor(jwtTokenMerchantInterceptor)
                .addPathPatterns("/merchant/**")
                .excludePathPatterns("/merchant/account/login");

        registry.addInterceptor(jwtTokenUserInterceptor)
                .addPathPatterns("/client/**")
                .excludePathPatterns(
                        "/client/user/login",
                        "/client/store/status",
                        "/client/category/list",
                        "/client/product/**",
                        "/client/bundle/**"
                );
    }

    @Override
    public void extendMessageConverters(List<HttpMessageConverter<?>> converters) {
        // 仅在现有 Jackson 转换器上定制日期格式，避免影响 SpringDoc OpenAPI 的 ByteArray / String 转换器
        for (HttpMessageConverter<?> converter : converters) {
            if (converter instanceof MappingJackson2HttpMessageConverter jacksonConverter) {
                jacksonConverter.setObjectMapper(new JacksonObjectMapper());
            }
        }
    }
}
