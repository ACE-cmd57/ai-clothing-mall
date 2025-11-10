package com.ruoyi.appmall.domain.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * 创建订单DTO
 * 
 * @author ruoyi
 */
public class AppMallCreateOrderDTO 
{
    /** 收货地址ID */
    private Long addressId;
    
    /** 总数量 */
    private Integer totalCount;
    
    /** 总金额 */
    private BigDecimal totalAmount;
    
    /** 支付方式 */
    private String paymentMethod;
    
    /** 订单商品明细列表 */
    private List<OrderItemDTO> orderItems;
    
    /** 购物车ID列表（从购物车结算时使用，用于结算后删除购物车商品） */
    private List<Long> cartIds;
    
    public Long getAddressId() {
        return addressId;
    }
    
    public void setAddressId(Long addressId) {
        this.addressId = addressId;
    }
    
    public Integer getTotalCount() {
        return totalCount;
    }
    
    public void setTotalCount(Integer totalCount) {
        this.totalCount = totalCount;
    }
    
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
    
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
    
    public String getPaymentMethod() {
        return paymentMethod;
    }
    
    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
    
    public List<OrderItemDTO> getOrderItems() {
        return orderItems;
    }
    
    public void setOrderItems(List<OrderItemDTO> orderItems) {
        this.orderItems = orderItems;
    }
    
    public List<Long> getCartIds() {
        return cartIds;
    }
    
    public void setCartIds(List<Long> cartIds) {
        this.cartIds = cartIds;
    }
    
    /**
     * 订单商品明细DTO
     */
    public static class OrderItemDTO {
        /** 商品ID */
        private Long productId;
        
        /** SKU ID */
        private Long skuId;
        
        /** 单价 */
        private BigDecimal price;
        
        /** 购买数量 */
        private Long count;
        
        /** 小计金额 */
        private BigDecimal amount;
        
        public Long getProductId() {
            return productId;
        }
        
        public void setProductId(Long productId) {
            this.productId = productId;
        }
        
        public Long getSkuId() {
            return skuId;
        }
        
        public void setSkuId(Long skuId) {
            this.skuId = skuId;
        }
        
        public BigDecimal getPrice() {
            return price;
        }
        
        public void setPrice(BigDecimal price) {
            this.price = price;
        }
        
        public Long getCount() {
            return count;
        }
        
        public void setCount(Long count) {
            this.count = count;
        }
        
        public BigDecimal getAmount() {
            return amount;
        }
        
        public void setAmount(BigDecimal amount) {
            this.amount = amount;
        }
    }
}

