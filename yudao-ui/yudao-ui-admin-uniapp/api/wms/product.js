import request from '@/utils/request'

export function getProductPage(query) {
  return request({
    url: '/wms/product/page',
    method: 'get',
    params: query
  })
}

export function getProductPageByProject(query) {
  return request({
    url: '/wms/product/page',
    method: 'get',
    params: query
  })
}

export function getProductSimpleList() {
  return request({
    url: '/wms/product/simple-list',
    method: 'get'
  })
}

export function getProduct(id) {
  return request({
    url: '/wms/product/get',
    method: 'get',
    params: { id }
  })
}

export function createProduct(data) {
  return request({
    url: '/wms/product/create',
    method: 'post',
    data: data
  })
}

export function updateProduct(data) {
  return request({
    url: '/wms/product/update',
    method: 'put',
    data: data
  })
}

export function deleteProduct(id) {
  return request({
    url: '/wms/product/delete',
    method: 'delete',
    params: { id }
  })
}

export function transferProductStock(data) {
  return request({
    url: '/wms/product/transfer-stock',
    method: 'put',
    data: data
  })
}

export function getProductBomList(productId) {
  return request({
    url: '/wms/product/bom/list',
    method: 'get',
    params: { productId }
  })
}

export function saveProductBom(data) {
  return request({
    url: '/wms/product/bom/save',
    method: 'put',
    data: data
  })
}

export function getProductStockList(productId) {
  return request({
    url: '/wms/product/stock/list',
    method: 'get',
    params: { productId }
  })
}

export function getProductStockDetail(productId) {
  return request({
    url: '/wms/product/stock/detail',
    method: 'get',
    params: { productId }
  })
}

export function getProductStockListByProject(query) {
  const params = typeof query === 'object' ? query : { projectId: query }
  return request({
    url: '/wms/product/stock/list-by-project',
    method: 'get',
    params
  })
}

export function getProductUnallocatedStock(productId) {
  return request({
    url: '/wms/product/stock/unallocated',
    method: 'get',
    params: { productId }
  })
}

export function saveProductStock(data) {
  return request({
    url: '/wms/product/stock/save',
    method: 'post',
    data: data
  })
}

export function deleteProductStock(id) {
  return request({
    url: '/wms/product/stock/delete',
    method: 'delete',
    params: { id }
  })
}

export function getProjectSimpleList() {
  return request({
    url: '/wms/project/simple-list',
    method: 'get'
  })
}
