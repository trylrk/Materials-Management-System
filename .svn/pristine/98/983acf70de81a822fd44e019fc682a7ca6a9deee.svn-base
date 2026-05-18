import request from '@/config/axios'

export interface ProductOutVO {
  id?: number
  outNo?: string
  projectId?: number
  projectName?: string
  projectCode?: string
  outType?: number
  outTypeText?: string
  outStatus?: number
  outStatusText?: string
  applyTime?: Date
  applyUser?: string
  applyUserName?: string
  auditUser?: string
  auditUserName?: string
  auditTime?: Date
  auditRemark?: string
  outTime?: Date
  remark?: string
  createTime?: Date
  creator?: string
  creatorName?: string
  updater?: string
  updaterName?: string
  items?: ProductOutItemVO[]
}

export interface ProductOutItemVO {
  id?: number
  productId?: number
  productName?: string
  productSpec?: string
  unitName?: string
  bookQty?: number
  applyQty?: number
  outQty?: number
  remark?: string
}

export interface ProductOutSaveVO {
  id?: number
  projectId?: number
  outType?: number
  applyTime?: Date
  remark?: string
  items: {
    productId?: number
    applyQty?: number
    remark?: string
  }[]
}

export const getProductOutPage = (params: PageParam) => {
  return request.get({ url: '/wms/product-out/page', params: params })
}

export const getProductOut = (id: number) => {
  return request.get({ url: '/wms/product-out/get', params: { id: id } })
}

export const createProductOut = (data: ProductOutSaveVO) => {
  return request.post({ url: '/wms/product-out/create', data: data })
}

export const updateProductOut = (data: ProductOutSaveVO) => {
  return request.put({ url: '/wms/product-out/update', data: data })
}

export const deleteProductOut = (id: number) => {
  return request.delete({ url: '/wms/product-out/delete', params: { id: id } })
}

export const submitProductOut = (id: number) => {
  return request.put({ url: '/wms/product-out/submit', params: { id: id } })
}

export const auditProductOut = (id: number, auditRemark?: string) => {
  return request.put({ url: '/wms/product-out/audit', params: { id: id, auditRemark: auditRemark } })
}

export const outProductOut = (id: number) => {
  return request.put({ url: '/wms/product-out/out', params: { id: id } })
}

export const completeProductOut = (id: number) => {
  return request.put({ url: '/wms/product-out/complete', params: { id: id } })
}

export const getProductOutListByProjectId = (projectId: number) => {
  return request.get({ url: '/wms/product-out/list-by-project', params: { projectId: projectId } })
}
