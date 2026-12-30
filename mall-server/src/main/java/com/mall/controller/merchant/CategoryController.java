package com.mall.controller.merchant;

import com.mall.dto.CategoryDTO;
import com.mall.dto.CategoryPageQueryDTO;
import com.mall.entity.Category;
import com.mall.result.PageResult;
import com.mall.result.Result;
import com.mall.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商家端 - 商品类目管理接口
 */
@RestController("merchantCategoryController")
@RequestMapping("/merchant/category")
@Tag(name = "商家端-商品类目管理")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @PostMapping
    @Operation(summary = "新增商品类目")
    public Result<Void> save(@RequestBody CategoryDTO categoryDTO) {
        categoryService.save(categoryDTO);
        return Result.success();
    }

    @GetMapping("/page")
    @Operation(summary = "分页查询商品类目")
    public Result<PageResult<Category>> page(CategoryPageQueryDTO queryDTO) {
        return Result.success(categoryService.pageQuery(queryDTO));
    }

    @DeleteMapping
    @Operation(summary = "根据 ID 删除类目", description = "若类目下仍存在关联商品或套装则拒绝删除")
    public Result<Void> deleteById(@RequestParam Long id) {
        categoryService.deleteById(id);
        return Result.success();
    }

    @PutMapping
    @Operation(summary = "修改商品类目")
    public Result<Void> update(@RequestBody CategoryDTO categoryDTO) {
        categoryService.update(categoryDTO);
        return Result.success();
    }

    @PostMapping("/status/{status}")
    @Operation(summary = "启用或禁用商品类目")
    public Result<Void> updateStatus(@PathVariable Integer status, @RequestParam Long id) {
        categoryService.updateStatus(status, id);
        return Result.success();
    }

    @GetMapping("/list")
    @Operation(summary = "按类型查询启用类目列表")
    public Result<List<Category>> list(@RequestParam(required = false) Integer type) {
        return Result.success(categoryService.list(type));
    }
}
