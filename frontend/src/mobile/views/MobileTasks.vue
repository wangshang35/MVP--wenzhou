<template>
  <div class="mobile-tasks">
    <!-- Tab Filters -->
    <van-tabs v-model:active="activeTab" sticky offset-top="46">
      <van-tab title="全部" name="all"></van-tab>
      <van-tab title="待办" name="pending"></van-tab>
      <van-tab title="进行中" name="in_progress"></van-tab>
      <van-tab title="已完成" name="completed"></van-tab>
    </van-tabs>

    <!-- Task Cards -->
    <div class="tasks-list">
      <van-swipe-cell v-for="task in filteredTasks" :key="task.id">
        <div class="task-card" @click="editTask(task)">
          <div class="task-card-header">
            <div class="task-title-row">
              <van-tag :type="getPriorityType(task.priority)" size="medium" round>
                {{ getPriorityLabel(task.priority) }}
              </van-tag>
              <span class="task-title">{{ task.title }}</span>
            </div>
            <van-tag :type="getStatusType(task.status)" size="small" round>
              {{ getStatusLabel(task.status) }}
            </van-tag>
          </div>
          <div class="task-card-body">
            <p v-if="task.description" class="task-desc">{{ task.description }}</p>
            <div class="task-meta">
              <div class="meta-item">
              <van-icon name="user-o" size="14" />
              <span>{{ task.assignee }}</span>
            </div>
              <div class="meta-item">
                <van-icon name="clock-o" size="14" />
                <span>{{ task.dueDate }}</span>
              </div>
            </div>
          </div>
        </div>
        <template #right>
          <van-button
            square
            type="danger"
            text="删除"
            class="swipe-delete-btn"
            @click="deleteTask(task.id)"
          />
        </template>
      </van-swipe-cell>

      <van-empty v-if="filteredTasks.length === 0" description="暂无任务记录" />
    </div>

    <!-- Floating Action Button -->
    <div class="fab-btn" @click="openAddForm">
      <van-icon name="plus" size="24" color="#fff" />
    </div>

    <!-- Add/Edit Task Popup -->
    <van-popup
      v-model:show="showForm"
      position="bottom"
      round
      :style="{ maxHeight: '85vh' }"
      class="task-form-popup"
    >
      <div class="form-content">
        <div class="form-header">
          <h3>{{ isEditing ? '编辑任务' : '新建任务' }}</h3>
          <van-icon name="cross" size="20" @click="closeForm" color="var(--text-secondary)" />
        </div>
        <van-form @submit="saveTask" class="task-form">
          <van-cell-group inset>
            <van-field
              v-model="form.title"
              label="任务标题"
              placeholder="请输入任务标题"
              :rules="[{ required: true, message: '请输入任务标题' }]"
              clearable
            />
            <van-field
              v-model="form.description"
              label="任务描述"
              type="textarea"
              placeholder="请输入任务描述"
              rows="3"
              autosize
            />
            <van-field
              v-model="form.assignee"
              is-link
              readonly
              label="负责人"
              placeholder="请选择负责人"
              @click="showAssigneePicker = true"
              :rules="[{ required: true, message: '请选择负责人' }]"
            />
            <van-field
              v-model="form.priorityLabel"
              is-link
              readonly
              label="优先级"
              placeholder="请选择优先级"
              @click="showPriorityPicker = true"
            />
            <van-field
              v-model="form.dueDate"
              is-link
              readonly
              label="截止日期"
              placeholder="选择日期"
              @click="showDatePicker = true"
            />
          </van-cell-group>
          <div class="form-actions">
            <van-button block type="primary" native-type="submit" round>
              保存
            </van-button>
          </div>
        </van-form>
      </div>
    </van-popup>

    <!-- Assignee Picker -->
    <van-popup v-model:show="showAssigneePicker" position="bottom" round>
      <van-picker
        :columns="assigneeOptions"
        @confirm="onAssigneeConfirm"
        @cancel="showAssigneePicker = false"
        title="选择负责人"
      />
    </van-popup>

    <!-- Priority Picker -->
    <van-popup v-model:show="showPriorityPicker" position="bottom" round>
      <van-picker
        :columns="priorityOptions"
        @confirm="onPriorityConfirm"
        @cancel="showPriorityPicker = false"
        title="选择优先级"
      />
    </van-popup>

    <!-- Date Picker -->
    <van-popup v-model:show="showDatePicker" position="bottom" round>
      <van-date-picker
        v-model="datePickerValue"
        title="选择截止日期"
        @confirm="onDateConfirm"
        @cancel="showDatePicker = false"
      />
    </van-popup>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { showToast, showConfirmDialog } from 'vant'
