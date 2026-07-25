import request from '../request'

// 分页查询参合人员
export function getPersonPage(params) {
  return request({
    url: '/api/person/page',
    method: 'get',
    params
  })
}

// 根据家庭ID查询人员
export function getPersonsByFamilyId(familyId) {
  return request({
    url: `/api/person/family/${familyId}`,
    method: 'get'
  })
}

// 根据农合证号查询人员
export function getPersonByMedicalCardNo(medicalCardNo) {
  return request({
    url: `/api/person/card/${medicalCardNo}`,
    method: 'get'
  })
}

// 新增参合人员
export function addPerson(data) {
  return request({
    url: '/api/person',
    method: 'post',
    data
  })
}

// 修改参合人员
export function updatePerson(data) {
  return request({
    url: '/api/person',
    method: 'put',
    data
  })
}

// 删除参合人员
export function deletePerson(personId) {
  return request({
    url: `/api/person/${personId}`,
    method: 'delete'
  })
}