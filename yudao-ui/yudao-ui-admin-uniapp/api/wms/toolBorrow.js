import request from '@/utils/request'

// 工具借还分页查询
export function getToolBorrowPage(query) {
  return request({
    url: '/wms/tool-loan/page',
    method: 'get',
    params: query
  })
}

// 工具借还详情
export function getToolBorrow(id) {
  return request({
    url: '/wms/tool-loan/get',
    method: 'get',
    params: { id }
  })
}

// 新增工具借还
export function createToolBorrow(data) {
  return request({
    url: '/wms/tool-loan/create',
    method: 'post',
    data: data
  })
}

// 修改工具借还
export function updateToolBorrow(data) {
  return request({
    url: '/wms/tool-loan/update',
    method: 'put',
    data: data
  })
}

// 删除工具借还
export function deleteToolBorrow(id) {
  return request({
    url: '/wms/tool-loan/delete',
    method: 'delete',
    params: { id }
  })
}
