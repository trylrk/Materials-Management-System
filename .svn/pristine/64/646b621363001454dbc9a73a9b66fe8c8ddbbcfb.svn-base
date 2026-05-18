import request from '@/config/axios'
import type { Dayjs } from 'dayjs'

/** 工具信息 */
export interface Tools {
  id?: number
  toolName: string // 工具名称
  spec1?: string // 自定义规格1
  spec2?: string // 自定义规格2
  spec3?: string // 自定义规格3
  stockNum: number // 库存数量
  unitId?: number // 工具单位ID
  status?: number // 状态（0启用 1禁用）
  remark?: string // 备注
  picUrl?: string // 工具图片
}

// 工具 API
export const ToolsApi = {
  // 查询工具分页
  getToolsPage: async (params: any) => {
    return await request.get({ url: `/wms/tool/page`, params })
  },

  // 查询工具详情
  getTools: async (id: number) => {
    return await request.get({ url: `/wms/tool/get?id=` + id })
  },

  // 查询工具精简列表
  getToolsSimpleList: async () => {
    return await request.get({ url: `/wms/tool/simple-list` })
  },

  // 新增工具
  createTools: async (data: Tools) => {
    return await request.post({ url: `/wms/tool/create`, data })
  },

  // 修改工具
  updateTools: async (data: Tools) => {
    return await request.put({ url: `/wms/tool/update`, data })
  },

  // 删除工具
  deleteTools: async (id: number) => {
    return await request.delete({ url: `/wms/tool/delete?id=` + id })
  },

  /** 批量删除工具 */
  deleteToolsList: async (ids: number[]) => {
    return await request.delete({ url: `/wms/tool/delete-list?ids=${ids.join(',')}` })
  },

  // 导出工具 Excel
  exportTools: async (params: any) => {
    return await request.download({ url: `/wms/tool/export-excel`, params })
  },

  // 下载工具导入模板
  importToolsTemplate: async () => {
    return await request.download({ url: `/wms/tool/get-import-template` })
  },

  // 导入工具
  importTools: async (formData: FormData) => {
    return await request.upload({ url: `/wms/tool/import`, data: formData })
  }
}
