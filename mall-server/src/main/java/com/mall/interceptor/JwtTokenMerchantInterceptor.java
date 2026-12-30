package com.mall.interceptor;

import com.mall.constant.JwtClaimsConstant;
import com.mall.context.BaseContext;
import com.mall.properties.JwtProperties;
import com.mall.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 商家端 JWT 令牌鉴权拦截器（升级至 Jakarta Servlet API，并在请求结束后主动清理 ThreadLocal）
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class JwtTokenMerchantInterceptor implements HandlerInterceptor {

    private final JwtProperties jwtProperties;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }
        String token = request.getHeader(jwtProperties.getMerchantTokenName());
        try {
            Claims claims = JwtUtil.parseJWT(jwtProperties.getMerchantSecretKey(), token);
            Long merchantId = Long.valueOf(claims.get(JwtClaimsConstant.MERCHANT_ID).toString());
            BaseContext.setCurrentId(merchantId);
            return true;
        } catch (Exception ex) {
            log.warn("商家端 JWT 令牌校验失败，URI={}", request.getRequestURI());
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        // 清理当前线程上下文，杜绝 Tomcat 线程池复用造成的登录态串号与内存泄漏
        BaseContext.removeCurrentId();
    }
}
