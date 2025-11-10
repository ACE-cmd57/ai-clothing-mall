package com.ruoyi.mall.domain;

import java.io.Serializable;

public class OrderStatusCount implements Serializable {
    private String statDate;   // ✅ 新增：统计日期，格式 'yyyy-MM-dd'
    private Integer status;    // 订单状态码
    private Long count;        // 该状态下的订单数量

    // statDate 的 getter/setter
    public String getStatDate() {
        return statDate;
    }

    public void setStatDate(String statDate) {
        this.statDate = statDate;
    }

    // status 的 getter/setter
    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    // count 的 getter/setter
    public Long getCount() {
        return count;
    }

    public void setCount(Long count) {
        this.count = count;
    }
}