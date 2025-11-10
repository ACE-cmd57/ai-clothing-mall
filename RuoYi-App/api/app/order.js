import request from '@/utils/request'

// 获取当前用户订单列表（移动端）
export function getOrderList(params) {
  return request({
    url: '/app/mall/order/app/myOrders',
    method: 'get',
    params: params
  })
}

// 获取订单详情（移动端）
export function getOrderDetail(orderId) {
  return request({
    url: `/app/mall/order/app/detail/${orderId}`,
    method: 'get'
  })
}

// 取消订单
export function cancelOrder(orderId) {
  return request({
    url: `/app/mall/order/cancel/${orderId}`,
    method: 'put'
  })
}

// 确认收货
export function confirmReceipt(orderId) {
  return request({
    url: `/app/mall/order/confirm/${orderId}`,
    method: 'put'
  })
}

// 删除订单
export function deleteOrder(orderId) {
  return request({
    url: `/app/mall/order/${orderId}`,
    method: 'delete'
  })
}

// 创建订单
export function createOrder(data) {
  return request({
    url: '/app/mall/order',
    method: 'post',
    data: data
  })
}

// 支付订单
export function payOrder(orderId, paymentMethod) {
  return request({
    url: `/app/mall/order/pay/${orderId}`,
    method: 'post',
    data: {
      paymentMethod: paymentMethod
    }
  })
}

// 获取物流信息
export function getLogistics(orderId) {
  return request({
    url: `/app/mall/order/logistics/${orderId}`,
    method: 'get'
  })
}

// 评价订单
export function reviewOrder(orderId, data) {
  return request({
    url: `/app/mall/order/review/${orderId}`,
    method: 'post',
    data: data
  })
}

// 更新订单地址
export function updateOrderAddress(orderId, data) {
  return request({
    url: `/app/mall/order/updateAddress/${orderId}`,
    method: 'put',
    data: data
  })
}

