package com.ruoyi.mall.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 用户收货地址（省市区合并）对象 mall_address
 *
 * @author chenziyi
 * @date 2025-10-28
 */
public class Address extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 地址ID */
    private Long addressId;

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
    @Excel(name = "省市区，格式如：浙江省杭州市西湖区")
    private String region;

    /** 详细地址 */
    @Excel(name = "详细地址")
    private String detailAddress;

    /** 地址标记（家/公司） */
    @Excel(name = "地址标记", readConverterExp = "家=/公司")
    private String addressLabel;

    /** 默认地址标记 */
    @Excel(name = "默认地址标记", readConverterExp = "0=是,1=否")
    private Integer isDefault;

    /** 状态 */
    @Excel(name = "状态", readConverterExp = "0=正常,1=停用")
    private Integer status;

    /** 用户名 */
    @Excel(name = "用户名")
    private String userName;

    /** 昵称 */
    @Excel(name = "昵称")
    private String nickName;

    /** 邮箱 */
    @Excel(name = "邮箱")
    private String email;


    public void setId(Long addressId)
    {
        this.addressId = addressId;
    }

    public Long getId()
    {
        return addressId;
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
                .append("id", getId())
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

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getNickName() {
        return nickName;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
