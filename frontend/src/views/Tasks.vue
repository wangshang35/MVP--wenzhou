<template>
  <div class="page-container">
    <main class="main-content" :class="{ mobile: isMobile }">
      <header class="header" :class="{ mobile: isMobile }">
        <h1>任务管理</h1>
        <div class="header-actions">
          <el-select v-model="statusFilter" placeholder="状态筛选" style="width: 130px; margin-right: 12px;" @change="filterTasks">
            <el-option label="全部状态" value="all" />
            <el-option label="待办" value="pending" />
            <el-option label="进行中" value="in_progress" />
            <el-option label="已完成" value="completed" />
          </el-select>
          <el-select v-model="priorityFilter" placeholder="优先级筛选" style="width: 130px; margin-right: 12px;" @change="filterTasks">
            <el-option label="全部优先级" value="all" />
            <el-option label="高" value="high" />
            <el-option label="中" value="medium" />
            <el-option label="低" value="low" />
          </el-select>
          <el-button type="primary" @click="openAddForm">
            <el-icon><component :is="Plus" /></el-icon>
            新建任务
          </el-button>
        </div>
      </header>
      <div class="task-stats" :class="{ mobile: isMobile }">
        <div 
          class="stat-card" 
          :class="{ active: selectedStatCard === 'all' }"
          @click="handleStatCardClick('all')"
        >
          <div class="stat-icon" style="background: #e3f2fd; color: #1976d2;">
            <el-icon><component :is="Notebook" /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ tasks.length }}</span>
            <span class="stat-label">总任务</span>
          </div>
        </div>
        <div 
          class="stat-card" 
          :class="{ active: selectedStatCard === 'pending' }"
          @click="handleStatCardClick('pending')"
        >
          <div class="stat-icon" style="background: #fff3e0; color: #f57c00;">
            <el-icon><component :is="DataAnalysis" /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ pendingCount }}</span>
            <span class="stat-label">待办</span>
          </div>
        </div>
        <div 
          class="stat-card" 
          :class="{ active: selectedStatCard === 'in_progress' }"
          @click="handleStatCardClick('in_progress')"
        >
          <div class="stat-icon" style="background: #e3f5ff; color: #409EFF;">
            <el-icon><component :is="Clock" /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ inProgressCount }}</span>
            <span class="stat-label">进行中</span>
          </div>
        </div>
        <div 
          class="stat-card" 
          :class="{ active: selectedStatCard === 'completed' }"
          @click="handleStatCardClick('completed')"
        >
          <div class="stat-icon" style="background: #e8f5e9; color: #2e7d32;">
            <el-icon><component :is="CircleCheck" /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ completedCount }}</span>
            <span class="stat-label">已完成</span>
          </div>
        </div>
      </div>
      <div class="task-list" :class="{ mobile: isMobile }">
        <div v-for="task in filteredTasks" :key="task.id" class="task-card" :class="{ mobile: isMobile }">
          <div class="task-header">
            <div class="task-title-row">
              <el-tag :type="getPriorityType(task.priority)" size="small" effect="dark">
                {{ getPriorityLabel(task.priority) }}
              </el-tag>
              <span class="task-title">{{ task.title }}</span>
            </div>
            <el-tag :type="getStatusType(task.status)" size="small">
              {{ getStatusLabel(task.status) }}
            </el-tag>
          </div>
          <div class="task-body">
            <p v-if="task.description" class="task-desc">{{ task.description }}</p>
            <div class="task-meta">
              <div class="meta-item">
                <el-icon><component :is="UserFilled" /></el-icon>
                <span>{{ task.assignee }}</span>
              </div>
              <div class="meta-item">
                <el-icon><component :is="Calendar" /></el-icon>
                <span>截止: {{ task.dueDate }}</span>
              </div>
            </div>
          </div>
          <div class="task-actions">
            <el-button type="primary" size="small" @click="editTask(task)">
              <el-icon><component :is="Edit" /></el-icon>
              编辑
            </el-button>
            <el-button type="danger" size="small" @click="deleteTask(task.id)">
              <el-icon><component :is="Delete" /></el-icon>
              删除
            </el-button>
          </div>
        </div>
        <div v-if="filteredTasks.length === 0" class="empty-tasks">
          <el-icon><component :is="Notebook" /></el-icon>
          <span>暂无任务记录</span>
        </div>
      </div>
      <div v-if="showForm" class="modal-overlay" :class="{ mobile: isMobile }" @click.self="closeForm">
        <div class="modal-content" :class="{ mobile: isMobile }">
          <div class="modal-header">
            <h3>{{ isEditing ? '编辑任务' : '新建任务' }}</h3>
            <el-button @click="closeForm">
              <el-icon><component :is="Close" /></el-icon>
            </el-button>
          </div>
          <div class="modal-body">
            <el-form :model="form" label-width="100px">
              <el-form-item label="任务标题">
                <el-input v-model="form.title" placeholder="请输入任务标题" />
              </el-form-item>
              <el-form-item label="任务描述">
                <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入任务描述" />
              </el-form-item>
              <el-form-item label="负责人">
                <el-select v-model="form.assignee" placeholder="请选择负责人" style="width: 100%;">
                  <el-option v-for="m in assigneeOptions" :key="m" :label="m" :value="m" />
                </el-select>
              </el-form-item>
              <el-form-item label="优先级">
                <el-select v-model="form.priority" placeholder="请选择优先级" style="width: 100%;">
                  <el-option label="高" value="high" />
                  <el-option label="中" value="medium" />
                  <el-option label="低" value="low" />
                </el-select>
              </el-form-item>
              <el-form-item label="截止日期">
                <el-input v-model="form.dueDate" placeholder="如: 2026-05-15" />
              </el-form-item>
            </el-form>
          </div>
          <div class="modal-footer">
            <el-button @click="closeForm">取消</el-button>
            <el-button type="primary" @click="saveTask">保存</el-button>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import {
  Plus,
  Notebook,
  DataAnalysis,
  CircleCheck,
  UserFilled,
  Calendar,
  Edit,
  Delete,
  Close,
  Clock
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useDevice } from '../utils/device.js'
import api from '../utils/api.js'

