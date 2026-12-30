package com.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mall.dto.GoodsSalesDTO;
import com.mall.entity.Orders;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 电商订单主表持久层接口（含营业额聚合与热销商品 Top10 统计 SQL）
 */
@Mapper
public interface OrderMapper extends BaseMapper<Orders> {

    /**
     * 统计指定时间区间及状态下的订单总营业额
     */
    @Select("<script>" +
            "SELECT IFNULL(SUM(amount), 0) FROM orders " +
            "<where>" +
            "  <if test='begin != null'> AND order_time &gt;= #{begin} </if>" +
            "  <if test='end != null'> AND order_time &lt;= #{end} </if>" +
            "  <if test='status != null'> AND status = #{status} </if>" +
            "</where>" +
            "</script>")
    Double sumTurnover(@Param("begin") LocalDateTime begin,
                       @Param("end") LocalDateTime end,
                       @Param("status") Integer status);

    /**
     * 统计指定时间段内已完成订单的热销商品 Top10
     */
    @Select("<script>" +
            "SELECT od.name AS name, SUM(od.number) AS number " +
            "FROM order_detail od INNER JOIN orders o ON od.order_id = o.id " +
            "WHERE o.status = 4 " +
            "<if test='begin != null'> AND o.order_time &gt;= #{begin} </if>" +
            "<if test='end != null'> AND o.order_time &lt;= #{end} </if>" +
            "GROUP BY od.name " +
            "ORDER BY number DESC " +
            "LIMIT 10" +
            "</script>")
    List<GoodsSalesDTO> getSalesTop10(@Param("begin") LocalDateTime begin,
                                      @Param("end") LocalDateTime end);
}
