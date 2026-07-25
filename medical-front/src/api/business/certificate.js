import request from '../request'

// 分页查询慢病证
export function getCertPage(params) {
  return request({
    url: '/api/certificate/page',
    method: 'get',
    params
  })
}

// 新增慢病证
export function addCert(data) {
  return request({
    url: '/api/certificate',
    method: 'post',
    data
  })
}

// 修改慢病证
export function updateCert(data) {
  return request({
    url: '/api/certificate',
    method: 'put',
    data
  })
}

// 删除慢病证
export function deleteCert(certificateId) {
  return request({
    url: `/api/certificate/${certificateId}`,
    method: 'delete'
  })
}

// 注销慢病证
export function cancelCert(certificateId) {
  return request({
    url: `/api/certificate/cancel/${certificateId}`,
    method: 'put'
  })
}

// 根据农合证号查询有效慢病证（报销联动）
export function getValidCertsByMedicalCardNo(medicalCardNo) {
  return request({
    url: `/api/certificate/card/${medicalCardNo}`,
    method: 'get'
  })
}

// 🔴 校验证件有效性（报销前校验）
export function validateCert(params) {
  return request({
    url: '/api/certificate/validate',
    method: 'get',
    params
  })
}

// 按病种统计
export function statByDisease(areaCode) {
  return request({
    url: '/api/certificate/stat/disease',
    method: 'get',
    params: { areaCode }
  })
}

// 证件状态统计
export function statStatus(areaCode) {
  return request({
    url: '/api/certificate/stat/status',
    method: 'get',
    params: { areaCode }
  })
}

// 导出数据
export function exportCertData(params) {
  return request({
    url: '/api/certificate/export',
    method: 'get',
    params
  })
}