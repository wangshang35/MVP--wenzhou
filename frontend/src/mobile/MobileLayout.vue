<template>
  <div class="mobile-layout">
    <van-nav-bar
      :title="navTitle"
      :left-arrow="showBack"
      @click-left="onBack"
      :border="false"
      class="mobile-nav-bar"
    >
      <template #right>
        <div class="theme-toggle-btn" @click="onToggleTheme">
          <van-icon
            :name="themeIcon"
            size="22"
            color="var(--text-primary)"
          />
        </div>
      </template>
    </van-nav-bar>
    <div class="mobile-content">
      <router-view />
    </div>
    <van-tabbar
      v-model="activeTab"
      :border="true"
      active-color="var(--tabbar-active)"
      inactive-color="var(--tabbar-inactive)"
      class="mobile-tabbar"
      route
    >
      <van-tabbar-item icon="home-o" to="/m/home">首页</van-tabbar-item>
      <van-tabbar-item icon="location-o" to="/m/map">客户</van-tabbar-item>
      <van-tabbar-item icon="records-o" to="/m/visits">拜访</van-tabbar-item>
      <van-tabbar-item icon="map-marked" to="/m/trajectory">轨迹</van-tabbar-item>
      <van-tabbar-item icon="friends-o" to="/m/team">团队</van-tabbar-item>
      <van-tabbar-item icon="chart-trending-o" to="/m/statistics">统计</van-tabbar-item>
    </van-tabbar>

    <van-popup
      v-model:show="showThemePicker"
      position="bottom"
      round
      :style="{ maxHeight: '40vh' }"
      class="theme-popup"
    >
      <div class="theme-picker">
        <div class="theme-picker__title">选择主题</div>
        <div
          v-for="theme in themeList"
          :key="theme.key"
          class="theme-picker__item"
          :class="{ 'theme-picker__item--active': currentTheme === theme.key }"
          @click="onSelectTheme(theme.key)"
        >
          <span class="theme-picker__icon">{{ theme.icon }}</span>
          <span class="theme-picker__label">{{ theme.label }}</span>
          <van-icon v-if="currentTheme === theme.key" name="success" color="var(--primary-color)" />
        </div>
      </div>
    </van-popup>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useTheme } from '../theme/index.js'

const router = useRouter()
const route = useRoute()
const { currentTheme, toggleTheme, setTheme, getThemeInfo } = useTheme()

const tabMap = {
  '/m/home': 0,
  '/m/map': 1,
  '/m/visits': 2,
  '/m/trajectory': 3,
  '/m/tasks': 4,
  '/m/team': 5,
  '/m/statistics': 6
}

const activeTab = ref(0)
const showThemePicker = ref(false)

const themeList = [
  { key: 'default', label: '默认蓝', icon: '🎨' },
  { key: 'dark', label: '暗黑', icon: '🌙' },
  { key: 'green', label: '自然绿', icon: '🌿' }
]

const showBack = computed(function() {
  return route.path !== '/m/home' && route.path !== '/m/login'
})

const navTitle = computed(function() {
  var path = route.path
  if (path === '/m/home') return '首页'
  if (path === '/m/map') return '周边客户'
  if (path === '/m/visits') return '拜访记录'
  if (path === '/m/team') return '团队管理'
  if (path === '/m/statistics') return '数据统计'
  if (path === '/m/trajectory') return '团队轨迹'
  if (path === '/m/tasks') return '任务管理'
  if (path.indexOf('/m/customer/') === 0) return '客户详情'
  if (path === '/m/pool/public') return '公共客户池'
  if (path.indexOf('/m/pool/public/customer/') === 0) return '池客户详情'
  if (path === '/m/pool/rules') return '退回规则'
  if (path === '/m/pool/monitor') return '池监控'
  if (path === '/m/pool/intervention') return '管理干预'
  if (path === '/m/templates') return '模板管理'
  if (path.indexOf('/m/templates/designer/') === 0) return '模板设计'
  if (path.indexOf('/m/templates/preview/') === 0) return '模板预览'
  if (path.indexOf('/m/templates/filing/') === 0) return '客户建档'
  if (path === '/m/system/users') return '用户管理'
  if (path === '/m/system/roles') return '角色管理'
  if (path === '/m/system/menus') return '菜单管理'
  if (path === '/m/system/orgs') return '组织管理'
  if (path === '/m/system/teams') return '团队管理'
  if (path === '/m/system/dicts') return '字典管理'
  if (path === '/m/system/params') return '参数配置'
  if (path === '/m/system/logs') return '操作日志'
  return '温州银行'
})

const themeIcon = computed(function() {
  var info = getThemeInfo(currentTheme.value)
  if (currentTheme.value === 'dark') return 'contrast'
  if (currentTheme.value === 'green') return 'flower-o'
  return 'paint-brush'
})

watch(function() { return route.path }, function(newPath) {
  if (tabMap[newPath] !== undefined) {
    activeTab.value = tabMap[newPath]
  }
}, { immediate: true })

function onBack() {
  router.go(-1)
}

function onToggleTheme() {
  showThemePicker.value = true
}

function onSelectTheme(themeKey) {
  setTheme(themeKey)
  showThemePicker.value = false
}
</script>

<style scoped>
.mobile-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: var(--bg-color);
  color: var(--text-primary);
}

.mobile-nav-bar {
  background: var(--nav-bar-bg) !important;
  position: sticky;
  top: 0;
  z-index: 100;
}

.mobile-nav-bar :deep(.van-nav-bar__title) {
  color: var(--text-primary);
  font-size: var(--font-lg);
  font-weight: 600;
}

.mobile-nav-bar :deep(.van-nav-bar__left .van-icon) {
  color: var(--text-primary);
}

.theme-toggle-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border-radius: var(--radius-sm);
  transition: background-color 0.2s ease;
  cursor: pointer;
}

.theme-toggle-btn:active {
  background-color: var(--primary-bg);
}

.mobile-content {
  flex: 1;
  overflow-y: auto;
  -webkit-overflow-scrolling: touch;
  padding-bottom: 56px;
  position: relative;
}

.mobile-tabbar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: var(--tabbar-bg) !important;
  z-index: 100;
  padding-bottom: env(safe-area-inset-bottom);
}

.mobile-tabbar :deep(.van-tabbar-item) {
  min-height: 50px;
}

.mobile-tabbar :deep(.van-tabbar-item__icon .van-icon) {
  font-size: 20px;
}

.mobile-tabbar :deep(.van-tabbar-item__text) {
  font-size: 10px;
}

.theme-popup :deep(.van-popup) {
  background: var(--card-bg);
}

.theme-picker {
  padding: 24px 16px;
  background: var(--card-bg);
}

.theme-picker__title {
  text-align: center;
  font-size: var(--font-lg);
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 20px;
}

.theme-picker__item {
  display: flex;
  align-items: center;
  height: 56px;
  padding: 0 16px;
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: background-color 0.2s ease;
}

.theme-picker__item:active {
  background-color: var(--primary-bg);
}

.theme-picker__item--active {
  background-color: var(--primary-bg);
  border-left: 3px solid var(--primary-color);
  padding-left: 13px;
}

.theme-picker__icon {
  font-size: 24px;
  margin-right: 16px;
}

.theme-picker__label {
  flex: 1;
  font-size: var(--font-md);
  color: var(--text-primary);
}
</style>
