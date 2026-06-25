<template>
  <div class="mobile-pool-monitor">
    <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
      <div class="monitor-content">
        <div class="stats-row">
          <div class="stat-card">
            <div class="stat-icon" style="background: #EBF0FF; color: #4A7CF7;">
              <van-icon name="shop-o" size="20" />
            </div>
            <div class="stat-body">
              <span class="stat-value">{{ stats.publicPoolTotal }}</span>
              <span class="stat-label">公共池总数</span>
              <span class="stat-change" :class="stats.publicPoolChange >= 0 ? 'up' : 'down'">
                {{ stats.publicPoolChange >= 0 ? '+' : '' }}{{ stats.publicPoolChange }}
              </span>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon" style="background: #FFF3E0; color: #F57C00;">
              <van-icon name="add-o" size="20" />
            </div>
            <div class="stat-body">
              <span class="stat-value">{{ stats.todayNewInPool }}</span>
              <span class="stat-label">今日新入池</span>
              <span class="stat-change" :class="stats.todayNewChange >= 0 ? 'up' : 'down'">
                {{ stats.todayNewChange >= 0 ? '+' : '' }}{{ stats.todayNewChange }}
              </span>
            </div>
          </div>
          <div class="stat-card" :class="{ warning: stats.upcomingReturn > 0 }">
            <div class="stat-icon" style="background: #FFEBEE; color: #C62828;">
              <van-icon name="warning-o" size="20" />
            </div>
            <div class="stat-body">
              <span class="stat-value danger">{{ stats.upcomingReturn }}</span>
              <span class="stat-label">即将退回</span>
              <span class="stat-change up danger">+{{ stats.upcomingReturnChange }}</span>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon" style="background: #E8F5E9; color: #2E7D32;">
              <van-icon name="passed" size="20" />
            </div>
            <div class="stat-body">
              <span class="stat-value">{{ stats.todayClaimed }}</span>
              <span class="stat-label">今日认领</span>
              <span class="stat-change" :class="stats.todayClaimedChange >= 0 ? 'up' : 'down'">
                {{ stats.todayClaimedChange >= 0 ? '+' : '' }}{{ stats.todayClaimedChange }}
              </span>
            </div>
          </div>
        </div>

        <div class="info-card">
          <div class="section-header">
            <h3>团队客户分布</h3>
          </div>
          <div class="manager-list" v-if="managerDistribution.length > 0">
            <div v-for="mgr in managerDistribution" :key="mgr.id" class="manager-item">
              <div class="manager-avatar">
                <van-icon name="manager-o" size="18" color="var(--primary-color)" />
              </div>
              <div class="manager-info">
                <span class="manager-name">{{ mgr.name }}</span>
                <div class="manager-stats">
                  <span class="mgr-stat">客户 <strong>{{ mgr.clientCount }}</strong></span>
                  <span class="mgr-stat" v-if="mgr.protectedCount > 0">保护期 <strong>{{ mgr.protectedCount }}</strong></span>
                  <span class="mgr-stat" v-if="mgr.strongIntentionCount > 0">意向强烈 <strong>{{ mgr.strongIntentionCount }}</strong></span>
                </div>
              </div>
              <van-tag v-if="mgr.warningCount > 0" type="warning" size="small" round>{{ mgr.warningCount }}个预警</van-tag>
            </div>
          </div>
          <van-empty v-else description="暂无经理数据" :image-size="60" />
          <div class="avg-bar" v-if="avgStats.length > 0">
            <span v-for="avg in avgStats" :key="avg.label" class="avg-item">
              均值{{ avg.label }}：<strong>{{ avg.value }}</strong>
            </span>
          </div>
        </div>

        <div class="info-card" v-if="returningCustomers.length > 0">
          <div class="section-header">
            <h3>即将退回客户</h3>
            <van-tag type="warning" size="small" round>{{ returningCustomers.length }}个</van-tag>
          </div>
          <div class="returning-list">
            <div v-for="item in returningCustomers" :key="item.id" class="returning-item">
              <div class="returning-info">
                <span class="returning-name">{{ item.name }}</span>
                <div class="returning-meta">
                  <span>归属：{{ item.managerName }}</span>
                  <span>最后拜访：{{ item.lastVisit }}</span>
                </div>
              </div>
              <van-button size="mini" type="warning" plain round @click="urgeFollowUp(item)">督促跟进</van-button>
            </div>
          </div>
        </div>

        <div class="info-card">
          <div class="section-header">
            <h3>池操作日志</h3>
            <van-button size="mini" @click="showLogFilter = true">{{ logFilterLabel }}</van-button>
          </div>
          <div class="log-list" v-if="filteredLogs.length > 0">
            <div v-for="log in filteredLogs" :key="log.id" class="log-item">
              <div class="log-header">
                <van-tag :type="getLogTagType(log.operationType)" size="small">{{ log.operationTypeLabel }}</van-tag>
                <span class="log-time">{{ log.time }}</span>
              </div>
              <div class="log-body">
                <span class="log-customer">{{ log.customerName }}</span>
                <span class="log-detail">{{ log.detail }}</span>
              </div>
              <div class="log-flow" v-if="log.fromManager || log.toManager">
                <span>{{ log.fromManager }}</span>
                <van-icon name="arrow" size="12" color="var(--text-hint)" />
                <span>{{ log.toManager }}</span>
              </div>
            </div>
          </div>
          <van-empty v-else description="暂无操作日志" :image-size="60" />
        </div>
      </div>
    </van-pull-refresh>

    <van-action-sheet
      v-model:show="showLogFilter"
      :actions="logFilterActions"
      @select="onLogFilterSelect"
      title="筛选操作类型"
    />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { showToast, showSuccessToast, showConfirmDialog } from 'vant'
