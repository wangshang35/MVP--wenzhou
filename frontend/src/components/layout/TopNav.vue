<template>
  <header class="top-nav">
    <div class="nav-left">
      <div class="collapse-btn" @click="toggleSidebar" :title="sidebarCollapsed ? '展开菜单' : '收起菜单'">
        <el-icon :size="18">
          <Fold v-if="!sidebarCollapsed" />
          <Expand v-else />
        </el-icon>
      </div>
      <div class="breadcrumb">
        <span class="breadcrumb-item" @click="goHome">首页</span>
        <template v-if="currentBreadcrumb">
          <el-icon class="breadcrumb-sep"><ArrowRight /></el-icon>
          <span class="breadcrumb-item current">{{ currentBreadcrumb }}</span>
        </template>
      </div>
    </div>
    <div class="nav-right">
      <div class="nav-action" title="刷新" @click="handleRefresh">
        <el-icon :size="16"><Refresh /></el-icon>
      </div>
      <div class="nav-action" title="全屏" @click="toggleFullscreen">
        <el-icon :size="16"><FullScreen /></el-icon>
      </div>
      <el-dropdown trigger="click" @command="handleUserCommand">
        <div class="user-info">
          <div class="user-avatar">
            {{ userInitial }}
          </div>
          <span class="user-name">{{ userName }}</span>
          <el-icon class="user-arrow"><ArrowDown /></el-icon>
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="profile">
              <el-icon><User /></el-icon>修改个人信息
            </el-dropdown-item>
            <el-dropdown-item command="password">
              <el-icon><Key /></el-icon>修改密码
            </el-dropdown-item>
            <el-dropdown-item divided command="logout">
              <el-icon><SwitchButton /></el-icon>退出系统
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </header>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  Fold, Expand, ArrowRight, ArrowDown, Refresh, FullScreen,
  User, Key, SwitchButton
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useApp } from '../../composables/useApp.js'
import { usePermission } from '../../composables/usePermission.js'

const router = useRouter()
const route = useRoute()
const { sidebarCollapsed, toggleSidebar } = useApp()
const { clearPermissions } = usePermission()

const managerInfo = ref(null)
const loadManagerInfo = () => {
  try {
    const raw = localStorage.getItem('manager')
    managerInfo.value = raw ? JSON.parse(raw) : null
  } catch { managerInfo.value = null }
}
loadManagerInfo()

watch(() => route.fullPath, () => { loadManagerInfo() })

const routeTitles = {
  '/': '首页', '/map': '周边客户', '/visits': '拜访记录',
  '/team': '团队管理', '/trajectory': '团队轨迹', '/tasks': '任务管理',
  '/statistics': '数据统计', '/pool/rules': '退回规则配置',
  '/pool/monitor': '池流转监控', '/pool/intervention': '管理干预',
  '/system/roles': '角色管理', '/system/users': '用户管理',
  '/system/menus': '菜单权限', '/system/orgs': '组织机构',
  '/system/teams': '团队协作', '/system/params': '参数配置',
  '/system/dicts': '数据字典', '/system/logs': '操作日志'
}

const currentBreadcrumb = computed(() => {
  const title = routeTitles[route.path]
  if (!title || route.path === '/') return ''
  return title
})

const userName = computed(() => {
  return managerInfo.value?.userName || '用户'
})

const userInitial = computed(() => {
  const name = userName.value
  return name && name !== '用户' ? name.charAt(0) : 'U'
})

const goHome = () => { router.push('/') }

const handleRefresh = () => {
  router.replace({ path: '/redirect' + route.fullPath })
}

const toggleFullscreen = () => {
  if (!document.fullscreenElement) {
    document.documentElement.requestFullscreen()
  } else {
    document.exitFullscreen()
  }
}

const handleUserCommand = async (command) => {
  if (command === 'logout') {
    await ElMessageBox.confirm('确定要退出系统吗？', '提示', { type: 'warning' })
    clearPermissions()
    localStorage.removeItem('token')
    localStorage.removeItem('manager')
    managerInfo.value = null
    ElMessage.success('退出成功')
    router.push('/login')
  } else if (command === 'profile') {
    ElMessage.info('个人信息修改功能开发中')
  } else if (command === 'password') {
    ElMessage.info('密码修改功能开发中')
  }
}
</script>

<style scoped>
.top-nav {
  height: 56px;
  background: #ffffff;
  border-bottom: 1px solid #eef0f5;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 16px;
  flex-shrink: 0;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
  z-index: 10;
}

.nav-left {
  display: flex;
  align-items: center;
  gap: 8px;
}

.collapse-btn {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  cursor: pointer;
  color: #606266;
  transition: all 0.2s ease;
}

.collapse-btn:hover {
  background: #f0f2f5;
  color: #409eff;
}

.breadcrumb {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 14px;
  color: #909399;
  margin-left: 4px;
}

.breadcrumb-item {
  cursor: pointer;
  transition: color 0.2s;
}

.breadcrumb-item:hover {
  color: #409eff;
}

.breadcrumb-item.current {
  color: #303133;
  cursor: default;
  font-weight: 500;
}

.breadcrumb-sep {
  font-size: 12px;
  color: #c0c4cc;
}

.nav-right {
  display: flex;
  align-items: center;
  gap: 4px;
}

.nav-action {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  cursor: pointer;
  color: #606266;
  transition: all 0.2s ease;
}

.nav-action:hover {
  background: #f0f2f5;
  color: #409eff;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 4px 12px 4px 4px;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.2s ease;
  margin-left: 8px;
}

.user-info:hover {
  background: #f5f7fa;
}

.user-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: linear-gradient(135deg, #4a7cf7 0%, #6b98f5 100%);
  color: #ffffff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 600;
  flex-shrink: 0;
}

.user-name {
  font-size: 14px;
  color: #303133;
  font-weight: 500;
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.user-arrow {
  font-size: 12px;
  color: #909399;
  transition: transform 0.2s;
}
</style>
