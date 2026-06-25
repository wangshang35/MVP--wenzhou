import { usePermission } from '../composables/usePermission.js'

export const permissionDirective = {
  mounted(el, binding) {
    const { hasPermission, isSuperAdmin } = usePermission()
    const requiredPermissions = Array.isArray(binding.value) ? binding.value : [binding.value]

    if (isSuperAdmin.value) return

    const hasAccess = requiredPermissions.some(perm => hasPermission(perm))
    if (!hasAccess) {
      el.parentNode?.removeChild(el)
    }
  }
}

export const roleDirective = {
  mounted(el, binding) {
    const { hasRole } = usePermission()
    const requiredRoles = Array.isArray(binding.value) ? binding.value : [binding.value]

    const hasAccess = requiredRoles.some(role => hasRole(role))
    if (!hasAccess) {
      el.parentNode?.removeChild(el)
    }
  }
}
