package com.ruoyi.appmall.domain;

import java.math.BigDecimal;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 订单明细对象 mall_order_detail
 * 
 * @author ruoyi
 * @date 2025-10-29
 */
public class AppMallOrderDetail extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 明细ID */
    private Long detailId;

    /** 订单ID */
    @Excel(name = "订单ID")
    private Long orderId;

    /** 商品ID(快照) */
    @Excel(name = "商品ID(快照)")
    private Long productId;

    /** SKU ID(快照) */
    @Excel(name = "SKU ID(快照)")
    private Long skuId;

    /** 单价 */
    @Excel(name = "单价")
    private BigDecimal price;

    /** 购买数量 */
    @Excel(name = "购买数量")
    private Long count;

    /** 小计金额 */
    @Excel(name = "小计金额")
    private BigDecimal amount;

    // 以下为查询时的扩展字段（不映射到数据库）
    /** 商品名称（查询时使用） */
    private String productName;

    /** 商品图片（查询时使用） */
    private String productImage;

    /** SKU规格（查询时使用） */
    private String skuSpec;

    /** 单价（查询时使用，同price） */
    private BigDecimal unitPrice;

    /** 数量（查询时使用，同count） */
    private Long quantity;

    public void setDetailId(Long detailId) 
    {
        this.detailId = detailId;
    }

    public Long getDetailId() 
    {
        return detailId;
    }

    public void setOrderId(Long orderId) 
    {
        this.orderId = orderId;
    }

    public Long getOrderId() 
    {
        return orderId;
    }

    public void setProductId(Long productId) 
    {
        this.productId = productId;
    }

    public Long getProductId() 
    {
        return productId;
    }

    public void setSkuId(Long skuId) 
    {
        this.skuId = skuId;
    }

    public Long getSkuId() 
    {
        return skuId;
    }

    public void setPrice(BigDecimal price) 
    {
        this.price = price;
    }

    public BigDecimal getPrice() 
    {
        return price;
    }

    public void setCount(Long count) 
    {
        this.count = count;
    }

    public Long getCount() 
    {
        return count;
    }

    public void setAmount(BigDecimal amount) 
    {
        this.amount = amount;
    }

    public BigDecimal getAmount() 
    {
        return amount;
    }

    public String getProductName() 
    {
        return productName;
    }

    public void setProductName(String productName) 
    {
        this.productName = productName;
    }

    public String getProductImage() 
    {
        return productImage;
    }

    public void setProductImage(String productImage) 
    {
        this.productImage = productImage;
    }

    public String getSkuSpec() 
    {
        return skuSpec;
    }

    public void setSkuSpec(String skuSpec) 
    {
        this.skuSpec = skuSpec;
    }

    public BigDecimal getUnitPrice() 
    {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) 
    {
        this.unitPrice = unitPrice;
    }

    public Long getQuantity() 
    {
        return quantity;
    }

    public void setQuantity(Long quantity) 
    {
        this.quantity = quantity;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("detailId", getDetailId())
            .append("orderId", getOrderId())
            .append("productId", getProductId())
            .append("skuId", getSkuId())
            .append("price", getPrice())
            .append("count", getCount())
            .append("amount", getAmount())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}

