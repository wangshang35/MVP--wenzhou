<template>
  <div class="page-container">
    <main class="main-content">
      <header class="page-header">
        <div class="header-left">
          <h1>管理干预</h1>
          <p class="header-desc">团队长可手动改派、强制回收、批量分配公共池客户</p>
        </div>
      </header>

      <div class="intervention-container">
        <!-- 待处理提醒 -->
        <div class="pending-alerts" v-if="pendingAlerts.length > 0">
          <el-alert
            v-for="alert in pendingAlerts"
            :key="alert.id"
            :title="alert.title"
            :type="alert.type"
            :closable="true"
            show-icon
            class="pending-alert"
          >
            {{ alert.content }}
            <el-button :type="alert.type" size="small" plain @click="handleAlertAction(alert)" style="margin-left: 8px;">
              {{ alert.actionText }}
            </el-button>
          </el-alert>
        </div>

        <!-- 操作模式切换 -->
        <div class="mode-tabs">
          <div
            v-for="mode in modeList"
            :key="mode.key"
            class="mode-tab"
            :class="{ active: currentMode === mode.key }"
            @click="switchMode(mode.key)"
          >
            {{ mode.label }}
          </div>
        </div>

        <!-- 手动改派 -->
        <el-card class="section-card" shadow="never" v-if="currentMode === 'reassign'">
          <template #header>
            <span class="section-title">手动改派</span>
          </template>
          <div class="reassign-form">
            <el-row :gutter="24">
              <el-col :span="12">
                <div class="form-group">
                  <label>选择来源客户经理</label>
                  <el-select v-model="reassignForm.fromManagerId" placeholder="请选择" style="width: 100%;" @change="onFromManagerChange">
                    <el-option
                      v-for="mgr in availableFromManagers"
                      :key="mgr.id"
                      :label="mgr.name + '（' + mgr.clientCount + '个客户）'"
                      :value="mgr.id"
                    />
                  </el-select>
                </div>
                <div class="form-group" v-if="sourceManagerCustomers.length > 0">
                  <label>选择要改派的客户（已选 {{ selectedCustomers.length }} 个）</label>
                  <el-checkbox
                    v-model="selectAllFromManager"
                    @change="onSelectAllChange"
                    style="margin-bottom: 8px; display: block;"
                  >
                    全选当前
                  </el-checkbox>
                  <el-checkbox-group v-model="selectedCustomers" class="customer-checkbox-group">
                    <div v-for="cust in sourceManagerCustomers" :key="cust.id" class="customer-checkbox-item">
                      <el-checkbox :value="cust.id">
                        <span class="cust-name">{{ cust.name }}</span>
                        <StatusTag type="intention" :value="cust.intentionLevel" style="margin-left: 8px;" />
                      </el-checkbox>
                      <span class="cust-last-visit">{{ cust.lastVisit }}</span>
                    </div>
                  </el-checkbox-group>
                </div>
              </el-col>
              <el-col :span="12">
                <div class="form-group">
                  <label>改派至目标经理</label>
                  <el-select v-model="reassignForm.toManagerId" placeholder="请选择" style="width: 100%;">
                    <el-option
                      v-for="mgr in availableToManagers"
                      :key="mgr.id"
                      :label="mgr.name + '（' + mgr.clientCount + '个客户）'"
                      :value="mgr.id"
                    />
                  </el-select>
                </div>
                <div class="form-group">
                  <label>改派原因</label>
                  <el-select v-model="reassignForm.reason" placeholder="请选择原因" style="width: 100%;">
                    <el-option label="客户经理区域调整" value="客户经理区域调整" />
                    <el-option label="工作量均衡分配" value="工作量均衡分配" />
                    <el-option label="客户主动要求更换" value="客户主动要求更换" />
                    <el-option label="专业领域匹配" value="专业领域匹配" />
                    <el-option label="其他管理需要" value="其他管理需要" />
                  </el-select>
                </div>
                <div class="reassign-summary" v-if="selectedCustomers.length > 0 && reassignForm.toManagerId">
                  <div class="summary-item">将 <strong>{{ selectedCustomers.length }}</strong> 个客户</div>
                  <div class="summary-item">
                    从 <strong>{{ getManagerName(reassignForm.fromManagerId) }}</strong>
                    改派至 <strong>{{ getManagerName(reassignForm.toManagerId) }}</strong>
                  </div>
                </div>
                <el-button
                  type="primary"
                  size="large"
                  :disabled="selectedCustomers.length === 0 || !reassignForm.toManagerId"
                  @click="executeReassign"
                  style="margin-top: 16px;"
                >
                  确认改派
                </el-button>
              </el-col>
            </el-row>
          </div>
        </el-card>

        <!-- 强制回收 -->
        <el-card class="section-card" shadow="never" v-if="currentMode === 'forceReturn'">
          <template #header>
            <span class="section-title">强制回收</span>
          </template>
          <div class="force-return-form">
            <div class="form-group">
              <label>选择客户经理</label>
              <el-select v-model="forceReturnForm.fromManagerId" placeholder="请选择" style="width: 320px;" @change="onForceReturnManagerChange">
                <el-option
                  v-for="mgr in allManagers"
                  :key="mgr.id"
                  :label="mgr.name + '（' + mgr.clientCount + '个客户）'"
                  :value="mgr.id"
                />
              </el-select>
            </div>
            <div class="form-group" v-if="forceReturnCustomers.length > 0">
              <label>选择要回收的客户（已选 {{ forceReturnSelected.length }} 个）</label>
              <el-checkbox
                v-model="selectAllForceReturn"
                @change="onForceReturnSelectAll"
                style="margin-bottom: 8px; display: block;"
              >
                全选当前
              </el-checkbox>
              <el-checkbox-group v-model="forceReturnSelected" class="customer-checkbox-group">
                <div v-for="cust in forceReturnCustomers" :key="cust.id" class="customer-checkbox-item">
                  <el-checkbox :value="cust.id">
                    <span class="cust-name">{{ cust.name }}</span>
                    <StatusTag type="intention" :value="cust.intentionLevel" style="margin-left: 8px;" />
                  </el-checkbox>
                  <span class="cust-last-visit" :class="{ danger: cust.lastVisitDays > 30 }">上次拜访：{{ cust.lastVisit }}</span>
                </div>
              </el-checkbox-group>
            </div>
            <div class="form-group">
              <label>回收原因</label>
              <el-input v-model="forceReturnForm.reason" type="textarea" :rows="2" placeholder="请输入回收原因" style="width: 400px;" />
            </div>
            <el-button
              type="danger"
              size="large"
              :disabled="forceReturnSelected.length === 0"
              @click="executeForceReturn"
            >
              确认强制回收
            </el-button>
          </div>
        </el-card>

        <!-- 批量分配 -->
        <el-card class="section-card" shadow="never" v-if="currentMode === 'batchAssign'">
          <template #header>
            <span class="section-title">批量分配</span>
          </template>
          <div class="batch-assign-form">
            <div class="form-group">
              <label>公共池待分配客户数：<strong>{{ batchAssignTotal }}</strong> 个</label>
            </div>
            <div class="form-group">
              <label>分配方式</label>
              <el-radio-group v-model="batchAssignForm.strategy">
                <el-radio value="even">平均分配</el-radio>
                <el-radio value="region">按区域分配</el-radio>
                <el-radio value="industry">按行业分配</el-radio>
              </el-radio-group>
            </div>
            <div class="form-group">
              <label>分配至成员</label>
              <el-checkbox-group v-model="batchAssignForm.memberIds" class="batch-member-group">
                <el-checkbox
                  v-for="mgr in batchAssignManagers"
                  :key="mgr.id"
                  :value="mgr.id"
                >
                  {{ mgr.name }}（当前 {{ mgr.clientCount }} 个客户）
                </el-checkbox>
              </el-checkbox-group>
            </div>
            <div class="batch-preview" v-if="batchAssignForm.memberIds.length > 0">
              <div class="preview-title">预计分配结果：</div>
              <div class="preview-text">
                共 {{ batchAssignTotal }} 个客户，按<strong>{{ getStrategyLabel(batchAssignForm.strategy) }}</strong>方式
                分配给 <strong>{{ batchAssignForm.memberIds.length }}</strong> 名成员
              </div>
            </div>
            <el-button
              type="primary"
              size="large"
              :disabled="batchAssignForm.memberIds.length === 0"
              @click="executeBatchAssign"
            >
              确认批量分配
            </el-button>
          </div>
        </el-card>

        <!-- 强制回收记录 -->
        <el-card class="section-card" shadow="never">
          <template #header>
            <span class="section-title">最近干预记录</span>
          </template>
          <PoolOperationLog :logs="recentInterventionLogs" />
        </el-card>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, computed, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import PoolOperationLog from '../components/PoolOperationLog.vue'
