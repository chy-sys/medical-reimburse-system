import request from '../request'

export function getApplyPage(params) {
  return request({
    url: '/api/apply/page',
    method: 'get',
    params
  })
}

export function getApplyDetail(applyId) {
  return request({
    url: `/api/apply/${applyId}`,
    method: 'get'
  })
}

export function addApply(data) {
  return request({
    url: '/api/apply',
    method: 'post',
    data
  })
}

export function updateApply(data) {
  return request({
    url: '/api/apply',
    method: 'put',
    data
  })
}

export function deleteApply(applyId) {
  return request({
    url: `/api/apply/${applyId}`,
    method: 'delete'
  })
}

export function calculateReimburse(params) {
  return request({
    url: '/api/apply/calculate',
    method: 'get',
    params
  })
}