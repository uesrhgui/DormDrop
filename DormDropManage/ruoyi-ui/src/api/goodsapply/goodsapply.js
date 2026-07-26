import request from '@/utils/request'

// 查询商品申请列表
export function listGoodsapply(query) {
  return request({
    url: '/goodsapply/goodsapply/list',
    method: 'get',
    params: query
  })
}

// 查询商品申请详细
export function getGoodsapply(id) {
  return request({
    url: '/goodsapply/goodsapply/' + id,
    method: 'get'
  })
}

// 新增商品申请
export function addGoodsapply(data) {
  return request({
    url: '/goodsapply/goodsapply',
    method: 'post',
    data: data
  })
}

// 修改商品申请
export function updateGoodsapply(data) {
  return request({
    url: '/goodsapply/goodsapply',
    method: 'put',
    data: data
  })
}

// 删除商品申请
export function delGoodsapply(id) {
  return request({
    url: '/goodsapply/goodsapply/' + id,
    method: 'delete'
  })
}

// 商品申请通过
export function passGoodsapply(data) {
  return request({
    url: '/goodsapply/goodsapply/pass',
    method: 'put',
    data: data
  })
}

// 商品申请拒绝
export function rejectGoodsapply(data) {
  return request({
    url: '/goodsapply/goodsapply/reject',
    method: 'put',
    data: data
  })
}
