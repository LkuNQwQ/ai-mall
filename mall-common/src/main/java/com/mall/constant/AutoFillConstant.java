package com.mall.constant;

/**
 * 公共字段自动填充反射方法名常量
 * <p>配合自定义 {@code @AutoFill} 注解与 AOP 切面，在新增或修改数据库记录时自动注入审计字段。</p>
 */
public final class AutoFillConstant {

    private AutoFillConstant() {
    }

    public static final String SET_CREATE_TIME = "setCreateTime";
    public static final String SET_UPDATE_TIME = "setUpdateTime";
    public static final String SET_CREATE_USER = "setCreateUser";
    public static final String SET_UPDATE_USER = "setUpdateUser";
}
