package com.mall.service;

import com.mall.dto.*;
import com.mall.result.PageResult;
import com.mall.vo.OrderPaymentVO;
import com.mall.vo.OrderStatisticsVO;
import com.mall.vo.OrderSubmitVO;
import com.mall.vo.OrderVO;

/**
 * 电商订单核心交易与履约服务接口
 */
public interface OrderService {

    /**
     * 用户提交订单（Redisson 分布式锁 + 数据库乐观扣库存防超卖 + 运费计算）
     */
    OrderSubmitVO submitOrder(OrdersSubmitDTO submitDTO);

    /**
     * 订单支付（更新支付状态并触发 WebSocket 新订单商家提醒）
     */
    OrderPaymentVO payment(OrdersPaymentDTO paymentDTO);

    /**
     * 客户端历史订单分页查询
     */
    PageResult<OrderVO> pageQueryClientOrders(int page, int pageSize, Integer status);

    /**
     * 查询订单完整详情（含商品明细）
     */
    OrderVO getOrderDetail(Long id);

    /**
     * 客户端取消订单（自动回滚商品/套装库存）
     */
    void cancelByClient(Long id);

    /**
     * 再来一单（将原订单商品重新放回购物车）
     */
    void repetition(Long id);

    /**
     * 买家催发货（WebSocket 实时提醒商家）
     */
    void reminder(Long id);

    /**
     * 买家确认收货
     */
    void confirmReceipt(Long id);

    /**
     * 商家端条件分页搜索订单
     */
    PageResult<OrderVO> conditionSearch(OrdersPageQueryDTO queryDTO);

    /**
     * 商家端各状态订单数量统计
     */
    OrderStatisticsVO statistics();

    /**
     * 商家发货并录入物流公司与运单号
     */
    void ship(OrdersShipDTO shipDTO);

    /**
     * 商家取消订单或发起退款（自动回滚库存）
     */
    void cancelOrRefundByMerchant(OrdersCancelDTO cancelDTO);

    /**
     * 商家手动标记订单已完成
     */
    void completeByMerchant(Long id);

    /**
     * 定时任务：自动关闭超时未支付订单并回滚库存
     */
    int cancelTimeoutUnpaidOrders(int timeoutMinutes);

    /**
     * 定时任务：自动确认超期已发货订单
     */
    int autoCompleteShippedOrders(int shippedDays);
}
