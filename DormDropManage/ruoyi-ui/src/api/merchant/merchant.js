import request from '@/utils/request'

// 查询商家申请列表
export function listMerchant(query) {
  return request({
    url: '/merchant/merchant/list',
    method: 'get',
    params: query
  })
}

// 查询商家申请详细
export function getMerchant(id) {
  return request({
    url: '/merchant/merchant/' + id,
    method: 'get'
  })
}

// 新增商家申请
export function addMerchant(data) {
  return request({
    url: '/merchant/merchant',
    method: 'post',
    data: data
  })
}

// 修改商家申请
export function updateMerchant(data) {
  return request({
    url: '/merchant/merchant',
    method: 'put',
    data: data
  })
}

// 删除商家申请
export function delMerchant(id) {
  return request({
    url: '/merchant/merchant/' + id,
    method: 'delete'
  })
}

// 通过商家申请
export function passMerchant(data) {
  return request({
    url: '/merchant/merchant/pass',
    method: 'put',
    data: data
  })
}

// 拒绝商家申请
export function rejectMerchant(data) {
  return request({
    url: '/merchant/merchant/reject',
    method: 'put',
    data: data
  })
}
