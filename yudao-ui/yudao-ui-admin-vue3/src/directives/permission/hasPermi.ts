import type { App } from 'vue'
import { useUserStore } from '@/store/modules/user'

/** 判断权限的指令 directive */
export function hasPermi(app: App<Element>) {
  app.directive('hasPermi', (el, binding) => {
    const { value } = binding

    if (value && value instanceof Array && value.length > 0) {
      const hasPermissions = hasPermission(value)

      if (!hasPermissions) {
        el.parentNode && el.parentNode.removeChild(el)
      }
    } else {
      const { t } = useI18n()
      throw new Error(t('permission.hasPermission'))
    }
  })
}

/** 判断权限的方法 function */
export const hasPermission = (permission: string[]) => {
  const userStore = useUserStore()
  const all_permission = '*:*:*'
  return (
    userStore.permissions.has(all_permission) ||
    permission.some((permission) => userStore.permissions.has(permission))
  )
}
