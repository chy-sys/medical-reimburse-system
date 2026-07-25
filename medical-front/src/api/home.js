import request from './request'

// 获取首页统计数据
export function getHomeStats() {
  return request({
    url: '/api/home/stats',
    method: 'get'
  })
}