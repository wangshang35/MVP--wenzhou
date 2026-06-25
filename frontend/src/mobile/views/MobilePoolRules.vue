<template>
  <div class="mobile-pool-rules">
    <div class="rules-content">
      <div class="stats-row">
        <div class="stat-card">
          <span class="stat-num">{{ ruleStats.totalRules }}</span>
          <span class="stat-label">总规则</span>
        </div>
        <div class="stat-card active">
          <span class="stat-num">{{ ruleStats.enabledRules }}</span>
          <span class="stat-label">已启用</span>
        </div>
        <div class="stat-card disabled">
          <span class="stat-num">{{ ruleStats.disabledRules }}</span>
          <span class="stat-label">已禁用</span>
        </div>
      </div>

      <div class="action-bar">
        <van-button type="primary" size="small" round icon="plus" @click="openAddDialog">新增规则</van-button>
        <van-button size="small" round icon="play-circle-o" @click="executeRules" :loading="executing">手动执行</van-button>
      </div>

      <div class="rule-list" v-if="ruleList.length > 0">
        <div v-for="(rule, index) in ruleList" :key="rule.id" class="rule-card">
          <div class="rule-header">
            <div class="rule-title-row">
              <span class="priority-badge">{{ index + 1 }}</span>
              <span class="rule-name">{{ rule.ruleName }}</span>
            </div>
            <van-switch
              :model-value="rule.enabled"
              size="20px"
              active-color="var(--primary-color)"
              @update:model-value="toggleRule(rule)"
            />
          </div>
          <div class="rule-tags">
            <van-tag type="primary" size="small" plain>{{ conditionTypeLabel(rule.conditionType) }}</van-tag>
          </div>
          <div class="rule-condition">{{ buildConditionText(rule) }}</div>
          <div class="rule-meta">
            <span v-if="rule.warningDays">预警：{{ rule.warningDays }}天</span>
            <span v-if="rule.protectionDays">保护期：{{ rule.protectionDays }}天</span>
            <span v-if="rule.coolingDays">冷却期：{{ rule.coolingDays }}天</span>
          </div>
          <div class="rule-actions">
            <van-button size="mini" type="primary" plain @click="openEditDialog(rule)">编辑</van-button>
            <van-button size="mini" type="danger" plain @click="deleteRule(rule)">删除</van-button>
            <van-button size="mini" :disabled="index === 0" @click="moveRule(rule, index, -1)">上移</van-button>
            <van-button size="mini" :disabled="index === ruleList.length - 1" @click="moveRule(rule, index, 1)">下移</van-button>
          </div>
        </div>
      </div>

      <van-empty v-else description="暂无规则配置" />
    </div>

    <van-popup
      v-model:show="showRuleDialog"
      position="bottom"
      round
      :style="{ maxHeight: '85vh' }"
    >
      <div class="rule-form-popup">
        <div class="form-header">
          <span class="form-title">{{ isEditing ? '编辑规则' : '新增规则' }}</span>
          <van-icon name="cross" size="20" @click="showRuleDialog = false" />
        </div>
        <div class="form-body">
          <van-field v-model="ruleForm.ruleName" label="规则名称" placeholder="请输入规则名称" required />
          <van-field v-model="ruleForm.ruleCode" label="规则编码" placeholder="唯一标识" :disabled="isEditing" required />
          <van-field
            v-model="ruleForm.conditionType"
            label="条件类型"
            placeholder="选择条件类型"
            readonly
            is-link
            @click="showConditionPicker = true"
            required
          />
          <van-field
            v-if="ruleForm.conditionType !== 'INTENTION_LOST'"
            v-model="ruleForm.conditionValue"
            label="阈值天数"
            type="digit"
            placeholder="输入天数"
          />
          <van-field v-model="ruleForm.warningDays" label="预警天数" type="digit" placeholder="0=不预警" />
          <van-field v-model="ruleForm.protectionDays" label="保护期天数" type="digit" placeholder="认领保护期" />
          <van-field v-model="ruleForm.coolingDays" label="冷却期天数" type="digit" placeholder="强制回收冷却期" />
          <van-field
            v-model="ruleForm.description"
            label="规则描述"
            type="textarea"
            rows="2"
            placeholder="可选，描述规则用途"
          />
        </div>
        <div class="form-footer">
          <van-button block type="primary" round @click="saveRule" :loading="saving">保存</van-button>
        </div>
      </div>
    </van-popup>

    <van-action-sheet
      v-model:show="showConditionPicker"
      :actions="conditionActions"
      @select="onConditionSelect"
      title="选择条件类型"
    />

    <van-dialog
      v-model:show="showExecuteResult"
      title="规则执行结果"
      :show-confirm-button="true"
    >
      <div class="execute-result-body">
        <template v-if="executeResult.returnedCount > 0">
          <van-icon name="warning-o" size="40" color="var(--warning-color)" />
          <p class="result-text">自动退回 {{ executeResult.returnedCount }} 个客户</p>
          <div class="result-list" v-if="executeResult.returnedList && executeResult.returnedList.length > 0">
            <div v-for="item in executeResult.returnedList" :key="item.customerName" class="result-item">
              <span>{{ item.customerName }}</span>
              <span class="result-reason">{{ item.reason }}</span>
            </div>
          </div>
        </template>
        <template v-else>
          <van-icon name="checked" size="40" color="var(--success-color)" />
          <p class="result-text">无需退回的客户</p>
          <p class="result-sub">当前所有客户均符合规则要求</p>
        </template>
        <div v-if="executeResult.warningCount > 0" class="warning-info">
          <van-icon name="warning-o" size="14" color="var(--warning-color)" />
          <span>{{ executeResult.warningCount }} 个客户即将触发退回规则</span>
        </div>
      </div>
    </van-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { showToast, showSuccessToast, showConfirmDialog } from 'vant'
