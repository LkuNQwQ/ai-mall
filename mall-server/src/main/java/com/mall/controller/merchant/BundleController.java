package com.mall.controller.merchant;

import com.mall.dto.BundleDTO;
import com.mall.dto.BundlePageQueryDTO;
import com.mall.result.PageResult;
import com.mall.result.Result;
import com.mall.service.BundleService;
import com.mall.vo.BundleVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商家端 - 组合套装管理接口（写操作集成 @CacheEvict 保持与客户端 Spring Cache 缓存一致）
 */
@RestController("merchantBundleController")
@RequestMapping("/merchant/bundle")
@Tag(name = "商家端-组合套装管理")
@RequiredArgsConstructor
public class BundleController {

    private final BundleService bundleService;

    @PostMapping
    @CacheEvict(cacheNames = "bundleCache", allEntries = true)
    @Operation(summary = "新增组合套装")
    public Result<Void> save(@RequestBody BundleDTO bundleDTO) {
        bundleService.saveWithProducts(bundleDTO);
        return Result.success();
    }

    @GetMapping("/page")
    @Operation(summary = "分页查询组合套装")
    public Result<PageResult<BundleVO>> page(BundlePageQueryDTO queryDTO) {
        return Result.success(bundleService.pageQuery(queryDTO));
    }

    @GetMapping("/{id}")
    @Operation(summary = "查询组合套装详情")
    public Result<BundleVO> getById(@PathVariable Long id) {
        return Result.success(bundleService.getByIdWithProducts(id));
    }

    @PutMapping
    @CacheEvict(cacheNames = "bundleCache", allEntries = true)
    @Operation(summary = "修改组合套装")
    public Result<Void> update(@RequestBody BundleDTO bundleDTO) {
        bundleService.updateWithProducts(bundleDTO);
        return Result.success();
    }

    @DeleteMapping
    @CacheEvict(cacheNames = "bundleCache", allEntries = true)
    @Operation(summary = "批量删除已下架套装")
    public Result<Void> deleteBatch(@RequestParam List<Long> ids) {
        bundleService.deleteBatch(ids);
        return Result.success();
    }

    @PostMapping("/status/{status}")
    @CacheEvict(cacheNames = "bundleCache", allEntries = true)
    @Operation(summary = "组合套装上架或下架")
    public Result<Void> updateStatus(@PathVariable Integer status, @RequestParam Long id) {
        bundleService.updateStatus(status, id);
        return Result.success();
    }
}
