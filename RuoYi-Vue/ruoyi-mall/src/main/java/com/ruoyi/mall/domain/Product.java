package com.ruoyi.mall.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 商品信息（SPU）对象 mall_product
 *
 * @author TLN
 * @date 2025-10-27
 */
public class Product extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 商品ID */
    private Integer productId;

    /** 商品名称 */
    @Excel(name = "商品名称")
    private String productName;

    /** 分类ID（数据库存储用）*/
    private Integer categoryId;

    /** 所属分类ID */
    @Excel(name = "所属分类")
    private String categoryName;;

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

    public String getCategoryName() {return categoryName;}
    public void setCategoryName(String categoryName) {this.categoryName = categoryName;}

    public void setProductId(Integer productId)
    {
        this.productId = productId;
    }

    public Integer getProductId()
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
    public void setCategoryId(Integer categoryId)
    {
        this.categoryId = categoryId;
    }

    public Integer getCategoryId()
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
                .append("createBy", getCreateBy())
                .append("createTime", getCreateTime())
                .append("updateBy", getUpdateBy())
                .append("updateTime", getUpdateTime())
                .append("remark", getRemark())
                .toString();
    }
}