import api from '../../utils/api.js'

var ruleList = ref([])
var ruleStats = ref({ totalRules: 0, enabledRules: 0, disabledRules: 0, publicPoolCount: 0 })
var saving = ref(false)
var executing = ref(false)
var showRuleDialog = ref(false)
var showExecuteResult = ref(false)
var showConditionPicker = ref(false)
var isEditing = ref(false)
var editingRuleId = ref(null)
var executeResult = ref({ returnedCount: 0, warningCount: 0, returnedList: [], warningList: [] })

var conditionActions = [
  { name: '无有效拜访', value: 'NO_VISIT' },
  { name: '无状态更新', value: 'NO_STATUS_UPDATE' },
  { name: '已流失', value: 'INTENTION_LOST' },
  { name: '保护期超期', value: 'PROTECTION_EXPIRED' },
  { name: '复合条件', value: 'COMPOUND' }
]

var defaultRuleForm = {
  ruleName: '',
  ruleCode: '',
  conditionType: 'NO_VISIT',
  conditionValue: 30,
  warningDays: 3,
  protectionDays: 15,
  coolingDays: 7,
  description: ''
}

var ruleForm = reactive(Object.assign({}, defaultRuleForm))

onMounted(function() {
  loadRules()
  loadRuleStats()
})

async function loadRules() {
  try {
    var response = await api.get('/pool/rules')
    ruleList.value = response || []
  } catch (e) {
    ruleList.value = [
      { id: 1, ruleName: '无拜访超30天自动退回', ruleCode: 'RULE_NO_VISIT_30', conditionType: 'NO_VISIT', conditionValue: 30, priority: 1, enabled: true, warningDays: 3, protectionDays: 15, coolingDays: 7, description: '连续30天无有效拜访自动退回' },
      { id: 2, ruleName: '无状态更新超30天退回', ruleCode: 'RULE_NO_STATUS_30', conditionType: 'NO_STATUS_UPDATE', conditionValue: 30, priority: 2, enabled: true, warningDays: 3, protectionDays: 15, coolingDays: 7, description: '连续30天无状态更新自动退回' },
      { id: 3, ruleName: '已流失客户立即退回', ruleCode: 'RULE_LOST_IMMEDIATE', conditionType: 'INTENTION_LOST', conditionValue: 0, priority: 3, enabled: true, warningDays: 0, protectionDays: 15, coolingDays: 7, description: '标记为已流失的客户立即退回' },
      { id: 4, ruleName: '保护期超期释放', ruleCode: 'RULE_PROTECTION_EXPIRED', conditionType: 'PROTECTION_EXPIRED', conditionValue: 90, priority: 4, enabled: true, warningDays: 3, protectionDays: 15, coolingDays: 7, description: '保护期累计超90天自动释放' }
    ]
  }
}

