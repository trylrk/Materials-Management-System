import request from '@/utils/request'

// 材料分页查询
export function getMaterialPage(query) {
  return request({
    url: '/wms/material/page',
    method: 'get',
    params: query
  })
}

// 获取材料详情
export function getMaterial(id) {
  return request({
    url: '/wms/material/get',
    method: 'get',
    params: { id }
  })
}

// 获取材料精简列表（启用状态）
export function getMaterialSimpleList() {
  return request({
    url: '/wms/material/simple-list',
    method: 'get'
  })
}

// 创建材料
export function createMaterial(data) {
  return request({
    url: '/wms/material/create',
    method: 'post',
    data: data
  })
}

// 更新材料
export function updateMaterial(data) {
  return request({
    url: '/wms/material/update',
    method: 'put',
    data: data
  })
}

// 删除材料
export function deleteMaterial(id) {
  return request({
    url: '/wms/material/delete',
    method: 'delete',
    params: { id }
  })
}

// 更新材料状态
export function updateMaterialStatus(id, status) {
  return request({
    url: '/wms/material/update-status',
    method: 'put',
    params: { id, status }
  })
}
