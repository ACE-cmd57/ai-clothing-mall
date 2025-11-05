package com.ruoyi.mall.service;

import java.util.List;

import com.ruoyi.mall.domain.AppMallOrder;
import com.ruoyi.mall.domain.dto.CreateOrderDTO;
import com.ruoyi.mall.domain.vo.AppMallOrderDetailVO;
import com.ruoyi.mall.domain.vo.AppMallOrderVO;

/**
 * 订单主Service接口
 * 
 * @author ruoyi
 * @date 2025-10-29
 */
public interface IAppMallOrderService 
{
    /**
     * 查询订单主
     * 
     * @param orderId 订单主主键
     * @return 订单主
     */
    public AppMallOrder selectOrderByOrderId(Long orderId);

    /**
     * 查询订单主列表
     * 
     * @param order 订单主
     * @return 订单主集合
     */
    public List<AppMallOrder> selectOrderList(AppMallOrder order);

    /**
     * 查询当前用户订单列表（移动端）
     * 
     * @param order 订单查询条件
     * @return 订单列表
     */
    public List<AppMallOrderVO> selectMyOrderList(AppMallOrder order);

    /**
     * 查询订单详情（移动端）
     * 
     * @param orderId 订单ID
     * @param userId 用户ID
     * @return 订单详情
     */
    public AppMallOrderDetailVO selectOrderDetailByOrderId(Long orderId, Long userId);

    /**
     * 新增订单主
     * 
     * @param order 订单主
     * @return 结果
     */
    public int insertOrder(AppMallOrder order);

    /**
     * 修改订单主
     * 
     * @param order 订单主
     * @return 结果
     */
    public int updateOrder(AppMallOrder order);

    /**
     * 批量删除订单主
     * 
     * @param orderIds 需要删除的订单主主键集合
     * @return 结果
     */
    public int deleteOrderByOrderIds(Long[] orderIds);

    /**
     * 删除订单主信息
     * 
     * @param orderId 订单主主键
     * @return 结果
     */
    public int deleteOrderByOrderId(Long orderId);
    
    /**
     * 创建订单（移动端）
     * 
     * @param createOrderDTO 创建订单DTO
     * @param userId 用户ID
     * @return 订单ID
     */
    public Long createOrder(CreateOrderDTO createOrderDTO, Long userId);

    /**
     * 取消订单（移动端）
     * 取消订单时会恢复库存
     * 
     * @param orderId 订单ID
     * @param userId 用户ID
     * @return 结果
     */
    public int cancelOrder(Long orderId, Long userId);
}

