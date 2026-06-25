<template>
  <div class="page-content">
    <header class="page-header">
      <div class="header-left">
        <h1>公共客户池</h1>
        <p class="header-desc">查看公共池客户数据，支持认领操作</p>
      </div>
    </header>

    <div class="filter-bar-wrapper">
      <el-card class="section-card filter-bar" shadow="never">
        <div class="filter-row">
          <el-input
            v-model="searchKeyword"
            placeholder="请输入企业名称 / 客户编号 / 所属行业"
            clearable
            style="width: 320px;"
            @input="onSearchInput"
            @clear="onSearchClear"
          >
            <template #prefix>
              <el-icon><component :is="Search" /></el-icon>
            </template>
          </el-input>
          <el-select v-model="filterIndustry" placeholder="行业" clearable multiple collapse-tags style="width: 160px;">
            <el-option v-for="opt in industryFilterOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
          </el-select>
          <el-select v-model="filterRegion" placeholder="区域" clearable multiple collapse-tags style="width: 140px;">
            <el-option v-for="opt in regionFilterOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
          </el-select>
          <el-select v-model="filterReturnReason" placeholder="退回原因" clearable style="width: 140px;">
            <el-option v-for="opt in returnReasonOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
          </el-select>
          <el-button @click="resetFilters">重置筛选</el-button>
        </div>
      </el-card>
    </div>

    <div class="pool-container">
        <div class="stats-row">
          <div
            class="stat-card"
            :class="{ clickable: true, active: activeFilter === 'available' }"
            @click="filterByStatus('available')"
          >
            <div class="stat-icon" :style="activeFilter === 'available' ? 'background: #4A7CF7; color: white;' : 'background: #EBF0FF; color: #4A7CF7;'">
              <el-icon size="18"><component :is="Collection" /></el-icon>
            </div>
            <div class="stat-body">
              <span class="stat-value">{{ statistics.available }}</span>
              <span class="stat-label">待认领</span>
            </div>
          </div>
          <div
            class="stat-card"
            :class="{ clickable: true, active: activeFilter === 'cooling' }"
            @click="filterByStatus('cooling')"
          >
            <div class="stat-icon" :style="activeFilter === 'cooling' ? 'background: #F57C00; color: white;' : 'background: #FFF3E0; color: #F57C00;'">
              <el-icon size="18"><component :is="Clock" /></el-icon>
            </div>
            <div class="stat-body">
              <span class="stat-value">{{ statistics.cooling }}</span>
              <span class="stat-label">冷却中</span>
            </div>
          </div>
          <div
            class="stat-card"
            :class="{ clickable: true, active: activeFilter === 'todayNew' }"
            @click="filterByStatus('todayNew')"
          >
            <div class="stat-icon" :style="activeFilter === 'todayNew' ? 'background: #2E7D32; color: white;' : 'background: #E8F5E9; color: #2E7D32;'">
              <el-icon size="18"><component :is="Plus" /></el-icon>
            </div>
            <div class="stat-body">
              <span class="stat-value">{{ statistics.todayNew }}</span>
              <span class="stat-label">今日新入</span>
            </div>
          </div>
          <div
            class="stat-card"
            :class="{ clickable: true, active: activeFilter === 'todayClaimed' }"
            @click="filterByStatus('todayClaimed')"
          >
            <div class="stat-icon" :style="activeFilter === 'todayClaimed' ? 'background: #7B1FA2; color: white;' : 'background: #F3E8FD; color: #7B1FA2;'">
              <el-icon size="18"><component :is="CircleCheck" /></el-icon>
            </div>
            <div class="stat-body">
              <span class="stat-value">{{ statistics.todayClaimed }}</span>
              <span class="stat-label">今日认领</span>
            </div>
          </div>
        </div>

        <div class="toolbar">
          <div class="toolbar-left">
            <el-button type="primary" :disabled="selectedCustomers.length === 0" @click="openBatchClaimDialog">
              批量认领（{{ selectedCustomers.length }}）
            </el-button>
            <span class="claim-limit-text">当前名下 <strong>{{ myClientCount }}</strong> / 上限 <strong>{{ claimLimit }}</strong> 个，余量 <strong>{{ claimLimit - myClientCount }}</strong></span>
          </div>
          <div class="toolbar-right">
            <el-text type="info" size="small">共 {{ totalRecords }} 条记录</el-text>
          </div>
        </div>

        <el-card class="section-card list-card" shadow="never">
          <el-table
            :data="customerList"
            stripe
            v-loading="loading"
            @selection-change="onSelectionChange"
            empty-text="暂无公共池客户"
            style="width: 100%;"
          >
            <el-table-column type="selection" width="50" :selectable="isSelectable" />
            <el-table-column prop="name" label="企业名称" min-width="200">
              <template #default="{ row }">
                <el-link type="primary" @click="goToDetail(row)">{{ row.name }}</el-link>
              </template>
            </el-table-column>
            <el-table-column prop="industry" label="行业" width="120" />
            <el-table-column label="区域" width="100">
              <template #default="{ row }">{{ getRegion(row.address) }}</template>
            </el-table-column>
            <el-table-column prop="returnReason" label="退回原因" width="150">
              <template #default="{ row }">{{ row.returnReason || '-' }}</template>
            </el-table-column>
            <el-table-column label="入池时间" width="120" sortable="custom" prop="poolEntryDate">
              <template #default="{ row }">{{ formatDate(row.poolEntryDate) }}</template>
            </el-table-column>
            <el-table-column label="状态" width="140" align="center">
              <template #default="{ row }">
                <template v-if="row.isCooling">
                  <el-tag type="warning" size="small" effect="dark">冷却中</el-tag>
                  <div class="cooling-hint">{{ formatDate(row.coolingEndDate) }}</div>
                </template>
                <el-tag v-else type="success" size="small">可认领</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120" align="center">
              <template #default="{ row }">
                <el-button
                  v-if="!row.isCooling"
                  type="primary"
                  size="small"
                  @click="openSingleClaimDialog(row)"
                >
                  认领
                </el-button>
                <el-button v-else type="info" size="small" disabled>冷却中</el-button>
              </template>
            </el-table-column>
          </el-table>

          <div class="pagination-row">
            <el-pagination
              v-model:current-page="currentPage"
              v-model:page-size="pageSize"
              :page-sizes="[10, 20, 50, 100]"
              :total="totalRecords"
              background
              layout="total, sizes, prev, pager, next, jumper"
              @current-change="loadCustomers"
              @size-change="loadCustomers"
            />
          </div>
        </el-card>
      </div>

      <el-dialog
        v-model="showClaimDialog"
        :title="isBatchClaim ? '确认批量认领客户' : '确认认领客户'"
        width="640px"
        :close-on-click-modal="false"
      >
        <div class="claim-dialog-body">
          <div class="claim-info-section">
            <p class="claim-info-text">您即将认领以下客户，认领后您将作为主要跟进人：</p>
            <el-table :data="claimTargetList" size="small" max-height="200" style="margin-top: 12px;">
              <el-table-column prop="name" label="企业名称" min-width="180" />
              <el-table-column prop="industry" label="行业" width="100" />
              <el-table-column label="区域" width="80">
                <template #default="{ row }">{{ getRegion(row.address) }}</template>
              </el-table-column>
              <el-table-column prop="returnReason" label="退回原因" width="120">
                <template #default="{ row }">{{ row.returnReason || '-' }}</template>
              </el-table-column>
            </el-table>
            <div class="claim-summary">
              <span>认领客户数：<strong>{{ claimTargetList.length }}</strong> 个</span>
              <span>当前名下客户：<strong>{{ myClientCount }}</strong> 个</span>
              <span>认领后：<strong>{{ myClientCount + claimTargetList.length }}</strong> 个（上限 {{ claimLimit }} 个，余量 {{ claimLimit - myClientCount - claimTargetList.length }}）</span>
            </div>
          </div>

          <el-alert type="warning" :closable="false" show-icon class="claim-rules-alert">
            <template #title>
              <div class="rules-text">
                <p>认领规则说明：</p>
                <p>· 认领后进入 15 天保护期，他人不可认领</p>
                <p>· 保护期内完成有效拜访，保护期自动顺延 15 天</p>
                <p>· 保护期内标记"意向强烈"，顺延 30 天</p>
                <p>· 保护期上限 90 天，到期未动作自动退回公共池</p>
                <p>· 退回后进入 7 天冷却期，冷却期内不可再次认领</p>
              </div>
            </template>
          </el-alert>

          <div class="claim-remark">
            <el-input v-model="claimRemark" placeholder="认领备注（选填）" />
          </div>
        </div>

        <template #footer>
          <el-button @click="showClaimDialog = false">取消</el-button>
          <el-button type="primary" @click="executeClaim" :loading="claiming">确认认领</el-button>
        </template>
      </el-dialog>

      <el-dialog v-model="showClaimResult" title="认领结果" width="520px" :close-on-click-modal="false">
        <div class="claim-result-body">
          <el-result v-if="claimResultType === 'success'" icon="success" title="认领成功" :sub-title="'成功认领 ' + claimSuccessCount + ' 个客户，保护期至 ' + protectionEndDate">
            <template #extra>
              <el-button type="primary" @click="goToMyCustomers">查看认领客户</el-button>
              <el-button @click="closeClaimResult">留在当前页面</el-button>
            </template>
          </el-result>
          <el-result v-else-if="claimResultType === 'partial'" icon="warning" title="部分认领成功" :sub-title="'成功 ' + claimSuccessCount + ' 个，失败 ' + claimFailList.length + ' 个'">
            <template #sub-title>
              <span>成功 {{ claimSuccessCount }} 个，失败 {{ claimFailList.length }} 个</span>
            </template>
            <template #extra>
              <div class="fail-detail">
                <div v-for="item in claimFailList" :key="item.customerId || item.name" class="fail-item">
                  <span>{{ item.customerName || item.name || '未知' }}</span>
                  <span class="fail-reason">{{ item.reason }}</span>
                </div>
              </div>
              <div style="margin-top: 12px;">
                <el-button type="primary" @click="goToMyCustomers">查看成功认领客户</el-button>
                <el-button @click="closeClaimResult">留在当前页面</el-button>
              </div>
            </template>
          </el-result>
          <el-result v-else icon="error" title="认领失败" sub-title="无法完成认领操作">
            <template #sub-title>
              <div class="fail-detail">
                <div v-for="item in claimFailList" :key="item.customerId || item.name" class="fail-item">
                  <span>{{ item.customerName || item.name || '全部' }}</span>
                  <span class="fail-reason">{{ item.reason }}</span>
                </div>
              </div>
            </template>
            <template #extra>
              <el-button type="primary" @click="showClaimResult = false">知道了</el-button>
            </template>
          </el-result>
        </div>
      </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Collection, Clock, Plus, CircleCheck, Search
} from '@element-plus/icons-vue'
import api from '../utils/api.js'

