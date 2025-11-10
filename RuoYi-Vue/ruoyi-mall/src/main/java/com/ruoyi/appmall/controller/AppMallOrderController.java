package com.ruoyi.appmall.controller;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ruoyi.appmall.domain.AppMallOrder;
import com.ruoyi.appmall.domain.AppMallProductReview;
import com.ruoyi.appmall.domain.vo.AppMallOrderDetailVO;
import com.ruoyi.appmall.domain.vo.AppMallOrderVO;
import com.ruoyi.appmall.service.IAppMallOrderService;
import com.ruoyi.appmall.service.IAppMallProductReviewService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.SecurityUtils;

/**
 * 订单管理 - 移动端接口
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/app/mall/order")
public class AppMallOrderController extends BaseController
{
    @Autowired
    private IAppMallOrderService orderService;

    @Autowired
    private IAppMallProductReviewService reviewService;

    /**
     * 获取当前用户订单列表（移动端）
     */
    @GetMapping("/app/myOrders")
    public TableDataInfo getMyOrders(@ModelAttribute AppMallOrder order)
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
        return AjaxResult.success(orderDetail);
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
                return error("订单状态不允许取消");
            }
            
            // 更新订单状态为已取消
            order.setStatus(5);  // 5: 已取消
            int result = orderService.updateOrder(order);
            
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
     * 创建订单
     */
    @PostMapping("")
    public AjaxResult createOrder(@RequestBody com.ruoyi.appmall.domain.dto.AppMallCreateOrderDTO createOrderDTO)
    {
        try {
            // 验证参数
            if (createOrderDTO.getAddressId() == null) {
                return error("收货地址不能为空");
            }
            if (createOrderDTO.getOrderItems() == null || createOrderDTO.getOrderItems().isEmpty()) {
                return error("订单商品不能为空");
            }
            
            // 创建订单
            Long orderId = orderService.createOrder(createOrderDTO);
            
            if (orderId != null && orderId > 0) {
                return success().put("orderId", orderId);
            } else {
                return error("创建订单失败");
            }
        } catch (Exception e) {
            logger.error("创建订单失败", e);
            return error("创建订单失败：" + e.getMessage());
        }
    }

    /**
     * 更新订单地址
     */
    @PutMapping("/updateAddress/{orderId}")
    public AjaxResult updateOrderAddress(@PathVariable("orderId") Long orderId, @RequestBody UpdateAddressRequest request)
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
            
            // 只有待付款和待发货状态可以修改地址
            if (order.getStatus() != 0 && order.getStatus() != 1) {
                return error("当前订单状态不支持修改地址");
            }
            
            // 更新地址ID（如果提供了addressId，直接更新；否则保持原地址ID）
            if (request.getAddressId() != null) {
                order.setAddressId(request.getAddressId());
            }
            
            int result = orderService.updateOrder(order);
            
            if (result > 0) {
                return success("地址更新成功");
            } else {
                return error("更新失败");
            }
        } catch (Exception e) {
            logger.error("更新订单地址失败", e);
            return error("更新失败：" + e.getMessage());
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

    /**
     * 更新地址请求参数
     */
    public static class UpdateAddressRequest {
        private Long addressId;

        public Long getAddressId() {
            return addressId;
        }

        public void setAddressId(Long addressId) {
            this.addressId = addressId;
        }
    }

    /**
     * 评价订单
     */
    @PostMapping("/review/{orderId}")
    public AjaxResult reviewOrder(@PathVariable("orderId") Long orderId, @RequestBody ReviewRequest request)
    {
        // 获取当前用户ID
        Long userId = SecurityUtils.getUserId();

        // 验证订单是否存在且属于当前用户
        AppMallOrder order = orderService.selectOrderByOrderId(orderId);
        if (order == null) {
            return AjaxResult.error("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            return AjaxResult.error("无权操作此订单");
        }

        // 验证订单状态（只有已完成的订单才能评价）
        if (order.getStatus() != 4) {
            return AjaxResult.error("订单状态不正确，无法评价");
        }

        // 检查是否已经评价过
        AppMallProductReview existingReview = new AppMallProductReview();
        existingReview.setOrderId(orderId);
        existingReview.setUserId(userId);
        List<AppMallProductReview> existingReviews = reviewService.selectAppMallProductReviewList(existingReview);
        if (existingReviews != null && !existingReviews.isEmpty()) {
            return AjaxResult.error("该订单已评价");
        }

        try {
            // 获取订单详情，获取商品ID
            AppMallOrderDetailVO orderDetail = orderService.selectOrderDetailByOrderId(orderId, userId);
            if (orderDetail == null || orderDetail.getItems() == null || orderDetail.getItems().isEmpty()) {
                return AjaxResult.error("订单信息异常");
            }

            // 获取第一个商品的ID（简化处理，实际可能需要为每个商品创建评价）
            Long productId = orderDetail.getItems().get(0).getProductId();

            // 处理图片列表：空字符串转为null，避免JSON字段验证错误
            String imageList = request.getImageList();
            if (imageList != null && imageList.trim().isEmpty()) {
                imageList = null;
            }

            // 创建评价记录
            AppMallProductReview review = new AppMallProductReview();
            review.setSpuId(productId);
            review.setUserId(userId);
            review.setOrderId(orderId);
            review.setRating(request.getRating());
            review.setContent(request.getContent());
            review.setImageList(imageList);
            review.setReviewTime(new Date());
            review.setStatus(1); // 1-正常显示
            review.setCreateBy(String.valueOf(userId));
            review.setCreateTime(new Date());

            // 保存评价
            int result = reviewService.insertAppMallProductReview(review);

            if (result > 0) {
                // 更新订单状态为已评价
                order.setStatus(5); // 5-已评价
                order.setUpdateTime(new Date());
                orderService.updateOrder(order);

                return AjaxResult.success("评价成功");
            } else {
                return AjaxResult.error("评价失败");
            }
        } catch (Exception e) {
            logger.error("评价订单失败", e);
            return AjaxResult.error("评价失败: " + e.getMessage());
        }
    }

    /**
     * 评价请求参数
     */
    public static class ReviewRequest {
        private Integer rating;
        private String content;
        private String imageList;

        public Integer getRating() {
            return rating;
        }

        public void setRating(Integer rating) {
            this.rating = rating;
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }

        public String getImageList() {
            return imageList;
        }

        public void setImageList(String imageList) {
            this.imageList = imageList;
        }
    }
}

