package com.ruoyi.appmall.service.impl;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.appmall.domain.AppMallOrder;
import com.ruoyi.appmall.domain.AppMallOrderDetail;
import com.ruoyi.appmall.domain.AppMallProductReview;
import com.ruoyi.appmall.domain.dto.AppMallCreateOrderDTO;
import com.ruoyi.appmall.domain.vo.AppMallOrderDetailVO;
import com.ruoyi.appmall.domain.vo.AppMallOrderVO;
import com.ruoyi.appmall.mapper.AppMallOrderDetailMapper;
import com.ruoyi.appmall.mapper.AppMallOrderMapper;
import com.ruoyi.appmall.mapper.AppMallProductReviewMapper;
import com.ruoyi.appmall.service.IAppMallCartService;
import com.ruoyi.appmall.service.IAppMallOrderService;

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
    
    @Autowired
    private AppMallOrderDetailMapper orderDetailMapper;
    
    @Autowired
    private AppMallProductReviewMapper reviewMapper;
    
    @Autowired
    private IAppMallCartService cartService;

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
        
        // 查询该订单的评价信息（如果有）
        AppMallProductReview review = reviewMapper.selectReviewByOrderId(orderId);
        if (review != null) {
            vo.setReview(review);
        }
        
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
    
    /**
     * 创建订单（包含订单明细）
     * 
     * @param createOrderDTO 创建订单DTO
     * @return 订单ID
     */
    @Override
    @Transactional
    public Long createOrder(AppMallCreateOrderDTO createOrderDTO)
    {
        // 获取当前用户ID
        Long userId = SecurityUtils.getUserId();
        
        // 生成订单编号
        String orderNumber = generateOrderNumber();
        
        // 创建订单主表
        AppMallOrder order = new AppMallOrder();
        order.setOrderNumber(orderNumber);
        order.setUserId(userId);
        order.setAddressId(createOrderDTO.getAddressId());
        order.setTotalCount(createOrderDTO.getTotalCount());
        order.setTotalAmount(createOrderDTO.getTotalAmount());
        order.setPaymentMethod(createOrderDTO.getPaymentMethod());
        order.setStatus(0); // 0: 待付款
        order.setOrderTime(new Date());
        
        // 插入订单主表
        int result = orderMapper.insertOrder(order);
        if (result <= 0) {
            throw new RuntimeException("创建订单失败");
        }
        
        // 获取生成的订单ID
        Long orderId = order.getOrderId();
        
        // 创建订单明细
        if (createOrderDTO.getOrderItems() != null && !createOrderDTO.getOrderItems().isEmpty()) {
            for (AppMallCreateOrderDTO.OrderItemDTO itemDTO : createOrderDTO.getOrderItems()) {
                AppMallOrderDetail orderDetail = new AppMallOrderDetail();
                orderDetail.setOrderId(orderId);
                orderDetail.setProductId(itemDTO.getProductId());
                orderDetail.setSkuId(itemDTO.getSkuId());
                orderDetail.setPrice(itemDTO.getPrice());
                orderDetail.setCount(itemDTO.getCount());
                orderDetail.setAmount(itemDTO.getAmount());
                
                // 插入订单明细
                int detailResult = orderDetailMapper.insertOrderDetail(orderDetail);
                if (detailResult <= 0) {
                    throw new RuntimeException("创建订单明细失败");
                }
            }
        }
        
        // 订单创建成功后，删除购物车中对应的商品
        if (createOrderDTO.getCartIds() != null && !createOrderDTO.getCartIds().isEmpty()) {
            List<Long> cartIdList = createOrderDTO.getCartIds();
            Long[] cartIdArray = new Long[cartIdList.size()];
            cartIdArray = cartIdList.toArray(cartIdArray);
            cartService.deleteAppMallCartByCartIds(cartIdArray);
        }
        
        return orderId;
    }
    
    /**
     * 生成订单编号
     * 格式：YYYYMMDD + 4位序号，如：202510240001
     */
    private String generateOrderNumber()
    {
        // 获取当前日期前缀（YYYYMMDD）
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyyMMdd");
        String datePrefix = sdf.format(new Date());
        
        // 查询当天最大订单编号
        String maxOrderNumber = orderMapper.selectMaxOrderNumberByDate(datePrefix);
        
        int sequence = 1;
        if (maxOrderNumber != null && maxOrderNumber.length() >= 12) {
            // 提取序号部分（后4位）
            String sequenceStr = maxOrderNumber.substring(8);
            try {
                sequence = Integer.parseInt(sequenceStr) + 1;
            } catch (NumberFormatException e) {
                sequence = 1;
            }
        }
        
        // 格式化为4位序号
        String sequenceStr = String.format("%04d", sequence);
        
        return datePrefix + sequenceStr;
    }
}

