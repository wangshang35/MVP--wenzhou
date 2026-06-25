﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿<template>
  <div class="page-container">
    <header class="header">
      <h1>欢迎回来，{{ managerName }}</h1>
      <span class="date">{{ currentDate }}</span>
    </header>
    <div class="dashboard" :class="{ mobile: isMobile }">
      <div class="stats-grid" :class="{ mobile: isMobile }">
        <div class="stat-card">
          <div class="stat-icon customers">
            <el-icon><component :is="OfficeBuilding" /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ customerCount }}</span>
            <span class="stat-label">周边客户</span>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon visits">
            <el-icon><component :is="CircleCheck" /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ todayVisits }}</span>
            <span class="stat-label">今日拜访</span>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon conversion">
            <el-icon><component :is="TopRight" /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ conversionRate }}%</span>
            <span class="stat-label">转化率</span>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon team">
            <el-icon><component :is="UserFilled" /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ teamCount }}</span>
            <span class="stat-label">团队成员</span>
          </div>
        </div>
      </div>
      <div class="quick-actions">
        <h3>快捷操作</h3>
        <div class="action-buttons" :class="{ mobile: isMobile }">
          <el-button type="primary" @click="goToMap">
            <el-icon><component :is="MapLocation" /></el-icon>
            查看周边客户
          </el-button>
          <el-button type="success" @click="createVisit">
            <el-icon><component :is="Plus" /></el-icon>
            新建拜访记录
          </el-button>
          <el-button type="info" @click="goToCustomer">
            <el-icon><component :is="Search" /></el-icon>
            搜索客户
          </el-button>
        </div>
      </div>
      <div class="recent-visits">
        <h3>最近拜访</h3>
        <el-table :data="recentVisits" border :class="{ mobile: isMobile }">
          <el-table-column prop="customerName" label="客户名称" />
          <el-table-column prop="visitDate" label="拜访时间" />
          <el-table-column prop="status" label="状态">
            <template #default="scope">
              <el-tag :type="getStatusType(scope.row.status)">{{ getStatusText(scope.row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="action" label="操作" v-if="!isMobile">
            <template #default>
              <el-button size="small">查看详情</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import {
  MapLocation,
  OfficeBuilding,
  CircleCheck,
  TopRight,
  UserFilled,
  Plus,
  Search
} from '@element-plus/icons-vue'
import { useDevice } from '../utils/device.js'

const router = useRouter()
const { isMobile } = useDevice()

const managerName = ref('客户经理')
const customerCount = ref(128)
const todayVisits = ref(15)
const conversionRate = ref(32)
const teamCount = ref(8)

const recentVisits = ref([
  { customerName: '温州科技有限公司', visitDate: '2026-04-28 14:30', status: 'completed' },
  { customerName: '浙江贸易集团', visitDate: '2026-04-28 10:15', status: 'follow_up' },
  { customerName: '温州制造有限公司', visitDate: '2026-04-27 16:45', status: 'completed' },
  { customerName: '华东电子科技', visitDate: '2026-04-27 09:30', status: 'intention' }
])

const currentDate = computed(() => {
  const date = new Date()
  return date.toLocaleDateString('zh-CN', { year: 'numeric', month: 'long', day: 'numeric', weekday: 'long' })
})

onMounted(() => {
  const manager = localStorage.getItem('manager')
  if (manager) {
    managerName.value = JSON.parse(manager).userName || '客户经理'
  }
})

const goToMap = () => router.push('/map')
const createVisit = () => router.push('/visits')
const goToCustomer = () => router.push('/map')

const getStatusType = (status) => {
  const types = { completed: 'success', follow_up: 'warning', intention: 'info', cancelled: 'danger', pending: 'warning', in_progress: 'info' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { completed: '已完成', follow_up: '跟进中', intention: '有意向', cancelled: '已取消', pending: '待拜访', in_progress: '跟进中' }
  return texts[status] || status
}
</script>

<style scoped>
.page-container {
  min-height: 100%;
}

.header {
  background: white;
  padding: 24px 28px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-radius: 10px;
  margin-bottom: 20px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
}

.header h1 {
  font-size: 22px;
  color: #1a1a2e;
  font-weight: 600;
}

.date {
  color: #909399;
  font-size: 14px;
}

.dashboard { padding: 0; }
.dashboard.mobile { padding: 0; }

.stats-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; margin-bottom: 20px; }
.stats-grid.mobile { grid-template-columns: repeat(2, 1fr); gap: 10px; }

.stat-card {
  background: white;
  padding: 20px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.stat-card .stat-icon { width: 48px; height: 48px; border-radius: 10px; display: flex; align-items: center; justify-content: center; margin-right: 16px; font-size: 22px; }
.stat-icon.customers { background: #ecf5ff; color: #409eff; }
.stat-icon.visits { background: #f0f9eb; color: #67c23a; }
.stat-icon.conversion { background: #fdf6ec; color: #e6a23c; }
.stat-icon.team { background: #fef0f0; color: #f56c6c; }
.stat-value { font-size: 26px; font-weight: 700; color: #1a1a2e; display: block; }
.stat-label { color: #909399; font-size: 13px; }

.quick-actions { background: white; padding: 20px; border-radius: 10px; margin-bottom: 20px; box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04); }
.quick-actions h3 { margin-bottom: 16px; color: #1a1a2e; font-size: 16px; font-weight: 600; }
.action-buttons { display: flex; gap: 12px; }
.action-buttons.mobile { flex-wrap: wrap; }
.action-buttons.mobile .el-button { flex: 1; min-width: 0; }

.recent-visits { background: white; padding: 20px; border-radius: 10px; box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04); }
.recent-visits h3 { margin-bottom: 16px; color: #1a1a2e; font-size: 16px; font-weight: 600; }

@media (max-width: 768px) {
  .header { padding: 16px; }
  .header h1 { font-size: 18px; }
  .stat-card { padding: 14px; }
  .stat-card .stat-icon { width: 40px; height: 40px; margin-right: 12px; font-size: 18px; }
  .stat-value { font-size: 22px; }
}
</style>