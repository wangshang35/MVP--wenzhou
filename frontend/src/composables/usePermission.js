import { ref, computed } from 'vue'
import api from '../utils/api.js'

const permissions = ref(JSON.parse(localStorage.getItem('permissions') || '[]'))
const roles = ref(JSON.parse(localStorage.getItem('roles') || '[]'))
const menuTree = ref(JSON.parse(localStorage.getItem('userMenus') || '[]'))
const loaded = ref(false)

export function usePermission() {
  const hasPermission = (code) => {
    if (roles.value.includes('super_admin')) return true
    if (permissions.value.includes('*')) return true
    return permissions.value.includes(code)
  }

  const hasRole = (roleCode) => {
    return roles.value.includes(roleCode)
  }

  const hasAnyPermission = (codes) => {
    if (roles.value.includes('super_admin')) return true
    if (permissions.value.includes('*')) return true
    return codes.some(code => permissions.value.includes(code))
  }

  const loadUserPermissions = async () => {
    if (loaded.value) return
    try {
      const res = await api.get('/system/menus/user')
      if (res) {
        menuTree.value = res.menus || []
        permissions.value = res.permissions || []
        localStorage.setItem('userMenus', JSON.stringify(res.menus || []))
        localStorage.setItem('permissions', JSON.stringify(res.permissions || []))
        loaded.value = true
      }
    } catch (e) {
      console.error('Failed to load user permissions:', e)
      menuTree.value = []
      permissions.value = []
      localStorage.removeItem('userMenus')
      localStorage.removeItem('permissions')
    }
  }

  const setLoginData = (data) => {
    if (data.roles) {
      roles.value = data.roles
      localStorage.setItem('roles', JSON.stringify(data.roles))
    }
    if (data.permissions) {
      permissions.value = data.permissions
      localStorage.setItem('permissions', JSON.stringify(data.permissions))
    }
  }

  const clearPermissions = () => {
    permissions.value = []
    roles.value = []
    menuTree.value = []
    loaded.value = false
    localStorage.removeItem('permissions')
    localStorage.removeItem('roles')
    localStorage.removeItem('userMenus')
  }

  const isSuperAdmin = computed(() => roles.value.includes('super_admin'))

  return {
    permissions, roles, menuTree, loaded, isSuperAdmin,
    hasPermission, hasRole, hasAnyPermission,
    loadUserPermissions, setLoginData, clearPermissions
  }
}
