import request from '@/config/axios'

export interface ProductInVO {
  id?: number
  inNo?: string
  inType?: number
  inTypeName?: string
  projectId?: number
  projectName?: string
  projectCode?: string
  status?: number
  statusName?: string
  inTime?: Date
  applyUser?: string
  confirmUser?: string
  confirmTime?: Date
  confirmRemark?: string
  remark?: string
  items?: ProductInItemVO[]
  productNames?: string
  createTime?: Date
}

export interface ProductInItemVO {
  id?: number
  inId?: number
  productId?: number
  projectId?: number
  projectName?: string
  productName?: string
  spec1?: string
  spec2?: string
  spec3?: string
  unitName?: string
  inQty?: number
  remark?: string
}

export interface ProductInSaveVO {
  id?: number
  inTime?: Date | string
  inType?: number
  projectId?: number
  remark?: string
  items: ProductInItemSaveVO[]
}

export interface ProductInItemSaveVO {
  id?: number
  productId?: number
  projectId?: number
  inQty?: number
  remark?: string
}

export interface ProductInPageQuery {
  pageNo: number
  pageSize: number
  inNo?: string
  inTime?: string[]
  inType?: number
  projectId?: number
  status?: number
}

export interface ProductInDateRange {
  0?: string
  1?: string
}

export const getProductInPage = (params: ProductInPageQuery) => {
  return request.get({ url: '/wms/product-in/page', params: params })
}

export const getProductIn = (id: number) => {
  return request.get({ url: '/wms/product-in/get', params: { id: id } })
}

export const createProductIn = (data: ProductInSaveVO) => {
  return request.post({ url: '/wms/product-in/create', data: data })
}

export const updateProductIn = (data: ProductInSaveVO) => {
  return request.put({ url: '/wms/product-in/update', data: data })
}

export const deleteProductIn = (id: number) => {
  return request.delete({ url: '/wms/product-in/delete', params: { id: id } })
}

export const confirmProductIn = (id: number, confirmRemark?: string) => {
  return request.put({ url: '/wms/product-in/confirm', params: { id, confirmRemark } })
}

export const cancelProductIn = (id: number) => {
  return request.put({ url: '/wms/product-in/cancel', params: { id: id } })
}

export const batchConfirmProductIn = (ids: number[]) => {
  return request.put({ url: '/wms/product-in/batch-confirm', data: ids })
}

export const batchCancelProductIn = (ids: number[]) => {
  return request.put({ url: '/wms/product-in/batch-cancel', data: ids })
}

export const exportProductInExcel = (params: any) => {
  return request.download({ url: '/wms/product-in/export', params })
}
