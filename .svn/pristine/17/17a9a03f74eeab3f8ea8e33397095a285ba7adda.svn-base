import request from '@/config/axios'

export interface MaterialInItemVO {
  id: number | undefined
  inId?: number
  materialId?: number
  materialName?: string
  materialSpec1?: string
  materialSpec2?: string
  materialSpec3?: string
  materialUnitName?: string
  inQty: number | undefined
  remark: string
}

export interface MaterialInVO {
  id: number | undefined
  inNo: string
  inDate: Date | number | undefined
  bizStatus?: number
  confirmTime?: Date
  cancelTime?: Date
  cancelReason?: string
  status?: number
  remark: string
  creator?: string
  creatorName?: string
  createTime?: Date
  updater?: string
  updaterName?: string
  updateTime?: Date
  items: MaterialInItemVO[]
}

// 分页查询材料入库
export const getMaterialInPage = (params: any) => {
  return request.get({ url: `/wms/material-in/page`, params })
}

// 查询材料入库详情
export const getMaterialIn = (id: number) => {
  return request.get({ url: `/wms/material-in/get?id=` + id })
}

// 新增材料入库
export const createMaterialIn = (data: MaterialInVO) => {
  return request.post({ url: `/wms/material-in/create`, data })
}

// 修改材料入库
export const updateMaterialIn = (data: MaterialInVO) => {
  return request.put({ url: `/wms/material-in/update`, data })
}

// 删除材料入库（草稿态可删）
export const deleteMaterialIn = (id: number) => {
  return request.delete({ url: `/wms/material-in/delete?id=` + id })
}

// 确认材料入库
export const confirmMaterialIn = (id: number) => {
  return request.put({ url: `/wms/material-in/confirm?id=` + id })
}

// 作废材料入库
export const cancelMaterialIn = (id: number) => {
  return request.put({ url: `/wms/material-in/cancel?id=` + id })
}

// 导出材料入库
export const exportMaterialIn = (params: any) => {
  return request.download({ url: `/wms/material-in/export`, params })
}

// 批量删除材料入库
export const batchDeleteMaterialIn = (ids: number[]) => {
  return request.delete({ url: `/wms/material-in/batch-delete?ids=` + ids.join(',') })
}

// 批量确认材料入库
export const batchConfirmMaterialIn = (ids: number[]) => {
  return request.put({ url: `/wms/material-in/batch-confirm?ids=` + ids.join(',') })
}

// 批量作废材料入库
export const batchCancelMaterialIn = (ids: number[]) => {
  return request.put({ url: `/wms/material-in/batch-cancel?ids=` + ids.join(',') })
}

export const materialInApi = {
  getMaterialInPage,
  getMaterialIn,
  createMaterialIn,
  updateMaterialIn,
  deleteMaterialIn,
  confirmMaterialIn,
  cancelMaterialIn,
  exportMaterialIn
}
