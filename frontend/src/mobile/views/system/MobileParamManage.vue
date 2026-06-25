<template>
  <div class="mobile-param-manage">
    <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
      <div class="search-bar">
        <van-search
          v-model="searchForm.paramCode"
          placeholder="搜索参数编码/名称"
          shape="round"
          @search="handleSearch"
        />
      </div>
      <div class="filter-bar">
        <van-dropdown-menu active-color="var(--primary-color)">
          <van-dropdown-item v-model="searchForm.paramCategory" :options="categoryOptions" title="分类" />
        </van-dropdown-menu>
      </div>
      <div class="stats-bar">
        <span>共 <strong>{{ pagination.total }}</strong> 个参数</span>
      </div>
      <div class="param-list" v-if="params.length > 0">
        <van-swipe-cell v-for="param in params" :key="param.paramCode">
          <div class="param-card" @click="handleEdit(param)">
            <div class="param-card-header">
              <div class="param-title-row">
                <span class="param-name">{{ param.paramName }}</span>
                <van-tag v-if="param.isSecret" type="danger" size="small" plain round>敏感</van-tag>
              </div>
            </div>
            <div class="param-card-body">
              <div class="param-meta">
                <div class="meta-item">
                  <van-icon name="label-o" size="14" />
                  <span>{{ param.paramCode }}</span>
                </div>
                <div class="meta-item" v-if="param.paramCategory">
                  <van-icon name="cluster-o" size="14" />
                  <span>{{ param.paramCategory }}</span>
                </div>
              </div>
              <div class="param-value-row">
                <span class="param-value-label">值：</span>
                <span class="param-value">{{ param.isSecret ? '******' : param.paramValue }}</span>
              </div>
              <div class="param-footer">
                <div class="param-type" v-if="param.paramType">
                  <van-tag type="primary" size="small" plain>{{ param.paramType }}</van-tag>
                </div>
                <span class="param-version" v-if="param.version">v{{ param.version }}</span>
              </div>
            </div>
          </div>
          <template #right>
            <van-button
              square
              type="primary"
              text="历史"
              class="swipe-btn"
              @click="handleViewHistory(param)"
            />
            <van-button
              square
              type="danger"
              text="删除"
              class="swipe-btn"
              @click="handleDelete(param)"
            />
          </template>
        </van-swipe-cell>
      </div>
      <van-empty v-else description="暂无参数数据" />
      <div class="load-more" v-if="params.length > 0 && params.length < pagination.total">
        <van-button plain type="primary" size="small" @click="loadMore" :loading="loadingMore">
          加载更多
        </van-button>
      </div>
    </van-pull-refresh>

    <div class="fab-btn" @click="handleAdd">
      <van-icon name="plus" size="24" color="#fff" />
    </div>

    <van-popup
      v-model:show="showForm"
      position="bottom"
      round
      :style="{ maxHeight: '85vh' }"
    >
      <div class="form-content">
        <div class="form-header">
          <h3>{{ isEditing ? '编辑参数' : '新增参数' }}</h3>
          <van-icon name="cross" size="20" @click="showForm = false" color="var(--text-secondary)" />
        </div>
        <van-form @submit="handleSubmit" class="manage-form">
          <van-cell-group inset>
            <van-field
              v-model="form.paramCode"
              label="参数编码"
              placeholder="请输入参数编码"
              :rules="[{ required: true, message: '请输入参数编码' }]"
              :disabled="isEditing"
              clearable
            />
            <van-field
              v-model="form.paramName"
              label="参数名称"
              placeholder="请输入参数名称"
              :rules="[{ required: true, message: '请输入参数名称' }]"
              clearable
            />
            <van-field
              v-model="form.paramValue"
              label="参数值"
              placeholder="请输入参数值"
              :rules="[{ required: true, message: '请输入参数值' }]"
              clearable
            />
            <van-field
              v-model="form.paramCategory"
              label="参数分类"
              placeholder="请输入参数分类"
              clearable
            />
            <van-field
              v-model="form.paramType"
              is-link
              readonly
              label="参数类型"
              placeholder="请选择"
              @click="showTypePicker = true"
            />
            <van-cell center title="是否敏感">
              <template #right-icon>
                <van-switch v-model="form.isSecret" size="20" />
              </template>
            </van-cell>
            <van-field
              v-model="form.description"
              label="描述"
              type="textarea"
              placeholder="请输入描述"
              rows="2"
              autosize
            />
            <van-field
              v-if="isEditing"
              v-model="form.changeReason"
              label="变更原因"
              type="textarea"
              placeholder="请输入变更原因"
              rows="2"
              autosize
              :rules="[{ required: true, message: '请输入变更原因' }]"
            />
          </van-cell-group>
          <div class="form-actions">
            <van-button block type="primary" native-type="submit" round :loading="submitting">
              保存
            </van-button>
          </div>
        </van-form>
      </div>
    </van-popup>

    <van-popup v-model:show="showTypePicker" position="bottom" round>
      <van-picker
        :columns="typeOptions"
        @confirm="onTypeConfirm"
        @cancel="showTypePicker = false"
        title="选择参数类型"
      />
    </van-popup>

    <van-popup
      v-model:show="showHistory"
      position="bottom"
      round
      :style="{ maxHeight: '70vh' }"
    >
      <div class="form-content">
        <div class="form-header">
          <h3>变更历史</h3>
          <van-icon name="cross" size="20" @click="showHistory = false" color="var(--text-secondary)" />
        </div>
        <div class="history-list" v-if="historyList.length > 0">
          <div v-for="record in historyList" :key="record.id" class="history-item">
            <div class="history-header">
              <span class="history-version">v{{ record.version }}</span>
              <span class="history-time">{{ record.createdAt }}</span>
            </div>
            <div class="history-value">
              <span class="history-label">值：</span>
              <span class="history-val">{{ record.isSecret ? '******' : record.paramValue }}</span>
            </div>
            <div class="history-reason" v-if="record.changeReason">
              原因：{{ record.changeReason }}
            </div>
            <div class="history-operator" v-if="record.operatorName">
              操作人：{{ record.operatorName }}
            </div>
          </div>
        </div>
        <van-empty v-else description="暂无变更记录" />
      </div>
    </van-popup>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { showToast, showConfirmDialog } from 'vant'
