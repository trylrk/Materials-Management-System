import request from '@/utils/request'

// 获得材料入库分页
export function getMaterialInPage(query) {
  return request({
    url: '/wms/material-in/page',
    method: 'get',
    params: query
  })
}

// 获得材料入库详情
export function getMaterialIn(id) {
  return request({
    url: '/wms/material-in/get',
    method: 'get',
    params: { id }
  })
}

// 创建材料入库
export function createMaterialIn(data) {
  return request({
    url: '/wms/material-in/create',
    method: 'post',
    data: data
  })
}

// 更新材料入库
export function updateMaterialIn(data) {
  return request({
    url: '/wms/material-in/update',
    method: 'put',
    data: data
  })
}

// 删除材料入库
export function deleteMaterialIn(id) {
  return request({
    url: '/wms/material-in/delete',
    method: 'delete',
    params: { id }
  })
}

// 确认材料入库
export function confirmMaterialIn(id) {
  return request({
    url: '/wms/material-in/confirm',
    method: 'put',
    params: { id }
  })
}

// 作废材料入库
export function cancelMaterialIn(id) {
  return request({
    url: '/wms/material-in/cancel',
    method: 'put',
    params: { id }
  })
}
