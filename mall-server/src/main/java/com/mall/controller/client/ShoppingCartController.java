package com.mall.controller.client;

import com.mall.dto.ShoppingCartDTO;
import com.mall.entity.ShoppingCart;
import com.mall.result.Result;
import com.mall.service.ShoppingCartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 客户端 - 购物车管理接口
 */
@RestController
@RequestMapping("/client/shoppingCart")
@Tag(name = "客户端-购物车管理")
@RequiredArgsConstructor
public class ShoppingCartController {

    private final ShoppingCartService shoppingCartService;

    @PostMapping("/add")
    @Operation(summary = "添加商品或套装至购物车")
    public Result<Void> add(@RequestBody ShoppingCartDTO cartDTO) {
        shoppingCartService.add(cartDTO);
        return Result.success();
    }

    @PostMapping("/sub")
    @Operation(summary = "减少购物车中商品数量（减至 0 自动移除）")
    public Result<Void> sub(@RequestBody ShoppingCartDTO cartDTO) {
        shoppingCartService.sub(cartDTO);
        return Result.success();
    }

    @GetMapping("/list")
    @Operation(summary = "查看当前登录会员购物车清单")
    public Result<List<ShoppingCart>> list() {
        return Result.success(shoppingCartService.listCurrentUserCart());
    }

    @DeleteMapping("/clean")
    @Operation(summary = "清空当前登录会员购物车")
    public Result<Void> clean() {
        shoppingCartService.cleanCurrentUserCart();
        return Result.success();
    }
}
