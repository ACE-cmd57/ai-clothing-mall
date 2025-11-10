package com.ruoyi.mall.service;

import java.time.LocalDate;
import java.util.List;
import com.ruoyi.mall.domain.Order;
import com.ruoyi.mall.domain.OrderStatusCount;

/**
 * 订单主Service接口
 *
 * @author chenziyi
 * @date 2025-10-28
 */
public interface IOrderService
{


    /**
     * 查询订单主
     *
     * @param orderId 订单主主键
     * @return 订单主
     */
    public Order selectMallOrderByOrderId(Long orderId);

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
     * 批量删除订单主
     *
     * @param orderIds 需要删除的订单主主键集合
     * @return 结果
     */
    public int deleteMallOrderByOrderIds(Long[] orderIds);

    /**
     * 删除订单主信息
     *
     * @param orderId 订单主主键
     * @return 结果
     */
    public int deleteMallOrderByOrderId(Long orderId);
    /**
     * 查询指定日期的订单状态数量统计
     *
     * @param date 日期（如 2025-10-28T00:00）
     * @return 各状态对应的订单数量列表
     */
    List<OrderStatusCount> getOrderStatusCountByDate(LocalDate date);
    List<OrderStatusCount> getOrderStatusCountTrend(String startDate, String endDate);
    List<OrderStatusCount> getOrderStatusCountByPeriod(String type, String date);


}
