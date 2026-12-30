package com.mall.controller.client;

import com.mall.constant.StatusConstant;
import com.mall.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 客户端 - 商城营业状态查询接口
 */
@RestController("clientStoreController")
@RequestMapping("/client/store")
@Tag(name = "客户端-商城状态")
@RequiredArgsConstructor
public class StoreController {

    private final RedisTemplate<String, Object> redisTemplate;

    @GetMapping("/status")
    @Operation(summary = "获取当前商城营业状态", description = "1 表示正常营业，0 表示暂停营业")
    public Result<Integer> getStatus() {
        Object val = redisTemplate.opsForValue().get(StatusConstant.REDIS_STORE_STATUS_KEY);
        Integer status = val instanceof Number n ? n.intValue() : StatusConstant.ENABLE;
        return Result.success(status);
    }
}
