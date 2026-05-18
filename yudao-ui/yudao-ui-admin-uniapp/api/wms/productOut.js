import request from '@/utils/request'

export const getProductOutPage = (params) => {
  return request.get('/wms/product-out/page', { params })
}

export const getProductOut = (id) => {
  return request.get('/wms/product-out/get', { params: { id } })
}

export const createProductOut = (data) => {
  return request.post('/wms/product-out/create', data)
}

export const updateProductOut = (data) => {
  return request.put('/wms/product-out/update', data)
}

export const deleteProductOut = (id) => {
  return request.delete('/wms/product-out/delete', { params: { id } })
}

export const submitProductOut = (id) => {
  return request.put('/wms/product-out/submit', { params: { id } })
}

export const auditProductOut = (id, auditRemark) => {
  return request.put('/wms/product-out/audit', { params: { id, auditRemark } })
}

export const outProductOut = (id) => {
  return request.put('/wms/product-out/out', { params: { id } })
}

export const completeProductOut = (id) => {
  return request.put('/wms/product-out/complete', { params: { id } })
}

export const getProductOutListByProjectId = (projectId) => {
  return request.get('/wms/product-out/list-by-project', { params: { projectId } })
}

export const getProductOutPendingPage = (params) => {
  return request.get('/wms/product-out/pending-page', { params })
}

export const confirmProductOut = (id) => {
  return request.put('/wms/product-out/confirm', { params: { id } })
}
