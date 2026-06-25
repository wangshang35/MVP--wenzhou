<template>
  <div class="mobile-tabbar">
    <div
      v-for="tab in tabs"
      :key="tab.path"
      class="tab-item"
      :class="{ active: currentPath === tab.path }"
      @click="switchTab(tab.path)"
    >
      <el-icon><component :is="tab.active ? tab.activeIcon : tab.icon" /></el-icon>
      <span>{{ tab.label }}</span>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  HomeFilled,
  MapLocation,
  Calendar,
  UserFilled,
  DataAnalysis
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()

const currentPath = computed(() => route.path)

const tabs = [
  { path: '/', icon: HomeFilled, activeIcon: HomeFilled, label: '首页' },
  { path: '/map', icon: MapLocation, activeIcon: MapLocation, label: '周边客户' },
  { path: '/visits', icon: Calendar, activeIcon: Calendar, label: '拜访记录' },
  { path: '/team', icon: UserFilled, activeIcon: UserFilled, label: '团队' },
  { path: '/statistics', icon: DataAnalysis, activeIcon: DataAnalysis, label: '统计' }
]

const switchTab = (path) => {
  if (route.path !== path) {
    router.push(path)
  }
}
</script>

<style scoped>
.mobile-tabbar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 56px;
  background: white;
  display: flex;
  align-items: center;
  justify-content: space-around;
  box-shadow: 0 -2px 8px rgba(0, 0, 0, 0.08);
  z-index: 999;
  padding-bottom: env(safe-area-inset-bottom);
}

.tab-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  flex: 1;
  height: 100%;
  color: #999;
  font-size: 10px;
  cursor: pointer;
  transition: color 0.2s;
}

.tab-item .el-icon {
  font-size: 22px;
  margin-bottom: 2px;
}

.tab-item.active {
  color: #667eea;
}

.tab-item span {
  line-height: 1;
}
</style>