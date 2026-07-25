import request from '../request'

// 分页查询家庭
export function getFamilyPage(params) {
  return request({
    url: '/api/family/page',
    method: 'get',
    params
  })
}

// 新增家庭
export function addFamily(data) {
  return request({
    url: '/api/family',
    method: 'post',
    data
  })
}

// 修改家庭
export function updateFamily(data) {
  return request({
    url: '/api/family',
    method: 'put',
    data
  })
}

// 删除家庭
export function deleteFamily(familyId) {
  return request({
    url: `/api/family/${familyId}`,
    method: 'delete'
  })
}