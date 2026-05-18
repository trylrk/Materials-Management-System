import request from '@/config/axios'

export type ProjectOutBizStatus = 0 | 1 | 2 | 3
export type ProjectOutItemType = 'product' | 'material'

export interface ProjectOutItemVO {
  id?: number
  outId?: number
  itemType?: ProjectOutItemType
  itemId?: number
  itemName?: string
  itemSpec1?: string
  itemSpec2?: string
  itemSpec3?: string
  itemUnitName?: string
  outQty?: number
  remark?: string
}

export interface ProjectOutVO {
  id?: number
  outNo?: string
  outDate?: string | number | Date
  projectId?: number
  projectName?: string
  projectCode?: string
  bizStatus?: ProjectOutBizStatus
  reviewerId?: number
  reviewerName?: string
  reviewTime?: string | number | Date
  reviewComment?: string
  tenantId?: number
  status?: number
  remark?: string
  creator?: string
  creatorName?: string
  createTime?: string | number | Date
  updater?: string
  updaterName?: string
  updateTime?: string | number | Date
  items?: ProjectOutItemVO[]
}

export interface ProjectOutSaveReqVO {
  id?: number
  outDate?: string | number | Date
  projectId?: number
  remark?: string
  items: {
    id?: number
    itemType?: ProjectOutItemType
    itemId?: number
    outQty?: number
    remark?: string
  }[]
}

export interface ProjectOutReviewReqVO {
  id: number
  reviewComment?: string
}

export const getProjectOutPage = (params: any) => {
  return request.get({ url: '/wms/project-out/page', params })
}

export const getMyProjectOutPage = (params: any) => {
  return request.get({ url: '/wms/project-out/my-page', params })
}

export const getProjectOut = (id: number) => {
  return request.get({ url: '/wms/project-out/get', params: { id } })
}

export const createProjectOut = (data: ProjectOutSaveReqVO) => {
  return request.post({ url: '/wms/project-out/create', data })
}

export const updateProjectOut = (data: ProjectOutSaveReqVO) => {
  return request.put({ url: '/wms/project-out/update', data })
}

export const deleteProjectOut = (id: number) => {
  return request.delete({ url: '/wms/project-out/delete', params: { id } })
}

export const submitProjectOut = (id: number) => {
  return request.put({ url: '/wms/project-out/submit', params: { id } })
}

export const approveProjectOut = (data: ProjectOutReviewReqVO) => {
  return request.put({ url: '/wms/project-out/approve', data })
}

export const rejectProjectOut = (data: ProjectOutReviewReqVO) => {
  return request.put({ url: '/wms/project-out/reject', data })
}

export const getProjectOutListByProjectId = (params: any) => {
  return request.get({ url: '/wms/project-out/list-by-project', params })
}

export const getProjectOutPageByProject = (params: any) => {
  return request.get({ url: '/wms/project-out/list-by-project', params })
}

export const projectOutApi = {
  getProjectOutPage,
  getMyProjectOutPage,
  getProjectOut,
  createProjectOut,
  updateProjectOut,
  deleteProjectOut,
  submitProjectOut,
  approveProjectOut,
  rejectProjectOut,
  getProjectOutListByProjectId,
  getProjectOutPageByProject
}
