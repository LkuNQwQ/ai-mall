package com.mall.constant;

/**
 * 商城业务状态与提示文案常量
 */
public final class MessageConstant {

    private MessageConstant() {
    }

    public static final String PASSWORD_ERROR = "账号或密码错误";
    public static final String ACCOUNT_NOT_FOUND = "商家账号不存在";
    public static final String ACCOUNT_LOCKED = "账号已被禁用，请联系超级管理员";
    public static final String ALREADY_EXISTS = "记录已存在，请勿重复提交";
    public static final String UNKNOWN_ERROR = "系统繁忙，请稍后重试";
    public static final String USER_NOT_LOGIN = "用户尚未登录或令牌已失效";
    public static final String LOGIN_FAILED = "登录认证失败";
    public static final String UPLOAD_FAILED = "文件上传失败";
    public static final String PASSWORD_EDIT_FAILED = "原密码校验失败，密码修改未生效";

    public static final String CATEGORY_BE_RELATED_BY_PRODUCT = "当前商品类目下仍关联有商品，不允许删除";
    public static final String CATEGORY_BE_RELATED_BY_BUNDLE = "当前商品类目下仍关联有组合套装，不允许删除";
    public static final String PRODUCT_ON_SALE = "上架销售中的商品不允许直接删除，请先下架";
    public static final String PRODUCT_BE_RELATED_BY_BUNDLE = "该商品已关联组合套装，不允许删除";
    public static final String BUNDLE_ON_SALE = "上架销售中的组合套装不允许直接删除，请先下架";
    public static final String BUNDLE_ENABLE_FAILED = "组合套装内包含未上架商品，无法上架";

    public static final String SHOPPING_CART_IS_NULL = "购物车为空，无法创建订单";
    public static final String ADDRESS_BOOK_IS_NULL = "收货地址不存在，请先填写收货地址";
    public static final String STOCK_NOT_ENOUGH = "商品库存不足，请调整购买数量";
    public static final String STOCK_LOCK_BUSY = "当前抢购人数过多，请稍后重试";
    public static final String ORDER_STATUS_ERROR = "当前订单状态不支持此操作";
    public static final String ORDER_NOT_FOUND = "订单不存在";
    public static final String STORE_CLOSED = "商城当前暂停营业，暂不支持下单";
}
