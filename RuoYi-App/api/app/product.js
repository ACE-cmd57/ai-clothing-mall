import request from '@/utils/request'

// 查询商品信息（SPU）列表
export function listProduct(query) {
  return request({
    url: '/app/mall/product/list',
    method: 'get',
    params: query
  })
}

// 查询商品信息（SPU）详细
export function getProduct(productId) {
  return request({
    url: '/app/mall/product/' + productId,
    method: 'get'
  })
}

// 新增商品信息（SPU）
export function addProduct(data) {
  return request({
    url: '/app/mall/product',
    method: 'post',
    data: data
  })
}

// 修改商品信息（SPU）
export function updateProduct(data) {
  return request({
    url: '/app/mall/product',
    method: 'put',
    data: data
  })
}

// 删除商品信息（SPU）
export function delProduct(productId) {
  return request({
    url: '/app/mall/product/' + productId,
    method: 'delete'
  })
}

// 获取AI试衣商品图片列表
export function getAITryOnImages() {
  return request({
    url: '/app/mall/product/app/aitryon/images',
    method: 'get'
  })
}