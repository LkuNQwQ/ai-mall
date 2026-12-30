package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mall.constant.StatusConstant;
import com.mall.entity.Bundle;
import com.mall.entity.Orders;
import com.mall.entity.Product;
import com.mall.entity.User;
import com.mall.mapper.BundleMapper;
import com.mall.mapper.OrderMapper;
import com.mall.mapper.ProductMapper;
import com.mall.mapper.UserMapper;
import com.mall.service.WorkspaceService;
import com.mall.vo.BusinessDataVO;
import com.mall.vo.OrderOverViewVO;
import com.mall.vo.ProductOverViewVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 商家端工作台运营总览服务实现
 */
@Service
@RequiredArgsConstructor
public class WorkspaceServiceImpl implements WorkspaceService {

    private final OrderMapper orderMapper;
    private final UserMapper userMapper;
    private final ProductMapper productMapper;
    private final BundleMapper bundleMapper;

    @Override
    public BusinessDataVO getBusinessData(LocalDateTime begin, LocalDateTime end) {
        int totalOrderCount = Math.toIntExact(orderMapper.selectCount(new LambdaQueryWrapper<Orders>()
                .ge(begin != null, Orders::getOrderTime, begin)
                .le(end != null, Orders::getOrderTime, end)));

        int validOrderCount = Math.toIntExact(orderMapper.selectCount(new LambdaQueryWrapper<Orders>()
                .eq(Orders::getStatus, Orders.COMPLETED)
                .ge(begin != null, Orders::getOrderTime, begin)
                .le(end != null, Orders::getOrderTime, end)));

        Double turnover = orderMapper.sumTurnover(begin, end, Orders.COMPLETED);
        turnover = turnover == null ? 0.0 : turnover;

        double orderCompletionRate = totalOrderCount == 0 ? 0.0 : (double) validOrderCount / totalOrderCount;
        double unitPrice = validOrderCount == 0 ? 0.0 : turnover / validOrderCount;

        int newUsers = Math.toIntExact(userMapper.selectCount(new LambdaQueryWrapper<User>()
                .ge(begin != null, User::getCreateTime, begin)
                .le(end != null, User::getCreateTime, end)));

        return BusinessDataVO.builder()
                .turnover(turnover)
                .validOrderCount(validOrderCount)
                .orderCompletionRate(orderCompletionRate)
                .unitPrice(unitPrice)
                .newUsers(newUsers)
                .build();
    }

    @Override
    public OrderOverViewVO getOrderOverView() {
        LocalDateTime todayStart = LocalDateTime.now().with(LocalTime.MIN);
        int toBeShipped = countTodayOrdersByStatus(todayStart, Orders.TO_BE_SHIPPED);
        int shipped = countTodayOrdersByStatus(todayStart, Orders.SHIPPED);
        int completed = countTodayOrdersByStatus(todayStart, Orders.COMPLETED);
        int cancelled = countTodayOrdersByStatus(todayStart, Orders.CANCELLED)
                + countTodayOrdersByStatus(todayStart, Orders.REFUNDED);
        int all = countTodayOrdersByStatus(todayStart, null);

        return OrderOverViewVO.builder()
                .toBeShippedOrders(toBeShipped)
                .shippedOrders(shipped)
                .completedOrders(completed)
                .cancelledOrders(cancelled)
                .allOrders(all)
                .build();
    }

    @Override
    public ProductOverViewVO getProductOverView() {
        int onSale = Math.toIntExact(productMapper.selectCount(
                new LambdaQueryWrapper<Product>().eq(Product::getStatus, StatusConstant.ENABLE)));
        int offShelf = Math.toIntExact(productMapper.selectCount(
                new LambdaQueryWrapper<Product>().eq(Product::getStatus, StatusConstant.DISABLE)));
        return ProductOverViewVO.builder().onSale(onSale).offShelf(offShelf).build();
    }

    @Override
    public ProductOverViewVO getBundleOverView() {
        int onSale = Math.toIntExact(bundleMapper.selectCount(
                new LambdaQueryWrapper<Bundle>().eq(Bundle::getStatus, StatusConstant.ENABLE)));
        int offShelf = Math.toIntExact(bundleMapper.selectCount(
                new LambdaQueryWrapper<Bundle>().eq(Bundle::getStatus, StatusConstant.DISABLE)));
        return ProductOverViewVO.builder().onSale(onSale).offShelf(offShelf).build();
    }

    private int countTodayOrdersByStatus(LocalDateTime todayStart, Integer status) {
        return Math.toIntExact(orderMapper.selectCount(new LambdaQueryWrapper<Orders>()
                .ge(Orders::getOrderTime, todayStart)
                .eq(status != null, Orders::getStatus, status)));
    }
}
