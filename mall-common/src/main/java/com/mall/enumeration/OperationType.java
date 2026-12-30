package com.mall.enumeration;

/**
 * 数据库写操作类型枚举（用于 @AutoFill 公共字段自动填充）
 */
public enum OperationType {
    /** 新增操作：自动填充 createTime / updateTime / createUser / updateUser */
    INSERT,
    /** 更新操作：自动填充 updateTime / updateUser */
    UPDATE
}
