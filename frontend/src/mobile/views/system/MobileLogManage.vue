<template>
  <div class="mobile-log-manage">
    <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
      <div class="stats-cards">
        <div class="stat-card">
          <div class="stat-icon" style="background: var(--primary-bg); color: var(--primary-color);">
            <van-icon name="records-o" size="20" />
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ statistics.total || 0 }}</span>
            <span class="stat-label">总操作</span>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon" style="background: var(--success-light); color: var(--success-color);">
            <van-icon name="clock-o" size="20" />
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ statistics.today || 0 }}</span>
            <span class="stat-label">今日</span>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon" style="background: var(--danger-light); color: var(--danger-color);">
            <van-icon name="warning-o" size="20" />
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ statistics.failures || 0 }}</span>
            <span class="stat-label">失败</span>
          </div>
        </div>
      </div>

      <div class="filter-bar">
        <van-dropdown-menu active-color="var(--primary-color)">
          <van-dropdown-item v-model="searchForm.operationType" :options="operationTypeOptions" title="操作类型" />
          <van-dropdown-item v-model="searchForm.operationStatus" :options="statusOptions" title="状态" />
          <van-dropdown-item v-model="searchForm.operationModule" :options="moduleOptions" title="模块" />
        </van-dropdown-menu>
      </div>

      <div class="search-bar">
        <van-search
          v-model="searchForm.userId"
          placeholder="搜索用户ID"
          shape="round"
          @search="handleSearch"
        />
      </div>

      <div class="date-filter">
        <van-field
          v-model="dateRangeLabel"
          is-link
          readonly
          label="时间范围"
          placeholder="选择日期范围"
          @click="showDatePicker = true"
          input-align="right"
        />
      </div>

      <div class="stats-bar">
        <span>共 <strong>{{ pagination.total }}</strong> 条日志</span>
      </div>

      <div class="log-list" v-if="logs.length > 0">
        <div
          v-for="log in logs"
          :key="log.logId"
          class="log-card"
          @click="handleViewDetail(log)"
        >
          <div class="log-card-header">
            <div class="log-title-row">
              <van-tag :type="getOpTypeTag(log.operationType)" size="small" round>
                {{ log.operationType }}
              </van-tag>
              <span class="log-module">{{ log.operationModule }}</span>
            </div>
            <van-tag :type="log.operationStatus === 'success' ? 'success' : 'danger'" size="small" round>
              {{ log.operationStatus === 'success' ? '成功' : '失败' }}
            </van-tag>
          </div>
          <div class="log-card-body">
            <div class="log-meta">
              <div class="meta-item">
                <van-icon name="user-o" size="14" />
                <span>{{ log.userName || log.userId }}</span>
              </div>
              <div class="meta-item">
                <van-icon name="clock-o" size="14" />
                <span>{{ formatTime(log.operationTime) }}</span>
              </div>
            </div>
            <div class="log-desc" v-if="log.operationDesc">{{ log.operationDesc }}</div>
            <div class="log-duration" v-if="log.duration !== undefined">
              <span class="duration-label">耗时</span>
              <span class="duration-value">{{ log.duration }}ms</span>
            </div>
          </div>
        </div>
      </div>
      <van-empty v-else description="暂无日志数据" />

      <div class="load-more" v-if="logs.length > 0 && logs.length < pagination.total">
        <van-button plain type="primary" size="small" @click="loadMore" :loading="loadingMore">
          加载更多
        </van-button>
      </div>
    </van-pull-refresh>

    <van-popup v-model:show="showDatePicker" position="bottom" round>
      <van-date-picker
        v-model="datePickerStart"
        title="选择开始日期"
        @confirm="onStartDateConfirm"
        @cancel="showDatePicker = false"
      />
    </van-popup>

    <van-popup v-model:show="showEndDatePicker" position="bottom" round>
      <van-date-picker
        v-model="datePickerEnd"
        title="选择结束日期"
        @confirm="onEndDateConfirm"
        @cancel="showEndDatePicker = false"
      />
    </van-popup>

    <van-popup
      v-model:show="showDetail"
      position="bottom"
      round
      :style="{ maxHeight: '75vh' }"
    >
      <div class="form-content" v-if="selectedLog">
        <div class="form-header">
          <h3>日志详情</h3>
          <van-icon name="cross" size="20" @click="showDetail = false" color="var(--text-secondary)" />
        </div>
        <van-cell-group :border="false">
          <van-cell title="操作用户" :value="selectedLog.userName || selectedLog.userId" />
          <van-cell title="用户ID" :value="selectedLog.userId" />
          <van-cell title="操作类型" :value="selectedLog.operationType" />
          <van-cell title="操作模块" :value="selectedLog.operationModule" />
          <van-cell title="操作状态" :value="selectedLog.operationStatus === 'success' ? '成功' : '失败'" />
          <van-cell title="操作时间" :value="formatTime(selectedLog.operationTime)" />
          <van-cell title="耗时" :value="selectedLog.duration + 'ms'" v-if="selectedLog.duration !== undefined" />
          <van-cell title="操作描述" :value="selectedLog.operationDesc" :label="selectedLog.operationDesc" v-if="selectedLog.operationDesc" />
        </van-cell-group>
        <div class="detail-section" v-if="selectedLog.requestUrl">
          <div class="detail-label">请求地址</div>
          <div class="detail-value code-text">{{ selectedLog.requestUrl }}</div>
        </div>
        <div class="detail-section" v-if="selectedLog.requestMethod">
          <div class="detail-label">请求方法</div>
          <div class="detail-value">{{ selectedLog.requestMethod }}</div>
        </div>
        <div class="detail-section" v-if="selectedLog.ipAddress">
          <div class="detail-label">IP地址</div>
          <div class="detail-value">{{ selectedLog.ipAddress }}</div>
        </div>
        <div class="detail-section" v-if="selectedLog.errorMessage">
          <div class="detail-label">错误信息</div>
          <div class="detail-value error-text">{{ selectedLog.errorMessage }}</div>
        </div>
        <div class="form-actions">
          <van-button block type="primary" round @click="showDetail = false">关闭</van-button>
        </div>
      </div>
    </van-popup>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { showToast } from 'vant'
