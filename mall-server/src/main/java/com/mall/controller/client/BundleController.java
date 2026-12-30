package com.mall.controller.client;

import com.mall.entity.Bundle;
import com.mall.result.Result;
import com.mall.service.BundleService;
import com.mall.vo.BundleProductItemVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 客户端 - 组合套装浏览接口（集成 Spring Cache @Cacheable 缓存加速）
 */
@RestController("clientBundleController")
@RequestMapping("/client/bundle")
@Tag(name = "客户端-组合套装浏览")
@RequiredArgsConstructor
public class BundleController {

    private final BundleService bundleService;

    @GetMapping("/list")
    @Cacheable(cacheNames = "bundleCache", key = "#categoryId")
    @Operation(summary = "根据类目查询在售组合套装列表")
    public Result<List<Bundle>> list(@RequestParam Long categoryId) {
        return Result.success(bundleService.listOnSaleByCategoryId(categoryId));
    }

    @GetMapping("/items/{id}")
    @Operation(summary = "查询指定组合套装包含的商品清单")
    public Result<List<BundleProductItemVO>> productItems(@PathVariable Long id) {
        return Result.success(bundleService.getProductItems(id));
    }
}
