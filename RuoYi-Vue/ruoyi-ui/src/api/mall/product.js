import request from '@/utils/request'

// 查询商品信息（SPU）列表
export function listProduct(query) {
  return request({
    url: '/mall/product/list',
    method: 'get',
    params: query
  })
}

// 查询商品信息（SPU）详细
export function getProduct(productId) {
  return request({
    url: '/mall/product/' + productId,
    method: 'get'
  })
}

// 新增商品信息（SPU）
export function addProduct(data) {
  return request({
    url: '/mall/product',
    method: 'post',
    data: data
  })
}
export function categoryTreeSelect() {
  return request({
    url: '/mall/product/categoryTree',
    method: 'get'
  })
}

// 修改商品信息（SPU）
export function updateProduct(data) {
  return request({
    url: '/mall/product',
    method: 'put',
    data: data
  })
}

// 删除商品信息（SPU）
export function delProduct(productId) {
  return request({
    url: '/mall/product/' + productId,
    method: 'delete'
  })
}
// 批量更新商品状态（上架/下架）
export function updateProductStatus(data) {
  return request({
    url: '/mall/product/status/batch',
    method: 'put',
    data: data
  });
}