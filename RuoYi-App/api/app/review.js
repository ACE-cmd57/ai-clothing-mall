import request from '@/utils/request'

// 查询商品评价列表
export function listReview(query) {
  return request({
    url: '/app/mall/review/list',
    method: 'get',
    params: query
  })
}

// 查询商品评价详细
export function getReview(reviewId) {
  return request({
    url: '/app/mall/review/' + reviewId,
    method: 'get'
  })
}

// 新增商品评价
export function addReview(data) {
  return request({
    url: '/app/mall/review',
    method: 'post',
    data: data
  })
}

// 修改商品评价
export function updateReview(data) {
  return request({
    url: '/app/mall/review',
    method: 'put',
    data: data
  })
}

// 删除商品评价
export function delReview(reviewId) {
  return request({
    url: '/app/mall/review/' + reviewId,
    method: 'delete'
  })
}
