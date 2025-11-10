package com.ruoyi.mall.domain;

import java.math.BigDecimal;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

public class SalesStats {
    private String statsDate; // 统计日期（格式：yyyy-MM-dd / yyyy-MM / yyyy）
    private Integer orderCount; // 当日订单数
    private BigDecimal totalSalesAmount; // 总销售额
    private BigDecimal refundAmount; // 退款金额（暂用0，后续可扩展）
    private Integer skuTotalQuantity; // SKU总销量
    private BigDecimal avgOrderAmount;   // 客单价
    private BigDecimal avgSkuPerOrder;   // 平均每单商品数
    public String getStatsDate() {
        return statsDate;
    }

    public void setStatsDate(String statsDate) {
        this.statsDate = statsDate;
    }

    public Integer getOrderCount() {
        return orderCount;
    }

    public void setOrderCount(Integer orderCount) {
        this.orderCount = orderCount;
    }

    public BigDecimal getTotalSalesAmount() {
        return totalSalesAmount;
    }

    public void setTotalSalesAmount(BigDecimal totalSalesAmount) {
        this.totalSalesAmount = totalSalesAmount;
    }

    public BigDecimal getRefundAmount() {
        return refundAmount;
    }

    public void setRefundAmount(BigDecimal refundAmount) {
        this.refundAmount = refundAmount;
    }

    public Integer getSkuTotalQuantity() {
        return skuTotalQuantity;
    }

    public void setSkuTotalQuantity(Integer skuTotalQuantity) {
        this.skuTotalQuantity = skuTotalQuantity;
    }

    public BigDecimal getAvgOrderAmount() {
        return avgOrderAmount;
    }

    public void setAvgOrderAmount(BigDecimal avgOrderAmount) {
        this.avgOrderAmount = avgOrderAmount;
    }

    public BigDecimal getAvgSkuPerOrder() {
        return avgSkuPerOrder;
    }

    public void setAvgSkuPerOrder(BigDecimal avgSkuPerOrder) {
        this.avgSkuPerOrder = avgSkuPerOrder;
    }
}
