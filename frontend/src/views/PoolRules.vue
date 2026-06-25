<template>
  <div class="page-container">
    <main class="main-content">
      <header class="page-header">
        <div class="header-left">
          <h1>退回规则配置</h1>
          <p class="header-desc">配置客户自动退回公共池的触发条件、优先级排序与保护期规则</p>
        </div>
        <div class="header-actions">
          <el-button type="primary" @click="openAddDialog">
            <el-icon><Plus /></el-icon>新增规则
          </el-button>
          <el-button @click="executeRules" :loading="executing">
            <el-icon><VideoPlay /></el-icon>手动执行
          </el-button>
        </div>
      </header>

      <div class="rules-container">
        <div class="rule-stats-bar">
          <div class="stat-item">
            <span class="stat-num">{{ ruleStats.totalRules || 0 }}</span>
            <span class="stat-label">总规则数</span>
          </div>
          <div class="stat-item active">
            <span class="stat-num">{{ ruleStats.enabledRules || 0 }}</span>
            <span class="stat-label">已启用</span>
          </div>
          <div class="stat-item disabled">
            <span class="stat-num">{{ ruleStats.disabledRules || 0 }}</span>
            <span class="stat-label">已禁用</span>
          </div>
          <div class="stat-item">
            <span class="stat-num">{{ ruleStats.publicPoolCount || 0 }}</span>
            <span class="stat-label">公共池客户</span>
          </div>
        </div>

        <el-card class="section-card" shadow="never">
          <template #header>
            <div class="section-header-row">
              <span class="section-title">规则列表</span>
              <span class="section-hint">拖拽行可调整优先级顺序，规则按优先级从高到低执行</span>
            </div>
          </template>
          <el-table :data="ruleList" stripe row-key="id" style="width: 100%;">
            <el-table-column label="优先级" width="80" align="center">
              <template #default="{ $index }">
                <span class="priority-badge">{{ $index + 1 }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="ruleName" label="规则名称" min-width="160">
              <template #default="{ row }">
                <span class="rule-name">{{ row.ruleName }}</span>
                <el-tag v-if="row.conditionType" size="small" type="info" style="margin-left: 8px;">{{ conditionTypeLabel(row.conditionType) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="触发条件" min-width="200">
              <template #default="{ row }">
                <span class="condition-text">{{ buildConditionText(row) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="预警" width="100" align="center">
              <template #default="{ row }">
                <span v-if="row.warningDays">{{ row.warningDays }}天</span>
                <span v-else class="text-muted">-</span>
              </template>
            </el-table-column>
            <el-table-column label="保护期" width="100" align="center">
              <template #default="{ row }">
                <span v-if="row.protectionDays">{{ row.protectionDays }}天</span>
                <span v-else class="text-muted">-</span>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="130" align="center">
              <template #default="{ row }">
                <el-switch
                  :model-value="row.enabled"
                  size="small"
                  active-text="启用"
                  inactive-text="禁用"
                  inline-prompt
                  @change="toggleRule(row)"
                />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="220" align="center">
              <template #default="{ row, $index }">
                <div class="action-btns">
                  <el-tooltip content="上移" placement="top" :show-after="300">
                    <el-button size="small" :disabled="$index === 0" @click="moveRule(row, $index, -1)" class="icon-btn">
                      <el-icon><ArrowUp /></el-icon>
                    </el-button>
                  </el-tooltip>
                  <el-tooltip content="下移" placement="top" :show-after="300">
                    <el-button size="small" :disabled="$index === ruleList.length - 1" @click="moveRule(row, $index, 1)" class="icon-btn">
                      <el-icon><ArrowDown /></el-icon>
                    </el-button>
                  </el-tooltip>
                  <el-button type="primary" size="small" @click="openEditDialog(row)">编辑</el-button>
                  <el-button type="danger" size="small" @click="deleteRule(row)">删除</el-button>
                </div>
              </template>
            </el-table-column>
          </el-table>
        </el-card>

        <el-card class="section-card" shadow="never">
          <template #header>
            <span class="section-title">退回预警通知模板</span>
          </template>
          <div class="template-preview">
            <el-alert type="info" :closable="false" show-icon>
              <template #title>
                <div class="template-text">
                  尊敬的<strong>{经理姓名}</strong>，您名下客户"<strong>{客户名称}</strong>"已连续<strong>{天数}</strong>天无有效拜访记录，将于<strong>{N}</strong>天后自动退回公共客户池。请及时跟进以避免退回。
                </div>
              </template>
              <template #default>
                <p style="margin-top: 8px; font-size: 12px; color: var(--text-hint);">
                  { } 内为系统自动替换的动态变量
                </p>
              </template>
            </el-alert>
          </div>
        </el-card>
      </div>

      <el-dialog v-model="showRuleDialog" :title="isEditing ? '编辑规则' : '新增规则'" width="680px" destroy-on-close>
        <el-form :model="ruleForm" label-width="180px" label-position="left">
          <el-form-item label="规则名称" required>
            <el-input v-model="ruleForm.ruleName" placeholder="请输入规则名称" />
          </el-form-item>
          <el-form-item label="规则编码" required>
            <el-input v-model="ruleForm.ruleCode" placeholder="唯一标识，如 RULE_NO_VISIT_30" :disabled="isEditing" />
          </el-form-item>
          <el-form-item label="条件类型" required>
            <el-select v-model="ruleForm.conditionType" placeholder="选择条件类型" style="width: 100%;">
              <el-option label="无有效拜访" value="NO_VISIT" />
              <el-option label="无状态更新" value="NO_STATUS_UPDATE" />
              <el-option label="已流失" value="INTENTION_LOST" />
              <el-option label="保护期超期" value="PROTECTION_EXPIRED" />
              <el-option label="复合条件" value="COMPOUND" />
            </el-select>
          </el-form-item>
          <el-form-item v-if="ruleForm.conditionType !== 'INTENTION_LOST'" label="阈值天数" required>
            <el-input-number v-model="ruleForm.conditionValue" :min="1" :max="365" size="small" />
            <span class="unit-text">天</span>
          </el-form-item>
          <el-form-item v-if="ruleForm.conditionType === 'COMPOUND'" label="逻辑关系">
            <el-radio-group v-model="ruleForm.logicOperator">
              <el-radio value="AND">且（AND）</el-radio>
              <el-radio value="OR">或（OR）</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-divider content-position="left">预警设置</el-divider>
          <el-form-item label="提前预警天数">
            <el-input-number v-model="ruleForm.warningDays" :min="0" :max="30" size="small" />
            <span class="unit-text">天（0=不预警）</span>
          </el-form-item>
          <el-form-item label="预警通知方式">
            <el-checkbox v-model="ruleForm.warningInApp">站内消息</el-checkbox>
            <el-checkbox v-model="ruleForm.warningSms">短信通知</el-checkbox>
          </el-form-item>
          <el-form-item label="预警期内有效拜访">
            <el-switch v-model="ruleForm.warningRemedial" active-text="中止退回" inactive-text="继续退回" size="small" />
          </el-form-item>
          <el-divider content-position="left">特殊状态</el-divider>
          <el-form-item label="">
            <el-checkbox v-model="ruleForm.exemptStrongIntention">"意向强烈"豁免自动退回</el-checkbox>
          </el-form-item>
          <el-form-item label="">
            <el-checkbox v-model="ruleForm.accelerateForNoneIntention">"暂无意向"加速退回</el-checkbox>
            <template v-if="ruleForm.accelerateForNoneIntention">
              <span class="sub-label">加速阈值：</span>
              <el-input-number v-model="ruleForm.accelerateDays" :min="1" :max="365" size="small" />
              <span class="unit-text">天</span>
            </template>
          </el-form-item>
          <el-form-item label="">
            <el-checkbox v-model="ruleForm.immediateForLost">"已流失"立即退回</el-checkbox>
          </el-form-item>
          <el-divider content-position="left">保护期设置</el-divider>
          <el-form-item label="认领保护期天数">
            <el-input-number v-model="ruleForm.protectionDays" :min="1" :max="90" size="small" />
            <span class="unit-text">天</span>
          </el-form-item>
          <el-form-item label="跟进顺延天数">
            <el-input-number v-model="ruleForm.protectionExtensionDays" :min="1" :max="90" size="small" />
            <span class="unit-text">天</span>
          </el-form-item>
          <el-form-item label="意向强烈顺延天数">
            <el-input-number v-model="ruleForm.strongIntentionExtensionDays" :min="1" :max="90" size="small" />
            <span class="unit-text">天</span>
          </el-form-item>
          <el-form-item label="保护期累计上限">
            <el-input-number v-model="ruleForm.protectionMaxDays" :min="15" :max="365" size="small" />
            <span class="unit-text">天</span>
          </el-form-item>
          <el-form-item label="强制回收冷却期">
            <el-input-number v-model="ruleForm.coolingDays" :min="1" :max="30" size="small" />
            <span class="unit-text">天</span>
          </el-form-item>
          <el-form-item label="规则描述">
            <el-input v-model="ruleForm.description" type="textarea" :rows="2" placeholder="可选，描述规则用途" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="showRuleDialog = false">取消</el-button>
          <el-button type="primary" @click="saveRule" :loading="saving">保存</el-button>
        </template>
      </el-dialog>

      <el-dialog v-model="showExecuteResult" title="规则执行结果" width="600px">
        <el-result v-if="executeResult.returnedCount > 0" icon="warning" :title="'自动退回 ' + executeResult.returnedCount + ' 个客户'" sub-title="以下客户已被自动退回公共池">
          <template #extra>
            <el-table :data="executeResult.returnedList || []" size="small" max-height="200">
              <el-table-column prop="customerName" label="客户" />
              <el-table-column prop="ruleName" label="触发规则" />
              <el-table-column prop="reason" label="原因" />
            </el-table>
          </template>
        </el-result>
        <el-result v-else icon="success" title="无需退回的客户" sub-title="当前所有客户均符合规则要求" />
        <div v-if="executeResult.warningCount > 0" style="margin-top: 16px;">
          <el-alert type="warning" :closable="false">
            <template #title>{{ executeResult.warningCount }} 个客户即将触发退回规则</template>
          </el-alert>
        </div>
      </el-dialog>
    </main>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, VideoPlay, ArrowUp, ArrowDown } from '@element-plus/icons-vue'
import api from '../utils/api.js'
import { mockPoolRules } from '../utils/mockPool.js'

var ruleList = ref([])
var ruleStats = ref({ totalRules: 0, enabledRules: 0, disabledRules: 0, publicPoolCount: 0 })
var saving = ref(false)
var executing = ref(false)
var showRuleDialog = ref(false)
var showExecuteResult = ref(false)
var isEditing = ref(false)
var editingRuleId = ref(null)
var executeResult = ref({ returnedCount: 0, warningCount: 0, returnedList: [], warningList: [] })

var defaultRuleForm = {
  ruleName: '',
  ruleCode: '',
  conditionType: 'NO_VISIT',
  conditionOperator: 'GTE',
  conditionValue: 30,
  logicOperator: 'AND',
  warningDays: 3,
  warningInApp: true,
  warningSms: true,
  warningRemedial: true,
  exemptStrongIntention: false,
  accelerateForNoneIntention: false,
  accelerateDays: 15,
  immediateForLost: false,
  protectionDays: 15,
  protectionExtensionDays: 15,
  strongIntentionExtensionDays: 30,
  protectionMaxDays: 90,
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
  } catch (error) {
    console.log('Backend unavailable, using mock rules')
    ruleList.value = [
      { id: 1, ruleName: '无拜访超30天自动退回', ruleCode: 'RULE_NO_VISIT_30', conditionType: 'NO_VISIT', conditionOperator: 'GTE', conditionValue: 30, logicOperator: 'AND', priority: 1, enabled: true, warningDays: 3, warningInApp: true, warningSms: true, warningRemedial: true, exemptStrongIntention: true, accelerateForNoneIntention: true, accelerateDays: 15, immediateForLost: false, protectionDays: 15, protectionExtensionDays: 15, strongIntentionExtensionDays: 30, protectionMaxDays: 90, coolingDays: 7, description: '连续30天无有效拜访自动退回' },
      { id: 2, ruleName: '无状态更新超30天退回', ruleCode: 'RULE_NO_STATUS_30', conditionType: 'NO_STATUS_UPDATE', conditionOperator: 'GTE', conditionValue: 30, logicOperator: 'AND', priority: 2, enabled: true, warningDays: 3, warningInApp: true, warningSms: false, warningRemedial: true, exemptStrongIntention: true, accelerateForNoneIntention: false, accelerateDays: null, immediateForLost: false, protectionDays: 15, protectionExtensionDays: 15, strongIntentionExtensionDays: 30, protectionMaxDays: 90, coolingDays: 7, description: '连续30天无状态更新自动退回' },
      { id: 3, ruleName: '已流失客户立即退回', ruleCode: 'RULE_LOST_IMMEDIATE', conditionType: 'INTENTION_LOST', conditionOperator: 'EQ', conditionValue: 0, logicOperator: null, priority: 3, enabled: true, warningDays: 0, warningInApp: false, warningSms: false, warningRemedial: false, exemptStrongIntention: false, accelerateForNoneIntention: false, accelerateDays: null, immediateForLost: true, protectionDays: 15, protectionExtensionDays: 15, strongIntentionExtensionDays: 30, protectionMaxDays: 90, coolingDays: 7, description: '标记为已流失的客户立即退回' },
      { id: 4, ruleName: '保护期超期释放', ruleCode: 'RULE_PROTECTION_EXPIRED', conditionType: 'PROTECTION_EXPIRED', conditionOperator: 'GTE', conditionValue: 90, logicOperator: null, priority: 4, enabled: true, warningDays: 3, warningInApp: true, warningSms: false, warningRemedial: true, exemptStrongIntention: false, accelerateForNoneIntention: false, accelerateDays: null, immediateForLost: false, protectionDays: 15, protectionExtensionDays: 15, strongIntentionExtensionDays: 30, protectionMaxDays: 90, coolingDays: 7, description: '保护期累计超90天自动释放' }
    ]
  }
}

async function loadRuleStats() {
  try {
    var response = await api.get('/pool/rules/statistics')
    ruleStats.value = response || ruleStats.value
  } catch (error) {
    ruleStats.value = { totalRules: 4, enabledRules: 4, disabledRules: 0, publicPoolCount: 8 }
  }
}

function conditionTypeLabel(type) {
  var map = { NO_VISIT: '无拜访', NO_STATUS_UPDATE: '无状态更新', INTENTION_LOST: '已流失', PROTECTION_EXPIRED: '保护期超期', COMPOUND: '复合条件' }
  return map[type] || type
}

function buildConditionText(row) {
  switch (row.conditionType) {
    case 'NO_VISIT': return '无有效拜访 ≥ ' + row.conditionValue + '天'
    case 'NO_STATUS_UPDATE': return '无状态更新 ≥ ' + row.conditionValue + '天'
    case 'INTENTION_LOST': return '客户标记为已流失'
    case 'PROTECTION_EXPIRED': return '保护期累计超 ' + (row.protectionMaxDays || row.conditionValue) + '天'
    case 'COMPOUND': return '复合条件(' + (row.logicOperator || 'AND') + ') ≥ ' + row.conditionValue + '天'
    default: return '-'
  }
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
  Object.assign(ruleForm, row)
  showRuleDialog.value = true
}

async function saveRule() {
  if (!ruleForm.ruleName) { ElMessage.warning('请输入规则名称'); return }
  if (!ruleForm.ruleCode) { ElMessage.warning('请输入规则编码'); return }

  saving.value = true
  try {
    if (isEditing.value) {
      await api.put('/pool/rules/' + editingRuleId.value, ruleForm)
    } else {
      await api.post('/pool/rules', ruleForm)
    }
    ElMessage.success(isEditing.value ? '规则更新成功' : '规则创建成功')
    showRuleDialog.value = false
    await loadRules()
    await loadRuleStats()
  } catch (error) {
    ElMessage.warning('后端未就绪，使用模拟保存')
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
    await ElMessageBox.confirm('确认删除规则"' + row.ruleName + '"？', '删除确认', { type: 'warning' })
  } catch { return }

  try {
    await api.delete('/pool/rules/' + row.id)
    ElMessage.success('规则已删除')
    await loadRules()
    await loadRuleStats()
  } catch (error) {
    ElMessage.warning('后端未就绪，使用模拟删除')
    ruleList.value = ruleList.value.filter(function(r) { return r.id !== row.id })
    await loadRuleStats()
  }
}

async function toggleRule(row) {
  try {
    await api.post('/pool/rules/' + row.id + '/toggle')
    row.enabled = !row.enabled
    await loadRuleStats()
  } catch (error) {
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
  } catch (error) {
    console.log('Reorder saved locally only')
  }
}

async function executeRules() {
  executing.value = true
  try {
    var response = await api.post('/pool/rules/execute')
    executeResult.value = response || { returnedCount: 0, warningCount: 0, returnedList: [], warningList: [] }
    showExecuteResult.value = true
    await loadRuleStats()
  } catch (error) {
    ElMessage.warning('后端未就绪，模拟执行完成')
    executeResult.value = { returnedCount: 0, warningCount: 2, returnedList: [], warningList: [{ customerName: '温州AA商贸有限公司', ruleName: '无拜访超30天自动退回', reason: '即将达到无拜访阈值' }] }
    showExecuteResult.value = true
  } finally {
    executing.value = false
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

.header-actions {
  display: flex;
  gap: 8px;
}

.rules-container {
  flex: 1;
  padding: 20px 24px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.rule-stats-bar {
  display: flex;
  gap: 16px;
}

.stat-item {
  background: white;
  border-radius: var(--radius-md);
  padding: 16px 24px;
  display: flex;
  flex-direction: column;
  align-items: center;
  box-shadow: var(--shadow-sm);
  flex: 1;
}

.stat-item .stat-num {
  font-size: 28px;
  font-weight: 700;
  color: var(--text-primary);
}

.stat-item.active .stat-num { color: #4A7CF7; }
.stat-item.disabled .stat-num { color: #9CA3AF; }

.stat-item .stat-label {
  font-size: 13px;
  color: var(--text-hint);
  margin-top: 4px;
}

.section-card {
  border-radius: var(--radius-md);
}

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

.section-hint {
  font-size: 12px;
  color: var(--text-hint);
}

.priority-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: #EBF0FF;
  color: #4A7CF7;
  font-weight: 600;
  font-size: 13px;
}

.rule-name {
  font-weight: 500;
  color: var(--text-primary);
}

.condition-text {
  font-size: 13px;
  color: var(--text-secondary);
}

.text-muted {
  color: #ccc;
}

.unit-text {
  margin-left: 8px;
  font-size: 13px;
  color: var(--text-hint);
}

.sub-label {
  margin: 0 8px;
  font-size: 13px;
  color: var(--text-secondary);
}

.el-input-number {
  width: 140px;
}

.el-input-number :deep(.el-input__wrapper) {
  padding-left: 6px;
  padding-right: 6px;
}

.el-input-number :deep(.el-input__inner) {
  text-align: center;
}

.el-switch {
  --el-switch-on-color: var(--primary-color, #4A7CF7);
}

.el-switch :deep(.el-switch__label) {
  font-size: 12px;
}

.el-switch :deep(.el-switch__label.is-active) {
  color: #fff;
}

.el-switch :deep(.el-switch__core) {
  min-width: 48px;
  height: 22px;
  border-radius: 11px;
}

.el-switch :deep(.el-switch__core .el-switch__action) {
  width: 16px;
  height: 16px;
}

.el-switch :deep(.el-switch__label--left) {
  margin-right: -26px;
  z-index: 1;
}

.el-switch :deep(.el-switch__label--right) {
  margin-left: -26px;
  z-index: 1;
}

.action-btns {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  white-space: nowrap;
  flex-wrap: nowrap;
}

.action-btns .icon-btn {
  padding: 5px 8px;
}

.action-btns .el-button {
  margin-left: 0 !important;
}

.template-preview {
  max-width: 680px;
}

.template-text {
  font-size: 14px;
  line-height: 1.8;
  color: var(--text-primary);
}

.template-text strong {
  color: var(--primary-color);
}
</style>
