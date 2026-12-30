package com.mall.controller.merchant;

import com.mall.dto.ProductDTO;
import com.mall.dto.ProductPageQueryDTO;
import com.mall.entity.Product;
import com.mall.result.PageResult;
import com.mall.result.Result;
import com.mall.service.ProductService;
import com.mall.vo.ProductVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商家端 - 商品 SPU、规格与库存管理接口
 */
@RestController("merchantProductController")
@RequestMapping("/merchant/product")
@Tag(name = "商家端-商品与库存管理")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping
    @Operation(summary = "新增商品（含规格属性）")
    public Result<Void> save(@RequestBody ProductDTO productDTO) {
        productService.saveWithSpecs(productDTO);
        return Result.success();
    }

    @GetMapping("/page")
    @Operation(summary = "商品条件分页查询")
    public Result<PageResult<ProductVO>> page(ProductPageQueryDTO queryDTO) {
        return Result.success(productService.pageQuery(queryDTO));
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据 ID 查询商品详情及规格")
    public Result<ProductVO> getById(@PathVariable Long id) {
        return Result.success(productService.getByIdWithSpecs(id));
    }

    @PutMapping
    @Operation(summary = "修改商品信息与规格")
    public Result<Void> update(@RequestBody ProductDTO productDTO) {
        productService.updateWithSpecs(productDTO);
        return Result.success();
    }

    @DeleteMapping
    @Operation(summary = "批量删除已下架商品")
    public Result<Void> deleteBatch(@RequestParam List<Long> ids) {
        productService.deleteBatch(ids);
        return Result.success();
    }

    @PostMapping("/status/{status}")
    @CacheEvict(cacheNames = "bundleCache", allEntries = true)
    @Operation(summary = "商品上架或下架", description = "下架商品时将自动联动下架包含该商品的组合套装并清理套装缓存")
    public Result<Void> updateStatus(@PathVariable Integer status, @RequestParam Long id) {
        productService.updateStatus(status, id);
        return Result.success();
    }

    @PutMapping("/stock")
    @Operation(summary = "快速调整商品可售库存")
    public Result<Void> updateStock(@RequestParam Long id, @RequestParam Integer stock) {
        productService.updateStock(id, stock);
        return Result.success();
    }

    @GetMapping("/list")
    @Operation(summary = "根据类目查询在售商品列表")
    public Result<List<Product>> list(@RequestParam(required = false) Long categoryId) {
        return Result.success(productService.listByCategoryId(categoryId));
    }
}
