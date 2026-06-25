import { ref, watch } from 'vue'

const TABS_KEY = 'wz_bank_tabs'
const ACTIVE_TAB_KEY = 'wz_bank_active_tab'

const defaultTab = {
  id: '/',
  title: '首页',
  path: '/',
  closable: false,
  icon: 'HomeFilled'
}

const tabs = ref(loadTabs())
const activeTabId = ref(loadActiveTab())

function loadTabs() {
  try {
    const saved = localStorage.getItem(TABS_KEY)
    if (saved) {
      const parsed = JSON.parse(saved)
      if (Array.isArray(parsed) && parsed.length > 0) {
        return parsed
      }
    }
  } catch {}
  return [{ ...defaultTab }]
}

function loadActiveTab() {
  try {
    const saved = localStorage.getItem(ACTIVE_TAB_KEY)
    if (saved) return saved
  } catch {}
  return '/'
}

function saveTabs() {
  localStorage.setItem(TABS_KEY, JSON.stringify(tabs.value))
  localStorage.setItem(ACTIVE_TAB_KEY, activeTabId.value)
}

watch([tabs, activeTabId], saveTabs, { deep: true })

export function useTabs() {
  const addTab = (tab) => {
    const existing = tabs.value.find(t => t.id === tab.id)
    if (!existing) {
      tabs.value.push({
        id: tab.id,
        title: tab.title,
        path: tab.path || tab.id,
        closable: tab.closable !== false,
        icon: tab.icon || ''
      })
    }
    activeTabId.value = tab.id
  }

  const closeTab = (tabId) => {
    const index = tabs.value.findIndex(t => t.id === tabId)
    if (index === -1) return
    const tab = tabs.value[index]
    if (!tab.closable) return

    tabs.value.splice(index, 1)

    if (activeTabId.value === tabId) {
      const newIndex = Math.min(index, tabs.value.length - 1)
      activeTabId.value = tabs.value[newIndex]?.id || '/'
    }
  }

  const closeOtherTabs = (tabId) => {
    tabs.value = tabs.value.filter(t => !t.closable || t.id === tabId)
    if (!tabs.value.find(t => t.id === activeTabId.value)) {
      activeTabId.value = tabId || tabs.value[0]?.id || '/'
    }
  }

  const closeAllTabs = () => {
    tabs.value = tabs.value.filter(t => !t.closable)
    activeTabId.value = tabs.value[0]?.id || '/'
  }

  const setActiveTab = (tabId) => {
    activeTabId.value = tabId
  }

  return {
    tabs,
    activeTabId,
    addTab,
    closeTab,
    closeOtherTabs,
    closeAllTabs,
    setActiveTab
  }
}
