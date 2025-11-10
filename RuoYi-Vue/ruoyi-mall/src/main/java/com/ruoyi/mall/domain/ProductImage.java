package com.ruoyi.mall.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 商品图片对象 mall_product_image
 * 
 * @author wqq
 * @date 2025-10-27
 */
public class ProductImage extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 图片ID */
    private Integer imageId;

    /** 商品SPU ID */
    @Excel(name = "商品SPU ID")
    private Integer productId;

    /** 图片存储地址 */
    @Excel(name = "图片存储地址")
    private String imageUrl;

    public void setImageId(Integer imageId) 
    {
        this.imageId = imageId;
    }

    public Integer getImageId() 
    {
        return imageId;
    }
    public void setProductId(Integer productId) 
    {
        this.productId = productId;
    }

    public Integer getProductId() 
    {
        return productId;
    }
    public void setImageUrl(String imageUrl) 
    {
        this.imageUrl = imageUrl;
    }

    public String getImageUrl() 
    {
        return imageUrl;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("imageId", getImageId())
            .append("productId", getProductId())
            .append("imageUrl", getImageUrl())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}