import StatusTag from '../components/StatusTag.vue'
import {
  mockManagers,
  mockPublicPoolCustomers,
  mockPoolOperationLogs
} from '../utils/mockPool.js'

var currentMode = ref('reassign')

var modeList = [
  { key: 'reassign', label: '手动改派' },
  { key: 'forceReturn', label: '强制回收' },
  { key: 'batchAssign', label: '批量分配' }
]

var allManagers = mockManagers.filter(function(m) { return m.role === 'manager' })

var pendingAlerts = ref([
  {
    id: 'alert1',
    title: '离职处理',
    type: 'danger',
    content: '客户经理"赵六"状态已变更为离职（2026-05-06），名下30位客户将自动退回公共池。',
    actionText: '立即执行',
    action: 'resign'
  },
  {
    id: 'alert2',
    title: '分配不均',
    type: 'warning',
    content: '团队内客户分配标准差为15.2，超过预警阈值10.0。',
    actionText: '一键均衡分配',
    action: 'balance'
  }
])

// 手动改派
var reassignForm = reactive({
  fromManagerId: '',
  toManagerId: '',
  reason: ''
})

var sourceManagerCustomers = ref([])
var selectAllFromManager = ref(false)
var selectedCustomers = ref([])

// 强制回收
var forceReturnForm = reactive({
  fromManagerId: '',
  reason: ''
})
var forceReturnCustomers = ref([])
var selectAllForceReturn = ref(false)
var forceReturnSelected = ref([])

