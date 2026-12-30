package com.mall.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 商城统一 REST 响应结果封装
 *
 * @param <T> 业务数据负载类型
 */
@Data
@Schema(description = "统一响应结构")
public class Result<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "业务状态码：1 表示成功，0 表示失败", example = "1")
    private Integer code;

    @Schema(description = "提示信息（失败时返回具体错误原因）")
    private String msg;

    @Schema(description = "响应业务数据")
    private T data;

    public static <T> Result<T> success() {
        Result<T> result = new Result<>();
        result.code = 1;
        return result;
    }

    public static <T> Result<T> success(T object) {
        Result<T> result = new Result<>();
        result.data = object;
        result.code = 1;
        return result;
    }

    public static <T> Result<T> error(String msg) {
        Result<T> result = new Result<>();
        result.msg = msg;
        result.code = 0;
        return result;
    }
}
