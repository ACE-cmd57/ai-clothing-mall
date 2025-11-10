package com.ruoyi.mall.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.mall.domain.OrderStatusCount;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import com.ruoyi.mall.mapper.OrderMapper;
import com.ruoyi.mall.domain.Order;
import com.ruoyi.mall.service.IOrderService;
import java.time.LocalDate;
/**
 * 订单主Service业务层处理
 *
 * @author chenziyi
 * @date 2025-10-28
 */
@Service
public class OrderServiceImpl implements IOrderService
{
    @Autowired
    private OrderMapper mallOrderMapper;

    /**
     * 查询订单主
     *
     * @param orderId 订单主主键
     * @return 订单主
     */
    @Override
    public Order selectMallOrderByOrderId(Long orderId)
    {
        return mallOrderMapper.selectMallOrderByOrderId(orderId);
    }

    @Override
    public List<Order> selectMallOrderList(Order query) {
        return mallOrderMapper.selectMallOrderListWithUserAndAddress(query);
    }

    /**
     * 查询订单主列表
     *
     * @param mallOrder 订单主
     * @return 订单主
     */
//    @Override
//    public List<MallOrder> selectMallOrderList(MallOrder mallOrder)
//    {
//        return mallOrderMapper.selectMallOrderList(mallOrder);
//    }

    /**
     * 新增订单主
     *
     * @param order 订单主
     * @return 结果
     */
    @Override
    public int insertMallOrder(Order order)
    {
        order.setCreateTime(DateUtils.getNowDate());
        return mallOrderMapper.insertMallOrder(order);
    }

    /**
     * 修改订单主
     *
     * @param order 订单主
     * @return 结果
     */
    @Override
    public int updateMallOrder(Order order) {
        // 设置更新时间为当前时间
        order.setUpdateTime(DateUtils.getNowDate());
        order.setSendTime(DateUtils.getNowDate());

        // 获取当前登录用户的用户名
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        order.setUpdateBy(currentUsername);

        return mallOrderMapper.updateMallOrder(order);
    }

    /**
     * 批量删除订单主
     *
     * @param orderIds 需要删除的订单主主键
     * @return 结果
     */
    @Override
    public int deleteMallOrderByOrderIds(Long[] orderIds)
    {
        return mallOrderMapper.deleteMallOrderByOrderIds(orderIds);
    }

    /**
     * 删除订单主信息
     *
     * @param orderId 订单主主键
     * @return 结果
     */
    @Override
    public int deleteMallOrderByOrderId(Long orderId)
    {
        return mallOrderMapper.deleteMallOrderByOrderId(orderId);
    }
    @Override
    public List<OrderStatusCount> getOrderStatusCountByDate(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("日期不能为空");
        }
        return mallOrderMapper.selectOrderStatusCountByDate(date);
    }
    @Override
    public List<OrderStatusCount> getOrderStatusCountTrend(String startDate, String endDate) {
        return mallOrderMapper.selectOrderStatusCountTrend(startDate, endDate);
    }
    public List<OrderStatusCount> getOrderStatusCountByPeriod(String type, String date) {
        return mallOrderMapper.selectOrderStatusCountByPeriod(type, date);
    }
}
