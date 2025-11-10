package com.ruoyi.web.controller.mall;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import com.ruoyi.mall.domain.OrderStatusCount;
import com.ruoyi.mall.service.IOrderService;
import com.ruoyi.system.domain.UserBehaviorStats;
import org.apache.commons.lang3.time.DateFormatUtils;
import com.ruoyi.mall.domain.SalesStats;
import com.ruoyi.mall.service.IMallStatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.core.domain.AjaxResult;
@RestController
@RequestMapping("/mall/statistics")
public class MallStatisticsController {

    @Autowired
    private IMallStatisticsService statisticsService;
    @Autowired
    private IOrderService orderService;

    @GetMapping("/sales/report")
    public AjaxResult salesReport(@RequestParam(defaultValue = "day") String type,
                                  @RequestParam(required = false) String startDate,
                                  @RequestParam(required = false) String endDate) {

        LocalDate now = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        if (startDate == null && endDate == null) {
            // 默认最近30天
            endDate = now.format(formatter);
            startDate = now.minusDays(29).format(formatter);

        } else if (startDate != null && endDate == null) {
            // 只传了开始时间：结束时间设为今天
            endDate = now.format(formatter);
        } else if (startDate == null && endDate != null) {
            // 只传了结束时间：开始时间设为7天前
            LocalDate endLocalDate = LocalDate.parse(endDate, formatter);
            startDate = endLocalDate.minusDays(6).format(formatter);
        }

        List<SalesStats> list = statisticsService.getSalesReport(type, startDate, endDate);
        return AjaxResult.success(list);
    }

    @GetMapping("/status-count")
    public AjaxResult getStatusCountByDate(@RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        List<OrderStatusCount> result = orderService.getOrderStatusCountByDate(date);
        return AjaxResult.success(result);
    }
    @GetMapping("/status-count/period")
    public AjaxResult getOrderStatusCountByPeriod(
            @RequestParam String type,
            @RequestParam String date) {
        List<OrderStatusCount> list = orderService.getOrderStatusCountByPeriod(type, date);
        return AjaxResult.success(list);
    }
    @GetMapping("/status-count/trend")
    public AjaxResult getStatusCountTrend(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {

        LocalDate now = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        // 默认最近30天
        if (startDate == null && endDate == null) {
            endDate = now.format(formatter);
            startDate = now.minusDays(29).format(formatter);
        } else if (startDate != null && endDate == null) {
            endDate = now.format(formatter);
        } else if (startDate == null && endDate != null) {
            LocalDate end = LocalDate.parse(endDate, formatter);
            startDate = end.minusDays(29).format(formatter); // 或 6 天，按需
        }

        // 调用 Service 查询范围数据
        List<OrderStatusCount> result = orderService.getOrderStatusCountTrend(startDate, endDate);
        return AjaxResult.success(result);
    }
    @GetMapping("/user/report")
    public AjaxResult userReport(@RequestParam(defaultValue = "day") String type,
                                 @RequestParam(required = false) String startDate,
                                 @RequestParam(required = false) String endDate) {

        Date now = new Date();
        String today = DateFormatUtils.format(now, "yyyy-MM-dd");

        if (startDate == null) {
            // 如果没传开始时间，默认7天前
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.DAY_OF_MONTH, -6);
            startDate = DateFormatUtils.format(cal.getTime(), "yyyy-MM-dd");
        }
        if (endDate == null) {
            endDate = today;
        }
        List<UserBehaviorStats> list = statisticsService.getUserBehaviorReport(type, startDate, endDate);
        return AjaxResult.success(list);
    }
}