var { isMobile } = useDevice()

var statusFilter = ref('all')
var priorityFilter = ref('all')
var showForm = ref(false)
var isEditing = ref(false)
var selectedStatCard = ref('all')

var form = ref({
  id: null,
  title: '',
  description: '',
  assignee: '',
  priority: 'medium',
  dueDate: '',
  status: 'pending'
})

var assigneeOptions = ['王主管', '李经理', '张经理', '陈经理', '刘经理', '赵经理']

var tasks = ref([
  { id: 1, title: '拜访温州科技有限公司', description: '讨论新产品合作方案，准备产品资料', assignee: '李经理', priority: 'high', dueDate: '2026-05-02', status: 'pending' },
  { id: 2, title: '跟进浙江贸易集团贷款审批', description: '催促审批流程，确保本周内完成', assignee: '张经理', priority: 'high', dueDate: '2026-04-30', status: 'in_progress' },
  { id: 3, title: '整理华东电子科技财务报表', description: '', assignee: '陈经理', priority: 'medium', dueDate: '2026-05-05', status: 'pending' },
  { id: 4, title: '提交月度客户拜访总结', description: '汇总本月所有拜访记录和成果', assignee: '王主管', priority: 'medium', dueDate: '2026-04-30', status: 'in_progress' },
  { id: 5, title: '更新客户风险评估报告', description: '', assignee: '刘经理', priority: 'low', dueDate: '2026-05-10', status: 'pending' },
  { id: 6, title: '完成温州金融服务公司开户', description: '已收集全部资料，提交开户申请', assignee: '赵经理', priority: 'medium', dueDate: '2026-04-28', status: 'completed' }
])

var pendingCount = computed(function() {
  return tasks.value.filter(function(t) { return t.status === 'pending' }).length
})

var completedCount = computed(function() {
  return tasks.value.filter(function(t) { return t.status === 'completed' }).length
})

var inProgressCount = computed(function() {
  return tasks.value.filter(function(t) { return t.status === 'in_progress' }).length
})

var filteredTasks = computed(function() {
  var result = tasks.value
  if (statusFilter.value !== 'all') {
    result = result.filter(function(t) { return t.status === statusFilter.value })
  }
  if (priorityFilter.value !== 'all') {
    result = result.filter(function(t) { return t.priority === priorityFilter.value })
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
      tasks.value = data.items
    }
  } catch (e) {
    console.log('使用模拟任务数据')
  }
}

function getPriorityType(priority) {
  var types = { high: 'danger', medium: 'warning', low: 'info' }
  return types[priority] || 'info'
}

function getPriorityLabel(priority) {
  var labels = { high: '高', medium: '中', low: '低' }
  return labels[priority] || priority
}

function getStatusType(status) {
  var types = { pending: 'warning', in_progress: 'primary', completed: 'success' }
  return types[status] || 'info'
}

function getStatusLabel(status) {
  var labels = { pending: '待办', in_progress: '进行中', completed: '已完成' }
  return labels[status] || status
}

