package com.mall.handler;

import com.mall.constant.MessageConstant;
import com.mall.exception.BaseException;
import com.mall.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.sql.SQLIntegrityConstraintViolationException;

/**
 * 全局异常统一捕获处理器
 * <p>拦截业务异常、数据库唯一键冲突及兜底系统异常，统一封装为标准 {@link Result} 结构返回给调用方。</p>
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * 捕获商城可预期业务异常
     */
    @ExceptionHandler(BaseException.class)
    public Result<Void> handleBaseException(BaseException ex) {
        log.warn("业务校验未通过：{}", ex.getMessage());
        return Result.error(ex.getMessage());
    }

    /**
     * 捕获数据库唯一约束冲突（如用户名、类目名、商品名称重复）
     */
    @ExceptionHandler({DuplicateKeyException.class, SQLIntegrityConstraintViolationException.class})
    public Result<Void> handleDuplicateException(Exception ex) {
        String message = ex.getMessage();
        log.warn("数据库唯一约束冲突：{}", message);
        if (message != null && message.contains("Duplicate entry")) {
            String[] split = message.split("'");
            if (split.length > 1) {
                return Result.error("[" + split[1] + "] 已存在，请勿重复创建");
            }
        }
        return Result.error(MessageConstant.ALREADY_EXISTS);
    }

    /**
     * 兜底未捕获运行时异常
     */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception ex) {
        log.error("系统发生未预期异常：", ex);
        return Result.error(MessageConstant.UNKNOWN_ERROR);
    }
}
