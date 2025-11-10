import request from '@/utils/request'

// 查询商品评价列表
export function listReview(query) {
  return request({
    url: '/mall/review/list',
    method: 'get',
    params: query
  })
}

// // 根据订单ID查询订单明细列表
// export function listReviewByOrderId(orderId) {
//   return request({
//     url: '/mall/review/list',
//     method: 'get',
//     params: { orderId: orderId }
//   })
// }
// 根据订单ID查询评价列表
export function listReviewByOrderId(orderId) {
  return request({
    url: '/mall/review/listByOrderId/' + orderId,
    method: 'get'
  })
}


// 查询商品评价详细
export function getReview(reviewId) {
  return request({
    url: '/mall/review/' + reviewId,
    method: 'get'
  })
}

// 新增商品评价
export function addReview(data) {
  return request({
    url: '/mall/review',
    method: 'post',
    data: data
  })
}

// 修改商品评价
export function updateReview(data) {
  return request({
    url: '/mall/review',
    method: 'put',
    data: data
  })
}

// 删除商品评价
export function delReview(reviewId) {
  return request({
    url: '/mall/review/' + reviewId,
    method: 'delete'
  })
}
