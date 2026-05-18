import request from '@/config/axios'

export interface SystemSettingsVO {
  systemName: string
  logoUrl: string
  loginBoxImgUrl: string
  loginBgImgUrl: string
}

export const getSystemSettings = (): Promise<SystemSettingsVO> => {
  return request.get({ url: '/system/settings/get' })
}

export const updateSystemSettings = (data: SystemSettingsVO) => {
  return request.put({ url: '/system/settings/update', data })
}
