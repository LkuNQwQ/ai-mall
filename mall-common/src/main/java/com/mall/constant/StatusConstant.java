package com.mall.constant;

/**
 * 通用业务状态、密码及 Redis Key 前缀常量
 */
public final class StatusConstant {

    private StatusConstant() {
    }

    /** 启用 / 上架 / 营业中 */
    public static final Integer ENABLE = 1;
    /** 禁用 / 下架 / 暂停营业 */
    public static final Integer DISABLE = 0;

    /** 新建商家运营账号默认初始密码 */
    public static final String DEFAULT_PASSWORD = "123456";

    /** Redis：商城营业状态 Key */
    public static final String REDIS_STORE_STATUS_KEY = "mall:store:status";
    /** Redis：按类目缓存客户端在售商品列表 Key 前缀 */
    public static final String REDIS_PRODUCT_CATEGORY_PREFIX = "mall:product:category:";
    /** Redis：单个商品详情缓存 Key 前缀 */
    public static final String REDIS_PRODUCT_DETAIL_PREFIX = "mall:product:detail:";
    /** Redis：Redisson 商品库存分布式锁 Key 前缀 */
    public static final String REDIS_LOCK_PRODUCT_STOCK_PREFIX = "mall:lock:product:stock:";
    /** Redis：Redisson 套装库存分布式锁 Key 前缀 */
    public static final String REDIS_LOCK_BUNDLE_STOCK_PREFIX = "mall:lock:bundle:stock:";
}
