package com.ruoyi.mall.service.impl;

import com.ruoyi.mall.domain.OrderStatusCount;
import com.ruoyi.mall.domain.SalesStats;
import com.ruoyi.mall.mapper.OrderDetailMapper;
import com.ruoyi.mall.mapper.OrderMapper;
import com.ruoyi.mall.service.IMallStatisticsService;
import com.ruoyi.system.domain.UserBehaviorStats;
import com.ruoyi.system.mapper.SysLogininforMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MallStatisticsServiceImpl implements IMallStatisticsService {

    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private OrderDetailMapper orderDetailMapper;
    @Autowired
    private SysLogininforMapper sysLogininforMapper;

    @Override
    public List<SalesStats> getSalesReport(String type, String startDate, String endDate) {
        Map<String, Object> params = new HashMap<>();
        params.put("type", type);
        params.put("startDate", startDate);
        params.put("endDate", endDate);

        return orderMapper.selectSalesStats(params);
    }

    @Override
    public List<UserBehaviorStats> getUserBehaviorReport(String type, String startDate, String endDate) {
        Map<String, Object> params = new HashMap<>();
        params.put("type", type);
        params.put("startDate", startDate);
        params.put("endDate", endDate);
        return sysLogininforMapper.selectUserBehaviorStats(params);
    }
}
