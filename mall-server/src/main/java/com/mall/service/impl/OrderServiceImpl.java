package com.mall.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.constant.MessageConstant;
import com.mall.constant.StatusConstant;
import com.mall.context.BaseContext;
import com.mall.dto.*;
import com.mall.entity.*;
import com.mall.exception.BaseException;
import com.mall.mapper.*;
import com.mall.result.PageResult;
import com.mall.service.OrderService;
import com.mall.vo.OrderPaymentVO;
import com.mall.vo.OrderStatisticsVO;
import com.mall.vo.OrderSubmitVO;
import com.mall.vo.OrderVO;
import com.mall.websocket.WebSocketServer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 电商核心订单与交易履约服务实现
 * <p>
 * 升级亮点：
 * 1. 下单链路融合黑马点评高并发实践：采用「Redisson 分布式 MultiLock（按 Key 排序防死锁）+ MySQL 原子乐观扣减库存」双保险彻底杜绝高并发超卖；
 * 2. 订单状态机升级为标准电商流转：待付款(1) → 待发货(2) → 已发货(3) → 已完成(4) / 已取消(5) / 售后退款(6)；
 * 3. 取消订单、商家退款及定时关单均自动回滚商品/套装库存；
 * 4. 支付成功与买家催发货保留 WebSocket 实时向商家管理端推送提醒。
 * </p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl implements OrderService {

    /** 满额包邮阈值（99 元起包邮，未满收取 8 元基础运费） */
    private static final BigDecimal FREE_SHIPPING_THRESHOLD = new BigDecimal("99.00");
    private static final BigDecimal DEFAULT_FREIGHT = new BigDecimal("8.00");

    private final OrderMapper orderMapper;
    private final OrderDetailMapper orderDetailMapper;
    private final AddressBookMapper addressBookMapper;
    private final ShoppingCartMapper shoppingCartMapper;
    private final ProductMapper productMapper;
    private final BundleMapper bundleMapper;
    private final UserMapper userMapper;
    private final RedissonClient redissonClient;
    private final RedisTemplate<String, Object> redisTemplate;
    private final WebSocketServer webSocketServer;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderSubmitVO submitOrder(OrdersSubmitDTO submitDTO) {
        // 1. 校验商城营业状态
        Object storeStatus = safeGetRedisValue(StatusConstant.REDIS_STORE_STATUS_KEY);
        if (StatusConstant.DISABLE.equals(storeStatus)) {
            throw new BaseException(MessageConstant.STORE_CLOSED);
        }

        // 2. 校验收货地址
        Long userId = BaseContext.getCurrentId();
        AddressBook addressBook = addressBookMapper.selectById(submitDTO.getAddressBookId());
        if (addressBook == null) {
            throw new BaseException(MessageConstant.ADDRESS_BOOK_IS_NULL);
        }

        // 3. 查询当前用户购物车
        List<ShoppingCart> cartList = shoppingCartMapper.selectList(
                new LambdaQueryWrapper<ShoppingCart>().eq(ShoppingCart::getUserId, userId));
        if (CollectionUtils.isEmpty(cartList)) {
            throw new BaseException(MessageConstant.SHOPPING_CART_IS_NULL);
        }

        // 4. 构建有序分布式锁集合（按锁 Key 字典序排序，防止多商品并发下单产生循环死锁）
        List<String> lockKeys = cartList.stream()
                .map(item -> item.getProductId() != null
                        ? StatusConstant.REDIS_LOCK_PRODUCT_STOCK_PREFIX + item.getProductId()
                        : StatusConstant.REDIS_LOCK_BUNDLE_STOCK_PREFIX + item.getBundleId())
                .distinct()
                .sorted()
                .toList();

        RLock[] locks = lockKeys.stream().map(redissonClient::getLock).toArray(RLock[]::new);
        RLock multiLock = redissonClient.getMultiLock(locks);

        boolean locked = false;
        try {
            locked = multiLock.tryLock(5, 30, TimeUnit.SECONDS);
            if (!locked) {
                throw new BaseException(MessageConstant.STOCK_LOCK_BUSY);
            }

            // 5. 逐项执行数据库原子扣减库存（WHERE stock >= qty）并核算实付金额
            BigDecimal goodsTotal = BigDecimal.ZERO;
            for (ShoppingCart cart : cartList) {
                int affected;
                if (cart.getProductId() != null) {
                    affected = productMapper.deductStock(cart.getProductId(), cart.getNumber());
                } else {
                    affected = bundleMapper.deductStock(cart.getBundleId(), cart.getNumber());
                }
                if (affected == 0) {
                    throw new BaseException(MessageConstant.STOCK_NOT_ENOUGH + "：" + cart.getName());
                }
                goodsTotal = goodsTotal.add(cart.getAmount().multiply(BigDecimal.valueOf(cart.getNumber())));
            }

            // 6. 计算运费与总实付金额
            BigDecimal freight = goodsTotal.compareTo(FREE_SHIPPING_THRESHOLD) >= 0 ? BigDecimal.ZERO : DEFAULT_FREIGHT;
            BigDecimal finalAmount = goodsTotal.add(freight);

            User user = userMapper.selectById(userId);
            String fullAddress = buildFullAddress(addressBook);
            String orderNumber = "MALL" + System.currentTimeMillis() + String.format("%04d", userId % 10000);

            Orders orders = Orders.builder()
                    .number(orderNumber)
                    .status(Orders.PENDING_PAYMENT)
                    .userId(userId)
                    .addressBookId(addressBook.getId())
                    .orderTime(LocalDateTime.now())
                    .payMethod(submitDTO.getPayMethod() != null ? submitDTO.getPayMethod() : 1)
                    .payStatus(Orders.UN_PAID)
                    .amount(finalAmount)
                    .freightAmount(freight)
                    .remark(submitDTO.getRemark())
                    .userName(user != null ? user.getName() : null)
                    .phone(addressBook.getPhone())
                    .address(fullAddress)
                    .consignee(addressBook.getConsignee())
                    .build();
            orderMapper.insert(orders);

            // 7. 批量写入订单明细
            for (ShoppingCart cart : cartList) {
                OrderDetail detail = OrderDetail.builder()
                        .orderId(orders.getId())
                        .name(cart.getName())
                        .productId(cart.getProductId())
                        .bundleId(cart.getBundleId())
                        .productSpec(cart.getProductSpec())
                        .number(cart.getNumber())
                        .amount(cart.getAmount())
                        .image(cart.getImage())
                        .build();
                orderDetailMapper.insert(detail);
            }

            // 8. 清空当前用户购物车
            shoppingCartMapper.delete(new LambdaQueryWrapper<ShoppingCart>().eq(ShoppingCart::getUserId, userId));

            return OrderSubmitVO.builder()
                    .id(orders.getId())
                    .orderNumber(orders.getNumber())
                    .orderAmount(orders.getAmount())
                    .freightAmount(orders.getFreightAmount())
                    .orderTime(orders.getOrderTime())
                    .build();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BaseException(MessageConstant.STOCK_LOCK_BUSY);
        } finally {
            if (locked) {
                try {
                    multiLock.unlock();
                } catch (Exception e) {
                    log.warn("释放 Redisson MultiLock 异常：{}", e.getMessage());
                }
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderPaymentVO payment(OrdersPaymentDTO paymentDTO) {
        Long userId = BaseContext.getCurrentId();
        Orders orders = orderMapper.selectOne(new LambdaQueryWrapper<Orders>()
                .eq(Orders::getNumber, paymentDTO.getOrderNumber())
                .eq(Orders::getUserId, userId));
        if (orders == null) {
            throw new BaseException(MessageConstant.ORDER_NOT_FOUND);
        }
        if (!Orders.PENDING_PAYMENT.equals(orders.getStatus())) {
            throw new BaseException(MessageConstant.ORDER_STATUS_ERROR);
        }

        LocalDateTime now = LocalDateTime.now();
        Orders update = Orders.builder()
                .id(orders.getId())
                .status(Orders.TO_BE_SHIPPED)
                .payStatus(Orders.PAID)
                .payMethod(paymentDTO.getPayMethod() != null ? paymentDTO.getPayMethod() : orders.getPayMethod())
                .checkoutTime(now)
                .build();
        orderMapper.updateById(update);

        // 通过 WebSocket 推送新订单待发货提醒给商家后台（type=1 表示新订单提醒）
        Map<String, Object> alert = new HashMap<>();
        alert.put("type", 1);
        alert.put("orderId", orders.getId());
        alert.put("content", "您有新的商城订单待发货，订单号：" + orders.getNumber());
        webSocketServer.sendToAllClient(JSON.toJSONString(alert));

        return OrderPaymentVO.builder()
                .orderNumber(orders.getNumber())
                .payStatusDesc("支付成功，等待商家发货")
                .checkoutTime(now)
                .build();
    }

    @Override
    public PageResult<OrderVO> pageQueryClientOrders(int page, int pageSize, Integer status) {
        OrdersPageQueryDTO dto = new OrdersPageQueryDTO();
        dto.setPage(page);
        dto.setPageSize(pageSize);
        dto.setStatus(status);
        dto.setUserId(BaseContext.getCurrentId());
        return conditionSearch(dto);
    }

    @Override
    public OrderVO getOrderDetail(Long id) {
        Orders orders = orderMapper.selectById(id);
        if (orders == null) {
            throw new BaseException(MessageConstant.ORDER_NOT_FOUND);
        }
        List<OrderDetail> details = orderDetailMapper.selectList(
                new LambdaQueryWrapper<OrderDetail>().eq(OrderDetail::getOrderId, id));
        return toOrderVO(orders, details);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelByClient(Long id) {
        Orders orders = orderMapper.selectById(id);
        if (orders == null || !orders.getUserId().equals(BaseContext.getCurrentId())) {
            throw new BaseException(MessageConstant.ORDER_NOT_FOUND);
        }
        // 仅允许「待付款」或「待发货」状态下直接取消
        if (!Orders.PENDING_PAYMENT.equals(orders.getStatus()) && !Orders.TO_BE_SHIPPED.equals(orders.getStatus())) {
            throw new BaseException("订单已发货或已完成，请联系客服走售后退款流程");
        }

        Orders update = Orders.builder()
                .id(orders.getId())
                .status(Orders.PAID.equals(orders.getPayStatus()) ? Orders.REFUNDED : Orders.CANCELLED)
                .payStatus(Orders.PAID.equals(orders.getPayStatus()) ? Orders.REFUND : orders.getPayStatus())
                .cancelReason("买家主动取消订单")
                .cancelTime(LocalDateTime.now())
                .build();
        orderMapper.updateById(update);

        // 自动回滚订单商品库存
        restoreOrderStock(orders.getId());
    }

    @Override
    public void repetition(Long id) {
        Long userId = BaseContext.getCurrentId();
        List<OrderDetail> details = orderDetailMapper.selectList(
                new LambdaQueryWrapper<OrderDetail>().eq(OrderDetail::getOrderId, id));
        for (OrderDetail detail : details) {
            ShoppingCart cart = ShoppingCart.builder()
                    .userId(userId)
                    .name(detail.getName())
                    .productId(detail.getProductId())
                    .bundleId(detail.getBundleId())
                    .productSpec(detail.getProductSpec())
                    .number(detail.getNumber())
                    .amount(detail.getAmount())
                    .image(detail.getImage())
                    .createTime(LocalDateTime.now())
                    .build();
            shoppingCartMapper.insert(cart);
        }
    }

    @Override
    public void reminder(Long id) {
        Orders orders = orderMapper.selectById(id);
        if (orders == null) {
            throw new BaseException(MessageConstant.ORDER_NOT_FOUND);
        }
        // 通过 WebSocket 推送买家催发货提醒（type=2 表示买家催单）
        Map<String, Object> alert = new HashMap<>();
        alert.put("type", 2);
        alert.put("orderId", orders.getId());
        alert.put("content", "买家催促尽快发货，订单号：" + orders.getNumber());
        webSocketServer.sendToAllClient(JSON.toJSONString(alert));
    }

    @Override
    public void confirmReceipt(Long id) {
        Orders orders = orderMapper.selectById(id);
        if (orders == null || !orders.getUserId().equals(BaseContext.getCurrentId())) {
            throw new BaseException(MessageConstant.ORDER_NOT_FOUND);
        }
        if (!Orders.SHIPPED.equals(orders.getStatus())) {
            throw new BaseException(MessageConstant.ORDER_STATUS_ERROR);
        }
        orderMapper.updateById(Orders.builder()
                .id(orders.getId())
                .status(Orders.COMPLETED)
                .completeTime(LocalDateTime.now())
                .build());
    }

    @Override
    public PageResult<OrderVO> conditionSearch(OrdersPageQueryDTO queryDTO) {
        Page<Orders> page = new Page<>(queryDTO.getPage(), queryDTO.getPageSize());
        LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<Orders>()
                .like(StringUtils.hasText(queryDTO.getNumber()), Orders::getNumber, queryDTO.getNumber())
                .like(StringUtils.hasText(queryDTO.getPhone()), Orders::getPhone, queryDTO.getPhone())
                .eq(queryDTO.getStatus() != null, Orders::getStatus, queryDTO.getStatus())
                .eq(queryDTO.getUserId() != null, Orders::getUserId, queryDTO.getUserId())
                .ge(queryDTO.getBeginTime() != null, Orders::getOrderTime, queryDTO.getBeginTime())
                .le(queryDTO.getEndTime() != null, Orders::getOrderTime, queryDTO.getEndTime())
                .orderByDesc(Orders::getOrderTime);

        Page<Orders> result = orderMapper.selectPage(page, wrapper);
        List<Orders> records = result.getRecords();
        if (CollectionUtils.isEmpty(records)) {
            return new PageResult<>(result.getTotal(), Collections.emptyList());
        }

        List<Long> orderIds = records.stream().map(Orders::getId).toList();
        Map<Long, List<OrderDetail>> detailMap = orderDetailMapper.selectList(
                        new LambdaQueryWrapper<OrderDetail>().in(OrderDetail::getOrderId, orderIds))
                .stream().collect(Collectors.groupingBy(OrderDetail::getOrderId));

        List<OrderVO> voList = records.stream()
                .map(o -> toOrderVO(o, detailMap.getOrDefault(o.getId(), Collections.emptyList())))
                .toList();
        return new PageResult<>(result.getTotal(), voList);
    }

    @Override
    public OrderStatisticsVO statistics() {
        int pendingPayment = Math.toIntExact(orderMapper.selectCount(
                new LambdaQueryWrapper<Orders>().eq(Orders::getStatus, Orders.PENDING_PAYMENT)));
        int toBeShipped = Math.toIntExact(orderMapper.selectCount(
                new LambdaQueryWrapper<Orders>().eq(Orders::getStatus, Orders.TO_BE_SHIPPED)));
        int shipped = Math.toIntExact(orderMapper.selectCount(
                new LambdaQueryWrapper<Orders>().eq(Orders::getStatus, Orders.SHIPPED)));
        return OrderStatisticsVO.builder()
                .pendingPayment(pendingPayment)
                .toBeShipped(toBeShipped)
                .shipped(shipped)
                .build();
    }

    @Override
    public void ship(OrdersShipDTO shipDTO) {
        Orders orders = orderMapper.selectById(shipDTO.getId());
        if (orders == null || !Orders.TO_BE_SHIPPED.equals(orders.getStatus())) {
            throw new BaseException(MessageConstant.ORDER_STATUS_ERROR);
        }
        orderMapper.updateById(Orders.builder()
                .id(orders.getId())
                .status(Orders.SHIPPED)
                .shippingCompany(StringUtils.hasText(shipDTO.getShippingCompany()) ? shipDTO.getShippingCompany() : "顺丰速运")
                .shippingNo(shipDTO.getShippingNo())
                .shipTime(LocalDateTime.now())
                .build());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrRefundByMerchant(OrdersCancelDTO cancelDTO) {
        Orders orders = orderMapper.selectById(cancelDTO.getId());
        if (orders == null) {
            throw new BaseException(MessageConstant.ORDER_NOT_FOUND);
        }
        if (Orders.CANCELLED.equals(orders.getStatus()) || Orders.REFUNDED.equals(orders.getStatus())) {
            throw new BaseException(MessageConstant.ORDER_STATUS_ERROR);
        }

        boolean alreadyPaid = Orders.PAID.equals(orders.getPayStatus());
        orderMapper.updateById(Orders.builder()
                .id(orders.getId())
                .status(alreadyPaid ? Orders.REFUNDED : Orders.CANCELLED)
                .payStatus(alreadyPaid ? Orders.REFUND : orders.getPayStatus())
                .cancelReason(cancelDTO.getCancelReason())
                .cancelTime(LocalDateTime.now())
                .build());

        restoreOrderStock(orders.getId());
    }

    @Override
    public void completeByMerchant(Long id) {
        Orders orders = orderMapper.selectById(id);
        if (orders == null || !Orders.SHIPPED.equals(orders.getStatus())) {
            throw new BaseException(MessageConstant.ORDER_STATUS_ERROR);
        }
        orderMapper.updateById(Orders.builder()
                .id(orders.getId())
                .status(Orders.COMPLETED)
                .completeTime(LocalDateTime.now())
                .build());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int cancelTimeoutUnpaidOrders(int timeoutMinutes) {
        LocalDateTime deadline = LocalDateTime.now().minusMinutes(timeoutMinutes);
        List<Orders> timeoutOrders = orderMapper.selectList(new LambdaQueryWrapper<Orders>()
                .eq(Orders::getStatus, Orders.PENDING_PAYMENT)
                .lt(Orders::getOrderTime, deadline));
        for (Orders order : timeoutOrders) {
            orderMapper.updateById(Orders.builder()
                    .id(order.getId())
                    .status(Orders.CANCELLED)
                    .cancelReason("订单超时未支付，系统自动关闭")
                    .cancelTime(LocalDateTime.now())
                    .build());
            restoreOrderStock(order.getId());
        }
        return timeoutOrders.size();
    }

    @Override
    public int autoCompleteShippedOrders(int shippedDays) {
        LocalDateTime deadline = LocalDateTime.now().minusDays(shippedDays);
        List<Orders> shippedOrders = orderMapper.selectList(new LambdaQueryWrapper<Orders>()
                .eq(Orders::getStatus, Orders.SHIPPED)
                .lt(Orders::getShipTime, deadline));
        for (Orders order : shippedOrders) {
            orderMapper.updateById(Orders.builder()
                    .id(order.getId())
                    .status(Orders.COMPLETED)
                    .completeTime(LocalDateTime.now())
                    .build());
        }
        return shippedOrders.size();
    }

    /**
     * 按订单明细回滚对应的商品/套装库存
     */
    private void restoreOrderStock(Long orderId) {
        List<OrderDetail> details = orderDetailMapper.selectList(
                new LambdaQueryWrapper<OrderDetail>().eq(OrderDetail::getOrderId, orderId));
        for (OrderDetail detail : details) {
            if (detail.getProductId() != null) {
                productMapper.restoreStock(detail.getProductId(), detail.getNumber());
            } else if (detail.getBundleId() != null) {
                bundleMapper.restoreStock(detail.getBundleId(), detail.getNumber());
            }
        }
    }

    private OrderVO toOrderVO(Orders orders, List<OrderDetail> details) {
        OrderVO vo = new OrderVO();
        BeanUtils.copyProperties(orders, vo);
        vo.setOrderDetailList(details);
        String summary = details.stream()
                .map(d -> d.getName() + "*" + d.getNumber() + ";")
                .collect(Collectors.joining(" "));
        vo.setOrderProducts(summary);
        return vo;
    }

    private String buildFullAddress(AddressBook ab) {
        return (ab.getProvinceName() == null ? "" : ab.getProvinceName())
                + (ab.getCityName() == null ? "" : ab.getCityName())
                + (ab.getDistrictName() == null ? "" : ab.getDistrictName())
                + (ab.getDetail() == null ? "" : ab.getDetail());
    }

    private Object safeGetRedisValue(String key) {
        try {
            return redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            log.warn("读取 Redis 营业状态失败，默认按营业中放行：{}", e.getMessage());
            return StatusConstant.ENABLE;
        }
    }
}
