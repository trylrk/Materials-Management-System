import request from '@/config/axios'

export interface ProjectVO {
  id?: number
  name: string
  code: string
  managerName: string
  managerId?: number
  managerPhone: string
  projectStatus: number
  startTime?: string | number
  endTime?: string | number
  remark?: string
}

export const projectApi = {
  getProjectPage: async (params: any): Promise<any> => {
    return await request.get({ url: '/wms/project/page', params })
  },
  getMyProjectPage: async (params: any): Promise<any> => {
    return await request.get({ url: '/wms/project/my-project-page', params })
  },
  getProject: async (id: number): Promise<any> => {
    return await request.get({ url: '/wms/project/get', params: { id } })
  },
  createProject: async (data: ProjectVO): Promise<any> => {
    return await request.post({ url: '/wms/project/create', data })
  },
  updateProject: async (data: ProjectVO): Promise<any> => {
    return await request.put({ url: '/wms/project/update', data })
  },
  deleteProject: async (id: number): Promise<any> => {
    return await request.delete({ url: '/wms/project/delete', params: { id } })
  },
  deleteProjectBatch: async (ids: number[]): Promise<any> => {
    return await request.delete({ url: '/wms/project/batch-delete', params: { ids: ids.join(',') } })
  },
  finishProject: async (id: number): Promise<any> => {
    return await request.put({ url: '/wms/project/finish', params: { id } })
  },
  finishProjectBatch: async (ids: number[]): Promise<any> => {
    return await request.put({ url: '/wms/project/batch-finish', params: { ids: ids.join(',') } })
  },
  getProjectSimpleList: async (): Promise<any> => {
    return await request.get({ url: '/wms/project/simple-list' })
  },
  exportProjectExcel: async (params: any): Promise<any> => {
    return await request.download({ url: '/wms/project/export-excel', params })
  }
}
