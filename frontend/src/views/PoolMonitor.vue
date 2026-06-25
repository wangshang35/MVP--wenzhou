<template>
  <div class="page-container">
    <main class="main-content">
      <header class="page-header">
        <div class="header-left">
          <h1>池流转监控</h1>
          <p class="header-desc">实时监控客户池状态变化与流转趋势</p>
        </div>
        <div class="header-actions">
          <el-select v-model="monitorTeam" placeholder="选择团队" style="width: 220px;" @change="onTeamChange">
            <el-option v-for="team in teamList" :key="team.value" :label="team.label" :value="team.value" />
          </el-select>
          <el-button @click="refreshData" :loading="loading">
            <el-icon><Refresh /></el-icon>刷新
          </el-button>
        </div>
      </header>

      <div class="monitor-container">
        <div class="stats-row">
          <div class="stat-card" :class="{ warning: stats.upcomingReturn > 0 }">
            <div class="stat-icon" style="background: #EBF0FF; color: #4A7CF7;">
              <el-icon size="24"><Collection /></el-icon>
            </div>
            <div class="stat-body">
              <span class="stat-value">{{ stats.publicPoolTotal }}</span>
              <span class="stat-label">公共池总数</span>
              <span class="stat-change up" v-if="stats.publicPoolChange > 0">↑{{ stats.publicPoolChange }}</span>
              <span class="stat-change down" v-else>↓{{ Math.abs(stats.publicPoolChange) }}</span>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon" style="background: #FFF3E0; color: #F57C00;">
              <el-icon size="24"><Plus /></el-icon>
            </div>
            <div class="stat-body">
              <span class="stat-value">{{ stats.todayNewInPool }}</span>
              <span class="stat-label">今日新入池</span>
              <span class="stat-change" :class="stats.todayNewChange >= 0 ? 'up' : 'down'">
                {{ stats.todayNewChange >= 0 ? '↑' : '↓' }}{{ Math.abs(stats.todayNewChange) }}
              </span>
            </div>
          </div>
          <div class="stat-card warning-highlight" v-if="stats.upcomingReturn > 0">
            <div class="stat-icon" style="background: #FFEBEE; color: #C62828;">
              <el-icon size="24"><WarningFilled /></el-icon>
            </div>
            <div class="stat-body">
              <span class="stat-value danger">{{ stats.upcomingReturn }}</span>
              <span class="stat-label">即将退回</span>
              <span class="stat-change up danger">↑{{ stats.upcomingReturnChange }}</span>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon" style="background: #E8F5E9; color: #2E7D32;">
              <el-icon size="24"><CircleCheck /></el-icon>
            </div>
            <div class="stat-body">
              <span class="stat-value">{{ stats.todayClaimed }}</span>
              <span class="stat-label">今日认领</span>
              <span class="stat-change" :class="stats.todayClaimedChange >= 0 ? 'up' : 'down'">
                {{ stats.todayClaimedChange >= 0 ? '↑' : '↓' }}{{ Math.abs(stats.todayClaimedChange) }}
              </span>
            </div>
          </div>
        </div>

        <el-alert
          v-if="showImbalanceAlert"
          title="检测到团队内客户分配不均衡"
          type="warning"
          :closable="false"
          show-icon
          class="imbalance-alert"
        >
          团队内客户数量标准差为 {{ imbalanceStd }}，超过预警阈值 10.0。建议进行调整。
          <el-button type="warning" size="small" plain @click="goToIntervention">查看详情并处理</el-button>
        </el-alert>

        <el-card class="section-card" shadow="never">
          <template #header>
            <span class="section-title">团队客户分布</span>
          </template>
          <el-table :data="managerDistribution" stripe empty-text="暂无数据" style="width: 100%;">
            <el-table-column prop="name" label="客户经理" width="120" />
            <el-table-column prop="clientCount" label="名下客户" width="100" align="center" sortable />
            <el-table-column prop="protectedCount" label="保护期" width="100" align="center">
              <template #default="{ row }">
                <el-tag v-if="row.protectedCount > 0" type="success" size="small">{{ row.protectedCount }}</el-tag>
                <span v-else>-</span>
              </template>
            </el-table-column>
            <el-table-column prop="strongIntentionCount" label="意向强烈" width="100" align="center">
              <template #default="{ row }">
                <el-tag v-if="row.strongIntentionCount > 0" type="danger" size="small">{{ row.strongIntentionCount }}</el-tag>
                <span v-else>-</span>
              </template>
            </el-table-column>
            <el-table-column label="即将退回" width="100" align="center">
              <template #default="{ row }">
                <el-tag v-if="row.warningCount > 0" type="warning" size="small" effect="dark">{{ row.warningCount }}</el-tag>
                <span v-else style="color: #ccc;">·</span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120" align="center">
              <template #default="{ row }">
                <el-button type="primary" size="small" link @click="viewManagerDetail(row)">查看详情</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="table-footer">
            <span v-for="avg in avgStats" :key="avg.label" class="avg-item">
              均值 {{ avg.label }}：<strong>{{ avg.value }}</strong>
            </span>
          </div>
        </el-card>

        <el-card class="section-card" shadow="never" v-if="returningCustomers.length > 0">
          <template #header>
            <span class="section-title">
              即将退回客户列表
              <el-tag type="warning" size="small" effect="dark" style="margin-left: 8px;">{{ returningCustomers.length }} 个</el-tag>
            </span>
          </template>
          <el-table :data="returningCustomers" stripe empty-text="暂无即将退回的客户" style="width: 100%;">
            <el-table-column prop="name" label="客户名称" min-width="180" />
            <el-table-column prop="managerName" label="归属经理" width="100" />
            <el-table-column prop="lastVisit" label="最后拜访" width="120" />
            <el-table-column prop="warningDate" label="预警触发" width="120" />
            <el-table-column label="操作" width="120" align="center">
              <template #default="{ row }">
                <el-button type="warning" size="small" @click="recallManager(row)">督促跟进</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>

        <el-card class="section-card" shadow="never">
          <template #header>
            <div class="section-header-row">
              <span class="section-title">池操作日志（近7天）</span>
              <el-select v-model="logFilter" placeholder="筛选操作类型" size="small" clearable style="width: 140px;">
                <el-option
                  v-for="opt in operationTypeOptions"
                  :key="opt.value"
                  :label="opt.label"
                  :value="opt.value"
                />
              </el-select>
            </div>
          </template>
          <PoolOperationLog :logs="filteredLogs" />
        </el-card>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import {
  Collection, Plus, CircleCheck, WarningFilled, Refresh
} from '@element-plus/icons-vue'
import PoolOperationLog from '../components/PoolOperationLog.vue'
import api from '../utils/api.js'
import {
  mockManagers,
  mockPoolOperationLogs,
  operationTypeOptions
} from '../utils/mockPool.js'

