package com.mall.controller.merchant;

import com.mall.constant.StatusConstant;
import com.mall.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

/**
 * 商家端 - 商城营业状态开关接口（存储于 Redis）
 */
@RestController("merchantStoreController")
@RequestMapping("/merchant/store")
@Tag(name = "商家端-商城营业状态")
@RequiredArgsConstructor
public class StoreController {

    private final RedisTemplate<String, Object> redisTemplate;

    @PutMapping("/{status}")
    @Operation(summary = "设置商城营业状态", description = "1 表示正常营业，0 表示维护打烊")
    public Result<Void> setStatus(@PathVariable Integer status) {
        redisTemplate.opsForValue().set(StatusConstant.REDIS_STORE_STATUS_KEY, status);
        return Result.success();
    }

    @GetMapping("/status")
    @Operation(summary = "查询当前商城营业状态")
    public Result<Integer> getStatus() {
        Object val = redisTemplate.opsForValue().get(StatusConstant.REDIS_STORE_STATUS_KEY);
        Integer status = val instanceof Number n ? n.intValue() : StatusConstant.ENABLE;
        return Result.success(status);
    }
}
