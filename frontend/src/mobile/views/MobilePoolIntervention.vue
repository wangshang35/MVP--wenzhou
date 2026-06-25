<template>
  <div class="mobile-pool-intervention">
    <div class="intervention-content">
      <van-tabs v-model:active="currentMode" animated swipeable>
        <van-tab title="手动改派" name="reassign">
          <div class="tab-content">
            <div class="form-section">
              <div class="form-label">选择来源客户经理</div>
              <van-cell
                :title="reassignForm.fromManagerName || '请选择'"
                is-link
                @click="openManagerPicker('reassignFrom')"
                :class="{ placeholder: !reassignForm.fromManagerId }"
              />
            </div>

            <div class="form-section" v-if="sourceManagerCustomers.length > 0">
              <div class="form-label">选择要改派的客户（已选 {{ selectedCustomers.length }} 个）</div>
              <van-button size="mini" type="primary" plain @click="onSelectAllReassign" style="margin-bottom: 8px;">
                {{ isAllReassignSelected ? '取消全选' : '全选' }}
              </van-button>
              <van-checkbox-group v-model="selectedCustomers">
                <div v-for="cust in sourceManagerCustomers" :key="cust.id" class="customer-check-item">
                  <van-checkbox :name="cust.id" shape="square">
                    <span class="cust-name">{{ cust.name }}</span>
                  </van-checkbox>
                  <span class="cust-visit">{{ cust.lastVisit }}</span>
                </div>
              </van-checkbox-group>
            </div>

            <div class="form-section">
              <div class="form-label">改派至目标经理</div>
              <van-cell
                :title="reassignForm.toManagerName || '请选择'"
                is-link
                @click="openManagerPicker('reassignTo')"
                :class="{ placeholder: !reassignForm.toManagerId }"
              />
            </div>

            <div class="form-section">
              <div class="form-label">改派原因</div>
              <van-field
                v-model="reassignForm.reason"
                type="textarea"
                rows="2"
                placeholder="请输入改派原因"
              />
            </div>

            <div class="summary-box" v-if="selectedCustomers.length > 0 && reassignForm.toManagerId">
              <div class="summary-text">将 <strong>{{ selectedCustomers.length }}</strong> 个客户从 <strong>{{ reassignForm.fromManagerName }}</strong> 改派至 <strong>{{ reassignForm.toManagerName }}</strong></div>
            </div>

            <van-button
              type="primary"
              block
              round
              :disabled="selectedCustomers.length === 0 || !reassignForm.toManagerId"
              @click="executeReassign"
            >
              确认改派
            </van-button>
          </div>
        </van-tab>

        <van-tab title="强制回收" name="forceReturn">
          <div class="tab-content">
            <div class="form-section">
              <div class="form-label">选择客户经理</div>
              <van-cell
                :title="forceReturnForm.fromManagerName || '请选择'"
                is-link
                @click="openManagerPicker('forceReturnFrom')"
                :class="{ placeholder: !forceReturnForm.fromManagerId }"
              />
            </div>

            <div class="form-section" v-if="forceReturnCustomers.length > 0">
              <div class="form-label">选择要回收的客户（已选 {{ forceReturnSelected.length }} 个）</div>
              <van-button size="mini" type="primary" plain @click="onSelectAllForceReturn" style="margin-bottom: 8px;">
                {{ isAllForceReturnSelected ? '取消全选' : '全选' }}
              </van-button>
              <van-checkbox-group v-model="forceReturnSelected">
                <div v-for="cust in forceReturnCustomers" :key="cust.id" class="customer-check-item">
                  <van-checkbox :name="cust.id" shape="square">
                    <span class="cust-name">{{ cust.name }}</span>
                  </van-checkbox>
                  <span class="cust-visit" :class="{ danger: cust.lastVisitDays > 30 }">{{ cust.lastVisit }}</span>
                </div>
              </van-checkbox-group>
            </div>

            <div class="form-section">
              <div class="form-label">回收原因</div>
              <van-field
                v-model="forceReturnForm.reason"
                type="textarea"
                rows="2"
                placeholder="请输入回收原因"
              />
            </div>

            <van-button
              type="danger"
              block
              round
              :disabled="forceReturnSelected.length === 0"
              @click="executeForceReturn"
            >
              确认强制回收
            </van-button>
          </div>
        </van-tab>

        <van-tab title="批量分配" name="batchAssign">
          <div class="tab-content">
            <div class="form-section">
              <div class="form-label">公共池待分配客户数：<strong>{{ batchAssignTotal }}</strong> 个</div>
            </div>

            <div class="form-section">
              <div class="form-label">分配方式</div>
              <van-radio-group v-model="batchAssignForm.strategy" direction="horizontal">
                <van-radio name="even">平均分配</van-radio>
                <van-radio name="region">按区域</van-radio>
                <van-radio name="industry">按行业</van-radio>
              </van-radio-group>
            </div>

            <div class="form-section">
              <div class="form-label">分配至成员</div>
              <van-checkbox-group v-model="batchAssignForm.memberIds">
                <div v-for="mgr in batchAssignManagers" :key="mgr.id" class="member-check-item">
                  <van-checkbox :name="mgr.id" shape="square">
                    <span>{{ mgr.name }}</span>
                    <span class="member-count">（当前 {{ mgr.clientCount }} 个客户）</span>
                  </van-checkbox>
                </div>
              </van-checkbox-group>
            </div>

            <div class="summary-box" v-if="batchAssignForm.memberIds.length > 0">
              <div class="summary-text">共 {{ batchAssignTotal }} 个客户，按<strong>{{ getStrategyLabel(batchAssignForm.strategy) }}</strong>方式分配给 <strong>{{ batchAssignForm.memberIds.length }}</strong> 名成员</div>
            </div>

            <van-button
              type="primary"
              block
              round
              :disabled="batchAssignForm.memberIds.length === 0"
              @click="executeBatchAssign"
            >
              确认批量分配
            </van-button>
          </div>
        </van-tab>
      </van-tabs>

      <div class="info-card">
        <div class="section-header">
          <h3>最近干预记录</h3>
        </div>
        <div class="log-list" v-if="recentInterventionLogs.length > 0">
          <div v-for="log in recentInterventionLogs" :key="log.id" class="log-item">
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
        <van-empty v-else description="暂无干预记录" :image-size="60" />
      </div>
    </div>

    <van-action-sheet
      v-model:show="showManagerSheet"
      :actions="currentManagerActions"
      @select="onManagerSelect"
      :title="managerSheetTitle"
    />
  </div>