var router = useRouter()
var loading = ref(false)
var monitorTeam = ref('t001')
var logFilter = ref('')

var teamList = [
  { label: '温州分行营业部', value: 't001' },
  { label: '鹿城支行', value: 't002' },
  { label: '瓯海支行', value: 't003' },
  { label: '龙湾支行', value: 't004' }
]

var stats = ref({ publicPoolTotal: 0, todayNewInPool: 0, upcomingReturn: 0, todayClaimed: 0, publicPoolChange: 0, todayNewChange: 0, upcomingReturnChange: 0, todayClaimedChange: 0 })
var managerDistribution = ref([])
var returningCustomers = ref([])
var flowLogs = ref([])

var imbalanceStd = ref(15.2)
var showImbalanceAlert = ref(true)

var avgStats = computed(function() {
  var dist = managerDistribution.value
  if (dist.length === 0) return []
  var totalClients = dist.reduce(function(s, m) { return s + m.clientCount }, 0)
  var totalProtected = dist.reduce(function(s, m) { return s + m.protectedCount }, 0)
  var totalIntention = dist.reduce(function(s, m) { return s + m.strongIntentionCount }, 0)
  var totalWarning = dist.reduce(function(s, m) { return s + m.warningCount }, 0)
  var n = dist.length
  return [
    { label: '名下客户', value: (totalClients / n).toFixed(1) },
    { label: '保护期', value: (totalProtected / n).toFixed(1) },
    { label: '意向强烈', value: (totalIntention / n).toFixed(1) },
    { label: '即将退回', value: (totalWarning / n).toFixed(1) }
  ]
})

var filteredLogs = computed(function() {
  var logs = flowLogs.value.length > 0 ? flowLogs.value : mockPoolOperationLogs
  if (logFilter.value) {
    logs = logs.filter(function(l) { return l.operationType === logFilter.value })
  }
  return logs
})

