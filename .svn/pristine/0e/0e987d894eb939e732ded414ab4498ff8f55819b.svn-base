import request from '@/utils/request'

// 工具分页查询
export function getToolsPage(query) {
  return request({
    url: '/wms/tool/page',
    method: 'get',
    params: query
  })
}

// 工具详情
export function getTools(id) {
  return request({
    url: '/wms/tool/get',
    method: 'get',
    params: { id }
  })
}

// 工具精简列表
export function getToolsSimpleList() {
  return request({
    url: '/wms/tool/simple-list',
    method: 'get'
  })
}

// 新增工具
export function createTools(data) {
  return request({
    url: '/wms/tool/create',
    method: 'post',
    data: data
  })
}

// 修改工具
export function updateTools(data) {
  return request({
    url: '/wms/tool/update',
    method: 'put',
    data: data
  })
}

// 删除工具
export function deleteTools(id) {
  return request({
    url: '/wms/tool/delete',
    method: 'delete',
    params: { id }
  })
}

// 批量删除工具
export function deleteToolsList(ids) {
  return request({
    url: '/wms/tool/delete-list',
    method: 'delete',
    params: { ids: ids.join(',') }
  })
}
