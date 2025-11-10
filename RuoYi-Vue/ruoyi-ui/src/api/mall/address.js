import request from '@/utils/request'

// 查询用户收货地址（省市区合并）列表
export function listAddress(query) {
  return request({
    url: '/mall/address/list',
    method: 'get',
    params: query
  })
}

// 查询用户收货地址（省市区合并）详细
export function getAddress(id) {
  return request({
    url: '/mall/address/' + id,
    method: 'get'
  })
}

// 新增用户收货地址（省市区合并）
export function addAddress(data) {
  return request({
    url: '/mall/address',
    method: 'post',
    data: data
  })
}

// 修改用户收货地址（省市区合并）
export function updateAddress(data) {
  return request({
    url: '/mall/address',
    method: 'put',
    data: data
  })
}

// 删除用户收货地址（省市区合并）
export function delAddress(id) {
  return request({
    url: '/mall/address/' + id,
    method: 'delete'
  })
}
