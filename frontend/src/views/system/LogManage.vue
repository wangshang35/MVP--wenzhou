<template>
  <div class="page-container">
      <div class="page-header">
        <h2>操作日志管理</h2>
      </div>

      <div class="stats-row" v-if="statistics">
        <div class="stat-card">
          <div class="stat-value">{{ statistics.totalLogs || 0 }}</div>
          <div class="stat-label">日志总量</div>
        </div>
        <div class="stat-card">
          <div class="stat-value">{{ statistics.todayLogs || 0 }}</div>
          <div class="stat-label">今日日志</div>
        </div>
        <div class="stat-card">
          <div class="stat-value">{{ failureCount }}</div>
          <div class="stat-label">失败操作</div>
        </div>
      </div>

      <div class="search-bar">
        <el-form :inline="true" :model="searchForm">
          <el-form-item label="用户ID">
            <el-input v-model="searchForm.userId" placeholder="请输入用户ID" clearable />
          </el-form-item>
          <el-form-item label="操作类型">
            <el-select v-model="searchForm.operationType" placeholder="请选择" clearable style="width: 120px">
              <el-option label="登录" value="login" />
              <el-option label="登出" value="logout" />
              <el-option label="查询" value="query" />
              <el-option label="新增" value="create" />
              <el-option label="修改" value="update" />
              <el-option label="删除" value="delete" />
              <el-option label="导出" value="export" />
              <el-option label="审批" value="approve" />
            </el-select>
          </el-form-item>
          <el-form-item label="操作模块">
            <el-input v-model="searchForm.operationModule" placeholder="请输入模块" clearable />
          </el-form-item>
          <el-form-item label="操作状态">
            <el-select v-model="searchForm.operationStatus" placeholder="请选择" clearable style="width: 120px">
              <el-option label="成功" value="success" />
              <el-option label="失败" value="failure" />
            </el-select>
          </el-form-item>
          <el-form-item label="时间范围">
            <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" value-format="YYYY-MM-DD" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <el-table :data="tableData" border stripe v-loading="loading" size="small">
        <el-table-column prop="userId" label="用户ID" width="120" />
        <el-table-column prop="userName" label="用户名" width="100" />
        <el-table-column prop="operationType" label="操作类型" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="opTypeTag(row.operationType)" size="small">{{ opTypeLabel(row.operationType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="operationModule" label="操作模块" width="120" />
        <el-table-column prop="operationDesc" label="操作描述" show-overflow-tooltip />
        <el-table-column prop="operationStatus" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.operationStatus === 'success' ? 'success' : 'danger'" size="small">
              {{ row.operationStatus === 'success' ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="clientIp" label="IP" width="140" />
        <el-table-column prop="executionTime" label="耗时(ms)" width="90" align="center" />
        <el-table-column prop="createdAt" label="操作时间" width="180">
          <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="80" fixed="right">
          <template #default="{ row }">
            <el-button size="small" link @click="handleDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          :page-sizes="[20, 50, 100, 200]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="fetchData"
          @current-change="fetchData"
        />
      </div>

      <el-dialog v-model="detailDialogVisible" title="日志详情" width="700px" destroy-on-close>
        <el-descriptions :column="2" border v-if="currentLog">
          <el-descriptions-item label="日志ID">{{ currentLog.logId }}</el-descriptions-item>
          <el-descriptions-item label="追踪ID">{{ currentLog.traceId }}</el-descriptions-item>
          <el-descriptions-item label="用户ID">{{ currentLog.userId }}</el-descriptions-item>
          <el-descriptions-item label="用户名">{{ currentLog.userName }}</el-descriptions-item>
          <el-descriptions-item label="操作类型">{{ currentLog.operationType }}</el-descriptions-item>
          <el-descriptions-item label="操作模块">{{ currentLog.operationModule }}</el-descriptions-item>
          <el-descriptions-item label="操作描述" :span="2">{{ currentLog.operationDesc }}</el-descriptions-item>
          <el-descriptions-item label="请求方法">{{ currentLog.requestMethod }}</el-descriptions-item>
          <el-descriptions-item label="请求URL">{{ currentLog.requestUrl }}</el-descriptions-item>
          <el-descriptions-item label="操作状态">{{ currentLog.operationStatus }}</el-descriptions-item>
          <el-descriptions-item label="执行耗时">{{ currentLog.executionTime }}ms</el-descriptions-item>
          <el-descriptions-item label="客户端IP">{{ currentLog.clientIp }}</el-descriptions-item>
          <el-descriptions-item label="客户端设备">{{ currentLog.clientDevice }}</el-descriptions-item>
          <el-descriptions-item label="操作时间" :span="2">{{ formatDate(currentLog.createdAt) }}</el-descriptions-item>
          <el-descriptions-item label="请求参数" :span="2">
            <pre class="json-pre">{{ formatJson(currentLog.requestParams) }}</pre>
          </el-descriptions-item>
          <el-descriptions-item label="请求体" :span="2">
            <pre class="json-pre">{{ formatJson(currentLog.requestBody) }}</pre>
          </el-descriptions-item>
          <el-descriptions-item label="错误信息" :span="2" v-if="currentLog.errorMessage">
            <span style="color: #f56c6c;">{{ currentLog.errorMessage }}</span>
          </el-descriptions-item>
        </el-descriptions>
      </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import api from '../../utils/api.js'

const loading = ref(false)
const tableData = ref([])
const statistics = ref(null)
const detailDialogVisible = ref(false)
const currentLog = ref(null)
const dateRange = ref(null)

const searchForm = reactive({ userId: '', operationType: '', operationModule: '', operationStatus: '' })
const pagination = reactive({ page: 1, pageSize: 20, total: 0 })

const failureCount = computed(() => (statistics.value?.statusStats || []).find(s => s.status === 'failure')?.count || 0)

const opTypeLabel = (t) => ({ login: '登录', logout: '登出', query: '查询', create: '新增', update: '修改', delete: '删除', export: '导出', import: '导入', approve: '审批', reject: '驳回' }[t] || t)
const opTypeTag = (t) => ({ login: 'success', logout: 'info', create: 'primary', update: 'warning', delete: 'danger', export: 'info' }[t] || 'info')
const formatDate = (date) => date ? new Date(date).toLocaleString('zh-CN') : ''
const formatJson = (data) => { try { if (typeof data === 'string') { const parsed = JSON.parse(data); return JSON.stringify(parsed, null, 2) } return JSON.stringify(data, null, 2) } catch { return String(data || '') } }

const fetchData = async () => {
  loading.value = true
  try {
    const params = { page: pagination.page, pageSize: pagination.pageSize, ...searchForm }
    if (dateRange.value?.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }
    const res = await api.get('/system/logs', { params })
    tableData.value = res.items
    pagination.total = res.total
  } catch (e) {
    ElMessage.error('获取数据失败')
  } finally {
    loading.value = false
  }
}

const fetchStatistics = async () => {
  try {
    const res = await api.get('/system/logs/statistics')
    statistics.value = res
  } catch (e) { /* ignore */ }
}

const handleSearch = () => { pagination.page = 1; fetchData() }
const resetSearch = () => {
  Object.assign(searchForm, { userId: '', operationType: '', operationModule: '', operationStatus: '' })
  dateRange.value = null
  handleSearch()
}

const handleDetail = (row) => {
  currentLog.value = row
  detailDialogVisible.value = true
}

onMounted(() => { fetchData(); fetchStatistics() })
</script>

<style scoped>
.page-container {
  min-height: 100%;
}
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 20px 24px;
  background: #ffffff;
  border-radius: 10px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
}
.page-header h2 {
  margin: 0;
  font-size: 18px;
  color: #1a1a2e;
  font-weight: 600;
}
.stats-row { display: flex; gap: 20px; margin-bottom: 20px; }
.stat-card { background: #fff; padding: 20px; border-radius: 10px; flex: 1; text-align: center; box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04); }
.stat-value { font-size: 28px; font-weight: bold; color: #1a1a2e; }
.stat-label { color: #909399; font-size: 14px; margin-top: 4px; }
.search-bar {
  background: #ffffff;
  padding: 20px 24px;
  border-radius: 10px;
  margin-bottom: 16px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
}
.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
.json-pre { background: #f5f7fa; padding: 10px; border-radius: 4px; max-height: 200px; overflow: auto; font-size: 12px; white-space: pre-wrap; word-break: break-all; }
</style>
