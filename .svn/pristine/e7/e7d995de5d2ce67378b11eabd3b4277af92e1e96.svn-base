import request from '@/config/axios'

export interface MaterialCheckVO {
  id?: number
  checkNo?: string
  checkDate?: number
  bizStatus?: number
  confirmTime?: number
  cancelTime?: number
  cancelReason?: string
  status?: number
  remark?: string
  createTime?: number
  creator?: string
  creatorName?: string
  updater?: string
  updaterName?: string
  items?: MaterialCheckItemVO[]
}

export interface MaterialCheckItemVO {
  id?: number
  checkId?: number
  materialId?: number
  materialName?: string
  materialSpec1?: string
  materialSpec2?: string
  materialSpec3?: string
  materialUnitName?: string
  bookQty?: number
  actualQty?: number
  deltaQty?: number
  remark?: string
  status?: number
  createTime?: number
}

export interface MaterialCheckSaveVO {
  id?: number
  checkNo?: string
  checkDate: number
  remark?: string
  items: MaterialCheckItemSaveVO[]
}

export interface MaterialCheckItemSaveVO {
  id?: number
  materialId: number
  bookQty?: number
  actualQty: number
  remark?: string
}

export interface MaterialCheckPageReqVO extends PageParam {
  checkNo?: string
  bizStatus?: number
  checkDate?: number[]
  createTime?: number[]
}

export const createMaterialCheck = (data: MaterialCheckSaveVO) => {
  return request.post({ url: '/wms/material-check/create', data })
}

export const updateMaterialCheck = (data: MaterialCheckSaveVO) => {
  return request.put({ url: '/wms/material-check/update', data })
}

export const deleteMaterialCheck = (id: number) => {
  return request.delete({ url: `/wms/material-check/delete?id=${id}` })
}

export const confirmMaterialCheck = (id: number) => {
  return request.put({ url: `/wms/material-check/confirm?id=${id}` })
}

export const cancelMaterialCheck = (id: number) => {
  return request.put({ url: `/wms/material-check/cancel?id=${id}` })
}

export const getMaterialCheck = (id: number) => {
  return request.get({ url: `/wms/material-check/get?id=${id}` })
}

export const getMaterialCheckPage = (params: MaterialCheckPageReqVO) => {
  return request.get({ url: '/wms/material-check/page', params })
}

export const exportMaterialCheckExcel = (params: MaterialCheckPageReqVO) => {
  return request.download({ url: '/wms/material-check/export', params })
}
