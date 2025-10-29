import request from '@/utils/request'

// 查询商品分类列表
export function listCategory(query) {
  return request({
    url: '/app/category/list',
    method: 'get',
    params: query
  })
}

// 查询商品分类树形结构
export function getCategoryTree() {
  return request({
    url: '/app/category/tree',
    method: 'get'
  })
}

// 查询商品分类详细
export function getCategory(id) {
  return request({
    url: '/app/category/' + id,
    method: 'get'
  })
}

