package com.ruoyi.appmall.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 用户收货地址对象 mall_address
 * 
 * @author ruoyi
 * @date 2025-11-04
 */
public class AppMallAddress extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 地址ID */
    private Long adressId;

    /** 用户ID */
    @Excel(name = "用户ID")
    private Long userId;

    /** 收货人姓名 */
    @Excel(name = "收货人姓名")
    private String receiverName;

    /** 手机号 */
    @Excel(name = "手机号")
    private String phone;

    /** 省市区，格式如：浙江省杭州市西湖区 */
    @Excel(name = "省市区")
    private String region;

    /** 详细地址 */
    @Excel(name = "详细地址")
    private String detailAddress;

    /** 地址标记（家/公司/学校等） */
    @Excel(name = "地址标记")
    private String addressLabel;

    /** 是否默认地址 */
    @Excel(name = "是否默认地址")
    private Integer isDefault;

    /** 状态：0-禁用 1-正常 */
    @Excel(name = "状态")
    private Integer status;

    public void setAdressId(Long adressId) 
    {
        this.adressId = adressId;
    }

    public Long getAdressId() 
    {
        return adressId;
    }

    public void setUserId(Long userId) 
    {
        this.userId = userId;
    }

    public Long getUserId() 
    {
        return userId;
    }

    public void setReceiverName(String receiverName) 
    {
        this.receiverName = receiverName;
    }

    public String getReceiverName() 
    {
        return receiverName;
    }

    public void setPhone(String phone) 
    {
        this.phone = phone;
    }

    public String getPhone() 
    {
        return phone;
    }

    public void setRegion(String region) 
    {
        this.region = region;
    }

    public String getRegion() 
    {
        return region;
    }

    public void setDetailAddress(String detailAddress) 
    {
        this.detailAddress = detailAddress;
    }

    public String getDetailAddress() 
    {
        return detailAddress;
    }

    public void setAddressLabel(String addressLabel) 
    {
        this.addressLabel = addressLabel;
    }

    public String getAddressLabel() 
    {
        return addressLabel;
    }

    public void setIsDefault(Integer isDefault) 
    {
        this.isDefault = isDefault;
    }

    public Integer getIsDefault() 
    {
        return isDefault;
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
            .append("adressId", getAdressId())
            .append("userId", getUserId())
            .append("receiverName", getReceiverName())
            .append("phone", getPhone())
            .append("region", getRegion())
            .append("detailAddress", getDetailAddress())
            .append("addressLabel", getAddressLabel())
            .append("isDefault", getIsDefault())
            .append("createTime", getCreateTime())
            .append("updateTime", getUpdateTime())
            .append("status", getStatus())
            .append("remark", getRemark())
            .toString();
    }
}

