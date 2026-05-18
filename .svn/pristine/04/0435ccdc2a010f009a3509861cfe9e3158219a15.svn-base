import request from '@/config/axios'

export interface MaterialOutItemVO {
  id: number | undefined
  outId?: number
  materialId?: number
  materialName?: string
  materialSpec1?: string
  materialSpec2?: string
  materialSpec3?: string
  materialUnitName?: string
  outQty: number | undefined
  remark: string
}

export interface MaterialOutVO {
  id: number | undefined
  outNo: string
  outDate: Date | number | undefined
  outMode: number | undefined
  projectId?: number
  projectName?: string
  productId?: number
  productQty?: number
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
  items: MaterialOutItemVO[]
}

// 分页查询材料出库
export const getMaterialOutPage = (params: any) => {
  return request.get({ url: `/wms/material-out/page`, params })
}

// 查询材料出库详情
export const getMaterialOut = (id: number) => {
  return request.get({ url: `/wms/material-out/get?id=` + id })
}

// 新增材料出库
export const createMaterialOut = (data: MaterialOutVO) => {
  return request.post({ url: `/wms/material-out/create`, data })
}

// 修改材料出库
export const updateMaterialOut = (data: MaterialOutVO) => {
  return request.put({ url: `/wms/material-out/update`, data })
}

// 删除材料出库（草稿态可删）
export const deleteMaterialOut = (id: number) => {
  return request.delete({ url: `/wms/material-out/delete?id=` + id })
}

// 确认材料出库
export const confirmMaterialOut = (id: number) => {
  return request.put({ url: `/wms/material-out/confirm?id=` + id })
}

// 作废材料出库
export const cancelMaterialOut = (id: number) => {
  return request.put({ url: `/wms/material-out/cancel?id=` + id })
}

// 导出材料出库
export const exportMaterialOut = (params: any) => {
  return request.download({ url: `/wms/material-out/export`, params })
}

// 批量删除材料出库
export const batchDeleteMaterialOut = (ids: number[]) => {
  return request.delete({ url: `/wms/material-out/batch-delete?ids=` + ids.join(',') })
}

// 批量确认材料出库
export const batchConfirmMaterialOut = (ids: number[]) => {
  return request.put({ url: `/wms/material-out/batch-confirm?ids=` + ids.join(',') })
}

// 批量作废材料出库
export const batchCancelMaterialOut = (ids: number[]) => {
  return request.put({ url: `/wms/material-out/batch-cancel?ids=` + ids.join(',') })
}

export const materialOutApi = {
  getMaterialOutPage,
  getMaterialOut,
  createMaterialOut,
  updateMaterialOut,
  deleteMaterialOut,
  confirmMaterialOut,
  cancelMaterialOut,
  exportMaterialOut,
  batchDeleteMaterialOut,
  batchConfirmMaterialOut,
  batchCancelMaterialOut
}