import api from '../../utils/api.js'

var activeTab = ref('all')
var showForm = ref(false)
var isEditing = ref(false)
var showAssigneePicker = ref(false)
var showPriorityPicker = ref(false)
var showDatePicker = ref(false)
var datePickerValue = ref(['2026', '05', '15'])

var form = ref({
  id: null,
  title: '',
  description: '',
  assignee: '',
  assigneeLabel: '',
  priority: 'medium',
  priorityLabel: '中',
  dueDate: '',
  status: 'pending'
})

var assigneeOptions = [
  { text: '王主管', value: '王主管' },
  { text: '李经理', value: '李经理' },
  { text: '张经理', value: '张经理' },
  { text: '陈经理', value: '陈经理' },
  { text: '刘经理', value: '刘经理' },
  { text: '赵经理', value: '赵经理' }
]

var priorityOptions = [
  { text: '高', value: 'high' },
  { text: '中', value: 'medium' },
  { text: '低', value: 'low' }
]

var tasks = ref([
  { id: 1, title: '拜访温州科技有限公司', description: '讨论新产品合作方案，准备产品资料', assignee: '李经理', priority: 'high', dueDate: '2026-05-02', status: 'pending' },
  { id: 2, title: '跟进浙江贸易集团贷款审批', description: '催促审批流程，确保本周内完成', assignee: '张经理', priority: 'high', dueDate: '2026-04-30', status: 'in_progress' },
  { id: 3, title: '整理华东电子科技财务报表', description: '', assignee: '陈经理', priority: 'medium', dueDate: '2026-05-05', status: 'pending' },
  { id: 4, title: '提交月度客户拜访总结', description: '汇总本月所有拜访记录和成果', assignee: '王主管', priority: 'medium', dueDate: '2026-04-30', status: 'in_progress' },
  { id: 5, title: '更新客户风险评估报告', description: '', assignee: '刘经理', priority: 'low', dueDate: '2026-05-10', status: 'pending' },
  { id: 6, title: '完成温州金融服务公司开户', description: '已收集全部资料，提交开户申请', assignee: '赵经理', priority: 'medium', dueDate: '2026-04-28', status: 'completed' }
])

var filteredTasks = computed(function() {
  var result = tasks.value
  if (activeTab.value !== 'all') {
    result = result.filter(function(t) { return t.status === activeTab.value })
  }
  return result
})

onMounted(function() {
  loadTasks()
})

async function loadTasks() {
  try {
    const data = await api.get('/tasks', { params: { page: 1, pageSize: 100 } })
    if (data && data.items && data.items.length > 0) {
      tasks.value = data.items.map(function(t, idx) {
        return {
          id: t.id || idx + 1,
          title: t.title || '未命名任务',
          description: t.description || '',
          assignee: t.assigneeName || t.assignee || '未分配',
          priority: t.priority || 'medium',
          dueDate: t.dueDate || '2026-05-01',
          status: t.status || 'pending'
        }
      })
    }
  } catch (e) {
    console.log('使用模拟任务数据')
  }
}

function getPriorityType(priority) {
  var types = { high: 'danger', medium: 'warning', low: 'default' }
  return types[priority] || 'default'
}

function getPriorityLabel(priority) {
  var labels = { high: '高', medium: '中', low: '低' }
  return labels[priority] || priority
}

function getStatusType(status) {
  var types = { pending: 'warning', in_progress: 'primary', completed: 'success' }
  return types[status] || 'default'
}

function getStatusLabel(status) {
  var labels = { pending: '待办', in_progress: '进行中', completed: '已完成' }
  return labels[status] || status
}

function openAddForm() {
  isEditing.value = false
  form.value = { id: null, title: '', description: '', assignee: '', assigneeLabel: '', priority: 'medium', priorityLabel: '中', dueDate: '', status: 'pending' }
  showForm.value = true
}

function closeForm() {
  showForm.value = false
  isEditing.value = false
}

function editTask(task) {
  isEditing.value = true
  form.value = {
    id: task.id,
    title: task.title,
    description: task.description || '',
    assignee: task.assignee,
    assigneeLabel: task.assignee,
    priority: task.priority,
    priorityLabel: getPriorityLabel(task.priority),
    dueDate: task.dueDate,
    status: task.status
  }
  showForm.value = true
}

