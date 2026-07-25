import request from '../request'

export function getPolicyPage(params) {
  return request({
    url: '/api/policy/page',
    method: 'get',
    params
  })
}

export function getAllPolicy() {
  return request({
    url: '/api/policy/list',
    method: 'get'
  })
}

export function addPolicy(data) {
  return request({
    url: '/api/policy',
    method: 'post',
    data
  })
}

export function updatePolicy(data) {
  return request({
    url: '/api/policy',
    method: 'put',
    data
  })
}

export function deletePolicy(policyId) {
  return request({
    url: `/api/policy/${policyId}`,
    method: 'delete'
  })
}