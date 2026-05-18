import request from '@/utils/request'

// 获得材料出库分页
export function getMaterialOutPage(query) {
  return request({
    url: '/wms/material-out/page',
    method: 'get',
    params: query
  })
}

// 获得材料出库详情
export function getMaterialOut(id) {
  return request({
    url: '/wms/material-out/get',
    method: 'get',
    params: { id }
  })
}

// 创建材料出库
export function createMaterialOut(data) {
  return request({
    url: '/wms/material-out/create',
    method: 'post',
    data: data
  })
}

// 更新材料出库
export function updateMaterialOut(data) {
  return request({
    url: '/wms/material-out/update',
    method: 'put',
    data: data
  })
}

// 删除材料出库
export function deleteMaterialOut(id) {
  return request({
    url: '/wms/material-out/delete',
    method: 'delete',
    params: { id }
  })
}

// 确认材料出库
export function confirmMaterialOut(id) {
  return request({
    url: '/wms/material-out/confirm',
    method: 'put',
    params: { id }
  })
}

// 作废材料出库
export function cancelMaterialOut(id) {
  return request({
    url: '/wms/material-out/cancel',
    method: 'put',
    params: { id }
  })
}