import { mockManagers, mockPoolOperationLogs, operationTypeOptions } from '../../utils/mockPool.js'
import api from '../../utils/api.js'

var refreshing = ref(false)
var loading = ref(false)
var showLogFilter = ref(false)
var logFilter = ref('')

var stats = ref({ publicPoolTotal: 0, todayNewInPool: 0, upcomingReturn: 0, todayClaimed: 0, publicPoolChange: 0, todayNewChange: 0, upcomingReturnChange: 0, todayClaimedChange: 0 })
var managerDistribution = ref([])
var returningCustomers = ref([])
var flowLogs = ref([])

var logFilterActions = operationTypeOptions.map(function(opt) {
  return { name: opt.label, value: opt.value }
})

var logFilterLabel = computed(function() {
  if (!logFilter.value) return '全部类型'
  var found = operationTypeOptions.find(function(o) { return o.value === logFilter.value })
  return found ? found.label : '全部类型'
})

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
  return logs.map(function(l) {
    var typeLabel = l.operationTypeLabel || getOperationTypeLabel(l.operationType) || l.operationType || '未知'
    return {
      id: l.id,
      time: l.time || '-',
      customerName: l.customerName || l.customerNo || '-',
      operationType: l.operationType || '',
      operationTypeLabel: typeLabel,
      detail: l.detail || l.remark || '',
      fromManager: l.fromManager || l.originalManagerName || l.originalManagerId || '',
      toManager: l.toManager || l.targetManagerName || l.targetManagerId || ''
    }
  })
})

function getOperationTypeLabel(type) {
  var map = {
    claim: '认领', release: '保护期释放', auto_return: '自动退回',
    force_return: '强制回收', reassign: '改派', status_change: '状态变更',
    resign_return: '离职回收', PROTECTION_RELEASE: '保护期释放'
  }
  return map[type] || type || ''
}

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
  } catch (e) {
    stats.value = { publicPoolTotal: 128, todayNewInPool: 5, upcomingReturn: 12, todayClaimed: 3, publicPoolChange: 3, todayNewChange: -2, upcomingReturnChange: 5, todayClaimedChange: 1 }
  }
}

async function loadManagerDistribution() {
  try {
    var response = await api.get('/pool/monitor/manager-distribution')
    managerDistribution.value = response || []
  } catch (e) {
    managerDistribution.value = mockManagers.filter(function(m) { return m.role === 'manager' })
  }
}

async function loadUpcomingReturns() {
  try {
    var response = await api.get('/pool/monitor/upcoming-returns')
    returningCustomers.value = response || []
  } catch (e) {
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
  } catch (e) {
    flowLogs.value = []
  }
}

function onRefresh() {
  refreshData().then(function() {
    refreshing.value = false
    showToast('刷新成功')
  }).catch(function() {
    refreshing.value = false
  })
}

function onLogFilterSelect(action) {
  logFilter.value = action.value
  showLogFilter.value = false
}

async function urgeFollowUp(item) {
  try {
    await showConfirmDialog({
      title: '督促跟进确认',
      message: '确认向客户经理"' + item.managerName + '"发送强提醒？'
    })
    showSuccessToast('已向"' + item.managerName + '"发送督促跟进通知')
  } catch (e) {
    // cancel
  }
}

