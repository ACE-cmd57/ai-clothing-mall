package com.ruoyi.mall.domain;

import java.math.BigDecimal;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 订单明细对象 mall_order_detail
 *
 * @author chenziyi
 * @date 2025-10-28
 */
public class OrderDetail extends BaseEntity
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

    // 来自 mall_product
    /** 商品名称 */
    @Excel(name = "商品名称")
    private String productName;

    /** 网络图片路径 */
    @Excel(name = "网络图片路径")
    private String neturl;

    /** 商品详情（富文本） */
    @Excel(name = "商品详情", readConverterExp = "富文本")
    private String description;

    // 来自 mall_product_sku
    /** 颜色 */
    @Excel(name = "颜色")
    private Integer color;

    /** 尺码 */
    @Excel(name = "尺码")
    private Integer size;

    /** 售卖价格 */
    @Excel(name = "售卖价格")
    private BigDecimal salePrice;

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

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getNeturl() {
        return neturl;
    }

    public void setNeturl(String neturl) {
        this.neturl = neturl;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getColor() {
        return color;
    }

    public void setColor(Integer color) {
        this.color = color;
    }

    public Integer getSize() {
        return size;
    }

    public void setSize(Integer size) {
        this.size = size;
    }

    public BigDecimal getSalePrice() {
        return salePrice;
    }

    public void setSalePrice(BigDecimal salePrice) {
        this.salePrice = salePrice;
    }
}
