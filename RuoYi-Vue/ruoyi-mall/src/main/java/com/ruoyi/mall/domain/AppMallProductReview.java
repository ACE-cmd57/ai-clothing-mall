package com.ruoyi.mall.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 商品评价对象 mall_product_review
 * 
 * @author ruoyi
 * @date 2025-10-30
 */
public class AppMallProductReview extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 评价ID */
    private String reviewId;

    /** 被评价商品ID */
    @Excel(name = "被评价商品ID")
    private String spuId;

    /** 评价人ID */
    @Excel(name = "评价人ID")
    private String userId;

    /** 来源订单ID */
    @Excel(name = "来源订单ID")
    private String orderId;

    /** 评分（1-5星） */
    @Excel(name = "评分", readConverterExp = "1=-5星")
    private String rating;

    /** 评价内容 */
    @Excel(name = "评价内容")
    private String content;

    /** 评价图片列表（JSON数组） */
    @Excel(name = "评价图片列表", readConverterExp = "J=SON数组")
    private String imageList;

    /** 评价时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "评价时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date reviewTime;

    /** 状态 */
    @Excel(name = "状态")
    private Integer status;

    public void setReviewId(String reviewId) 
    {
        this.reviewId = reviewId;
    }

    public String getReviewId() 
    {
        return reviewId;
    }

    public void setSpuId(String spuId) 
    {
        this.spuId = spuId;
    }

    public String getSpuId() 
    {
        return spuId;
    }

    public void setUserId(String userId) 
    {
        this.userId = userId;
    }

    public String getUserId() 
    {
        return userId;
    }

    public void setOrderId(String orderId) 
    {
        this.orderId = orderId;
    }

    public String getOrderId() 
    {
        return orderId;
    }

    public void setRating(String rating) 
    {
        this.rating = rating;
    }

    public String getRating() 
    {
        return rating;
    }

    public void setContent(String content) 
    {
        this.content = content;
    }

    public String getContent() 
    {
        return content;
    }

    public void setImageList(String imageList) 
    {
        this.imageList = imageList;
    }

    public String getImageList() 
    {
        return imageList;
    }

    public void setReviewTime(Date reviewTime) 
    {
        this.reviewTime = reviewTime;
    }

    public Date getReviewTime() 
    {
        return reviewTime;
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
            .append("reviewId", getReviewId())
            .append("spuId", getSpuId())
            .append("userId", getUserId())
            .append("orderId", getOrderId())
            .append("rating", getRating())
            .append("content", getContent())
            .append("imageList", getImageList())
            .append("reviewTime", getReviewTime())
            .append("status", getStatus())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}
