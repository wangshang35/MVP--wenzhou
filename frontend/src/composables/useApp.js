import { ref } from 'vue'

const sidebarCollapsed = ref(localStorage.getItem('wz_sidebar_collapsed') === 'true')

export function useApp() {
  const toggleSidebar = () => {
    sidebarCollapsed.value = !sidebarCollapsed.value
    localStorage.setItem('wz_sidebar_collapsed', String(sidebarCollapsed.value))
  }

  const setSidebarCollapsed = (val) => {
    sidebarCollapsed.value = val
    localStorage.setItem('wz_sidebar_collapsed', String(val))
  }

  return {
    sidebarCollapsed,
    toggleSidebar,
    setSidebarCollapsed
  }
}
