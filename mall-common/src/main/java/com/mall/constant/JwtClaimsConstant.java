package com.mall.constant;

/**
 * JWT 令牌载荷（Claims）键名常量
 */
public final class JwtClaimsConstant {

    private JwtClaimsConstant() {
    }

    /** 商家端管理员主键 ID */
    public static final String MERCHANT_ID = "merchantId";
    /** 客户端会员主键 ID */
    public static final String USER_ID = "userId";
    /** 账号用户名 */
    public static final String USERNAME = "username";
    /** 用户显示姓名/昵称 */
    public static final String NAME = "name";
}