import api from '../../../utils/api.js'

var refreshing = ref(false)
var loadingMore = ref(false)
var logs = ref([])
var statistics = ref({})
var showDatePicker = ref(false)
var showEndDatePicker = ref(false)
var showDetail = ref(false)
var selectedLog = ref(null)

var searchForm = reactive({
  userId: '',
  operationType: '',
  operationModule: '',
  operationStatus: '',
  startDate: '',
  endDate: ''
})

var pagination = reactive({ page: 1, pageSize: 20, total: 0 })

var datePickerStart = ref(['2026', '01', '01'])
var datePickerEnd = ref(['2026', '12', '31'])

var operationTypeOptions = [
  { text: '全部类型', value: '' },
  { text: '查询', value: 'QUERY' },
  { text: '新增', value: 'CREATE' },
  { text: '修改', value: 'UPDATE' },
  { text: '删除', value: 'DELETE' },
  { text: '登录', value: 'LOGIN' },
  { text: '导出', value: 'EXPORT' }
]

var statusOptions = [
  { text: '全部状态', value: '' },
  { text: '成功', value: 'success' },
  { text: '失败', value: 'failure' }
]

var moduleOptions = [
  { text: '全部模块', value: '' },
  { text: '用户管理', value: 'user' },
  { text: '角色管理', value: 'role' },
  { text: '菜单管理', value: 'menu' },
  { text: '组织管理', value: 'org' },
  { text: '团队管理', value: 'team' },
  { text: '字典管理', value: 'dict' },
  { text: '参数管理', value: 'param' }
]

var dateRangeLabel = computed(function() {
  if (searchForm.startDate && searchForm.endDate) {
    return searchForm.startDate + ' ~ ' + searchForm.endDate
  }
  if (searchForm.startDate) {
    return searchForm.startDate + ' 起'
  }
  return ''
})

onMounted(function() {
  fetchStatistics()
  fetchLogs()
})

async function fetchStatistics() {
  try {
    var res = await api.get('/system/logs/statistics')
    statistics.value = res || {}
  } catch (e) {
    statistics.value = {}
  }
}

async function fetchLogs() {
  try {
    var params = {
      page: pagination.page,
      pageSize: pagination.pageSize,
      userId: searchForm.userId || undefined,
      operationType: searchForm.operationType || undefined,
      operationModule: searchForm.operationModule || undefined,
      operationStatus: searchForm.operationStatus || undefined,
      startDate: searchForm.startDate || undefined,
      endDate: searchForm.endDate || undefined
    }
    var res = await api.get('/system/logs', { params: params })
    if (pagination.page === 1) {
      logs.value = res.items || []
    } else {
      logs.value = logs.value.concat(res.items || [])
    }
    pagination.total = res.total || 0
  } catch (e) {
    showToast('获取日志数据失败')
  }
}

