package com.mall.exception;

/**
 * 商城业务异常基类
 * <p>所有可预期的业务校验失败（如库存不足、账号禁用、订单状态不合法等）均抛出此异常或其子类，由全局异常处理器转换为统一 JSON 响应。</p>
 */
public class BaseException extends RuntimeException {

    public BaseException() {
    }

    public BaseException(String msg) {
        super(msg);
    }
}
