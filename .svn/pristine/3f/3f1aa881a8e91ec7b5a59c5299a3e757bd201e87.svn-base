import request from '@/utils/request'

// 获得材料盘点分页
export function getMaterialCheckPage(query) {
  return request({
    url: '/wms/material-check/page',
    method: 'get',
    params: query
  })
}

// 获得材料盘点详情
export function getMaterialCheck(id) {
  return request({
    url: '/wms/material-check/get',
    method: 'get',
    params: { id }
  })
}

// 创建材料盘点
export function createMaterialCheck(data) {
  return request({
    url: '/wms/material-check/create',
    method: 'post',
    data: data
  })
}

// 更新材料盘点
export function updateMaterialCheck(data) {
  return request({
    url: '/wms/material-check/update',
    method: 'put',
    data: data
  })
}

// 删除材料盘点
export function deleteMaterialCheck(id) {
  return request({
    url: '/wms/material-check/delete',
    method: 'delete',
    params: { id }
  })
}

// 确认材料盘点
export function confirmMaterialCheck(id) {
  return request({
    url: '/wms/material-check/confirm',
    method: 'put',
    params: { id }
  })
}

// 作废材料盘点
export function cancelMaterialCheck(id) {
  return request({
    url: '/wms/material-check/cancel',
    method: 'put',
    params: { id }
  })
}
