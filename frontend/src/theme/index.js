import { ref, watch } from 'vue'

const STORAGE_KEY = 'wz_bank_theme'

const currentTheme = ref(localStorage.getItem(STORAGE_KEY) || 'default')

const themes = {
  default: { label: '默认蓝', icon: '🎨' },
  dark: { label: '暗黑', icon: '🌙' },
  green: { label: '自然绿', icon: '🌿' }
}

function applyTheme(themeName) {
  if (!themes[themeName]) {
    themeName = 'default'
  }
  currentTheme.value = themeName
  document.documentElement.setAttribute('data-theme', themeName)
  localStorage.setItem(STORAGE_KEY, themeName)
}

function toggleTheme() {
  const themeKeys = Object.keys(themes)
  const currentIndex = themeKeys.indexOf(currentTheme.value)
  const nextIndex = (currentIndex + 1) % themeKeys.length
  applyTheme(themeKeys[nextIndex])
}

function setTheme(themeName) {
  applyTheme(themeName)
}

function getThemeInfo(themeName) {
  return themes[themeName] || themes.default
}

function getAllThemes() {
  return themes
}

// Initialize theme on load
applyTheme(currentTheme.value)

export function useTheme() {
  return {
    currentTheme,
    themes,
    toggleTheme,
    setTheme,
    getThemeInfo,
    getAllThemes
  }
}

export { currentTheme, toggleTheme, setTheme, getThemeInfo, getAllThemes }