var router = useRouter()

var customerList = ref([])
var loading = ref(false)
var totalRecords = ref(0)
var currentPage = ref(1)
var pageSize = ref(10)
var searchKeyword = ref('')
var filterIndustry = ref([])
var filterRegion = ref([])
var filterReturnReason = ref('')
var activeFilter = ref('')

var statistics = ref({ available: 0, cooling: 0, todayNew: 0, todayClaimed: 0 })
var myClientCount = ref(0)
var claimLimit = ref(50)

var selectedCustomers = ref([])
var showClaimDialog = ref(false)
var isBatchClaim = ref(false)
var claimTargetList = ref([])
var claimRemark = ref('')
var claiming = ref(false)

var showClaimResult = ref(false)
var claimResultType = ref('success')
var claimSuccessCount = ref(0)
var claimFailList = ref([])
var protectionEndDate = ref('')

var industryFilterOptions = [
  { value: '制造业', label: '制造业' },
  { value: '汽车制造', label: '汽车制造' },
  { value: '电气设备', label: '电气设备' },
  { value: '机械制造', label: '机械制造' },
  { value: '塑料制品', label: '塑料制品' },
  { value: '印刷包装', label: '印刷包装' },
  { value: '食品加工', label: '食品加工' },
  { value: '农业', label: '农业' },
  { value: '旅游服务', label: '旅游服务' },
  { value: '眼镜制造', label: '眼镜制造' },
  { value: '商务服务', label: '商务服务' },
  { value: '投资管理', label: '投资管理' },
  { value: '贸易', label: '贸易' },
  { value: '物流运输', label: '物流运输' },
  { value: '新材料', label: '新材料' }
]

