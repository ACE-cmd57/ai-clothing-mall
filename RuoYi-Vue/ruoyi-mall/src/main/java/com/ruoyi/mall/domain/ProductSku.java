package com.ruoyi.mall.domain;

import java.math.BigDecimal;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 商品SKU对象 mall_product_sku
 * 
 * @author wqq
 * @date 2025-10-27
 */
public class ProductSku extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** SKU ID */
    private Integer skuId;

    /** 所属商品ID */
    @Excel(name = "所属商品ID")
    private Integer productId;

    /** 规格信息（JSON格式） */
    @Excel(name = "规格信息", readConverterExp = "J=SON格式")
    private String specInfo;

    /** 颜色 */
    @Excel(name = "颜色")
    private Integer color;

    /** 尺码 */
    @Excel(name = "尺码")
    private Integer size;

    /** 原价 */
    @Excel(name = "原价")
    private BigDecimal oldPrice;

    /** 售卖价格 */
    @Excel(name = "售卖价格")
    private BigDecimal salePrice;

    /** 成本价 */
    @Excel(name = "成本价")
    private BigDecimal costPrice;

    /** 库存 */
    @Excel(name = "库存")
    private Long stock;

    /** 是否启用 */
    @Excel(name = "是否启用")
    private Integer status;

    public void setSkuId(Integer skuId) 
    {
        this.skuId = skuId;
    }

    public Integer getSkuId() 
    {
        return skuId;
    }
    public void setProductId(Integer productId) 
    {
        this.productId = productId;
    }

    public Integer getProductId() 
    {
        return productId;
    }
    public void setSpecInfo(String specInfo) 
    {
        this.specInfo = specInfo;
    }

    public String getSpecInfo() 
    {
        return specInfo;
    }
    public void setColor(Integer color) 
    {
        this.color = color;
    }

    public Integer getColor() 
    {
        return color;
    }
    public void setSize(Integer size) 
    {
        this.size = size;
    }

    public Integer getSize() 
    {
        return size;
    }
    public void setOldPrice(BigDecimal oldPrice) 
    {
        this.oldPrice = oldPrice;
    }

    public BigDecimal getOldPrice() 
    {
        return oldPrice;
    }
    public void setSalePrice(BigDecimal salePrice) 
    {
        this.salePrice = salePrice;
    }

    public BigDecimal getSalePrice() 
    {
        return salePrice;
    }
    public void setCostPrice(BigDecimal costPrice) 
    {
        this.costPrice = costPrice;
    }

    public BigDecimal getCostPrice() 
    {
        return costPrice;
    }
    public void setStock(Long stock) 
    {
        this.stock = stock;
    }

    public Long getStock() 
    {
        return stock;
    }
    public void setStatus(Integer status) 
    {
        this.status = status;
    }

    public Integer getStatus() 
    {
        return status;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("skuId", getSkuId())
            .append("productId", getProductId())
            .append("specInfo", getSpecInfo())
            .append("color", getColor())
            .append("size", getSize())
            .append("oldPrice", getOldPrice())
            .append("salePrice", getSalePrice())
            .append("costPrice", getCostPrice())
            .append("stock", getStock())
            .append("status", getStatus())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}
