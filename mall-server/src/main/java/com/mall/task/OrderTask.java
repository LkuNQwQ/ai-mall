package com.mall.task;

import com.mall.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 电商订单生命周期定时任务（升级自苍穹外卖 OrderTask，新增超时关单自动回滚库存能力）
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class OrderTask {

    private final OrderService orderService;

    /**
     * 每分钟执行一次：扫描超过 15 分钟未支付的待付款订单，自动取消并释放锁定的商品/套装库存
     */
    @Scheduled(cron = "0 * * * * ?")
    public void processTimeoutUnpaidOrders() {
        int count = orderService.cancelTimeoutUnpaidOrders(15);
        if (count > 0) {
            log.info("定时任务已自动取消 {} 笔超时未支付订单并完成库存回滚", count);
        }
    }

    /**
     * 每天凌晨 01:00 执行：将已发货超过 7 天且买家未手动确认收货的订单自动标记为已完成
     */
    @Scheduled(cron = "0 0 1 * * ?")
    public void processAutoConfirmOrders() {
        int count = orderService.autoCompleteShippedOrders(7);
        if (count > 0) {
            log.info("定时任务已自动确认签收 {} 笔超期已发货订单", count);
        }
    }
}
