package com.mall.controller.merchant;

import com.mall.dto.OrdersCancelDTO;
import com.mall.dto.OrdersPageQueryDTO;
import com.mall.dto.OrdersShipDTO;
import com.mall.result.PageResult;
import com.mall.result.Result;
import com.mall.service.OrderService;
import com.mall.vo.OrderStatisticsVO;
import com.mall.vo.OrderVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 商家端 - 电商订单履约与发货管理接口
 */
@RestController("merchantOrderController")
@RequestMapping("/merchant/order")
@Tag(name = "商家端-订单履约管理")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping("/conditionSearch")
    @Operation(summary = "多条件分页检索订单")
    public Result<PageResult<OrderVO>> conditionSearch(OrdersPageQueryDTO queryDTO) {
        return Result.success(orderService.conditionSearch(queryDTO));
    }

    @GetMapping("/statistics")
    @Operation(summary = "各状态订单数量角标统计")
    public Result<OrderStatisticsVO> statistics() {
        return Result.success(orderService.statistics());
    }

    @GetMapping("/details/{id}")
    @Operation(summary = "查询订单完整详情及明细")
    public Result<OrderVO> details(@PathVariable Long id) {
        return Result.success(orderService.getOrderDetail(id));
    }

    @PutMapping("/ship")
    @Operation(summary = "订单发货并录入物流单号")
    public Result<Void> ship(@RequestBody OrdersShipDTO shipDTO) {
        orderService.ship(shipDTO);
        return Result.success();
    }

    @PutMapping("/cancel")
    @Operation(summary = "商家取消订单或发起售后退款", description = "执行后自动回滚对应商品/套装库存")
    public Result<Void> cancel(@RequestBody OrdersCancelDTO cancelDTO) {
        orderService.cancelOrRefundByMerchant(cancelDTO);
        return Result.success();
    }

    @PutMapping("/complete/{id}")
    @Operation(summary = "手动标记已发货订单完成")
    public Result<Void> complete(@PathVariable Long id) {
        orderService.completeByMerchant(id);
        return Result.success();
    }
}
