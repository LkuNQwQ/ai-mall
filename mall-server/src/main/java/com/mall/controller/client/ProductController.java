package com.mall.controller.client;

import com.mall.result.Result;
import com.mall.service.ProductService;
import com.mall.vo.ProductVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * 客户端 - 商品浏览、搜索与详情接口
 */
@RestController("clientProductController")
@RequestMapping("/client/product")
@Tag(name = "客户端-商品浏览与搜索")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping("/list")
    @Operation(summary = "按类目查询在售商品及规格", description = "命中 Redis 类目缓存时直接返回，减轻数据库查询压力")
    public Result<List<ProductVO>> list(@RequestParam Long categoryId) {
        return Result.success(productService.listOnSaleWithSpecs(categoryId));
    }

    @GetMapping("/search")
    @Operation(summary = "按关键词与最高预算检索在售商品")
    public Result<List<ProductVO>> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) BigDecimal maxPrice) {
        return Result.success(productService.searchOnSaleProducts(keyword, maxPrice));
    }

    @GetMapping("/{id}")
    @Operation(summary = "查看商品详情、实时库存与规格属性")
    public Result<ProductVO> detail(@PathVariable Long id) {
        return Result.success(productService.getByIdWithSpecs(id));
    }
}