function onRefresh() {
  pagination.page = 1
  fetchStatistics()
  fetchLogs().then(function() {
    refreshing.value = false
    showToast('刷新成功')
  }).catch(function() {
    refreshing.value = false
  })
}

function handleSearch() {
  pagination.page = 1
  fetchLogs()
}

function loadMore() {
  pagination.page++
  loadingMore.value = true
  fetchLogs().finally(function() {
    loadingMore.value = false
  })
}

function getOpTypeTag(type) {
  var tags = { QUERY: 'primary', CREATE: 'success', UPDATE: 'warning', DELETE: 'danger', LOGIN: 'primary', EXPORT: 'default' }
  return tags[type] || 'default'
}

function formatTime(time) {
  if (!time) return ''
  var d = new Date(time)
  var pad = function(n) { return n < 10 ? '0' + n : String(n) }
  return d.getFullYear() + '-' + pad(d.getMonth() + 1) + '-' + pad(d.getDate()) + ' ' + pad(d.getHours()) + ':' + pad(d.getMinutes()) + ':' + pad(d.getSeconds())
}

function onStartDateConfirm(value) {
  searchForm.startDate = value[0] + '-' + value[1] + '-' + value[2]
  showDatePicker.value = false
  showEndDatePicker.value = true
}

function onEndDateConfirm(value) {
  searchForm.endDate = value[0] + '-' + value[1] + '-' + value[2]
  showEndDatePicker.value = false
  handleSearch()
}

function handleViewDetail(log) {
  selectedLog.value = log
  showDetail.value = true
}
</script>

<style scoped>
.mobile-log-manage {
  min-height: 100%;
  background: var(--bg-color);
}

.stats-cards {
  display: flex;
  gap: 10px;
  padding: 12px 16px;
}

.stat-card {
  flex: 1;
  background: var(--card-bg);
  border-radius: var(--radius-md);
  padding: 12px 10px;
  display: flex;
  flex-direction: column;
  align-items: center;
  box-shadow: var(--shadow-sm);
}

.stat-icon {
  width: 36px;
  height: 36px;
  border-radius: var(--radius-sm);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 8px;
}

.stat-value {
  display: block;
  font-size: var(--font-lg);
  font-weight: 700;
  color: var(--text-primary);
  text-align: center;
  line-height: 1.2;
}

.stat-label {
  display: block;
  font-size: var(--font-xs);
  color: var(--text-hint);
  text-align: center;
  margin-top: 2px;
}

.filter-bar {
  margin-bottom: 0;
}

.search-bar {
  background: var(--card-bg);
  padding: 0 8px;
}

.date-filter {
  background: var(--card-bg);
  padding: 0 8px;
}

.date-filter :deep(.van-field__label) {
  color: var(--text-secondary);
  width: 80px;
}

.stats-bar {
  padding: 8px 16px;
  font-size: var(--font-sm);
  color: var(--text-hint);
}

.log-list {
  padding: 0 16px 20px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.log-card {
  background: var(--card-bg);
  border-radius: var(--radius-md);
  padding: 14px 16px;
  box-shadow: var(--shadow-sm);
}

.log-card:active {
  background: var(--divider-color);
}

.log-card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 8px;
}

.log-title-row {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
  min-width: 0;
}

.log-module {
  font-size: var(--font-sm);
  font-weight: 600;
  color: var(--text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.log-card-body {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.log-meta {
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

.log-desc {
  font-size: var(--font-xs);
  color: var(--text-hint);
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.log-duration {
  display: flex;
  align-items: center;
  gap: 4px;
}

.duration-label {
  font-size: var(--font-xs);
  color: var(--text-hint);
}

.duration-value {
  font-size: var(--font-xs);
  color: var(--primary-color);
  font-weight: 500;
}

.load-more {
  padding: 12px 16px 20px;
  text-align: center;
}

.form-content {
  padding: 0 0 16px;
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

.detail-section {
  padding: 8px 16px;
}

.detail-label {
  font-size: var(--font-xs);
  color: var(--text-hint);
  margin-bottom: 4px;
}

.detail-value {
  font-size: var(--font-sm);
  color: var(--text-primary);
  word-break: break-all;
}

.code-text {
  font-family: monospace;
  background: var(--bg-color);
  padding: 6px 10px;
  border-radius: var(--radius-xs);
  font-size: var(--font-xs);
}

.error-text {
  color: var(--danger-color);
  background: var(--danger-light);
  padding: 6px 10px;
  border-radius: var(--radius-xs);
  font-size: var(--font-xs);
}

.form-actions {
  padding: 16px;
}
</style>