function filterTasks() {
  // computed handles filtering
}

function handleStatCardClick(status) {
  selectedStatCard.value = status
  statusFilter.value = status
}

function openAddForm() {
  isEditing.value = false
  form.value = { id: null, title: '', description: '', assignee: '', priority: 'medium', dueDate: '', status: 'pending' }
  showForm.value = true
}

function closeForm() {
  showForm.value = false
  isEditing.value = false
}

function editTask(task) {
  isEditing.value = true
  form.value = { id: task.id, title: task.title, description: task.description, assignee: task.assignee, priority: task.priority, dueDate: task.dueDate, status: task.status }
  showForm.value = true
}

function saveTask() {
  if (!form.value.title) {
    ElMessage.error('请填写任务标题')
    return
  }
  if (isEditing.value) {
    var index = tasks.value.findIndex(function(t) { return t.id === form.value.id })
    if (index !== -1) {
      tasks.value[index] = Object.assign({}, tasks.value[index], form.value)
    }
    ElMessage.success('更新成功')
  } else {
    tasks.value.push(Object.assign({}, form.value, { id: Date.now() }))
    ElMessage.success('创建成功')
  }
  closeForm()
}

function deleteTask(id) {
  tasks.value = tasks.value.filter(function(t) { return t.id !== id })
  ElMessage.success('删除成功')
}
</script>

<style scoped>
.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.header {
  background: white;
  padding: 20px 30px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.header h1 {
  font-size: 24px;
  color: #333;
}

.header-actions {
  display: flex;
  align-items: center;
}

.task-stats {
  display: flex;
  gap: 20px;
  padding: 20px 30px;
}

.stat-card {
  flex: 1;
  background: white;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid transparent;
}

.stat-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

.stat-card.active {
  border-color: #409EFF;
  background: linear-gradient(135deg, #f0f7ff 0%, #e6f0ff 100%);
  box-shadow: 0 4px 16px rgba(64, 158, 255, 0.2);
}

.stat-icon {
  width: 50px;
  height: 50px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  margin-right: 20px;
}

.stat-value {
  display: block;
  font-size: 28px;
  font-weight: bold;
  color: #333;
}

.stat-label {
  display: block;
  font-size: 14px;
  color: #888;
}

.task-list {
  flex: 1;
  padding: 0 30px 30px;
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(480px, 1fr));
  gap: 16px;
}

.task-card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  display: flex;
  flex-direction: column;
  gap: 14px;
  border-left: 4px solid #409EFF;
}

.task-card .task-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}

.task-title-row {
  display: flex;
  align-items: center;
  gap: 10px;
  flex: 1;
  min-width: 0;
}

.task-title {
  font-weight: bold;
  color: #333;
  font-size: 16px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.task-body {
  flex: 1;
}

.task-desc {
  font-size: 14px;
  color: #666;
  margin: 0 0 10px;
  line-height: 1.5;
}

.task-meta {
  display: flex;
  gap: 20px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #888;
}

.task-actions {
  display: flex;
  gap: 8px;
  justify-content: flex-end;
}

.empty-tasks {
  grid-column: 1 / -1;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 60px;
  color: #999;
}

.empty-tasks .el-icon {
  font-size: 48px;
  margin-bottom: 12px;
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-content {
  background: white;
  width: 520px;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.2);
}

.modal-header {
  padding: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.modal-header h3 {
  margin: 0;
}

.modal-body {
  padding: 20px;
}

.modal-footer {
  padding: 15px 20px;
  border-top: 1px solid #eee;
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

@media (max-width: 768px) {
  .header.mobile {
    padding: 12px 16px;
    flex-direction: column;
    gap: 10px;
  }

  .header.mobile h1 {
    font-size: 18px;
  }

  .header-actions {
    width: 100%;
    flex-wrap: wrap;
    gap: 8px;
  }

  .header-actions .el-select {
    flex: 1;
    min-width: 0;
    margin-right: 0 !important;
  }

  .task-stats.mobile {
    flex-direction: column;
    padding: 12px 16px;
    gap: 10px;
  }

  .stat-card {
    padding: 14px;
  }

  .task-list.mobile {
    grid-template-columns: 1fr;
    padding: 0 16px 16px;
    gap: 12px;
  }

  .task-card.mobile {
    padding: 14px;
  }

  .task-meta {
    flex-direction: column;
    gap: 6px;
  }

  .modal-content.mobile {
    width: 100%;
    height: 100%;
    border-radius: 0;
  }

  .modal-overlay.mobile {
    align-items: flex-start;
  }
}
</style>
