package com.mall.context;

/**
 * 基于 ThreadLocal 的当前登录用户上下文管理器
 * <p>由 JWT 拦截器在请求入口写入当前商家或客户端会员 ID，请求完成后必须调用 {@link #removeCurrentId()} 释放，防止线程池复用造成内存泄漏或数据串号。</p>
 */
public final class BaseContext {

    private static final ThreadLocal<Long> CURRENT_ID_HOLDER = new ThreadLocal<>();

    private BaseContext() {
    }

    public static void setCurrentId(Long id) {
        CURRENT_ID_HOLDER.set(id);
    }

    public static Long getCurrentId() {
        return CURRENT_ID_HOLDER.get();
    }

    public static void removeCurrentId() {
        CURRENT_ID_HOLDER.remove();
    }
}
