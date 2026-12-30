package com.mall.annotation;

import com.mall.enumeration.OperationType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 公共审计字段自动填充注解（复用并升级自苍穹外卖 AOP 自动填充机制）
 * <p>标注在 Mapper 新增/更新方法上，在执行 SQL 前由 {@link com.mall.aspect.AutoFillAspect} 自动注入创建/更新时间与操作人 ID。</p>
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface AutoFill {

    /** 数据库操作类型：INSERT 或 UPDATE */
    OperationType value();
}
