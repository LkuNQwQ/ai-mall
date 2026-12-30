package com.mall.controller.merchant;

import com.mall.result.Result;
import com.mall.service.WorkspaceService;
import com.mall.vo.BusinessDataVO;
import com.mall.vo.OrderOverViewVO;
import com.mall.vo.ProductOverViewVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 商家端 - 工作台实时运营总览接口
 */
@RestController
@RequestMapping("/merchant/workspace")
@Tag(name = "商家端-工作台总览")
@RequiredArgsConstructor
public class WorkspaceController {

    private final WorkspaceService workspaceService;

    @GetMapping("/businessData")
    @Operation(summary = "查询今日核心运营指标")
    public Result<BusinessDataVO> businessData() {
        LocalDateTime begin = LocalDateTime.now().with(LocalTime.MIN);
        LocalDateTime end = LocalDateTime.now().with(LocalTime.MAX);
        return Result.success(workspaceService.getBusinessData(begin, end));
    }

    @GetMapping("/overviewOrders")
    @Operation(summary = "查询今日订单状态总览")
    public Result<OrderOverViewVO> overviewOrders() {
        return Result.success(workspaceService.getOrderOverView());
    }

    @GetMapping("/overviewProducts")
    @Operation(summary = "查询商品在售/下架总览")
    public Result<ProductOverViewVO> overviewProducts() {
        return Result.success(workspaceService.getProductOverView());
    }

    @GetMapping("/overviewBundles")
    @Operation(summary = "查询组合套装在售/下架总览")
    public Result<ProductOverViewVO> overviewBundles() {
        return Result.success(workspaceService.getBundleOverView());
    }
}
