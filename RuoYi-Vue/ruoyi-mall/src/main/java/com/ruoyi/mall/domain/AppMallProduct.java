package com.ruoyi.mall.domain;

import java.math.BigDecimal;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 商品信息（SPU）对象 mall_product
 * 
 * @author ruoyi
 * @date 2025-10-30
 */
public class AppMallProduct extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 商品ID */
    private String productId;

    /** 商品名称 */
    @Excel(name = "商品名称")
    private String productName;

    /** 所属分类ID */
    @Excel(name = "所属分类ID")
    private String categoryId;

    /** 网络图片路径 */
    @Excel(name = "网络图片路径")
    private String neturl;

    /** 图片路径 */
    @Excel(name = "图片路径")
    private String thumb;

    /** 商品详情（富文本） */
    @Excel(name = "商品详情", readConverterExp = "富=文本")
    private String description;

    /** 状态：0-上架，1-下架 */
    @Excel(name = "状态：0-上架，1-下架")
    private Integer status;

    /** 展示价格（来自SKU最小售卖价） */
    private BigDecimal price;

    /** 销售价（所有SKU中的最低价格）*/
    private BigDecimal salePrice;
    /** 原价（所有SKU中的最大原价）*/
    private BigDecimal oldPrice;

    /** 库存总量（SKU库存汇总） */
    private Long totalStock;

    /** 总销量（预留，暂无订单表时为0） */
    private Long totalSales;

    public void setProductId(String productId) 
    {
        this.productId = productId;
    }

    public String getProductId() 
    {
        return productId;
    }

    public void setProductName(String productName) 
    {
        this.productName = productName;
    }

    public String getProductName() 
    {
        return productName;
    }

    public void setCategoryId(String categoryId) 
    {
        this.categoryId = categoryId;
    }

    public String getCategoryId() 
    {
        return categoryId;
    }

    public void setNeturl(String neturl) 
    {
        this.neturl = neturl;
    }

    public String getNeturl() 
    {
        return neturl;
    }

    public void setThumb(String thumb) 
    {
        this.thumb = thumb;
    }

    public String getThumb() 
    {
        return thumb;
    }

    public void setDescription(String description) 
    {
        this.description = description;
    }

    public String getDescription() 
    {
        return description;
    }

    public void setStatus(Integer status) 
    {
        this.status = status;
    }

    public Integer getStatus() 
    {
        return status;
    }

    public void setPrice(BigDecimal price)
    {
        this.price = price;
    }

    public BigDecimal getPrice()
    {
        return price;
    }

    public void setSalePrice(BigDecimal salePrice) { this.salePrice = salePrice; }
    public BigDecimal getSalePrice() { return salePrice; }
    public void setOldPrice(BigDecimal oldPrice) { this.oldPrice = oldPrice; }
    public BigDecimal getOldPrice() { return oldPrice; }

    public void setTotalStock(Long totalStock) { this.totalStock = totalStock; }
    public Long getTotalStock() { return totalStock; }

    public void setTotalSales(Long totalSales) { this.totalSales = totalSales; }
    public Long getTotalSales() { return totalSales; }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("productId", getProductId())
            .append("productName", getProductName())
            .append("categoryId", getCategoryId())
            .append("neturl", getNeturl())
            .append("thumb", getThumb())
            .append("description", getDescription())
            .append("status", getStatus())
            .append("price", getPrice())
            .append("salePrice", getSalePrice())
            .append("oldPrice", getOldPrice())
            .append("totalStock", getTotalStock())
            .append("totalSales", getTotalSales())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}
