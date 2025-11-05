package com.ruoyi.mall.controller;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.mall.domain.AppMallOrder;
import com.ruoyi.mall.domain.dto.CreateOrderDTO;
import com.ruoyi.mall.domain.vo.AppMallOrderDetailVO;
import com.ruoyi.mall.domain.vo.AppMallOrderVO;
import com.ruoyi.mall.service.IAppMallOrderService;

/**
 * 订单管理 - 移动端接口
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/mall/order")
public class AppMallOrderController extends BaseController
{
    @Autowired
    private IAppMallOrderService orderService;

    /**
     * 创建订单（移动端）
     */
    @PostMapping
    public AjaxResult createOrder(@RequestBody CreateOrderDTO createOrderDTO)
    {
        try {
            // 获取当前用户ID
            Long userId = SecurityUtils.getUserId();
            
            // 验证必填参数
            if (createOrderDTO.getAddressId() == null) {
                return error("请选择收货地址");
            }
            if (createOrderDTO.getOrderItems() == null || createOrderDTO.getOrderItems().isEmpty()) {
                return error("订单商品不能为空");
            }
            
            // 调用Service创建订单
            Long orderId = orderService.createOrder(createOrderDTO, userId);
            
            return success(orderId);
        } catch (Exception e) {
            logger.error("创建订单失败", e);
            return error("创建订单失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取当前用户订单列表（移动端）
     */
    @GetMapping("/app/myOrders")
    public TableDataInfo getMyOrders(AppMallOrder order)
    {
        startPage();
        // 设置当前用户ID
        order.setUserId(SecurityUtils.getUserId());
        List<AppMallOrderVO> list = orderService.selectMyOrderList(order);
        return getDataTable(list);
    }

    /**
     * 获取订单详情（移动端）
     */
    @GetMapping("/app/detail/{orderId}")
    public AjaxResult getOrderDetail(@PathVariable("orderId") Long orderId)
    {
        // 验证订单是否属于当前用户
        Long userId = SecurityUtils.getUserId();
        AppMallOrderDetailVO orderDetail = orderService.selectOrderDetailByOrderId(orderId, userId);
        if (orderDetail == null) {
            return error("订单不存在或无权访问");
        }
        return success(orderDetail);
    }

    /**
     * 支付订单
     */
    @PostMapping("/pay/{orderId}")
    public AjaxResult payOrder(@PathVariable("orderId") Long orderId, @RequestBody PaymentRequest request)
    {
        try {
            // 验证订单是否属于当前用户
            Long userId = SecurityUtils.getUserId();
            AppMallOrder order = orderService.selectOrderByOrderId(orderId);
            
            if (order == null) {
                return error("订单不存在");
            }
            
            if (!order.getUserId().equals(userId)) {
                return error("无权操作此订单");
            }
            
            if (order.getStatus() != 0) {
                return error("订单状态不允许支付");
            }
            
            // 更新订单状态为待发货（付款后等待商家发货），设置支付信息
            order.setStatus(1);  // 1: 待发货
            order.setPaymentMethod(request.getPaymentMethod());
            order.setPaymentTime(new Date());
            
            int result = orderService.updateOrder(order);
            if (result > 0) {
                return success("支付成功");
            } else {
                return error("支付失败");
            }
        } catch (Exception e) {
            logger.error("支付订单失败", e);
            return error("支付失败：" + e.getMessage());
        }
    }

    /**
     * 取消订单
     */
    @PutMapping("/cancel/{orderId}")
    public AjaxResult cancelOrder(@PathVariable("orderId") Long orderId)
    {
        try {
            Long userId = SecurityUtils.getUserId();
            // 调用Service层的取消订单方法（会恢复库存）
            int result = orderService.cancelOrder(orderId, userId);
            
            if (result > 0) {
                return success("订单已取消");
            } else {
                return error("取消失败");
            }
        } catch (Exception e) {
            logger.error("取消订单失败", e);
            return error("取消失败：" + e.getMessage());
        }
    }

    /**
     * 确认收货
     */
    @PutMapping("/confirm/{orderId}")
    public AjaxResult confirmReceipt(@PathVariable("orderId") Long orderId)
    {
        try {
            // 验证订单是否属于当前用户
            Long userId = SecurityUtils.getUserId();
            AppMallOrder order = orderService.selectOrderByOrderId(orderId);
            
            if (order == null) {
                return error("订单不存在");
            }
            
            if (!order.getUserId().equals(userId)) {
                return error("无权操作此订单");
            }
            
            if (order.getStatus() != 2) {
                return error("订单状态不允许确认收货");
            }
            
            // 更新订单状态为待评价（确认收货后等待用户评价）
            order.setStatus(4);  // 4: 待评价
            int result = orderService.updateOrder(order);
            
            if (result > 0) {
                return success("确认收货成功");
            } else {
                return error("操作失败");
            }
        } catch (Exception e) {
            logger.error("确认收货失败", e);
            return error("操作失败：" + e.getMessage());
        }
    }

    /**
     * 删除订单
     */
    @DeleteMapping("/{orderId}")
    public AjaxResult deleteOrder(@PathVariable("orderId") Long orderId)
    {
        try {
            // 验证订单是否属于当前用户
            Long userId = SecurityUtils.getUserId();
            AppMallOrder order = orderService.selectOrderByOrderId(orderId);
            
            if (order == null) {
                return error("订单不存在");
            }
            
            if (!order.getUserId().equals(userId)) {
                return error("无权操作此订单");
            }
            
            // 只有已完成或已取消的订单可以删除
            if (order.getStatus() != 4 && order.getStatus() != 5) {
                return error("订单状态不允许删除");
            }
            
            int result = orderService.deleteOrderByOrderId(orderId);
            
            if (result > 0) {
                return success("删除成功");
            } else {
                return error("删除失败");
            }
        } catch (Exception e) {
            logger.error("删除订单失败", e);
            return error("删除失败：" + e.getMessage());
        }
    }

    /**
     * 支付请求参数
     */
    public static class PaymentRequest {
        private String paymentMethod;  // 支付方式：wechat/alipay

        public String getPaymentMethod() {
            return paymentMethod;
        }

        public void setPaymentMethod(String paymentMethod) {
            this.paymentMethod = paymentMethod;
        }
    }
}