var regionFilterOptions = [
  { value: '龙湾', label: '龙湾区' },
  { value: '瑞安', label: '瑞安市' },
  { value: '乐清', label: '乐清市' },
  { value: '永嘉', label: '永嘉县' },
  { value: '平阳', label: '平阳县' },
  { value: '苍南', label: '苍南县' },
  { value: '洞头', label: '洞头区' },
  { value: '文成', label: '文成县' },
  { value: '泰顺', label: '泰顺县' },
  { value: '瓯海', label: '瓯海区' },
  { value: '鹿城', label: '鹿城区' },
  { value: '龙港', label: '龙港市' }
]

var returnReasonOptions = [
  { value: '连续30天无有效拜访', label: '连续30天无有效拜访' },
  { value: '保护期到期未跟进', label: '保护期到期未跟进' },
  { value: '客户状态标记为已流失', label: '客户状态标记为已流失' }
]

function formatDate(dt) {
  if (!dt) return '-'
  if (typeof dt === 'string') return dt.slice(0, 10)
  return new Date(dt).toISOString().slice(0, 10)
}

function getRegion(address) {
  if (!address) return '-'
  var regions = ['龙湾', '瑞安', '乐清', '永嘉', '平阳', '苍南', '洞头', '文成', '泰顺', '瓯海', '鹿城', '龙港']
  for (var i = 0; i < regions.length; i++) {
    if (address.indexOf(regions[i]) !== -1) return regions[i]
  }
  return address.slice(0, 6)
}

