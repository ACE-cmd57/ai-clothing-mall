package com.ruoyi.mall.domain;

import java.math.BigDecimal;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 购物车对象 mall_cart
 * 
 * @author ruoyi
 * @date 2025-10-31
 */
public class AppMallCart extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** ID（主键） */
    private Long cartId;

    /** 用户ID */
    @Excel(name = "用户ID")
    private Long userId;

    /** 商品ID */
    @Excel(name = "商品ID")
    private Long productId;

    /** SKUID */
    @Excel(name = "SKUID")
    private Long skuId;

    /** 购买数量 */
    @Excel(name = "购买数量")
    private Long count;

    /** 价格 */
    @Excel(name = "价格")
    private BigDecimal price;

    /** 总金额 */
    @Excel(name = "总金额")
    private BigDecimal amount;

    /** 删除标志（0存在 2删除） */
    private String delFlag;

    private AppMallProduct appMallProduct;
    private AppMallProductSku appMallProductSku;

    public AppMallProduct getAppMallProduct() {
        return appMallProduct;
    }

    public void setAppMallProduct(AppMallProduct appMallProduct) {
        this.appMallProduct = appMallProduct;
    }

    public AppMallProductSku getAppMallProductSku() {
        return appMallProductSku;
    }

    public void setAppMallProductSku(AppMallProductSku appMallProductSku) {
        this.appMallProductSku = appMallProductSku;
    }

    public void setCartId(Long cartId)
    {
        this.cartId = cartId;
    }

    public Long getCartId() 
    {
        return cartId;
    }

    public void setUserId(Long userId) 
    {
        this.userId = userId;
    }

    public Long getUserId() 
    {
        return userId;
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

    public void setCount(Long count) 
    {
        this.count = count;
    }

    public Long getCount() 
    {
        return count;
    }

    public void setPrice(BigDecimal price) 
    {
        this.price = price;
    }

    public BigDecimal getPrice() 
    {
        return price;
    }

    public void setAmount(BigDecimal amount) 
    {
        this.amount = amount;
    }

    public BigDecimal getAmount() 
    {
        return amount;
    }

    public void setDelFlag(String delFlag) 
    {
        this.delFlag = delFlag;
    }

    public String getDelFlag() 
    {
        return delFlag;
    }

    @Override
    public String toString() {
        return "AppMallCart{" +
                "cartId=" + cartId +
                ", userId=" + userId +
                ", productId=" + productId +
                ", skuId=" + skuId +
                ", count=" + count +
                ", price=" + price +
                ", amount=" + amount +
                ", delFlag='" + delFlag + '\'' +
                ", appMallProduct=" + appMallProduct +
                ", appMallProductSku=" + appMallProductSku +
                '}';
    }
}