onMounted(function() {
  refreshData()
})

async function refreshData() {
  loading.value = true
  try {
    await Promise.all([loadOverview(), loadManagerDistribution(), loadUpcomingReturns(), loadFlowLogs()])
  } finally {
    loading.value = false
  }
}

async function loadOverview() {
  try {
    var response = await api.get('/pool/monitor/overview')
    stats.value = response || stats.value
  } catch (error) {
    console.log('Backend unavailable, using mock overview')
    stats.value = { publicPoolTotal: 128, todayNewInPool: 5, upcomingReturn: 12, todayClaimed: 3, publicPoolChange: 3, todayNewChange: -2, upcomingReturnChange: 5, todayClaimedChange: 1 }
  }
}

async function loadManagerDistribution() {
  try {
    var response = await api.get('/pool/monitor/manager-distribution')
    managerDistribution.value = response || []
  } catch (error) {
    managerDistribution.value = mockManagers.filter(function(m) { return m.role === 'manager' })
  }
}

async function loadUpcomingReturns() {
  try {
    var response = await api.get('/pool/monitor/upcoming-returns')
    returningCustomers.value = response || []
  } catch (error) {
    returningCustomers.value = [
      { id: 'r1', name: '温州AA商贸有限公司', managerName: '李四', lastVisit: '2026-04-01', warningDate: '2026-05-09' },
      { id: 'r2', name: '温州BB制造有限公司', managerName: '李四', lastVisit: '2026-03-28', warningDate: '2026-05-09' }
    ]
  }
}

async function loadFlowLogs() {
  try {
    var response = await api.get('/pool/monitor/flow-logs?days=7')
    flowLogs.value = response || []
  } catch (error) {
    flowLogs.value = []
  }
}

function onTeamChange() {
  refreshData()
}

function viewManagerDetail(row) {
  ElMessage.info('查看客户经理"' + row.name + '"的详细客户列表')
}

function recallManager(row) {
  ElMessageBox.confirm(
    '确认向客户经理"' + row.managerName + '"发送强提醒？',
    '督促跟进确认',
    { confirmButtonText: '确认发送', cancelButtonText: '取消', type: 'warning' }
  ).then(function() {
    ElMessage.success('已向"' + row.managerName + '"发送督促跟进通知')
  }).catch(function() {})
}

function goToIntervention() {
  router.push('/pool/intervention')
  showImbalanceAlert.value = false
}
</script>

<style scoped>
.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
  background: #f5f7fa;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  background: white;
  border-bottom: 1px solid var(--border-color);
}

.header-left h1 {
  margin: 0;
  font-size: 20px;
  color: var(--text-primary);
}

.header-desc {
  margin: 4px 0 0;
  font-size: 13px;
  color: var(--text-hint);
}

.header-actions {
  display: flex;
  gap: 8px;
  align-items: center;
}

.monitor-container {
  flex: 1;
  padding: 20px 24px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.stats-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.stat-card {
  background: white;
  border-radius: var(--radius-md);
  padding: 20px;
  display: flex;
  align-items: flex-start;
  gap: 16px;
  box-shadow: var(--shadow-sm);
  border-left: 4px solid var(--primary-color);
}

.stat-card.warning-highlight {
  border-left-color: #C62828;
  background: #FFF5F5;
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: var(--radius-sm);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-body {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: var(--text-primary);
  line-height: 1.2;
}

.stat-value.danger {
  color: #C62828;
}

.stat-label {
  font-size: 13px;
  color: var(--text-hint);
  margin-top: 2px;
}

.stat-change {
  font-size: 12px;
  margin-top: 4px;
  font-weight: 500;
}

.stat-change.up { color: var(--success-color); }
.stat-change.down { color: var(--danger-color); }
.stat-change.up.danger { color: #C62828; }

.imbalance-alert { margin-bottom: 0; }
.imbalance-alert .el-button { margin-left: 12px; }

.section-card { border-radius: var(--radius-md); }

.section-header-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
}

.table-footer {
  display: flex;
  gap: 16px;
  padding: 12px 0;
  flex-wrap: wrap;
}

.avg-item {
  font-size: 13px;
  color: var(--text-secondary);
}

.avg-item strong {
  color: var(--primary-color);
}
</style>
