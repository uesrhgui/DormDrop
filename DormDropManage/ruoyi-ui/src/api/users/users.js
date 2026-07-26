import request from '@/utils/request'

// 查询客户列表
export function listUsers(query) {
  return request({
    url: '/users/users/list',
    method: 'get',
    params: query
  })
}

// 查询客户详细
export function getUsers(id) {
  return request({
    url: '/users/users/' + id,
    method: 'get'
  })
}

// 新增客户
export function addUsers(data) {
  return request({
    url: '/users/users',
    method: 'post',
    data: data
  })
}

// 修改客户
export function updateUsers(data) {
  return request({
    url: '/users/users',
    method: 'put',
    data: data
  })
}

// 删除客户
export function delUsers(id) {
  return request({
    url: '/users/users/' + id,
    method: 'delete'
  })
}
