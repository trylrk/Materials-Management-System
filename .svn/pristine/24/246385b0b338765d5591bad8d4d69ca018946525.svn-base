import request from '@/utils/request'

export function getProjectOutPage(query) {
  return request({
    url: '/wms/project-out/page',
    method: 'get',
    params: query
  })
}

export function getProjectOut(id) {
  return request({
    url: '/wms/project-out/get',
    method: 'get',
    params: { id }
  })
}

export function createProjectOut(data) {
  return request({
    url: '/wms/project-out/create',
    method: 'post',
    data
  })
}

export function updateProjectOut(data) {
  return request({
    url: '/wms/project-out/update',
    method: 'put',
    data
  })
}

export function deleteProjectOut(id) {
  return request({
    url: '/wms/project-out/delete',
    method: 'delete',
    params: { id }
  })
}

export function submitProjectOut(id) {
  return request({
    url: '/wms/project-out/submit',
    method: 'put',
    params: { id }
  })
}

export function approveProjectOut(data) {
  return request({
    url: '/wms/project-out/approve',
    method: 'put',
    data
  })
}

export function rejectProjectOut(data) {
  return request({
    url: '/wms/project-out/reject',
    method: 'put',
    data
  })
}

export function getProjectOutListByProjectId(query) {
  return request({
    url: '/wms/project-out/list-by-project',
    method: 'get',
    params: typeof query === 'object' ? query : { projectId: query }
  })
}

export function getProjectOutPageByProject(query) {
  return request({
    url: '/wms/project-out/list-by-project',
    method: 'get',
    params: query
  })
}
