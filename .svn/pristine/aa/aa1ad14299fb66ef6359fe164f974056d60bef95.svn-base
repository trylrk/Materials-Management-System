import request from '@/utils/request'

export function getUnitSimpleList() {
  return request({
    url: '/wms/unit/simple-list',
    method: 'get'
  })
}

export function getUnit(id) {
  return request({
    url: '/wms/unit/get',
    method: 'get',
    params: { id }
  })
}

export function createUnit(data) {
  return request({
    url: '/wms/unit/create',
    method: 'post',
    data: data
  })
}

export function updateUnit(data) {
  return request({
    url: '/wms/unit/update',
    method: 'put',
    data: data
  })
}