function getLogTagType(type) {
  var map = { claim: 'success', release: 'warning', auto_return: 'danger', force_return: 'danger', reassign: 'primary', status_change: 'default', resign_return: 'danger' }
  return map[type] || 'default'
}
</script>

<style scoped>
.mobile-pool-monitor {
  min-height: 100%;
  background: var(--bg-color);
  overflow-y: auto;
  -webkit-overflow-scrolling: touch;
}

.monitor-content {
  padding: 12px 16px 80px;
}

.stats-row {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
  margin-bottom: 12px;
}

.stat-card {
  background: var(--card-bg);
  border-radius: var(--radius-md);
  padding: 14px 12px;
  display: flex;
  align-items: flex-start;
  gap: 10px;
  box-shadow: var(--shadow-sm);
  border-left: 3px solid var(--primary-color);
}

.stat-card.warning {
  border-left-color: #C62828;
  background: #FFF5F5;
}

.stat-icon {
  width: 40px;
  height: 40px;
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
  font-size: 22px;
  font-weight: 700;
  color: var(--text-primary);
  line-height: 1.2;
}

.stat-value.danger {
  color: #C62828;
}

.stat-label {
  font-size: var(--font-xs);
  color: var(--text-hint);
  margin-top: 2px;
}

.stat-change {
  font-size: var(--font-xs);
  margin-top: 2px;
  font-weight: 500;
}

.stat-change.up {
  color: var(--success-color);
}

.stat-change.down {
  color: var(--danger-color);
}

.stat-change.up.danger {
  color: #C62828;
}

.info-card {
  background: var(--card-bg);
  border-radius: var(--radius-md);
  margin-bottom: 12px;
  box-shadow: var(--shadow-sm);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 16px;
  border-bottom: 1px solid var(--divider-color);
}

.section-header h3 {
  margin: 0;
  font-size: var(--font-md);
  color: var(--text-primary);
}

.manager-list {
  padding: 8px 16px;
}

.manager-item {
  display: flex;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid var(--divider-color);
}

.manager-item:last-child {
  border-bottom: none;
}

.manager-avatar {
  width: 36px;
  height: 36px;
  background: var(--primary-bg);
  border-radius: var(--radius-sm);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 10px;
  flex-shrink: 0;
}

.manager-info {
  flex: 1;
  min-width: 0;
}

.manager-name {
  display: block;
  font-size: var(--font-md);
  font-weight: 600;
  color: var(--text-primary);
}

.manager-stats {
  display: flex;
  gap: 10px;
  margin-top: 2px;
}

.mgr-stat {
  font-size: var(--font-xs);
  color: var(--text-secondary);
}

.mgr-stat strong {
  color: var(--primary-color);
}

.avg-bar {
  display: flex;
  gap: 12px;
  padding: 10px 16px;
  flex-wrap: wrap;
  border-top: 1px solid var(--divider-color);
  background: var(--bg-color);
}

.avg-item {
  font-size: var(--font-xs);
  color: var(--text-secondary);
}

.avg-item strong {
  color: var(--primary-color);
}

.returning-list {
  padding: 8px 16px;
}

.returning-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 0;
  border-bottom: 1px solid var(--divider-color);
}

.returning-item:last-child {
  border-bottom: none;
}

.returning-info {
  flex: 1;
  min-width: 0;
  margin-right: 10px;
}

.returning-name {
  display: block;
  font-size: var(--font-sm);
  font-weight: 600;
  color: var(--text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.returning-meta {
  display: flex;
  gap: 8px;
  font-size: var(--font-xs);
  color: var(--text-hint);
  margin-top: 2px;
}

.log-list {
  padding: 8px 16px;
}

.log-item {
  padding: 10px 0;
  border-bottom: 1px solid var(--divider-color);
}

.log-item:last-child {
  border-bottom: none;
}

.log-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.log-time {
  font-size: var(--font-xs);
  color: var(--text-hint);
}

.log-body {
  margin-bottom: 4px;
}

.log-customer {
  font-size: var(--font-sm);
  font-weight: 600;
  color: var(--text-primary);
  margin-right: 6px;
}

.log-detail {
  font-size: var(--font-xs);
  color: var(--text-secondary);
}

.log-flow {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: var(--font-xs);
  color: var(--text-hint);
}
</style>
