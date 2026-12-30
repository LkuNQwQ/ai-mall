package com.mall.aspect;

import com.mall.annotation.AutoFill;
import com.mall.constant.AutoFillConstant;
import com.mall.context.BaseContext;
import com.mall.enumeration.OperationType;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.time.LocalDateTime;

/**
 * 公共字段自动填充切面
 * <p>拦截带有 {@link AutoFill} 注解的 Mapper 方法，通过反射自动为实体注入审计时间戳与当前登录人 ID。</p>
 */
@Aspect
@Component
@Slf4j
public class AutoFillAspect {

    @Pointcut("execution(* com.mall.mapper.*.*(..)) && @annotation(com.mall.annotation.AutoFill)")
    public void autoFillPointCut() {
    }

    @Before("autoFillPointCut()")
    public void autoFill(JoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        AutoFill autoFill = signature.getMethod().getAnnotation(AutoFill.class);
        OperationType operationType = autoFill.value();

        Object[] args = joinPoint.getArgs();
        if (args == null || args.length == 0 || args[0] == null) {
            return;
        }
        Object entity = args[0];
        LocalDateTime now = LocalDateTime.now();
        Long currentId = BaseContext.getCurrentId();

        try {
            if (operationType == OperationType.INSERT) {
                invokeIfPresent(entity, AutoFillConstant.SET_CREATE_TIME, LocalDateTime.class, now);
                invokeIfPresent(entity, AutoFillConstant.SET_UPDATE_TIME, LocalDateTime.class, now);
                invokeIfPresent(entity, AutoFillConstant.SET_CREATE_USER, Long.class, currentId);
                invokeIfPresent(entity, AutoFillConstant.SET_UPDATE_USER, Long.class, currentId);
            } else if (operationType == OperationType.UPDATE) {
                invokeIfPresent(entity, AutoFillConstant.SET_UPDATE_TIME, LocalDateTime.class, now);
                invokeIfPresent(entity, AutoFillConstant.SET_UPDATE_USER, Long.class, currentId);
            }
        } catch (Exception e) {
            log.warn("公共字段自动填充反射执行异常，目标类型：{}", entity.getClass().getSimpleName(), e);
        }
    }

    private void invokeIfPresent(Object target, String methodName, Class<?> paramType, Object value) {
        try {
            Method method = target.getClass().getDeclaredMethod(methodName, paramType);
            method.invoke(target, value);
        } catch (NoSuchMethodException ignored) {
            // 部分实体无审计字段时静默跳过
        } catch (Exception e) {
            log.debug("调用 {} 失败：{}", methodName, e.getMessage());
        }
    }
}