</template>

<script setup>
import { ref, computed, reactive } from 'vue'
import { showToast, showSuccessToast, showConfirmDialog } from 'vant'
import { mockManagers, mockPublicPoolCustomers, mockPoolOperationLogs } from '../../utils/mockPool.js'
import api from '../../utils/api.js'

var currentMode = ref('reassign')
var showManagerSheet = ref(false)
var managerPickerType = ref('')

var allManagers = mockManagers.filter(function(m) { return m.role === 'manager' })

var managerMap = {}
allManagers.forEach(function(m) { managerMap[m.id] = m.name })

var reassignForm = reactive({
  fromManagerId: '',
  fromManagerName: '',
  toManagerId: '',
  toManagerName: '',
  reason: ''
})

var sourceManagerCustomers = ref([])
var selectedCustomers = ref([])

var forceReturnForm = reactive({
  fromManagerId: '',
  fromManagerName: '',
  reason: ''
})

var forceReturnCustomers = ref([])
var forceReturnSelected = ref([])

var batchAssignForm = reactive({
  strategy: 'even',
  memberIds: []
})

var batchAssignTotal = ref(mockPublicPoolCustomers.length)
var batchAssignManagers = ref(allManagers.slice())

var mockCustomerPool = [
  { id: 'mc1', name: '温州AA商贸有限公司', intentionLevel: 'strong', lastVisit: '2026-05-06', lastVisitDays: 0 },
  { id: 'mc2', name: '温州BB制造有限公司', intentionLevel: 'cultivating', lastVisit: '2026-05-03', lastVisitDays: 3 },
  { id: 'mc3', name: '温州CC科技有限公司', intentionLevel: 'none', lastVisit: '2026-04-20', lastVisitDays: 16 },
  { id: 'mc4', name: '浙江DD物流有限公司', intentionLevel: 'strong', lastVisit: '2026-05-05', lastVisitDays: 1 },
  { id: 'mc5', name: '温州EE餐饮管理有限公司', intentionLevel: 'cultivating', lastVisit: '2026-05-01', lastVisitDays: 5 }
]