// 批量分配
var batchAssignForm = reactive({
  strategy: 'even',
  memberIds: []
})

var batchAssignTotal = ref(mockPublicPoolCustomers.length)
var batchAssignManagers = ref(allManagers.slice())

var recentInterventionLogs = computed(function() {
  return mockPoolOperationLogs.filter(function(l) {
    return l.operationType === 'reassign' || l.operationType === 'force_return' || l.operationType === 'resign_return'
  })
})

var availableFromManagers = computed(function() {
  return allManagers
})

var availableToManagers = computed(function() {
  return allManagers.filter(function(m) { return m.id !== reassignForm.fromManagerId })
})

var managerMap = {}
allManagers.forEach(function(m) { managerMap[m.id] = m.name })

var mockCustomerPool = [
  { id: 'mc1', name: '温州AA商贸有限公司', intentionLevel: 'strong', lastVisit: '2026-05-06', lastVisitDays: 0 },
  { id: 'mc2', name: '温州BB制造有限公司', intentionLevel: 'cultivating', lastVisit: '2026-05-03', lastVisitDays: 3 },
  { id: 'mc3', name: '温州CC科技有限公司', intentionLevel: 'none', lastVisit: '2026-04-20', lastVisitDays: 16 },
  { id: 'mc4', name: '浙江DD物流有限公司', intentionLevel: 'strong', lastVisit: '2026-05-05', lastVisitDays: 1 },
  { id: 'mc5', name: '温州EE餐饮管理有限公司', intentionLevel: 'cultivating', lastVisit: '2026-05-01', lastVisitDays: 5 }
]

function switchMode(mode) {
  currentMode.value = mode
  selectedCustomers.value = []
  forceReturnSelected.value = []
}

function getManagerName(id) {
  return managerMap[id] || ''
}

// 手动改派逻辑
function onFromManagerChange(mgrId) {
  reassignForm.toManagerId = ''
  selectedCustomers.value = []
  selectAllFromManager.value = false
  sourceManagerCustomers.value = mockCustomerPool.slice()
}

function onSelectAllChange(val) {
  if (val) {
    selectedCustomers.value = sourceManagerCustomers.value.map(function(c) { return c.id })
  } else {
    selectedCustomers.value = []
  }
}

function executeReassign() {
  ElMessageBox.confirm(
    '确认将 ' + selectedCustomers.value.length + ' 个客户从 '
    + getManagerName(reassignForm.fromManagerId) + ' 改派至 '
    + getManagerName(reassignForm.toManagerId) + '？',
    '确认改派',
    { confirmButtonText: '确认改派', cancelButtonText: '取消', type: 'warning' }
  ).then(function() {
    ElMessage.success('改派成功！' + selectedCustomers.value.length + ' 个客户已改派至 ' + getManagerName(reassignForm.toManagerId))
    selectedCustomers.value = []
    sourceManagerCustomers.value = []
    reassignForm.fromManagerId = ''
    reassignForm.toManagerId = ''
    reassignForm.reason = ''
  }).catch(function() {})
}

