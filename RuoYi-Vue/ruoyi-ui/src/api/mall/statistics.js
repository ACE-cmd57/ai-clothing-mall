import request from '@/utils/request'

// 已有函数
export function fetchSalesReport(queryParams) {
  return request({
    url: '/mall/statistics/sales/report',
    method: 'get',
    params: queryParams
  })
}

export function fetchUserReport(queryParams) {
  return request({
    url: '/mall/statistics/user/report',
    method: 'get',
    params: queryParams
  })
}

// ✅ 新增：订单状态统计接口
export function getOrderStatusCountByDate(date) {
  return request({
    url: '/mall/statistics/status-count', // ✅ 匹配后端 @GetMapping("/status-count")
    method: 'get',
    params: { date }
  })
}
// 新增
export function getOrderStatusTrend(startDate, endDate) {
  return request({
    url: '/mall/statistics/status-count/trend',
    method: 'get',
    params: { startDate, endDate }
  })
}
// ✅ 新增通用接口
export function getOrderStatusByPeriod(params) {
  return request({
    url: '/mall/statistics/status-count/period',
    method: 'get',
    params // { type: 'day'|'month'|'year', date: string }
  });
}