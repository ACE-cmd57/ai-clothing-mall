package com.ruoyi.mall.service;

import com.ruoyi.mall.domain.OrderStatusCount;
import com.ruoyi.mall.domain.SalesStats;
import com.ruoyi.system.domain.UserBehaviorStats;

import java.util.List;

public interface IMallStatisticsService {
    // 销售统计
    List<SalesStats> getSalesReport(String type, String startDate, String endDate);

    // 用户行为分析
    List<UserBehaviorStats> getUserBehaviorReport(String type, String startDate, String endDate);
}
