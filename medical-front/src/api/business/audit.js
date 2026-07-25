import request from '../request'

export function getAuditHistory(applyId) {
  return request({
    url: `/api/audit/history/${applyId}`,
    method: 'get'
  })
}

export function auditApply(data) {
  return request({
    url: '/api/audit',
    method: 'post',
    data
  })
}