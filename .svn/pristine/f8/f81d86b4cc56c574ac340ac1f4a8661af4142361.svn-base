import request from '@/utils/request'

export function getProductCheckPage(query) {
  return request({
    url: '/wms/productcheck/page',
    method: 'get',
    params: query
  })
}

export function getProductCheck(id) {
  return request({
    url: '/wms/productcheck/get',
    method: 'get',
    params: { id }
  })
}

export function createProductCheck(data) {
  return request({
    url: '/wms/productcheck/create',
    method: 'post',
    data: data
  })
}

export function updateProductCheck(data) {
  return request({
    url: '/wms/productcheck/update',
    method: 'put',
    data: data
  })
}

export function deleteProductCheck(id) {
  return request({
    url: '/wms/productcheck/delete',
    method: 'delete',
    params: { id }
  })
}

export function confirmProductCheck(id) {
  return request({
    url: '/wms/productcheck/confirm',
    method: 'put',
    params: { id }
  })
}

export function cancelProductCheck(id) {
  return request({
    url: '/wms/productcheck/cancel',
    method: 'put',
    params: { id }
  })
}
