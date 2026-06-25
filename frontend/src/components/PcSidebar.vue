<template>
  <aside class="sidebar">
    <div class="logo">
      <div class="logo-icon">
        <el-icon><component :is="OfficeBuilding" /></el-icon>
      </div>
      <span>展业工作台</span>
    </div>
    <el-menu :default-active="activeMenu" mode="vertical">
      <el-menu-item index="/" @click="goTo('/')">
        <el-icon><component :is="HomeFilled" /></el-icon>
        <span>首页</span>
      </el-menu-item>
      <el-menu-item index="/map" @click="goTo('/map')">
        <el-icon><component :is="MapLocation" /></el-icon>
        <span>周边客户</span>
      </el-menu-item>
      <el-menu-item index="/visits" @click="goTo('/visits')">
        <el-icon><component :is="Calendar" /></el-icon>
        <span>拜访记录</span>
      </el-menu-item>
      <el-menu-item index="/team" @click="goTo('/team')">
        <el-icon><component :is="UserFilled" /></el-icon>
        <span>团队管理</span>
      </el-menu-item>
      <el-menu-item index="/trajectory" @click="goTo('/trajectory')">
        <el-icon><component :is="Position" /></el-icon>
        <span>团队轨迹</span>
      </el-menu-item>
      <el-menu-item index="/tasks" @click="goTo('/tasks')">
        <el-icon><component :is="Notebook" /></el-icon>
        <span>任务管理</span>
      </el-menu-item>
      <el-menu-item index="/statistics" @click="goTo('/statistics')">
        <el-icon><component :is="DataAnalysis" /></el-icon>
        <span>数据统计</span>
      </el-menu-item>

      <div class="menu-divider">
        <span>客户池管理</span>
      </div>
      <el-menu-item index="/pool/public" @click="goTo('/pool/public')">
        <el-icon><component :is="Collection" /></el-icon>
        <span>公共客户池</span>
      </el-menu-item>
      <el-menu-item index="/pool/rules" @click="goTo('/pool/rules')">
        <el-icon><component :is="Setting" /></el-icon>
        <span>退回规则配置</span>
      </el-menu-item>
      <el-menu-item index="/pool/monitor" @click="goTo('/pool/monitor')">
        <el-icon><component :is="Monitor" /></el-icon>
        <span>池流转监控</span>
      </el-menu-item>
      <el-menu-item index="/pool/intervention" @click="goTo('/pool/intervention')">
        <el-icon><component :is="Operation" /></el-icon>
        <span>管理干预</span>
      </el-menu-item>

      <div class="menu-divider">
        <span>系统管理</span>
      </div>
      <el-sub-menu index="system">
        <template #title>
          <el-icon><component :is="Tools" /></el-icon>
          <span>系统管理</span>
        </template>
        <el-menu-item index="/system/roles" @click="goTo('/system/roles')">
          <el-icon><component :is="Stamp" /></el-icon>
          <span>角色管理</span>
        </el-menu-item>
        <el-menu-item index="/system/users" @click="goTo('/system/users')">
          <el-icon><component :is="Avatar" /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
        <el-menu-item index="/system/menus" @click="goTo('/system/menus')">
          <el-icon><component :is="Menu" /></el-icon>
          <span>菜单权限</span>
        </el-menu-item>
        <el-menu-item index="/system/orgs" @click="goTo('/system/orgs')">
          <el-icon><component :is="OfficeBuilding" /></el-icon>
          <span>组织机构</span>
        </el-menu-item>
        <el-menu-item index="/system/teams" @click="goTo('/system/teams')">
          <el-icon><component :is="UserFilled" /></el-icon>
          <span>团队协作</span>
        </el-menu-item>
        <el-menu-item index="/system/params" @click="goTo('/system/params')">
          <el-icon><component :is="Setting" /></el-icon>
          <span>参数配置</span>
        </el-menu-item>
        <el-menu-item index="/system/dicts" @click="goTo('/system/dicts')">
          <el-icon><component :is="Collection" /></el-icon>
          <span>数据字典</span>
        </el-menu-item>
        <el-menu-item index="/system/logs" @click="goTo('/system/logs')">
          <el-icon><component :is="Document" /></el-icon>
          <span>操作日志</span>
        </el-menu-item>
      </el-sub-menu>
    </el-menu>
    <div class="logout" @click="handleLogout">
      <el-icon><component :is="SwitchButton" /></el-icon>
      <span>退出登录</span>
    </div>
  </aside>
</template>

<script setup>
import { useRouter } from 'vue-router'
import {
  HomeFilled,
  MapLocation,
  Calendar,
  UserFilled,
  DataAnalysis,
  OfficeBuilding,
  SwitchButton,
  Position,
  Notebook,
  Setting,
  Monitor,
  Operation,
  Tools,
  Stamp,
  Avatar,
  Menu,
  Collection,
  Document
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

defineProps({
  activeMenu: {
    type: String,
    default: '/'
  }
})

const router = useRouter()

const goTo = (path) => {
  router.push(path)
}

const handleLogout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('manager')
  ElMessage.success('退出成功')
  router.push('/login')
}
</script>

<style scoped>
.sidebar {
  width: 240px;
  background: #2d3748;
  color: white;
  display: flex;
  flex-direction: column;
  padding: 20px 0;
}

.logo {
  display: flex;
  align-items: center;
  padding: 0 20px 20px;
  border-bottom: 1px solid #4a5568;
}

.logo-icon {
  width: 40px;
  height: 40px;
  margin-right: 10px;
  border-radius: 8px;
  background: #4a5568;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
}

.logo span {
  font-size: 18px;
  font-weight: bold;
}

.el-menu {
  flex: 1;
  border-right: none;
}

.menu-divider {
  padding: 12px 20px 4px;
  font-size: 11px;
  color: #718096;
  text-transform: uppercase;
  letter-spacing: 1px;
  border-top: 1px solid #4a5568;
  margin-top: 4px;
}

.logout {
  padding: 15px 20px;
  cursor: pointer;
  display: flex;
  align-items: center;
  border-top: 1px solid #4a5568;
}

.logout:hover {
  background: #4a5568;
}
</style>