async function loadRuleStats() {
  try {
    var response = await api.get('/pool/rules/statistics')
    ruleStats.value = response || ruleStats.value
  } catch (e) {
    ruleStats.value = { totalRules: 4, enabledRules: 4, disabledRules: 0, publicPoolCount: 8 }
  }
}

function conditionTypeLabel(type) {
  var map = { NO_VISIT: '无拜访', NO_STATUS_UPDATE: '无状态更新', INTENTION_LOST: '已流失', PROTECTION_EXPIRED: '保护期超期', COMPOUND: '复合条件' }
  return map[type] || type
}

function buildConditionText(row) {
  switch (row.conditionType) {
    case 'NO_VISIT': return '无有效拜访 >= ' + row.conditionValue + '天'
    case 'NO_STATUS_UPDATE': return '无状态更新 >= ' + row.conditionValue + '天'
    case 'INTENTION_LOST': return '客户标记为已流失'
    case 'PROTECTION_EXPIRED': return '保护期累计超 ' + (row.conditionValue || 90) + '天'
    case 'COMPOUND': return '复合条件 >= ' + row.conditionValue + '天'
    default: return '-'
  }
}

function onConditionSelect(action) {
  ruleForm.conditionType = action.value
  showConditionPicker.value = false
}

function openAddDialog() {
  isEditing.value = false
  editingRuleId.value = null
  Object.assign(ruleForm, defaultRuleForm, { ruleCode: 'RULE_' + Date.now() })
  showRuleDialog.value = true
}

function openEditDialog(row) {
  isEditing.value = true
  editingRuleId.value = row.id
  Object.assign(ruleForm, {
    ruleName: row.ruleName,
    ruleCode: row.ruleCode,
    conditionType: row.conditionType,
    conditionValue: row.conditionValue,
    warningDays: row.warningDays,
    protectionDays: row.protectionDays,
    coolingDays: row.coolingDays,
    description: row.description || ''
  })
  showRuleDialog.value = true
}

async function saveRule() {
  if (!ruleForm.ruleName) { showToast('请输入规则名称'); return }
  if (!ruleForm.ruleCode) { showToast('请输入规则编码'); return }

  saving.value = true
  try {
    if (isEditing.value) {
      await api.put('/pool/rules/' + editingRuleId.value, ruleForm)
    } else {
      await api.post('/pool/rules', ruleForm)
    }
    showSuccessToast(isEditing.value ? '规则更新成功' : '规则创建成功')
    showRuleDialog.value = false
    await loadRules()
    await loadRuleStats()
  } catch (e) {
    showToast('后端未就绪，使用模拟保存')
    if (isEditing.value) {
      var idx = ruleList.value.findIndex(function(r) { return r.id === editingRuleId.value })
      if (idx !== -1) Object.assign(ruleList.value[idx], ruleForm)
    } else {
      ruleForm.id = Date.now()
      ruleForm.priority = ruleList.value.length + 1
      ruleForm.enabled = true
      ruleList.value.push(Object.assign({}, ruleForm))
    }
    showRuleDialog.value = false
    await loadRuleStats()
  } finally {
    saving.value = false
  }
}

async function deleteRule(row) {
  try {
    await showConfirmDialog({ title: '删除确认', message: '确认删除规则"' + row.ruleName + '"？' })
  } catch (e) { return }

  try {
    await api.delete('/pool/rules/' + row.id)
    showSuccessToast('规则已删除')
    await loadRules()
    await loadRuleStats()
  } catch (e) {
    showToast('后端未就绪，使用模拟删除')
    ruleList.value = ruleList.value.filter(function(r) { return r.id !== row.id })
    await loadRuleStats()
  }
}

async function toggleRule(row) {
  try {
    await api.post('/pool/rules/' + row.id + '/toggle')
    row.enabled = !row.enabled
    await loadRuleStats()
  } catch (e) {
    row.enabled = !row.enabled
    await loadRuleStats()
  }
}

