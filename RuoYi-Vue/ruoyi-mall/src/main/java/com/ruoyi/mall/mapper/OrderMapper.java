package com.ruoyi.mall.mapper;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import com.ruoyi.mall.domain.Order;
import com.ruoyi.mall.domain.OrderStatusCount;
import com.ruoyi.mall.domain.SalesStats;
import org.apache.ibatis.annotations.Param;

/**
 * 订单主Mapper接口
 *
 * @author chenziyi
 * @date 2025-10-28
 */
public interface OrderMapper
{
    /**
     * 查询订单主
     *
     * @param orderId 订单主主键
     * @return 订单主
     */
    public Order selectMallOrderByOrderId(Long orderId);
    List<Order> selectMallOrderListWithUserAndAddress(Order query);
    List<SalesStats> selectSalesStats(Map<String, Object> params);
    List<OrderStatusCount> selectOrderStatusCountByDate(LocalDate date);
    List<OrderStatusCount> selectOrderStatusCountTrend(
            @Param("startDate") String startDate,
            @Param("endDate") String endDate
    );
    List<OrderStatusCount> selectOrderStatusCountByPeriod(@Param("type") String type, @Param("date") String date);

    /**
     * 查询订单主列表
     *
     * @param order 订单主
     * @return 订单主集合
     */
    public List<Order> selectMallOrderList(Order order);

    /**
     * 新增订单主
     *
     * @param order 订单主
     * @return 结果
     */
    public int insertMallOrder(Order order);

    /**
     * 修改订单主
     *
     * @param order 订单主
     * @return 结果
     */
    public int updateMallOrder(Order order);

    /**
     * 删除订单主
     *
     * @param orderId 订单主主键
     * @return 结果
     */
    public int deleteMallOrderByOrderId(Long orderId);

    /**
     * 批量删除订单主
     *
     * @param orderIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteMallOrderByOrderIds(Long[] orderIds);
}
