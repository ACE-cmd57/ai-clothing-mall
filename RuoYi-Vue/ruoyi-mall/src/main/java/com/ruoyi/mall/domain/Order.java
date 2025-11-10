package com.ruoyi.mall.domain;

import java.math.BigDecimal;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 订单主对象 mall_order
 *
 * @author chenziyi
 * @date 2025-10-28
 */
public class Order extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** ID（主键） */
    private Long orderId;

    /** 订单编号(202510240001） */
    @Excel(name = "订单编号(202510240001）")
    private String orderNumber;

    /** 用户号(关联下单的用户) */
    @Excel(name = "用户号(关联下单的用户)")
    private Long userId;

    /** 总数量 */
    @Excel(name = "总数量")
    private Integer totalCount;

    /** 总金额 */
    @Excel(name = "总金额")
    private BigDecimal totalAmount;

    /** 下单时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")  // 修改这里，增加时间部分
    @Excel(name = "下单时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date orderTime;

    // 新增时间字段
    private String beginOrderTime;
    private String endOrderTime;

    // getter/setter 必须要有！
    public String getBeginOrderTime() { return beginOrderTime; }
    public void setBeginOrderTime(String beginOrderTime) { this.beginOrderTime = beginOrderTime; }

    public String getEndOrderTime() { return endOrderTime; }
    public void setEndOrderTime(String endOrderTime) { this.endOrderTime = endOrderTime; }

    /** 发货时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")  // 修改这里，增加时间部分
    @Excel(name = "发货时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date sendTime;


    /** 快递单号 */
    @Excel(name = "快递单号")
    private String deliverNumber;

    /** 收货地址 */
    @Excel(name = "收货地址")
    private Long addressId;

    /** 支付方式(如微信、支付宝) */
    @Excel(name = "支付方式(如微信、支付宝)")
    private String paymentMethod;

    /** 支付时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")  // 修改这里，增加时间部分
    @Excel(name = "支付时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date paymentTime;

    /** 订单状态(0待付款 1待发货 2待收货 3已完成 4待评价 5已取消) */
    @Excel(name = "订单状态(0待付款 1待发货 2待收货 3已完成 4待评价 5已取消)")
    private Integer status;


    /** 删除标志（0未删除 1已删除） */
    private String delFlag;


    private String userName;      // 用户名

    private String nickName;      // 昵称
    private String receiverName;  // 收货人姓名
    private String receiverPhone; // 收货人电话
    private String region;        // 区域
    private String detailAddress; // 详细地址
    private String addressLabel;  // 地址标签

    private String updateBy;


    public void setOrderId(Long orderId)
    {
        this.orderId = orderId;
    }

    public Long getOrderId()
    {
        return orderId;
    }
    public void setOrderNumber(String orderNumber)
    {
        this.orderNumber = orderNumber;
    }

    public String getOrderNumber()
    {
        return orderNumber;
    }
    public void setUserId(Long userId)
    {
        this.userId = userId;
    }

    public Long getUserId()
    {
        return userId;
    }
    public void setTotalCount(Integer totalCount)
    {
        this.totalCount = totalCount;
    }

    public Integer getTotalCount()
    {
        return totalCount;
    }
    public void setTotalAmount(BigDecimal totalAmount)
    {
        this.totalAmount = totalAmount;
    }

    public BigDecimal getTotalAmount()
    {
        return totalAmount;
    }
    public void setOrderTime(Date orderTime)
    {
        this.orderTime = orderTime;
    }

    public Date getOrderTime()
    {
        return orderTime;
    }
    public void setSendTime(Date sendTime)
    {
        this.sendTime = sendTime;
    }

    public Date getSendTime()
    {
        return sendTime;
    }
    public void setDeliverNumber(String deliverNumber)
    {
        this.deliverNumber = deliverNumber;
    }

    public String getDeliverNumber()
    {
        return deliverNumber;
    }
    public void setAddressId(Long addressId)
    {
        this.addressId = addressId;
    }

    public Long getAddressId()
    {
        return addressId;
    }
    public void setPaymentMethod(String paymentMethod)
    {
        this.paymentMethod = paymentMethod;
    }

    public String getPaymentMethod()
    {
        return paymentMethod;
    }
    public void setPaymentTime(Date paymentTime)
    {
        this.paymentTime = paymentTime;
    }

    public Date getPaymentTime()
    {
        return paymentTime;
    }
    public void setStatus(Integer status)
    {
        this.status = status;
    }

    public Integer getStatus()
    {
        return status;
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
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
                .append("orderId", getOrderId())
                .append("orderNumber", getOrderNumber())
                .append("userId", getUserId())
                .append("totalCount", getTotalCount())
                .append("totalAmount", getTotalAmount())
                .append("orderTime", getOrderTime())
                .append("sendTime", getSendTime())
                .append("deliverNumber", getDeliverNumber())
                .append("addressId", getAddressId())
                .append("paymentMethod", getPaymentMethod())
                .append("paymentTime", getPaymentTime())
                .append("status", getStatus())
                .append("delFlag", getDelFlag())
                .append("createBy", getCreateBy())
                .append("createTime", getCreateTime())
                .append("updateBy", getUpdateBy())
                .append("updateTime", getUpdateTime())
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

    public String getReceiverName() {
        return receiverName;
    }

    public void setReceiverName(String receiverName) {
        this.receiverName = receiverName;
    }

    public String getReceiverPhone() {
        return receiverPhone;
    }

    public void setReceiverPhone(String receiverPhone) {
        this.receiverPhone = receiverPhone;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public String getDetailAddress() {
        return detailAddress;
    }

    public void setDetailAddress(String detailAddress) {
        this.detailAddress = detailAddress;
    }

    public String getAddressLabel() {
        return addressLabel;
    }

    public void setAddressLabel(String addressLabel) {
        this.addressLabel = addressLabel;
    }

    @Override
    public String getUpdateBy() {
        return updateBy;
    }

    @Override
    public void setUpdateBy(String updateBy) {
        this.updateBy = updateBy;
    }
}