async function moveRule(row, index, direction) {
  var targetIndex = index + direction
  if (targetIndex < 0 || targetIndex >= ruleList.value.length) return

  var list = ruleList.value.slice()
  var temp = list[index]
  list[index] = list[targetIndex]
  list[targetIndex] = temp
  ruleList.value = list

  try {
    var orderList = list.map(function(r, i) { return { id: r.id, priority: i + 1 } })
    await api.put('/pool/rules/reorder', orderList)
  } catch (e) {
    // ignore
  }
}

async function executeRules() {
  executing.value = true
  try {
    var response = await api.post('/pool/rules/execute')
    executeResult.value = response || { returnedCount: 0, warningCount: 0, returnedList: [], warningList: [] }
    showExecuteResult.value = true
    await loadRuleStats()
  } catch (e) {
    showToast('后端未就绪，模拟执行完成')
    executeResult.value = { returnedCount: 0, warningCount: 2, returnedList: [], warningList: [{ customerName: '温州AA商贸有限公司', ruleName: '无拜访超30天自动退回', reason: '即将达到无拜访阈值' }] }
    showExecuteResult.value = true
  } finally {
    executing.value = false
  }
}
</script>

<style scoped>
.mobile-pool-rules {
  min-height: 100%;
  background: var(--bg-color);
}

.rules-content {
  padding: 12px 16px;
}

.stats-row {
  display: flex;
  gap: 10px;
  margin-bottom: 12px;
}

.stat-card {
  flex: 1;
  background: var(--card-bg);
  border-radius: var(--radius-md);
  padding: 14px 12px;
  display: flex;
  flex-direction: column;
  align-items: center;
  box-shadow: var(--shadow-sm);
}

.stat-card .stat-num {
  font-size: 24px;
  font-weight: 700;
  color: var(--text-primary);
}

.stat-card.active .stat-num {
  color: var(--primary-color);
}

.stat-card.disabled .stat-num {
  color: #9CA3AF;
}

.stat-card .stat-label {
  font-size: var(--font-xs);
  color: var(--text-hint);
  margin-top: 4px;
}

.action-bar {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
}

.rule-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.rule-card {
  background: var(--card-bg);
  border-radius: var(--radius-md);
  padding: 14px 16px;
  box-shadow: var(--shadow-sm);
}

.rule-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.rule-title-row {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
  min-width: 0;
}

.priority-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: var(--primary-bg);
  color: var(--primary-color);
  font-weight: 600;
  font-size: var(--font-xs);
  flex-shrink: 0;
}

.rule-name {
  font-size: var(--font-md);
  font-weight: 600;
  color: var(--text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.rule-tags {
  margin-bottom: 6px;
}

.rule-condition {
  font-size: var(--font-sm);
  color: var(--text-secondary);
  margin-bottom: 6px;
}

.rule-meta {
  display: flex;
  gap: 12px;
  font-size: var(--font-xs);
  color: var(--text-hint);
  margin-bottom: 10px;
}

.rule-actions {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
}

.rule-form-popup {
  display: flex;
  flex-direction: column;
  max-height: 85vh;
}

.form-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  border-bottom: 1px solid var(--divider-color);
}

.form-title {
  font-size: var(--font-lg);
  font-weight: 600;
  color: var(--text-primary);
}

.form-body {
  flex: 1;
  overflow-y: auto;
  padding: 0 0 16px;
}

.form-footer {
  padding: 12px 16px;
  border-top: 1px solid var(--divider-color);
}

.execute-result-body {
  padding: 20px;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.result-text {
  font-size: var(--font-md);
  font-weight: 600;
  color: var(--text-primary);
  margin: 12px 0 4px;
}

.result-sub {
  font-size: var(--font-sm);
  color: var(--text-secondary);
  margin: 0;
}

.result-list {
  width: 100%;
  margin-top: 12px;
}

.result-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
  border-bottom: 1px solid var(--divider-color);
  font-size: var(--font-sm);
}

.result-reason {
  color: var(--text-hint);
  font-size: var(--font-xs);
}

.warning-info {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-top: 12px;
  font-size: var(--font-sm);
  color: var(--warning-color);
}
</style>