// 强制回收逻辑
function onForceReturnManagerChange(mgrId) {
  forceReturnSelected.value = []
  selectAllForceReturn.value = false
  forceReturnCustomers.value = mockCustomerPool.slice()
}

function onForceReturnSelectAll(val) {
  if (val) {
    forceReturnSelected.value = forceReturnCustomers.value.map(function(c) { return c.id })
  } else {
    forceReturnSelected.value = []
  }
}

function executeForceReturn() {
  ElMessageBox.confirm(
    '确认将 ' + forceReturnSelected.value.length + ' 个客户从 '
    + getManagerName(forceReturnForm.fromManagerId) + ' 强制回收至公共池？回收后原经理在冷却期内不可重新认领。',
    '确认强制回收',
    { confirmButtonText: '确认回收', cancelButtonText: '取消', type: 'danger' }
  ).then(function() {
    ElMessage.success('强制回收成功！' + forceReturnSelected.value.length + ' 个客户已退回公共池，原经理进入7天冷却期')
    forceReturnSelected.value = []
    forceReturnCustomers.value = []
    forceReturnForm.fromManagerId = ''
    forceReturnForm.reason = ''
  }).catch(function() {})
}

// 批量分配逻辑
function getStrategyLabel(strategy) {
  var labels = { even: '平均', region: '区域', industry: '行业' }
  return labels[strategy] || strategy
}

function executeBatchAssign() {
  ElMessageBox.confirm(
    '确认将 ' + batchAssignTotal.value + ' 个公共池客户按'
    + getStrategyLabel(batchAssignForm.strategy) + '方式分配给 '
    + batchAssignForm.memberIds.length + ' 名成员？',
    '确认批量分配',
    { confirmButtonText: '确认分配', cancelButtonText: '取消', type: 'primary' }
  ).then(function() {
    ElMessage.success('批量分配成功！' + batchAssignTotal.value + ' 个客户已分配至 ' + batchAssignForm.memberIds.length + ' 名成员')
    batchAssignTotal.value = 0
    batchAssignForm.memberIds = []
  }).catch(function() {})
}

function handleAlertAction(alert) {
  if (alert.action === 'resign') {
    currentMode.value = 'forceReturn'
    forceReturnForm.fromManagerId = 'm004'
    onForceReturnManagerChange('m004')
  } else if (alert.action === 'balance') {
    currentMode.value = 'batchAssign'
    batchAssignForm.memberIds = allManagers.map(function(m) { return m.id })
  }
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

.intervention-container {
  flex: 1;
  padding: 20px 24px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.pending-alerts {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.mode-tabs {
  display: flex;
  background: white;
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-sm);
  overflow: hidden;
}

.mode-tab {
  flex: 1;
  text-align: center;
  padding: 14px 0;
  font-size: 15px;
  font-weight: 500;
  color: var(--text-secondary);
  cursor: pointer;
  transition: all 0.2s;
  border-bottom: 2px solid transparent;
}

.mode-tab:hover {
  color: var(--primary-color);
  background: var(--primary-bg);
}

.mode-tab.active {
  color: var(--primary-color);
  font-weight: 600;
  border-bottom-color: var(--primary-color);
  background: var(--primary-bg);
}

.section-card {
  border-radius: var(--radius-md);
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  font-size: 14px;
  font-weight: 500;
  color: var(--text-primary);
  margin-bottom: 8px;
}

.customer-checkbox-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
  max-height: 300px;
  overflow-y: auto;
  padding: 8px;
  background: var(--bg-color);
  border-radius: var(--radius-sm);
}

.customer-checkbox-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 12px;
  background: white;
  border-radius: var(--radius-xs);
}

.cust-name {
  font-size: 14px;
  color: var(--text-primary);
}

.cust-last-visit {
  font-size: 12px;
  color: var(--text-hint);
}

.cust-last-visit.danger {
  color: var(--danger-color);
  font-weight: 500;
}

.reassign-summary {
  margin: 16px 0;
  padding: 16px;
  background: var(--primary-bg);
  border-radius: var(--radius-sm);
}

.summary-item {
  font-size: 14px;
  color: var(--text-secondary);
  line-height: 1.8;
}

.summary-item strong {
  color: var(--primary-color);
}

.batch-member-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.batch-preview {
  margin: 16px 0;
  padding: 16px;
  background: var(--primary-bg);
  border-radius: var(--radius-sm);
}

.preview-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 4px;
}

.preview-text {
  font-size: 14px;
  color: var(--text-secondary);
}

.preview-text strong {
  color: var(--primary-color);
}
</style>
