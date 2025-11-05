package com.ruoyi.mall.service.impl;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.mall.domain.AppMallOrder;
import com.ruoyi.mall.domain.AppMallOrderDetail;
import com.ruoyi.mall.domain.dto.CreateOrderDTO;
import com.ruoyi.mall.domain.vo.AppMallOrderDetailVO;
import com.ruoyi.mall.domain.vo.AppMallOrderVO;
import com.ruoyi.mall.mapper.AppMallCartMapper;
import com.ruoyi.mall.mapper.AppMallOrderDetailMapper;
import com.ruoyi.mall.mapper.AppMallOrderMapper;
import com.ruoyi.mall.mapper.AppMallProductSkuMapper;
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
    
    @Autowired
    private AppMallOrderDetailMapper orderDetailMapper;
    
    @Autowired
    private AppMallCartMapper cartMapper;
    
    @Autowired
    private AppMallProductSkuMapper productSkuMapper;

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
    
    /**
     * 创建订单（移动端）
     * 
     * @param createOrderDTO 创建订单DTO
     * @param userId 用户ID
     * @return 订单ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createOrder(CreateOrderDTO createOrderDTO, Long userId)
    {
        // 1. 生成订单号
        String orderNumber = generateOrderNumber();
        
        // 2. 创建订单主表
        AppMallOrder order = new AppMallOrder();
        order.setOrderNumber(orderNumber);
        order.setUserId(userId);
        order.setAddressId(createOrderDTO.getAddressId());
        order.setTotalCount(createOrderDTO.getTotalCount());
        order.setTotalAmount(createOrderDTO.getTotalAmount());
        order.setOrderTime(DateUtils.getNowDate());
        order.setStatus(0); // 0: 待付款
        order.setPaymentMethod(createOrderDTO.getPaymentMethod());
        order.setDelFlag("0");
        order.setCreateTime(DateUtils.getNowDate());
        
        int orderResult = orderMapper.insertOrder(order);
        if (orderResult <= 0) {
            throw new RuntimeException("创建订单失败");
        }
        
        Long orderId = order.getOrderId();
        
        // 3. 创建订单明细并减少库存
        if (createOrderDTO.getOrderItems() != null && !createOrderDTO.getOrderItems().isEmpty()) {
            for (CreateOrderDTO.OrderItemDTO item : createOrderDTO.getOrderItems()) {
                // 3.1 减少SKU库存（原子操作，库存不足时会返回0）
                if (item.getSkuId() != null && item.getCount() != null) {
                    // 将Long类型的skuId转换为String
                    String skuIdStr = String.valueOf(item.getSkuId());
                    int updateStockResult = productSkuMapper.decreaseStock(skuIdStr, item.getCount());
                    if (updateStockResult <= 0) {
                        throw new RuntimeException("商品库存不足，SKU ID: " + item.getSkuId());
                    }
                }
                
                // 3.2 创建订单明细
                AppMallOrderDetail detail = new AppMallOrderDetail();
                detail.setOrderId(orderId);
                detail.setProductId(item.getProductId());
                detail.setSkuId(item.getSkuId());
                detail.setPrice(item.getPrice());
                detail.setCount(item.getCount());
                detail.setAmount(item.getAmount());
                detail.setCreateTime(DateUtils.getNowDate());
                
                int detailResult = orderDetailMapper.insertOrderDetail(detail);
                if (detailResult <= 0) {
                    throw new RuntimeException("创建订单明细失败");
                }
            }
        }
        
        // 4. 删除购物车商品（如果是从购物车结算）
        if (createOrderDTO.getCartIds() != null && !createOrderDTO.getCartIds().isEmpty()) {
            int size = createOrderDTO.getCartIds().size();
            Long[] cartIds = createOrderDTO.getCartIds().toArray(new Long[size]);
            cartMapper.deleteAppMallCartByCartIds(cartIds);
        }
        
        return orderId;
    }
    
    /**
     * 生成订单号
     * 格式：yyyyMMdd + 4位序号，例如：202510240001
     */
    private String generateOrderNumber()
    {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        String datePrefix = sdf.format(new Date());
        
        // 查询当天最大订单号
        String maxOrderNumber = orderMapper.selectMaxOrderNumberByDate(datePrefix);
        
        int sequence = 1;
        if (maxOrderNumber != null && maxOrderNumber.length() >= 12) {
            // 提取最后4位序号
            String seqStr = maxOrderNumber.substring(8);
            try {
                sequence = Integer.parseInt(seqStr) + 1;
            } catch (NumberFormatException e) {
                sequence = 1;
            }
        }
        
        // 格式化序号为4位数字
        String orderNumber = datePrefix + String.format("%04d", sequence);
        return orderNumber;
    }

    /**
     * 取消订单（移动端）
     * 取消订单时会恢复库存
     * 
     * @param orderId 订单ID
     * @param userId 用户ID
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int cancelOrder(Long orderId, Long userId)
    {
        // 1. 验证订单是否存在且属于当前用户
        AppMallOrder order = orderMapper.selectOrderByOrderId(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        
        if (!order.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作此订单");
        }
        
        // 只有待付款状态的订单可以取消
        if (order.getStatus() != 0) {
            throw new RuntimeException("订单状态不允许取消");
        }
        
        // 2. 获取订单明细，恢复库存
        List<AppMallOrderDetail> orderDetails = orderMapper.selectOrderDetailList(orderId);
        if (orderDetails != null && !orderDetails.isEmpty()) {
            for (AppMallOrderDetail detail : orderDetails) {
                // 恢复SKU库存
                if (detail.getSkuId() != null && detail.getCount() != null) {
                    // 将Long类型的skuId转换为String
                    String skuIdStr = String.valueOf(detail.getSkuId());
                    int updateStockResult = productSkuMapper.increaseStock(skuIdStr, detail.getCount());
                    if (updateStockResult <= 0) {
                        throw new RuntimeException("恢复库存失败，SKU ID: " + detail.getSkuId());
                    }
                }
            }
        }
        
        // 3. 更新订单状态为已取消
        order.setStatus(5);  // 5: 已取消
        int result = orderMapper.updateOrder(order);
        
        return result;
    }
}