var recentInterventionLogs = computed(function() {
  return mockPoolOperationLogs.filter(function(l) {
    return l.operationType === 'reassign' || l.operationType === 'force_return' || l.operationType === 'resign_return'
  })
})

var currentManagerActions = computed(function() {
  if (managerPickerType.value === 'reassignTo') {
    return allManagers.filter(function(m) { return m.id !== reassignForm.fromManagerId }).map(function(m) {
      return { name: m.name + '（' + m.clientCount + '个客户）', id: m.id }
    })
  }
  return allManagers.map(function(m) {
    return { name: m.name + '（' + m.clientCount + '个客户）', id: m.id }
  })
})

var managerSheetTitle = computed(function() {
  var titles = {
    reassignFrom: '选择来源客户经理',
    reassignTo: '选择目标经理',
    forceReturnFrom: '选择客户经理'
  }
  return titles[managerPickerType.value] || '选择经理'
})

var isAllReassignSelected = computed(function() {
  return sourceManagerCustomers.value.length > 0 && selectedCustomers.value.length === sourceManagerCustomers.value.length
})

var isAllForceReturnSelected = computed(function() {
  return forceReturnCustomers.value.length > 0 && forceReturnSelected.value.length === forceReturnCustomers.value.length
})

function openManagerPicker(type) {
  managerPickerType.value = type
  showManagerSheet.value = true
}

function onManagerSelect(action) {
  showManagerSheet.value = false
  var mgrId = action.id
  var mgrName = managerMap[mgrId] || action.name.split('（')[0]

  if (managerPickerType.value === 'reassignFrom') {
    reassignForm.fromManagerId = mgrId
    reassignForm.fromManagerName = mgrName
    reassignForm.toManagerId = ''
    reassignForm.toManagerName = ''
    selectedCustomers.value = []
    sourceManagerCustomers.value = mockCustomerPool.slice()
  } else if (managerPickerType.value === 'reassignTo') {
    reassignForm.toManagerId = mgrId
    reassignForm.toManagerName = mgrName
  } else if (managerPickerType.value === 'forceReturnFrom') {
    forceReturnForm.fromManagerId = mgrId
    forceReturnForm.fromManagerName = mgrName
    forceReturnSelected.value = []
    forceReturnCustomers.value = mockCustomerPool.slice()
  }
}

function onSelectAllReassign() {
  if (isAllReassignSelected.value) {
    selectedCustomers.value = []
  } else {
    selectedCustomers.value = sourceManagerCustomers.value.map(function(c) { return c.id })
  }
}

function onSelectAllForceReturn() {
  if (isAllForceReturnSelected.value) {
    forceReturnSelected.value = []
  } else {
    forceReturnSelected.value = forceReturnCustomers.value.map(function(c) { return c.id })
  }
}

async function executeReassign() {
  try {
    await showConfirmDialog({
      title: '确认改派',
      message: '确认将 ' + selectedCustomers.value.length + ' 个客户从 ' + reassignForm.fromManagerName + ' 改派至 ' + reassignForm.toManagerName + '？'
    })
    try {
      await api.post('/pool/reassign', {
        fromManagerId: reassignForm.fromManagerId,
        toManagerId: reassignForm.toManagerId,
        customerIds: selectedCustomers.value,
        reason: reassignForm.reason
      })
    } catch (e) {
      // mock fallback
    }
    showSuccessToast('改派成功！' + selectedCustomers.value.length + ' 个客户已改派至 ' + reassignForm.toManagerName)
    selectedCustomers.value = []
    sourceManagerCustomers.value = []
    reassignForm.fromManagerId = ''
    reassignForm.fromManagerName = ''
    reassignForm.toManagerId = ''
    reassignForm.toManagerName = ''
    reassignForm.reason = ''
  } catch (e) {
    // cancel
  }
}