import api from '../../../utils/api.js'

var refreshing = ref(false)
var loadingMore = ref(false)
var submitting = ref(false)
var params = ref([])
var historyList = ref([])
var showForm = ref(false)
var isEditing = ref(false)
var showTypePicker = ref(false)
var showHistory = ref(false)
var currentParamCode = ref('')

var searchForm = reactive({ paramCode: '', paramCategory: '' })
var pagination = reactive({ page: 1, pageSize: 20, total: 0 })

var form = reactive({
  paramCode: '',
  paramName: '',
  paramValue: '',
  paramCategory: '',
  paramType: 'string',
  isSecret: false,
  description: '',
  changeReason: ''
})

var categoryOptions = [
  { text: '全部分类', value: '' },
  { text: '系统', value: 'system' },
  { text: '业务', value: 'business' },
  { text: '安全', value: 'security' }
]

var typeOptions = [
  { text: '字符串', value: 'string' },
  { text: '数字', value: 'number' },
  { text: '布尔', value: 'boolean' },
  { text: 'JSON', value: 'json' }
]

onMounted(function() {
  fetchParams()
})

async function fetchParams() {
  try {
    var p = {
      page: pagination.page,
      pageSize: pagination.pageSize,
      paramCode: searchForm.paramCode || undefined,
      paramName: searchForm.paramCode || undefined,
      paramCategory: searchForm.paramCategory || undefined
    }
    var res = await api.get('/system/parameters', { params: p })
    if (pagination.page === 1) {
      params.value = res.items || []
    } else {
      params.value = params.value.concat(res.items || [])
    }
    pagination.total = res.total || 0
  } catch (e) {
    showToast('获取参数数据失败')
  }
}

function onRefresh() {
  pagination.page = 1
  fetchParams().then(function() {
    refreshing.value = false
    showToast('刷新成功')
  }).catch(function() {
    refreshing.value = false
  })
}

function handleSearch() {
  pagination.page = 1
  fetchParams()
}

function loadMore() {
  pagination.page++
  loadingMore.value = true
  fetchParams().finally(function() {
    loadingMore.value = false
  })
}

function handleAdd() {
  isEditing.value = false
  Object.assign(form, {
    paramCode: '', paramName: '', paramValue: '', paramCategory: '',
    paramType: 'string', isSecret: false, description: '', changeReason: ''
  })
  showForm.value = true
}

function handleEdit(param) {
  isEditing.value = true
  currentParamCode.value = param.paramCode
  Object.assign(form, {
    paramCode: param.paramCode,
    paramName: param.paramName,
    paramValue: param.paramValue || '',
    paramCategory: param.paramCategory || '',
    paramType: param.paramType || 'string',
    isSecret: param.isSecret || false,
    description: param.description || '',
    changeReason: ''
  })
  showForm.value = true
}

