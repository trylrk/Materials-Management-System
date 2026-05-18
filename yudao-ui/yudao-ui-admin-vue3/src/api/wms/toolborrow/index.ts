import request from '@/config/axios'
import type { Dayjs } from 'dayjs'

/** 工具借出归还信息 */
export interface ToolBorrow {
  id?: number
  loanNo?: string // 单号
  toolId: number // 工具ID
  toolName?: string // 工具名称
  borrowNum: number // 借出数量
  projectId?: number // 所属项目ID
  projectName?: string // 所属项目名称
  borrowTime?: string | Dayjs // 借出时间
  returned: number // 是否归还 0否 1是
  returnTime?: string | Dayjs // 归还时间
  remark?: string // 备注
  borrowerId?: number // 借用人ID
  borrowerName?: string // 借用人名称
}

// 工具借出归还 API
export const ToolBorrowApi = {
  // 查询工具借出归还分页
  getToolBorrowPage: async (params: any) => {
    return await request.get({ url: `/wms/tool-loan/page`, params })
  },

  // 查询工具借出归还详情
  getToolBorrow: async (id: number) => {
    return await request.get({ url: `/wms/tool-loan/get?id=` + id })
  },

  // 新增工具借出归还
  createToolBorrow: async (data: ToolBorrow) => {
    return await request.post({ url: `/wms/tool-loan/create`, data })
  },

  // 修改工具借出归还
  updateToolBorrow: async (data: ToolBorrow) => {
    return await request.put({ url: `/wms/tool-loan/update`, data })
  },

  // 删除工具借出归还
  deleteToolBorrow: async (id: number) => {
    return await request.delete({ url: `/wms/tool-loan/delete?id=` + id })
  },

  /** 批量删除工具借出归还 */
  deleteToolBorrowList: async (ids: number[]) => {
    return await request.delete({ url: `/wms/tool-loan/delete-list?ids=${ids.join(',')}` })
  },

  // 导出工具借出归还 Excel
  exportToolBorrow: async (params: any) => {
    return await request.download({ url: `/wms/tool-loan/export-excel`, params })
  }
}
