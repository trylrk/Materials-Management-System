import request from '@/utils/request'

export function getProjectPage(query) {
  return request({
    url: '/wms/project/page',
    method: 'get',
    params: query
  })
}

export function getMyProjectPage(query) {
  return request({
    url: '/wms/project/my-project-page',
    method: 'get',
    params: query
  })
}

export function getProject(id) {
  return request({
    url: '/wms/project/get?id=' + id,
    method: 'get'
  })
}

export function createProject(data) {
  return request({
    url: '/wms/project/create',
    method: 'post',
    data: data
  })
}

export function updateProject(data) {
  return request({
    url: '/wms/project/update',
    method: 'put',
    data: data
  })
}

export function deleteProject(id) {
  return request({
    url: '/wms/project/delete',
    method: 'delete',
    params: { id }
  })
}

export function finishProject(id) {
  return request({
    url: '/wms/project/finish',
    method: 'put',
    params: { id }
  })
}

export function getProjectSimpleList() {
  return request({
    url: '/wms/project/simple-list',
    method: 'get'
  })
}