async function handleSubmit() {
  submitting.value = true
  try {
    var payload = {
      paramCode: form.paramCode,
      paramName: form.paramName,
      paramValue: form.paramValue,
      paramCategory: form.paramCategory,
      paramType: form.paramType,
      isSecret: form.isSecret,
      description: form.description
    }
    if (isEditing.value) {
      payload.changeReason = form.changeReason
      await api.put('/system/parameters/' + currentParamCode.value, payload)
    } else {
      await api.post('/system/parameters', payload)
    }
    showToast(isEditing.value ? '更新成功' : '创建成功')
    showForm.value = false
    pagination.page = 1
    fetchParams()
  } catch (e) {
    showToast(e.message || '操作失败')
  } finally {
    submitting.value = false
  }
}

function onTypeConfirm(value) {
  form.paramType = value.selectedOptions[0].value
  showTypePicker.value = false
}

async function handleViewHistory(param) {
  try {
    var res = await api.get('/system/parameters/' + param.paramCode + '/history')
    historyList.value = res || []
    showHistory.value = true
  } catch (e) {
    showToast('获取历史记录失败')
  }
}

async function handleDelete(param) {
  try {
    await showConfirmDialog({ title: '确认删除', message: '确定删除参数"' + param.paramName + '"吗？' })
    await api.delete('/system/parameters/' + param.paramCode)
    showToast('删除成功')
    pagination.page = 1
    fetchParams()
  } catch (e) {
    if (e !== 'cancel') showToast(e.message || '删除失败')
  }
}
</script>

<style scoped>
.mobile-param-manage {
  min-height: 100%;
  background: var(--bg-color);
}

.search-bar {
  background: var(--card-bg);
  padding: 0 8px;
}

.filter-bar {
  margin-bottom: 4px;
}

.stats-bar {
  padding: 8px 16px;
  font-size: var(--font-sm);
  color: var(--text-hint);
}

.param-list {
  padding: 0 16px 90px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.param-card {
  background: var(--card-bg);
  border-radius: var(--radius-md);
  padding: 14px 16px;
  box-shadow: var(--shadow-sm);
}

.param-card:active {
  background: var(--divider-color);
}

.param-card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 8px;
}

.param-title-row {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
  min-width: 0;
}

.param-name {
  font-size: var(--font-md);
  font-weight: 600;
  color: var(--text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.param-card-body {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.param-meta {
  display: flex;
  gap: 16px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: var(--font-xs);
  color: var(--text-secondary);
}

.param-value-row {
  display: flex;
  align-items: center;
}

.param-value-label {
  font-size: var(--font-xs);
  color: var(--text-hint);
  flex-shrink: 0;
}

.param-value {
  font-size: var(--font-sm);
  color: var(--primary-color);
  font-weight: 500;
  word-break: break-all;
}

.param-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.param-version {
  font-size: var(--font-xs);
  color: var(--text-hint);
}

.swipe-btn {
  height: 100% !important;
}

.load-more {
  padding: 12px 16px 90px;
  text-align: center;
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

.form-content {
  padding: 0;
  background: var(--card-bg);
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

.manage-form {
  padding: 16px 0;
}

.manage-form :deep(.van-cell-group--inset) {
  margin: 0;
}

.manage-form :deep(.van-field__label) {
  color: var(--text-secondary);
  width: 80px;
}

.form-actions {
  padding: 16px;
}

.history-list {
  padding: 16px;
  max-height: 55vh;
  overflow-y: auto;
}

.history-item {
  padding: 10px 12px;
  background: var(--bg-color);
  border-radius: var(--radius-sm);
  margin-bottom: 8px;
}

.history-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}

.history-version {
  font-size: var(--font-sm);
  font-weight: 600;
  color: var(--primary-color);
}

.history-time {
  font-size: var(--font-xs);
  color: var(--text-hint);
}

.history-value {
  margin-bottom: 4px;
}

.history-label {
  font-size: var(--font-xs);
  color: var(--text-hint);
}

.history-val {
  font-size: var(--font-sm);
  color: var(--text-primary);
  word-break: break-all;
}

.history-reason {
  font-size: var(--font-xs);
  color: var(--text-secondary);
  margin-bottom: 2px;
}

.history-operator {
  font-size: var(--font-xs);
  color: var(--text-hint);
}
</style>
