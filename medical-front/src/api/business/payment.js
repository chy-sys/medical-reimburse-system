import request from '../request'

// 分页查询缴费记录
export function getPaymentPage(params) {
  return request({
    url: '/api/payment/page',
    method: 'get',
    params
  })
}

// 新增缴费记录
export function addPayment(data) {
  return request({
    url: '/api/payment',
    method: 'post',
    data
  })
}

// 删除缴费记录
export function deletePayment(payId) {
  return request({
    url: `/api/payment/${payId}`,
    method: 'delete'
  })
}

// 校验是否已参合
export function checkParticipated(medicalCardNo) {
  return request({
    url: '/api/payment/check',
    method: 'get',
    params: { medicalCardNo }
  })
}