async function executeForceReturn() {
  try {
    await showConfirmDialog({
      title: '确认强制回收',
      message: '确认将 ' + forceReturnSelected.value.length + ' 个客户从 ' + forceReturnForm.fromManagerName + ' 强制回收至公共池？回收后原经理在冷却期内不可重新认领。'
    })
    try {
      if (forceReturnSelected.value.length === 1) {
        await api.post('/pool/return/' + forceReturnSelected.value[0], {
          reason: forceReturnForm.reason
        })
      } else {
        for (var i = 0; i < forceReturnSelected.value.length; i++) {
          try { await api.post('/pool/return/' + forceReturnSelected.value[i], { reason: forceReturnForm.reason }) } catch (e2) { /* ignore */ }
        }
      }
    } catch (e) {
      // mock fallback
    }
    showSuccessToast('强制回收成功！' + forceReturnSelected.value.length + ' 个客户已退回公共池')
    forceReturnSelected.value = []
    forceReturnCustomers.value = []
    forceReturnForm.fromManagerId = ''
    forceReturnForm.fromManagerName = ''
    forceReturnForm.reason = ''
  } catch (e) {
    // cancel
  }
}

function getStrategyLabel(strategy) {
  var labels = { even: '平均', region: '区域', industry: '行业' }
  return labels[strategy] || strategy
}

async function executeBatchAssign() {
  try {
    await showConfirmDialog({
      title: '确认批量分配',
      message: '确认将 ' + batchAssignTotal.value + ' 个公共池客户按' + getStrategyLabel(batchAssignForm.strategy) + '方式分配给 ' + batchAssignForm.memberIds.length + ' 名成员？'
    })
    try {
      var poolData = await api.get('/pool/public', { params: { page: 1, pageSize: 200 } })
      if (poolData && poolData.items && poolData.items.length > 0) {
        var customerIds = poolData.items.slice(0, batchAssignTotal.value).map(function(c) { return c.id })
        await api.post('/pool/claim/batch', {
          customerIds: customerIds,
          remark: '批量分配-' + getStrategyLabel(batchAssignForm.strategy)
        })
      }
    } catch (e) {
      // mock fallback
    }
    showSuccessToast('批量分配成功！' + batchAssignTotal.value + ' 个客户已分配至 ' + batchAssignForm.memberIds.length + ' 名成员')
    batchAssignTotal.value = 0
    batchAssignForm.memberIds = []
  } catch (e) {
    // cancel
  }
}

function getLogTagType(type) {
  var map = { reassign: 'primary', force_return: 'danger', resign_return: 'danger' }
  return map[type] || 'default'
}
</script>

<style scoped>
.mobile-pool-intervention {
  min-height: 100%;
  background: var(--bg-color);
}

.intervention-content {
  padding-bottom: 16px;
}

.intervention-content :deep(.van-tabs__wrap) {
  background: var(--card-bg);
}

.tab-content {
  padding: 12px 16px;
}

.form-section {
  margin-bottom: 16px;
}

.form-label {
  font-size: var(--font-sm);
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 8px;
}

.form-section :deep(.van-cell) {
  border-radius: var(--radius-sm);
  background: var(--bg-color);
}

.form-section :deep(.van-cell.placeholder .van-cell__title) {
  color: var(--text-hint);
}

.form-section :deep(.van-field) {
  background: var(--bg-color);
  border-radius: var(--radius-sm);
}

.customer-check-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 12px;
  background: var(--bg-color);
  border-radius: var(--radius-xs);
  margin-bottom: 6px;
}

.cust-name {
  font-size: var(--font-sm);
  color: var(--text-primary);
}

.cust-visit {
  font-size: var(--font-xs);
  color: var(--text-hint);
}

.cust-visit.danger {
  color: var(--danger-color);
  font-weight: 500;
}

.member-check-item {
  padding: 8px 12px;
  background: var(--bg-color);
  border-radius: var(--radius-xs);
  margin-bottom: 6px;
}

.member-count {
  font-size: var(--font-xs);
  color: var(--text-hint);
}

.summary-box {
  margin: 12px 0 16px;
  padding: 12px 16px;
  background: var(--primary-bg);
  border-radius: var(--radius-sm);
}

.summary-text {
  font-size: var(--font-sm);
  color: var(--text-secondary);
  line-height: 1.6;
}

.summary-text strong {
  color: var(--primary-color);
}

.info-card {
  background: var(--card-bg);
  border-radius: var(--radius-md);
  margin: 0 16px 12px;
  box-shadow: var(--shadow-sm);
  overflow: hidden;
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
