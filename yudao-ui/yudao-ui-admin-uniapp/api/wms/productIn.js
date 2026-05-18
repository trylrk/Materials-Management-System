import request from '@/utils/request'

export function getProductInPage(query) {
  return request({
    url: '/wms/product-in/page',
    method: 'get',
    params: query
  })
}

export function getProductIn(id) {
  return request({
    url: '/wms/product-in/get',
    method: 'get',
    params: { id }
  })
}

export function createProductIn(data) {
  return request({
    url: '/wms/product-in/create',
    method: 'post',
    data: data
  })
}

export function updateProductIn(data) {
  return request({
    url: '/wms/product-in/update',
    method: 'put',
    data: data
  })
}

export function deleteProductIn(id) {
  return request({
    url: '/wms/product-in/delete',
    method: 'delete',
    params: { id }
  })
}

export function confirmProductIn(id) {
  return request({
    url: '/wms/product-in/confirm',
    method: 'put',
    params: { id }
  })
}

// export function cancelProductIn(id) {
//   return request({
//     url: '/wms/product-in/cancel',
//     method: 'put',
//     params: { id }
//   })
// }
