import request from '@/config/axios'

export interface ProductVO {
  id: number | undefined
  name: string
  unitId: number | undefined
  unitName?: string
  spec1?: string
  spec2?: string
  spec3?: string
  picture?: string
  status: number
  remark?: string
  createTime?: Date
  updateTime?: Date
  creator?: string
  creatorName?: string
  updater?: string
  updaterName?: string
  totalStock?: number
  unallocatedStock?: number
  stockQty?: number
}

export interface ProductTransferReqVO {
  productId: number
  targetProjectId: number
  transferQty: number
}

export interface ProductBomReqVO {
  productId: number
  items: BomItem[]
}

export interface BomItem {
  id?: number
  materialId: number
  materialName?: string
  unitId: number
  unitName?: string
  unitQty: number
  remark?: string
}

export const getProductPage = (params: PageParam) => {
  return request.get({ url: '/wms/product/page', params })
}

export const getProduct = (id: number) => {
  return request.get({ url: '/wms/product/get', params: { id } })
}

export const getProductSimpleList = () => {
  return request.get({ url: '/wms/product/simple-list' })
}

export const createProduct = (data: ProductVO) => {
  return request.post({ url: '/wms/product/create', data })
}

export const updateProduct = (data: ProductVO) => {
  return request.put({ url: '/wms/product/update', data })
}

export const deleteProduct = (id: number) => {
  return request.delete({ url: '/wms/product/delete', params: { id } })
}

export const batchDeleteProduct = (ids: number[]) => {
  return request.delete({ url: '/wms/product/batch-delete', data: ids })
}

export const updateProductStatus = (id: number, status: number) => {
  return request.put({ url: '/wms/product/update-status', params: { id, status } })
}

export const batchUpdateProductStatus = (ids: number[], status: number) => {
  return request.put({ url: '/wms/product/batch-update-status', params: { ids, status } })
}

export const transferProductStock = (data: ProductTransferReqVO) => {
  return request.put({ url: '/wms/product/transfer-stock', data })
}

export const exportProduct = (params: any) => {
  return request.download({ url: '/wms/product/export', params })
}

export const getProductBomList = (productId: number) => {
  return request.get({ url: '/wms/product/bom/list', params: { productId } })
}

export const saveProductBom = (data: ProductBomReqVO) => {
  return request.put({ url: '/wms/product/bom/save', data })
}

export interface ProductStockItem {
  id?: number
  productId: number
  projectId?: number
  projectName?: string
  projectCode?: string
  stockQty?: number
  actualQty?: number
  updateTime?: Date
}

export interface ProductStockSaveReqVO {
  id?: number
  productId: number
  projectId: number
  stockQty: number
}

export const getProductStockList = (productId: number) => {
  return request.get({ url: '/wms/product/stock/list', params: { productId } })
}

export const getProductStockDetail = (productId: number) => {
  return request.get({ url: '/wms/product/stock/detail', params: { productId } })
}

export const getProductUnallocatedStock = (productId: number) => {
  return request.get({ url: '/wms/product/stock/unallocated', params: { productId } })
}

export interface ProductPageParams {
  pageNo?: number
  pageSize?: number
  projectId?: number
  name?: string
  status?: number
}

export const getProductStockListByProject = (params: ProductPageParams) => {
  return request.get({ url: '/wms/product/stock/list-by-project', params })
}

export const saveProductStock = (data: ProductStockSaveReqVO) => {
  return request.post({ url: '/wms/product/stock/save', data })
}

export const deleteProductStock = (id: number) => {
  return request.delete({ url: '/wms/product/stock/delete', params: { id } })
}

export const saveProductStockList = (productId: number, data: ProductStockSaveReqVO[]) => {
  return request.put({ url: '/wms/product/stock/save-list', params: { productId }, data })
}
