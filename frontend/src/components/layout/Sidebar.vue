<template>
  <aside class="sidebar" :class="{ collapsed: sidebarCollapsed }">
    <div class="sidebar-logo" @click="goHome">
      <div class="logo-icon">
        <svg viewBox="0 0 32 32" width="28" height="28">
          <rect x="2" y="4" width="28" height="24" rx="3" fill="none" stroke="currentColor" stroke-width="2"/>
          <line x1="2" y1="12" x2="30" y2="12" stroke="currentColor" stroke-width="2"/>
          <rect x="7" y="16" width="6" height="4" rx="1" fill="currentColor" opacity="0.6"/>
          <rect x="19" y="16" width="6" height="4" rx="1" fill="currentColor" opacity="0.6"/>
        </svg>
      </div>
      <transition name="fade-text">
        <span v-show="!sidebarCollapsed" class="logo-text">展业工作台</span>
      </transition>
    </div>

    <div class="sidebar-menu-wrapper">
      <el-menu
        :default-active="activeMenu"
        :collapse="sidebarCollapsed"
        :collapse-transition="true"
        mode="vertical"
      >
        <template v-for="menu in dynamicMenuTree" :key="menu.menuId">
          <el-menu-item v-if="!menu.children || menu.children.length === 0" :index="menu.path" @click="handleMenuClick(menu.path)">
            <el-icon><component :is="iconMap[menu.menuCode]" /></el-icon>
            <template #title>{{ menu.menuName }}</template>
          </el-menu-item>
          <el-sub-menu v-else :index="menu.menuId">
            <template #title>
              <el-icon><component :is="iconMap[menu.menuCode]" /></el-icon>
              <span>{{ menu.menuName }}</span>
            </template>
            <el-menu-item v-for="child in menu.children" :key="child.menuId" :index="child.path" @click="handleMenuClick(child.path)">
              <el-icon><component :is="iconMap[child.menuCode]" /></el-icon>
              <template #title>{{ child.menuName }}</template>
            </el-menu-item>
          </el-sub-menu>
        </template>
      </el-menu>
    </div>
  </aside>
</template>

<script setup>
import { computed, markRaw } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  HomeFilled, MapLocation, Calendar, UserFilled, DataAnalysis,
  OfficeBuilding, Position, Notebook, Setting, Monitor, Operation,
  Tools, Stamp, Avatar, Menu, Collection, Document, Coin, DocumentAdd
} from '@element-plus/icons-vue'
import { useApp } from '../../composables/useApp.js'
import { useTabs } from '../../composables/useTabs.js'
import { usePermission } from '../../composables/usePermission.js'

const router = useRouter()
const route = useRoute()
const { sidebarCollapsed } = useApp()
const { addTab } = useTabs()
const { menuTree } = usePermission()

const iconMap = {
  home: markRaw(HomeFilled),
  map: markRaw(MapLocation),
  visits: markRaw(Calendar),
  team: markRaw(UserFilled),
  trajectory: markRaw(Position),
  tasks: markRaw(Notebook),
  statistics: markRaw(DataAnalysis),
  'statistics:dashboard': markRaw(HomeFilled),
  'statistics:pool': markRaw(Collection),
  'statistics:team': markRaw(UserFilled),
  'statistics:org': markRaw(OfficeBuilding),
  'statistics:warning': markRaw(Monitor),
  pool: markRaw(Coin),
  'pool:public': markRaw(Collection),
  'pool:rules': markRaw(Setting),
  'pool:monitor': markRaw(Monitor),
  'pool:intervention': markRaw(Operation),
  templates: markRaw(DocumentAdd),
  'templates:list': markRaw(Notebook),
  system: markRaw(Tools),
  'system:users': markRaw(Avatar),
  'system:roles': markRaw(Stamp),
  'system:menus': markRaw(Menu),
  'system:orgs': markRaw(OfficeBuilding),
  'system:teams': markRaw(UserFilled),
  'system:parameters': markRaw(Setting),
  'system:dictionaries': markRaw(Collection),
  'system:logs': markRaw(Document),
  marketing: markRaw(DataAnalysis),
  'marketing:scene': markRaw(DataAnalysis)
}

const menuMeta = {
  '/': { title: '首页', icon: 'HomeFilled' },
  '/map': { title: '周边客户', icon: 'MapLocation' },
  '/visits': { title: '拜访记录', icon: 'Calendar' },
  '/team': { title: '团队管理', icon: 'UserFilled' },
  '/trajectory': { title: '团队轨迹', icon: 'Position' },
  '/tasks': { title: '任务管理', icon: 'Notebook' },
  '/statistics': { title: '数据统计', icon: 'DataAnalysis' },
  '/statistics?tab=dashboard': { title: '首页仪表盘', icon: 'HomeFilled' },
  '/statistics?tab=pool': { title: '公共池统计', icon: 'Collection' },
  '/statistics?tab=team': { title: '团队统计', icon: 'UserFilled' },
  '/statistics?tab=org': { title: '机构统计', icon: 'OfficeBuilding' },
  '/statistics?tab=warning': { title: '预警监控', icon: 'Monitor' },
  '/templates': { title: '模板管理', icon: 'Notebook' },
  '/pool/public': { title: '公共客户池', icon: 'Collection' },
  '/pool/rules': { title: '退回规则配置', icon: 'Setting' },
  '/pool/monitor': { title: '池流转监控', icon: 'Monitor' },
  '/pool/intervention': { title: '管理干预', icon: 'Operation' },
  '/system/roles': { title: '角色管理', icon: 'Stamp' },
  '/system/users': { title: '用户管理', icon: 'Avatar' },
  '/system/menus': { title: '菜单权限', icon: 'Menu' },
  '/system/orgs': { title: '组织机构', icon: 'OfficeBuilding' },
  '/system/teams': { title: '团队协作', icon: 'UserFilled' },
  '/system/params': { title: '参数配置', icon: 'Setting' },
  '/system/dicts': { title: '数据字典', icon: 'Collection' },
  '/system/logs': { title: '操作日志', icon: 'Document' },
  '/marketing-scene': { title: '客户营销场景', icon: 'DataAnalysis' }
}

