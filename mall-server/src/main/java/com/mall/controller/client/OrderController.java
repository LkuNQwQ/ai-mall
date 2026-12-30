package com.mall.controller.client;

import com.mall.dto.OrdersPaymentDTO;
import com.mall.dto.OrdersSubmitDTO;
import com.mall.result.Result;
import com.mall.result.PageResult;
import com.mall.service.OrderService;
import com.mall.vo.OrderPaymentVO;
import com.mall.vo.OrderSubmitVO;
import com.mall.vo.OrderVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 客户端 - 商城下单、支付与物流收货接口
 */
@RestController("clientOrderController")
@RequestMapping("/client/order")
@Tag(name = "客户端-订单交易")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/submit")
    @Operation(summary = "提交订单", description = "通过 Redisson 分布式锁 + MySQL 乐观扣库存防超卖，满 99 元自动包邮")
    public Result<OrderSubmitVO> submit(@RequestBody OrdersSubmitDTO submitDTO) {
        return Result.success(orderService.submitOrder(submitDTO));
    }

    @PutMapping("/payment")
    @Operation(summary = "订单支付", description = "支付成功后状态流转为待发货，并通过 WebSocket 实时提醒商家")
    public Result<OrderPaymentVO> payment(@RequestBody OrdersPaymentDTO paymentDTO) {
        return Result.success(orderService.payment(paymentDTO));
    }

    @GetMapping("/historyOrders")
    @Operation(summary = "分页查询个人历史订单")
    public Result<PageResult<OrderVO>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Integer status) {
        return Result.success(orderService.pageQueryClientOrders(page, pageSize, status));
    }

    @GetMapping("/orderDetail/{id}")
    @Operation(summary = "查看订单详情与物流单号")
    public Result<OrderVO> detail(@PathVariable Long id) {
        return Result.success(orderService.getOrderDetail(id));
    }

    @PutMapping("/cancel/{id}")
    @Operation(summary = "买家取消订单", description = "仅待付款/待发货状态支持直接取消，取消后自动回滚库存")
    public Result<Void> cancel(@PathVariable Long id) {
        orderService.cancelByClient(id);
        return Result.success();
    }

    @PostMapping("/repetition/{id}")
    @Operation(summary = "再来一单（复购商品一键加入购物车）")
    public Result<Void> repetition(@PathVariable Long id) {
        orderService.repetition(id);
        return Result.success();
    }

    @GetMapping("/reminder/{id}")
    @Operation(summary = "买家催发货（触发商家端 WebSocket 实时提醒）")
    public Result<Void> reminder(@PathVariable Long id) {
        orderService.reminder(id);
        return Result.success();
    }

    @PutMapping("/confirmReceipt/{id}")
    @Operation(summary = "买家确认收货")
    public Result<Void> confirmReceipt(@PathVariable Long id) {
        orderService.confirmReceipt(id);
        return Result.success();
    }
}