async function loadCustomers() {
  loading.value = true
  try {
    var params = new URLSearchParams()
    params.set('page', currentPage.value)
    params.set('pageSize', pageSize.value)

    if (activeFilter.value) {
      params.set('status', activeFilter.value)
    }
    if (searchKeyword.value) {
      params.set('keyword', searchKeyword.value)
    }
    if (filterIndustry.value.length > 0) {
      params.set('industry', filterIndustry.value[0])
    }
    if (filterRegion.value.length > 0) {
      params.set('region', filterRegion.value[0])
    }
    if (filterReturnReason.value) {
      params.set('returnReason', filterReturnReason.value)
    }

    var response = await api.get('/pool/public?' + params.toString())
    customerList.value = response.items || []
    totalRecords.value = response.total || 0
  } catch (error) {
    console.error('Failed to load customers:', error)
    ElMessage.error('加载客户列表失败: ' + (error.message || '未知错误'))
    customerList.value = []
    totalRecords.value = 0
  } finally {
    loading.value = false
  }
}

async function loadStatistics() {
  try {
    var response = await api.get('/pool/statistics')
    statistics.value = {
      available: response.availableCount || 0,
      cooling: response.coolingCount || 0,
      todayNew: response.todayNewInPool || 0,
      todayClaimed: response.claimedToday || 0
    }
  } catch (error) {
    console.error('Failed to load statistics:', error)
  }
}

async function loadMyStatistics() {
  try {
    var response = await api.get('/pool/my/statistics')
    myClientCount.value = response.myClientCount || 0
    claimLimit.value = response.claimLimit || 50
  } catch (error) {
    console.error('Failed to load my statistics:', error)
  }
}

function refreshAll() {
  loadCustomers()
  loadStatistics()
  loadMyStatistics()
}

function isSelectable(row) {
  return !row.isCooling
}

function onSelectionChange(selection) {
  selectedCustomers.value = selection
}

function onSearchInput() {
  currentPage.value = 1
  loadCustomers()
}

function onSearchClear() {
  searchKeyword.value = ''
  currentPage.value = 1
  loadCustomers()
}

function resetFilters() {
  searchKeyword.value = ''
  filterIndustry.value = []
  filterRegion.value = []
  filterReturnReason.value = ''
  activeFilter.value = ''
  currentPage.value = 1
  loadCustomers()
}

function filterByStatus(status) {
  if (activeFilter.value === status) {
    activeFilter.value = ''
  } else {
    activeFilter.value = status
  }
  searchKeyword.value = ''
  filterIndustry.value = []
  filterRegion.value = []
  filterReturnReason.value = ''
  currentPage.value = 1
  loadCustomers()
}

function goToDetail(row) {
  router.push('/pool/public/customer/' + row.id)
}

function openSingleClaimDialog(customer) {
  isBatchClaim.value = false
  claimTargetList.value = [customer]
  claimRemark.value = ''
  showClaimDialog.value = true
}

function openBatchClaimDialog() {
  isBatchClaim.value = true
  claimTargetList.value = selectedCustomers.value.slice()
  claimRemark.value = ''
  showClaimDialog.value = true
}