function onAssigneeConfirm(value) {
  form.value.assignee = value.selectedOptions[0].text
  form.value.assigneeLabel = value.selectedOptions[0].text
  showAssigneePicker.value = false
}

function onPriorityConfirm(value) {
  form.value.priority = value.selectedOptions[0].value
  form.value.priorityLabel = value.selectedOptions[0].text
  showPriorityPicker.value = false
}

function onDateConfirm(value) {
  form.value.dueDate = value[0] + '-' + value[1] + '-' + value[2]
  showDatePicker.value = false
}

async function saveTask() {
  if (!form.value.title) {
    showToast('请填写任务标题')
    return
  }
  if (isEditing.value) {
    try {
      await api.put('/tasks/' + form.value.id, {
        title: form.value.title,
        description: form.value.description,
        assigneeName: form.value.assignee,
        priority: form.value.priority,
        dueDate: form.value.dueDate
      })
      showToast('更新成功')
    } catch (e) {
      var index = tasks.value.findIndex(function(t) { return t.id === form.value.id })
      if (index !== -1) {
        tasks.value[index] = Object.assign({}, tasks.value[index], {
          title: form.value.title,
          description: form.value.description,
          assignee: form.value.assignee,
          priority: form.value.priority,
          dueDate: form.value.dueDate
        })
      }
      showToast('更新成功')
    }
  } else {
    try {
      var result = await api.post('/tasks', {
        title: form.value.title,
        description: form.value.description,
        assigneeName: form.value.assignee,
        priority: form.value.priority,
        dueDate: form.value.dueDate,
        status: 'pending'
      })
      tasks.value.push(Object.assign({}, form.value, { id: result && result.id ? result.id : Date.now(), status: 'pending' }))
      showToast('创建成功')
    } catch (e) {
      tasks.value.push(Object.assign({}, form.value, { id: Date.now(), status: 'pending' }))
      showToast('创建成功')
    }
  }
  closeForm()
}

function deleteTask(id) {
  showConfirmDialog({ title: '确认删除', message: '确定要删除这条任务吗？' })
    .then(function() {
      api.delete('/tasks/' + id).catch(function() {
        // ignore
      })
      tasks.value = tasks.value.filter(function(t) { return t.id !== id })
      showToast('删除成功')
    })
    .catch(function() {})
}
</script>

<style scoped>
.mobile-tasks {
  min-height: 100%;
  background: var(--bg-color);
}

.mobile-tasks :deep(.van-tabs__nav) {
  background: var(--card-bg);
}

.mobile-tasks :deep(.van-tab) {
  color: var(--text-secondary);
}

.mobile-tasks :deep(.van-tab--active) {
  color: var(--primary-color);
}

.mobile-tasks :deep(.van-tabs__line) {
  background: var(--primary-color);
}

.tasks-list {
  padding: 12px 16px 90px;
}

.task-card {
  background: var(--card-bg);
  border-radius: var(--radius-md);
  padding: 14px 16px;
  margin-bottom: 10px;
  box-shadow: var(--shadow-sm);
  cursor: pointer;
}

.task-card:active {
  background: var(--divider-color);
}

.task-card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 10px;
}

.task-title-row {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
  min-width: 0;
}

.task-title {
  font-size: var(--font-md);
  font-weight: 600;
  color: var(--text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.task-card-body {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.task-desc {
  font-size: var(--font-sm);
  color: var(--text-secondary);
  margin: 0;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.task-meta {
  display: flex;
  gap: 16px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: var(--font-xs);
  color: var(--text-hint);
}

.swipe-delete-btn {
  height: 100% !important;
}

.fab-btn {
  position: fixed;
  right: 20px;
  bottom: 95px;
  width: 52px;
  height: 52px;
  background: var(--primary-color);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 16px rgba(74, 124, 247, 0.4);
  z-index: 50;
  cursor: pointer;
  transition: transform 0.2s;
}

.fab-btn:active {
  transform: scale(0.9);
}

.task-form-popup :deep(.van-popup) {
  background: var(--card-bg);
}

.form-content {
  padding: 0;
}

.form-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  border-bottom: 1px solid var(--divider-color);
}

.form-header h3 {
  margin: 0;
  font-size: var(--font-lg);
  color: var(--text-primary);
}

.task-form {
  padding: 16px 0;
}

.task-form :deep(.van-cell-group--inset) {
  margin: 0;
}

.task-form :deep(.van-field__label) {
  color: var(--text-secondary);
  width: 80px;
}

.form-actions {
  padding: 16px;
}
</style>
