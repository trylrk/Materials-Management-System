import request from '@/config/axios'

export interface MaterialVO {
  id: number | undefined
  name: string
  materialType: number
  materialTypeName?: string
  spec1?: string
  spec2?: string
  spec3?: string
  unitId: number
  unitName?: string
  imageUrl?: string
  stockQty?: number
  status: number
  remark?: string
  createTime?: Date
  updateTime?: Date
  creator?: string
  creatorName?: string
  updater?: string
  updaterName?: string
}

export const getMaterialPage = (params: PageParam) => {
  return request.get({ url: '/wms/material/page', params })
}

export const getMaterial = (id: number) => {
  return request.get({ url: '/wms/material/get', params: { id } })
}

export const getMaterialSimpleList = () => {
  return request.get({ url: '/wms/material/simple-list' })
}

export const createMaterial = (data: MaterialVO) => {
  return request.post({ url: '/wms/material/create', data })
}

export const updateMaterial = (data: MaterialVO) => {
  return request.put({ url: '/wms/material/update', data })
}

export const deleteMaterial = (id: number) => {
  return request.delete({ url: '/wms/material/delete', params: { id } })
}

export const batchDeleteMaterial = (ids: number[]) => {
  return request.delete({ url: '/wms/material/batch-delete', params: { ids: ids.join(',') } })
}

export const updateMaterialStatus = (id: number, status: number) => {
  return request.put({ url: '/wms/material/update-status', params: { id, status } })
}

export const batchUpdateMaterialStatus = (ids: number[], status: number) => {
  return request.put({ url: '/wms/material/batch-update-status', params: { ids: ids.join(','), status } })
}

export const exportMaterial = (params: any) => {
  return request.download({ url: '/wms/material/export', params })
}

export const importMaterialTemplate = () => {
  return request.download({ url: '/wms/material/get-import-template' })
}

export const handleImportMaterial = (formData) => {
  return request.upload({ url: '/wms/material/import', data: formData })
}