async function executeClaim() {
  if (myClientCount.value + claimTargetList.value.length > claimLimit.value) {
    showClaimDialog.value = false
    claimResultType.value = 'error'
    claimFailList.value = [{ name: '全部', reason: '认领后达 ' + (myClientCount.value + claimTargetList.value.length) + ' 个，超出上限 ' + claimLimit.value + ' 个' }]
    claimSuccessCount.value = 0
    showClaimResult.value = true
    return
  }

  claiming.value = true

  try {
    if (isBatchClaim.value) {
      var customerIds = claimTargetList.value.map(function(c) { return c.id })
      var response = await api.post('/pool/claim/batch', {
        customerIds: customerIds,
        remark: claimRemark.value || ''
      })

      claimSuccessCount.value = response.successCount || 0
      claimFailList.value = (response.failList || []).map(function(f) {
        return { name: f.customerName || '未知', reason: f.reason }
      })

      if (claimSuccessCount.value > 0 && claimFailList.value.length > 0) {
        claimResultType.value = 'partial'
      } else if (claimSuccessCount.value > 0) {
        claimResultType.value = 'success'
      } else {
        claimResultType.value = 'error'
      }
    } else {
      var customerId = claimTargetList.value[0].id
      var claimResponse = await api.post('/pool/claim/' + customerId)
      claimSuccessCount.value = 1
      claimFailList.value = []
      claimResultType.value = 'success'

      if (claimResponse && claimResponse.protectionEndDate) {
        protectionEndDate.value = formatDate(claimResponse.protectionEndDate)
      } else {
        var expire = new Date()
        expire.setDate(expire.getDate() + 15)
        protectionEndDate.value = expire.toISOString().slice(0, 10)
      }
    }

    myClientCount.value += claimSuccessCount.value
    selectedCustomers.value = []
  } catch (error) {
    claimResultType.value = 'error'
    claimSuccessCount.value = 0
    claimFailList.value = [{ name: '全部', reason: error.message || '认领失败，请稍后重试' }]
    ElMessage.error(error.message || '认领失败')
  } finally {
    claiming.value = false
    showClaimDialog.value = false
    showClaimResult.value = true
    refreshAll()
  }
}

function closeClaimResult() {
  showClaimResult.value = false
}

function goToMyCustomers() {
  showClaimResult.value = false
  router.push('/')
}

onMounted(function() {
  refreshAll()
})
</script>

<style scoped>
.page-content {
  height: 100%;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 24px;
  background: white;
  border-bottom: 1px solid var(--border-color);
  flex-shrink: 0;
}

.header-left h1 {
  margin: 0;
  font-size: 18px;
  color: var(--text-primary);
}

.header-desc {
  margin: 4px 0 0;
  font-size: 12px;
  color: var(--text-hint);
}

.filter-bar-wrapper {
  position: sticky;
  top: 0;
  z-index: 100;
  background: var(--bg-color);
  padding: 8px 24px;
  border-bottom: 1px solid var(--border-color);
  flex-shrink: 0;
}

.filter-bar {
  margin: 0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.pool-container {
  flex: 1;
  padding: 16px 24px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.stats-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
}

.stat-card {
  background: white;
  border-radius: var(--radius-sm);
  padding: 12px 16px;
  display: flex;
  align-items: center;
  gap: 12px;
  box-shadow: var(--shadow-sm);
  border-left: 3px solid var(--primary-color);
}

.stat-card.clickable {
  cursor: pointer;
  transition: all 0.15s ease;
}

.stat-card.clickable:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}

.stat-card.active {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.12);
  transform: translateY(-2px);
}

.stat-icon {
  width: 32px;
  height: 32px;
  border-radius: var(--radius-xs);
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
  font-size: 20px;
  font-weight: 600;
  color: var(--text-primary);
  line-height: 1.2;
}

.stat-label {
  font-size: 12px;
  color: var(--text-hint);
  margin-top: 1px;
}

.section-card {
  border-radius: var(--radius-md);
}

.filter-row {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.toolbar-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.claim-limit-text {
  font-size: 13px;
  color: var(--text-secondary);
}

.claim-limit-text strong {
  color: var(--primary-color);
}

.cooling-hint {
  font-size: 11px;
  color: var(--warning-color);
  margin-top: 2px;
}

.pagination-row {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.claim-dialog-body {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.claim-info-text {
  font-size: 14px;
  color: var(--text-secondary);
  margin: 0;
}

.claim-summary {
  display: flex;
  gap: 24px;
  margin-top: 12px;
  font-size: 13px;
  color: var(--text-secondary);
}

.claim-summary strong {
  color: var(--primary-color);
}

.claim-rules-alert {
  margin-top: 4px;
}

.rules-text p {
  margin: 0;
  line-height: 1.8;
  font-size: 13px;
}

.claim-remark {
  margin-top: 4px;
}

.claim-result-body {
  padding: 0 20px;
}

.fail-detail {
  text-align: left;
  margin: 8px 0;
}

.fail-item {
  display: flex;
  justify-content: space-between;
  padding: 6px 0;
  border-bottom: 1px solid var(--border-color);
  font-size: 13px;
}

.fail-reason {
  color: var(--danger-color);
}
</style>
