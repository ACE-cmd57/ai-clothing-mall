package com.ruoyi.mall.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.mall.mapper.AppMallOrderMapper;
import com.ruoyi.mall.domain.AppMallOrder;
import com.ruoyi.mall.domain.vo.AppMallOrderVO;
import com.ruoyi.mall.domain.vo.AppMallOrderDetailVO;
import com.ruoyi.mall.service.IAppMallOrderService;

/**
 * 订单Service业务层处理
 * 
 * @author ruoyi
 */
@Service
public class AppMallOrderServiceImpl implements IAppMallOrderService 
{
    @Autowired
    private AppMallOrderMapper orderMapper;

    /**
     * 查询订单
     * 
     * @param orderId 订单主键
     * @return 订单
     */
    @Override
    public AppMallOrder selectOrderByOrderId(Long orderId)
    {
        return orderMapper.selectOrderByOrderId(orderId);
    }

    /**
     * 查询订单列表
     * 
     * @param order 订单
     * @return 订单
     */
    @Override
    public List<AppMallOrder> selectOrderList(AppMallOrder order)
    {
        return orderMapper.selectOrderList(order);
    }

    /**
     * 查询当前用户订单列表（移动端）
     * 
     * @param order 订单查询条件
     * @return 订单列表
     */
    @Override
    public List<AppMallOrderVO> selectMyOrderList(AppMallOrder order)
    {
        // 直接使用 Mapper 的 VO 查询，已包含商品信息
        return orderMapper.selectOrderVOList(order);
    }

    /**
     * 查询订单详情（移动端）
     * 
     * @param orderId 订单ID
     * @param userId 用户ID
     * @return 订单详情
     */
    @Override
    public AppMallOrderDetailVO selectOrderDetailByOrderId(Long orderId, Long userId)
    {
        // 先验证订单是否存在且属于当前用户
        AppMallOrder order = orderMapper.selectOrderByOrderId(orderId);
        
        if (order == null || !order.getUserId().equals(userId)) {
            return null;
        }
        
        // 直接使用 Mapper 查询详情（已包含订单明细和商品信息）
        AppMallOrderDetailVO vo = orderMapper.selectOrderDetailByOrderId(orderId);
        return vo;
    }

    /**
     * 新增订单
     * 
     * @param order 订单
     * @return 结果
     */
    @Override
    public int insertOrder(AppMallOrder order)
    {
        return orderMapper.insertOrder(order);
    }

    /**
     * 修改订单
     * 
     * @param order 订单
     * @return 结果
     */
    @Override
    public int updateOrder(AppMallOrder order)
    {
        return orderMapper.updateOrder(order);
    }

    /**
     * 批量删除订单
     * 
     * @param orderIds 需要删除的订单主键
     * @return 结果
     */
    @Override
    public int deleteOrderByOrderIds(Long[] orderIds)
    {
        return orderMapper.deleteOrderByOrderIds(orderIds);
    }

    /**
     * 删除订单信息
     * 
     * @param orderId 订单主键
     * @return 结果
     */
    @Override
    public int deleteOrderByOrderId(Long orderId)
    {
        return orderMapper.deleteOrderByOrderId(orderId);
    }
}

