import request from '@/config/axios'

export interface UnitVO {
  id: number | undefined
  name: string
  shortName: string
  sort: number
  status: number
  remark: string
  creator: string
  creatorName?: string
  createTime: Date
  updater: string
  updaterName?: string
  updateTime: Date
}

export const getUnitPage = (params: PageParam) => {
  return request.get({ url: '/wms/unit/page', params })
}

export const getUnitSimpleList = () => {
  return request.get({ url: '/wms/unit/simple-list' })
}

export const getUnit = (id: number) => {
  return request.get({ url: '/wms/unit/get?id=' + id })
}

export const createUnit = (data: UnitVO) => {
  return request.post({ url: '/wms/unit/create', data })
}

export const updateUnit = (data: UnitVO) => {
  return request.put({ url: '/wms/unit/update', data })
}

export const deleteUnit = (id: number) => {
  return request.delete({ url: '/wms/unit/delete?id=' + id })
}

export const updateUnitStatus = (id: number, status: number) => {
  return request.put({ url: '/wms/unit/update-status', params: { id, status } })
}

export const batchUpdateUnitStatus = (ids: number[], status: number) => {
  return request.put({ url: '/wms/unit/batch-update-status?status=' + status, data: ids })
}

export const batchDeleteUnit = (ids: number[]) => {
  return request.delete({ url: '/wms/unit/batch-delete', data: ids })
}

export const exportUnit = (params: any) => {
  return request.download({ url: '/wms/unit/export-excel', params })
}
