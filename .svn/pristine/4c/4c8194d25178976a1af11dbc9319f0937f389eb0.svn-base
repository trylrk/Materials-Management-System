import store from '@/store'

const PERMISSION_CODES_KEY = 'permission_codes'
const ALL_PERMISSION = '*:*:*'

function getStoragePermissionCodes() {
  return uni.getStorageSync(PERMISSION_CODES_KEY) || []
}

function setStoragePermissionCodes(codes) {
  uni.setStorageSync(PERMISSION_CODES_KEY, codes)
}

function clearStoragePermissionCodes() {
  uni.removeStorageSync(PERMISSION_CODES_KEY)
}

export function hasPerm(code) {
  console.log('hasPerm called, code:', code)
  if (!code) {
    console.log('code is empty, return false')
    return false
  }
  const permissions = store.getters && store.getters.permissions
  console.log('permissions:', permissions, 'type:', typeof permissions)
  if (!permissions) {
    console.log('permissions is null/undefined, return false')
    return false
  }
  // 如果是 Set（前端管理端方式）
  if (permissions instanceof Set) {
    const result = permissions.has(ALL_PERMISSION) || permissions.has(code)
    console.log('Set check result:', result)
    return result
  }
  // 如果是数组
  if (Array.isArray(permissions)) {
    console.log('permissions is array, length:', permissions.length)
    if (permissions.length === 0) {
      console.log('array is empty, return false')
      return false
    }
    if (permissions.includes(ALL_PERMISSION)) {
      console.log('has ALL_PERMISSION, return true')
      return true
    }
    const result = permissions.includes(code)
    console.log('array includes check result:', result)
    return result
  }
  console.log('permissions is neither Set nor Array, return false')
  return false
}

export function hasAnyPerm(codes) {
  if (!codes || !Array.isArray(codes) || codes.length === 0) {
    return false
  }
  const permissions = store.getters && store.getters.permissions
  if (!permissions) {
    return false
  }
  if (permissions instanceof Set) {
    return permissions.has(ALL_PERMISSION) || codes.some(code => permissions.has(code))
  }
  if (Array.isArray(permissions)) {
    if (permissions.length === 0) {
      return false
    }
    if (permissions.includes(ALL_PERMISSION)) {
      return true
    }
    return codes.some(code => permissions.includes(code))
  }
  return false
}

export function assertPerm(code, msg = '无权限操作') {
  if (!hasPerm(code)) {
    uni.showToast({
      title: msg,
      icon: 'none',
      duration: 2000
    })
    return false
  }
  return true
}

export function assertAnyPerm(codes, msg = '无权限操作') {
  if (!hasAnyPerm(codes)) {
    uni.showToast({
      title: msg,
      icon: 'none',
      duration: 2000
    })
    return false
  }
  return true
}

export function checkPermi(value) {
  if (value && Array.isArray(value) && value.length > 0) {
    return hasAnyPerm(value)
  }
  return false
}

export function checkRole(value) {
  if (value && Array.isArray(value) && value.length > 0) {
    const roles = store.getters && store.getters.roles
    if (!roles || !Array.isArray(roles)) {
      return false
    }
    const super_admin = 'admin'
    return roles.includes(super_admin) || value.some(role => roles.includes(role))
  }
  return false
}

export default {
  hasPerm,
  hasAnyPerm,
  assertPerm,
  assertAnyPerm,
  checkPermi,
  checkRole,
  getStoragePermissionCodes,
  setStoragePermissionCodes,
  clearStoragePermissionCodes
}
