import request from '@/utils/request'

// 查询商品列表
export function listProduct(query) {
  return request({
    url: '/app/product/list',
    method: 'get',
    params: query
  })
}

// 查询商品详细
export function getProduct(id) {
  return request({
    url: '/app/product/' + id,
    method: 'get'
  })
}

// 根据分类ID查询商品列表
export function getProductsByCategoryId(categoryId, query) {
  return request({
    url: '/app/product/category/' + categoryId,
    method: 'get',
    params: query
  })
}

