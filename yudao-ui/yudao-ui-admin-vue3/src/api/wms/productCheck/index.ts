import request from '@/config/axios'

export interface ProductCheckVO {
  id?: number
  checkNo?: string
  checkDate?: Date | string
  projectId?: number
  projectName?: string
  status?: number
  statusName?: string
  remark?: string
  items?: ProductCheckItemVO[]
  createTime?: Date
  creator?: string
  creatorName?: string
}

export interface ProductCheckItemVO {
  id?: number
  productId?: number
  productName?: string
  unitName?: string
  spec1?: string
  spec2?: string
  spec3?: string
  bookQty?: number
  actualQty?: number
  diffQty?: number
  remark?: string
  stockDetails?: StockDetailItem[]
}

export interface StockDetailItem {
  projectId?: number
  projectName?: string
  stockQty?: number
  actualQty?: number
}

export interface ProductCheckSaveVO {
  id?: number
  checkDate?: Date | string
  projectId?: number
  remark?: string
  items: ProductCheckItemSaveVO[]
}

export interface ProductCheckItemSaveVO {
  id?: number
  productId?: number
  bookQty?: number
  actualQty?: number
  remark?: string
  stockDetails?: StockDetailItem[]
}

export interface StockDetailItem {
  projectId?: number
  projectName?: string
  stockQty?: number
  actualQty?: number
}

export interface ProductCheckPageQuery {
  pageNo: number
  pageSize: number
  checkNo?: string
  checkDate?: string[]
  projectId?: number
  bizStatus?: number
}

export const getProductCheckPage = (params: ProductCheckPageQuery) => {
  return request.get({ url: '/wms/productcheck/page', params })
}

export const getProductCheck = (id: number) => {
  return request.get({ url: '/wms/productcheck/get', params: { id } })
}

export const createProductCheck = (data: ProductCheckSaveVO) => {
  return request.post({ url: '/wms/productcheck/create', data })
}

export const updateProductCheck = (data: ProductCheckSaveVO) => {
  return request.put({ url: '/wms/productcheck/update', data })
}

export const deleteProductCheck = (id: number) => {
  return request.delete({ url: '/wms/productcheck/delete', params: { id } })
}

export const confirmProductCheck = (id: number) => {
  return request.put({ url: '/wms/productcheck/confirm', params: { id } })
}

export const cancelProductCheck = (id: number, cancelReason?: string) => {
  return request.put({ url: '/wms/productcheck/cancel', params: { id, cancelReason } })
}

export const exportProductCheckExcel = (params: any) => {
  return request.download({ url: '/wms/productcheck/export', params })
}

export const getProductCheckItemList = (checkId: number) => {
  return request.get({ url: '/wms/productcheck/item/list', params: { checkId } })
}
