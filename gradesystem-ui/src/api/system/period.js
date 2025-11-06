import request from '@/utils/request'

// 查询成绩查询期限列表
export function listPeriod(query) {
  return request({
    url: '/system/period/list',
    method: 'get',
    params: query
  })
}

// 查询成绩查询期限详细
export function getPeriod(id) {
  return request({
    url: '/system/period/' + id,
    method: 'get'
  })
}

// 新增成绩查询期限
export function addPeriod(data) {
  return request({
    url: '/system/period',
    method: 'post',
    data: data
  })
}

// 修改成绩查询期限
export function updatePeriod(data) {
  return request({
    url: '/system/period',
    method: 'put',
    data: data
  })
}

// 删除成绩查询期限
export function delPeriod(id) {
  return request({
    url: '/system/period/' + id,
    method: 'delete'
  })
}