const dynamicMenuTree = computed(() => {
  return menuTree.value || []
})

const activeMenu = computed(() => {
  if (route.path === '/statistics' && route.query.tab) {
    return '/statistics?tab=' + route.query.tab
  }
  return route.path
})

const handleMenuClick = (path) => {
  const meta = menuMeta[path] || { title: path, icon: '' }
  addTab({ id: path, title: meta.title, path, icon: meta.icon, closable: path !== '/' })
  if (path.includes('?')) {
    const [pathPart, queryPart] = path.split('?')
    const query = {}
    queryPart.split('&').forEach(param => {
      const [key, value] = param.split('=')
      query[key] = value
    })
    router.push({ path: pathPart, query })
  } else {
    router.push(path)
  }
}

const goHome = () => {
  handleMenuClick('/')
}
</script>

<style scoped>
.sidebar {
  position: fixed;
  left: 0;
  top: 0;
  bottom: 0;
  width: 220px;
  background: #1e2a3a;
  display: flex;
  flex-direction: column;
  z-index: 100;
  transition: width 0.28s cubic-bezier(0.4, 0, 0.2, 1);
  overflow: hidden;
}

.sidebar.collapsed {
  width: 64px;
}

.sidebar-logo {
  height: 56px;
  display: flex;
  align-items: center;
  padding: 0 16px;
  cursor: pointer;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
  flex-shrink: 0;
  gap: 10px;
  overflow: hidden;
  white-space: nowrap;
}

.logo-icon {
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #5b9bf7;
  flex-shrink: 0;
}

.logo-text {
  font-size: 16px;
  font-weight: 600;
  color: #e8edf3;
  letter-spacing: 0.5px;
}

.fade-text-enter-active { transition: opacity 0.2s ease 0.1s; }
.fade-text-leave-active { transition: opacity 0.1s ease; }
.fade-text-enter-from, .fade-text-leave-to { opacity: 0; }

.sidebar-menu-wrapper {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  padding: 8px 0;
}

.sidebar-menu-wrapper::-webkit-scrollbar {
  width: 4px;
}

.sidebar-menu-wrapper::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.15);
  border-radius: 4px;
}

.sidebar-menu-wrapper::-webkit-scrollbar-thumb:hover {
  background: rgba(255, 255, 255, 0.25);
}

.sidebar :deep(.el-menu) {
  border-right: none !important;
  background: transparent;
  --el-menu-bg-color: transparent;
  --el-menu-text-color: #a3b1c6;
  --el-menu-active-color: #ffffff;
  --el-menu-hover-bg-color: rgba(91, 155, 247, 0.12);
  --el-menu-hover-text-color: #ffffff;
}

.sidebar :deep(.el-menu-item) {
  height: 44px;
  line-height: 44px;
  margin: 2px 8px;
  border-radius: 8px;
  padding-left: 16px !important;
  font-size: 14px;
  transition: all 0.2s ease;
}

.sidebar :deep(.el-menu-item:hover) {
  background: rgba(91, 155, 247, 0.1);
}

.sidebar :deep(.el-menu-item.is-active) {
  background: linear-gradient(135deg, #4a7cf7 0%, #5b9bf7 100%);
  color: #ffffff !important;
  box-shadow: 0 2px 8px rgba(74, 124, 247, 0.35);
}

.sidebar :deep(.el-menu-item.is-active .el-icon) {
  color: #ffffff !important;
}

.sidebar :deep(.el-sub-menu__title) {
  height: 44px;
  line-height: 44px;
  margin: 2px 8px;
  border-radius: 8px;
  padding-left: 16px !important;
  font-size: 14px;
}

.sidebar :deep(.el-sub-menu__title:hover) {
  background: rgba(91, 155, 247, 0.1);
}

.sidebar :deep(.el-sub-menu .el-menu-item) {
  height: 40px;
  line-height: 40px;
  padding-left: 44px !important;
  font-size: 13px;
  min-width: auto;
}

.sidebar :deep(.el-sub-menu .el-menu) {
  background: transparent;
}

.sidebar :deep(.el-menu--collapse .el-menu-item),
.sidebar :deep(.el-menu--collapse .el-sub-menu__title) {
  margin: 2px 4px;
  padding-left: 20px !important;
  justify-content: center;
}

.sidebar :deep(.el-menu--collapse .el-sub-menu__title .el-icon:last-child) {
  display: none;
}
</style>
