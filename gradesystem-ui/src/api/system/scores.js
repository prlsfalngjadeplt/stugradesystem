import request from '@/utils/request'

// 查询成绩列表
export function listScores(query) {
  return request({
    url: '/system/scores/list',
    method: 'get',
    params: query
  })
}

// 查询成绩详细
export function getScores(id) {
  return request({
    url: '/system/scores/' + id,
    method: 'get'
  })
}

// 新增成绩
export function addScores(data) {
  return request({
    url: '/system/scores',
    method: 'post',
    data: data
  })
}

// 修改成绩
export function updateScores(data) {
  return request({
    url: '/system/scores',
    method: 'put',
    data: data
  })
}

// 删除成绩
export function delScores(id) {
  return request({
    url: '/system/scores/' + id,
    method: 'delete'
  })
}

// 导入成绩数据
export function importScoresData(data) {
  return request({
    url: '/system/scores/importData',
    method: 'post',
    data: data
  })
}

// 下载成绩导入模板
export function importScoresTemplate() {
  return request({
    url: '/system/scores/importTemplate',
    method: 'get',
    responseType: 'blob'
  })
}

// 检查查询期限
export function checkQueryPeriod() {
  return request({
    url: '/system/scores/checkQueryPeriod',
    method: 'get'
  })
}

// 获取查询期限时间范围
export function getQueryPeriodRange() {
  return request({
    url: '/system/scores/getQueryPeriodRange',
    method: 'get'
  })
}