<template>
  <div class="page-container">
    <main class="main-content">
      <!-- 顶栏 -->
      <header class="header">
        <div class="back-btn" @click="goBack">
          <el-icon><ArrowLeft /></el-icon>
          <span>返回</span>
        </div>
        <div class="header-title">
          <h1>客户360视图</h1>
        </div>
        <div class="header-actions">
          <el-button type="primary" size="small" @click="handleEditInfo" class="header-edit-btn">
            <el-icon><Edit /></el-icon>
            <span>编辑信息</span>
          </el-button>
        </div>
      </header>

      <!-- 加载状态 -->
      <div v-if="loading" class="loading-container">
        <el-icon class="loading-icon"><Loading /></el-icon>
        <span>加载中...</span>
      </div>

      <!-- 错误状态 -->
      <div v-else-if="loadError" class="error-container">
        <el-icon class="error-icon"><WarningFilled /></el-icon>
        <p>{{ loadError }}</p>
        <el-button type="primary" @click="loadCustomerProfile">重新加载</el-button>
      </div>

      <!-- 双栏布局 -->
      <div v-else class="detail-layout">
        <!-- ===== 左侧面板 ===== -->
        <aside class="left-panel">
          <!-- 客户头像区 -->
          <div class="profile-card">
            <div class="profile-gradient-bar"></div>
            <div class="profile-body">
              <div class="profile-type-row">
                <el-tag
                  :type="isBankCustomer ? 'success' : 'warning'"
                  size="small"
                  class="customer-type-tag"
                >
                  {{ isBankCustomer ? '本行客户' : '外部客户' }}
                </el-tag>
                <el-tag
                  :type="statusTagType"
                  size="small"
                  effect="plain"
                >
                  {{ statusLabel }}
                </el-tag>
              </div>
              <h2 class="profile-name">
                {{ basicInfo.customerName || '--' }}
              </h2>
              <p v-if="basicInfo.shortName" class="profile-short-name">{{ basicInfo.shortName }}</p>
              <div class="profile-tags">
                <span v-if="basicInfo.industry" class="profile-tag-item">{{ basicInfo.industry }}</span>
                <span v-if="basicInfo.region" class="profile-tag-item">{{ basicInfo.region }}</span>
              </div>
              <div v-if="basicInfo.address" class="profile-address">
                <el-icon><Location /></el-icon>
                <span>{{ basicInfo.address }}</span>
              </div>
            </div>
          </div>

          <!-- 关键信息 -->
          <div class="info-card">
            <div class="info-card-title">关键信息</div>
            <div class="key-info-list">
              <div class="key-info-row">
                <span class="key-label">合作状态</span>
                <span class="key-value">{{ statusLabel }}</span>
              </div>
              <div class="key-info-row">
                <span class="key-label">负责经理</span>
                <span class="key-value">{{ basicInfo.managerName || '--' }}</span>
              </div>
              <div class="key-info-row">
                <span class="key-label">所属机构</span>
                <span class="key-value">{{ basicInfo.orgName || '--' }}</span>
              </div>
              <div class="key-info-row">
                <span class="key-label">客户来源</span>
                <span class="key-value">{{ basicInfo.source || '--' }}</span>
              </div>
              <div class="key-info-row">
                <span class="key-label">客户编号</span>
                <span class="key-value mono">{{ basicInfo.customerNo || '--' }}</span>
              </div>
            </div>
          </div>

          <!-- 联系人 -->
          <div class="info-card">
            <div class="info-card-title">联系人</div>
            <div class="key-info-list">
              <div class="key-info-row">
                <span class="key-label">姓名</span>
                <span class="key-value">{{ basicInfo.contactName || '--' }}</span>
              </div>
              <div class="key-info-row contact-phone-row" @click="handleCall">
                <span class="key-label">电话</span>
                <span class="key-value phone-value">
                  {{ maskPhone(basicInfo.contactPhone) }}
                  <el-icon class="phone-icon"><Phone /></el-icon>
                </span>
              </div>
              <div class="key-info-row">
                <span class="key-label">职位</span>
                <span class="key-value">{{ basicInfo.contactPosition || '--' }}</span>
              </div>
            </div>
          </div>

          <!-- 快捷操作 - 移动端显示 -->
          <div class="quick-actions mobile-only">
            <el-button type="primary" @click="handleCall" class="action-btn">
              <el-icon><Phone /></el-icon>
              拨打电话
            </el-button>
            <el-button type="success" plain @click="handleNavigate" class="action-btn">
              <el-icon><Position /></el-icon>
              导航至此
            </el-button>
            <el-button type="info" plain @click="handleAddVisit" class="action-btn">
              <el-icon><Calendar /></el-icon>
              新增拜访
            </el-button>
          </div>
        </aside>

        <!-- ===== 右侧主内容区 ===== -->
        <section class="right-content">
          <!-- Tab导航 -->
          <div class="tab-nav">
            <div
              v-for="tab in visibleTabs"
              :key="tab.key"
              :class="['tab-item', { active: activeTab === tab.key }]"
              @click="activeTab = tab.key"
            >
              {{ tab.label }}
            </div>
          </div>

          <!-- 基本信息 Tab -->
          <div v-show="activeTab === 'basic'" class="tab-panel">
            <div class="section-header">
              <h2>基本信息</h2>
              <div class="section-actions">
                <el-button v-if="!isEditing" size="small" @click="startEdit" class="section-edit-btn">
                  <el-icon><Edit /></el-icon> 编辑
                </el-button>
                <template v-if="isEditing">
                  <el-button type="primary" size="small" @click="saveEdit" class="section-save-btn">保存</el-button>
                  <el-button size="small" @click="cancelEdit" class="section-cancel-btn">取消</el-button>
                </template>
              </div>
            </div>

            <!-- 编辑模式 -->
            <div v-if="isEditing" class="edit-form">
              <el-form :model="editForm" label-width="120px" label-position="right">
                <div class="form-group">
                  <div class="form-group-title">基础信息</div>
                  <el-form-item v-if="!isBankCustomer" label="企业名称">
                    <el-input v-model="editForm.customerName" />
                  </el-form-item>
                  <el-form-item v-if="!isBankCustomer" label="企业简称">
                    <el-input v-model="editForm.shortName" />
                  </el-form-item>
                  <el-form-item label="所属行业">
                    <el-select v-model="editForm.industry" :disabled="isBankCustomer">
                      <el-option label="制造业" value="制造业" />
                      <el-option label="贸易" value="贸易" />
                      <el-option label="科技" value="科技" />
                      <el-option label="建筑" value="建筑" />
                      <el-option label="服务业" value="服务业" />
                    </el-select>
                  </el-form-item>
                  <el-form-item label="所属区域">
                    <el-select v-model="editForm.region" :disabled="isBankCustomer">
                      <el-option label="鹿城区" value="鹿城区" />
                      <el-option label="龙湾区" value="龙湾区" />
                      <el-option label="瓯海区" value="瓯海区" />
                    </el-select>
                  </el-form-item>
                  <el-form-item label="详细地址">
                    <el-input v-model="editForm.address" />
                  </el-form-item>
                </div>
                <div class="form-group">
                  <div class="form-group-title">联系人</div>
                  <el-form-item label="联系人姓名">
                    <el-input v-model="editForm.contactName" />
                  </el-form-item>
                  <el-form-item label="联系人电话">
                    <el-input v-model="editForm.contactPhone" />
                  </el-form-item>
                  <el-form-item label="联系人职位">
                    <el-input v-model="editForm.contactPosition" />
                  </el-form-item>
                </div>
                <div v-if="!isBankCustomer" class="form-group">
                  <div class="form-group-title">工商信息</div>
                  <el-form-item label="信用代码">
                    <el-input v-model="editForm.creditCode" />
                  </el-form-item>
                  <el-form-item label="法定代表人">
                    <el-input v-model="editForm.legalPerson" />
                  </el-form-item>
                  <el-form-item label="注册资本(万元)">
                    <el-input v-model="editForm.registeredCapital" />
                  </el-form-item>
                  <el-form-item label="成立日期">
                    <el-date-picker v-model="editForm.establishDate" type="date" value-format="YYYY-MM-DD" />
                  </el-form-item>
                </div>
                <div class="form-group">
                  <div class="form-group-title">管理信息</div>
                  <el-form-item label="合作状态">
                    <el-select v-model="editForm.status">
                      <el-option label="活跃客户" value="active" />
                      <el-option label="非活跃客户" value="inactive" />
                      <el-option v-if="!isBankCustomer" label="潜在客户" value="potential" />
                    </el-select>
                  </el-form-item>
                  <el-form-item v-if="!isBankCustomer" label="客户来源">
                    <el-select v-model="editForm.source">
                      <el-option label="上门" value="上门" />
                      <el-option label="转介绍" value="转介绍" />
                      <el-option label="活动获客" value="活动获客" />
                      <el-option label="公池认领" value="公池认领" />
                    </el-select>
                  </el-form-item>
                </div>
              </el-form>
            </div>

            <!-- 查看模式 -->
            <div v-else class="info-groups">
              <!-- 基础信息 -->
              <div class="info-group">
                <div class="info-group-title">基础信息</div>
                <div class="info-grid-2col">
                  <div class="info-item">
                    <span class="label">企业名称</span>
                    <span class="value">{{ basicInfo.customerName || '--' }}</span>
                  </div>
                  <div class="info-item">
                    <span class="label">企业简称</span>
                    <span class="value">{{ basicInfo.shortName || '--' }}</span>
                  </div>
                  <div class="info-item">
                    <span class="label">所属行业</span>
                    <span class="value">{{ basicInfo.industry || '--' }}</span>
                  </div>
                  <div class="info-item">
                    <span class="label">所属区域</span>
                    <span class="value">{{ basicInfo.region || '--' }}</span>
                  </div>
                  <div class="info-item span-full">
                    <span class="label">详细地址</span>
                    <span class="value">{{ basicInfo.address || '--' }}</span>
                  </div>
                </div>
              </div>

              <!-- 工商信息 -->
              <div class="info-group">
                <div class="info-group-title">工商信息</div>
                <div class="info-grid-2col">
                  <div class="info-item">
                    <span class="label">统一社会信用代码</span>
                    <span class="value mono">{{ maskCreditCode(basicInfo.creditCode) }}</span>
                  </div>
                  <div class="info-item">
                    <span class="label">法定代表人</span>
                    <span class="value">{{ getFieldValue(basicInfo.legalPerson) }}</span>
                  </div>
                  <div class="info-item">
                    <span class="label">注册资本</span>
                    <span class="value">{{ formatCapital(basicInfo.registeredCapital) }}</span>
                  </div>
                  <div class="info-item">
                    <span class="label">成立日期</span>
                    <span class="value">{{ getFieldValue(basicInfo.establishDate) }}</span>
                  </div>
                </div>
              </div>

              <!-- 管理信息 -->
              <div class="info-group">
                <div class="info-group-title">管理信息</div>
                <div class="info-grid-2col">
                  <div class="info-item">
                    <span class="label">客户编号</span>
                    <span class="value mono">{{ basicInfo.customerNo || '--' }}</span>
                  </div>
                  <div class="info-item">
                    <span class="label">客户来源</span>
                    <span class="value">{{ basicInfo.source || '--' }}</span>
                  </div>
                  <div class="info-item">
                    <span class="label">负责经理</span>
                    <span class="value">{{ basicInfo.managerName || '--' }}</span>
                  </div>
                  <div class="info-item">
                    <span class="label">所属机构</span>
                    <span class="value">{{ basicInfo.orgName || '--' }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- 产品持有 Tab（仅行内客户） -->
          <div v-show="activeTab === 'products'" class="tab-panel">
            <div class="section-header">
              <h2>产品持有</h2>
            </div>
            <div v-if="productList.length === 0" class="empty-state">
              <el-icon><Document /></el-icon>
              <span>暂无产品持有记录</span>
            </div>
            <div v-else>
              <!-- 产品统计卡片 -->
              <div class="product-stat-cards">
                <div
                  v-for="typeItem in productStatCards"
                  :key="typeItem.type"
                  class="stat-card"
                  :class="typeItem.cssClass"
                >
                  <div class="stat-card-icon">{{ typeItem.icon }}</div>
                  <div class="stat-card-info">
                    <div class="stat-card-label">{{ typeItem.label }}</div>
                    <div class="stat-card-value">{{ formatAmount(typeItem.amount) }}</div>
                  </div>
                </div>
              </div>
              <!-- 产品表格 -->
              <el-table :data="productList" style="width: 100%" class="product-table">
                <el-table-column label="产品类型" width="120">
                  <template #default="scope">
                    <el-tag :type="getProductTagType(scope.row.productType)" size="small">
                      {{ productTypeLabel(scope.row.productType) }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="productName" label="产品名称" min-width="150" />
                <el-table-column label="金额(元)" width="160">
                  <template #default="scope">
                    {{ formatAmount(scope.row.amount) }}
                  </template>
                </el-table-column>
                <el-table-column label="生效日期" width="120">
                  <template #default="scope">
                    {{ scope.row.startDate || '--' }}
                  </template>
                </el-table-column>
                <el-table-column label="到期日期" width="120">
                  <template #default="scope">
                    <span :class="{ 'expired-date': scope.row.status === 'expired' }">
                      {{ scope.row.endDate || '--' }}
                    </span>
                  </template>
                </el-table-column>
                <el-table-column label="状态" width="110">
                  <template #default="scope">
                    <el-tag :type="getProductStatusTagType(scope.row.status)" size="small">
                      {{ productStatusLabel(scope.row.status) }}
                    </el-tag>
                    <span v-if="isExpiringSoon(scope.row)" class="expiry-warning">即将到期</span>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </div>

          <!-- 拜访记录 Tab -->
          <div v-show="activeTab === 'visits'" class="tab-panel">
            <div class="section-header">
              <h2>拜访记录</h2>
              <el-button type="primary" size="small" @click="handleAddVisit">
                <el-icon><Plus /></el-icon>
                新增拜访
              </el-button>
            </div>
            <!-- 筛选栏 -->
            <div class="visit-filter">
              <el-select
                v-model="visitFilter.status"
                placeholder="拜访状态"
                clearable
                size="small"
                style="width: 120px;"
              >
                <el-option label="有意向" value="intention" />
                <el-option label="跟进中" value="follow_up" />
                <el-option label="已完成" value="completed" />
                <el-option label="已取消" value="cancelled" />
              </el-select>
              <el-select
                v-model="visitFilter.visitType"
                placeholder="拜访类型"
                clearable
                size="small"
                style="width: 120px;"
              >
                <el-option label="文字记录" value="text" />
                <el-option label="语音记录" value="audio" />
              </el-select>
              <el-date-picker
                v-model="visitFilter.dateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                size="small"
                value-format="YYYY-MM-DD"
                style="width: 240px;"
              />
              <el-button type="primary" size="small" @click="loadVisitRecords">查询</el-button>
              <el-button size="small" @click="resetVisitFilter">重置</el-button>
            </div>
            <div v-if="visitList.length === 0" class="empty-state">
              <el-icon><Calendar /></el-icon>
              <span>暂无拜访记录</span>
            </div>
            <div v-else class="visit-table-wrapper">
              <el-table :data="visitList" style="width: 100%" class="visit-table">
                <el-table-column label="拜访经理" width="100">
                  <template #default="scope">
                    {{ scope.row.managerName || '--' }}
                  </template>
                </el-table-column>
                <el-table-column label="拜访类型" width="100">
                  <template #default="scope">
                    <el-tag :type="scope.row.visitType === 'audio' ? 'success' : ''" size="small">
                      {{ scope.row.visitType === 'audio' ? '语音记录' : '文字记录' }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="拜访内容" min-width="200">
                  <template #default="scope">
                    <span class="visit-content-text" :title="scope.row.content">
                      {{ truncateContent(scope.row.content) }}
                    </span>
                  </template>
                </el-table-column>
                <el-table-column label="拜访状态" width="100">
                  <template #default="scope">
                    <el-tag :type="getVisitStatusTagType(scope.row.status)" size="small">
                      {{ visitStatusLabel(scope.row.status) }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="拜访时间" width="160">
                  <template #default="scope">
                    {{ formatVisitTime(scope.row) }}
                  </template>
                </el-table-column>
                <el-table-column label="下次拜访" width="120">
                  <template #default="scope">
                    <span :class="{ 'next-visit-soon': isNextVisitSoon(scope.row.nextVisitDate) }">
                      {{ scope.row.nextVisitDate || '--' }}
                    </span>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="80" fixed="right">
                  <template #default="scope">
                    <el-button link type="primary" size="small" @click="showVisitDetail(scope.row)">
                      详情
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
              <div class="visit-pagination">
                <el-pagination
                  v-model:current-page="visitPagination.page"
                  :page-size="visitPagination.pageSize"
                  :total="visitPagination.total"
                  layout="total, prev, pager, next"
                  @current-change="loadVisitRecords"
                />
              </div>
            </div>
          </div>
        </section>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  ArrowLeft, Plus, Calendar, Position, Edit, Document, Phone,
  Loading, WarningFilled, Location
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '../utils/api.js'

const router = useRouter()
const route = useRoute()

// 状态
const loading = ref(false)
const loadError = ref('')
const activeTab = ref('basic')
const isEditing = ref(false)
const customerId = ref(null)

// 基本信息
const basicInfo = ref({})
const editForm = ref({})

// 产品和拜访
const productList = ref([])
const productSummary = ref({})
const visitList = ref([])

// 拜访筛选和分页
const visitFilter = ref({ status: '', visitType: '', dateRange: null })
const visitPagination = ref({ page: 1, pageSize: 10, total: 0, totalPages: 0 })

// 计算属性
const isBankCustomer = computed(() => basicInfo.value.customerType === 'bank')

const visibleTabs = computed(() => {
  const tabs = [{ key: 'basic', label: '基本信息' }]
  if (isBankCustomer.value) {
    tabs.push({ key: 'products', label: '产品持有' })
  }
  tabs.push({ key: 'visits', label: '拜访记录' })
  return tabs
})

const statusLabel = computed(() => {
  const labels = { active: '活跃客户', inactive: '非活跃客户', potential: '潜在客户' }
  return labels[basicInfo.value.status] || basicInfo.value.status || '--'
})

const statusTagType = computed(() => {
  const types = { active: 'success', inactive: 'info', potential: 'warning' }
  return types[basicInfo.value.status] || 'info'
})

const productStatCards = computed(() => {
  const types = [
    { type: 'loan', label: '贷款', icon: '💰', cssClass: 'stat-loan' },
    { type: 'deposit', label: '存款', icon: '🏦', cssClass: 'stat-deposit' },
    { type: 'settlement', label: '结算', icon: '🔄', cssClass: 'stat-settlement' },
    { type: 'guarantee', label: '担保', icon: '🛡', cssClass: 'stat-guarantee' },
    { type: 'wealth', label: '理财', icon: '📈', cssClass: 'stat-wealth' }
  ]
  return types.filter(t => productSummary.value[t.type]).map(t => ({
    ...t,
    amount: productSummary.value[t.type]
  }))
})

// 初始化
onMounted(() => {
  customerId.value = route.params.id
  if (customerId.value) {
    loadCustomerProfile()
  }
})

// 数据加载
const loadCustomerProfile = async () => {
  loading.value = true
  loadError.value = ''
  try {
    const data = await api.get(`/customers/${customerId.value}/profile`)
    if (data) {
      basicInfo.value = data.basicInfo || {}
      productList.value = data.productList || []
      productSummary.value = data.productSummary || {}
      visitList.value = (data.visitList || []).map(v => ({
        ...v,
        managerName: basicInfo.value.managerName || '--'
      }))
    }
    await loadVisitRecords()
  } catch (error) {
    loadError.value = error.message || '加载客户信息失败，请稍后重试'
  } finally {
    loading.value = false
  }
}

const loadVisitRecords = async () => {
  try {
    const params = {
      page: visitPagination.value.page,
      pageSize: visitPagination.value.pageSize
    }
    if (visitFilter.value.status) params.status = visitFilter.value.status
    if (visitFilter.value.visitType) params.visitType = visitFilter.value.visitType
    if (visitFilter.value.dateRange && visitFilter.value.dateRange.length === 2) {
      params.startDate = visitFilter.value.dateRange[0]
      params.endDate = visitFilter.value.dateRange[1]
    }
    const data = await api.get(`/customers/${customerId.value}/visits`, { params })
    if (data) {
      visitList.value = (data.items || []).map(v => ({
        ...v,
        managerName: basicInfo.value.managerName || '--'
      }))
      visitPagination.value.total = data.total || 0
      visitPagination.value.totalPages = data.totalPages || 0
    }
  } catch (error) {
    console.error('加载拜访记录失败:', error)
  }
}

const resetVisitFilter = () => {
  visitFilter.value = { status: '', visitType: '', dateRange: null }
  visitPagination.value.page = 1
  loadVisitRecords()
}

// 编辑
const startEdit = () => {
  editForm.value = { ...basicInfo.value }
  isEditing.value = true
}

const cancelEdit = () => {
  isEditing.value = false
  editForm.value = {}
}

const saveEdit = async () => {
  try {
    const payload = {}
    const editableFields = ['address', 'longitude', 'latitude', 'contactName', 'contactPhone', 'contactPosition', 'status']
    if (!isBankCustomer.value) {
      editableFields.push('customerName', 'shortName', 'industry', 'region', 'creditCode', 'legalPerson', 'registeredCapital', 'establishDate', 'source')
    }
    editableFields.forEach(field => {
      if (editForm.value[field] !== undefined && editForm.value[field] !== basicInfo.value[field]) {
        payload[field] = editForm.value[field]
      }
    })
    if (Object.keys(payload).length === 0) {
      ElMessage.info('没有修改任何内容')
      isEditing.value = false
      return
    }
    await api.put(`/customers/${customerId.value}`, payload)
    ElMessage.success('信息更新成功')
    isEditing.value = false
    await loadCustomerProfile()
  } catch (error) {
    ElMessage.error(error.message || '更新失败，请稍后重试')
  }
}

// 操作
const handleEditInfo = () => {
  activeTab.value = 'basic'
  startEdit()
}

const handleAddVisit = () => {
  localStorage.setItem('selectedCustomer', JSON.stringify({
    id: customerId.value,
    name: basicInfo.value.customerName
  }))
  router.push('/visits')
}

const handleCall = () => {
  const phone = basicInfo.value.contactPhone
  if (!phone) {
    ElMessage.warning('暂无有效联系方式')
    return
  }
  window.location.href = `tel:${phone}`
}

const handleNavigate = () => {
  const address = basicInfo.value.address
  if (!address) {
    ElMessage.warning('暂无有效地址信息')
    return
  }
  ElMessage.info('正在打开导航...')
}

const goBack = () => {
  router.back()
}

const showVisitDetail = (visit) => {
  const content = visit.content || '未填写拜访内容'
  const audioInfo = visit.visitType === 'audio' && visit.audioUrl
    ? `\n语音时长：${formatDuration(visit.audioDuration)}`
    : ''
  ElMessageBox.alert(
    `拜访编号：${visit.visitNo || '--'}\n` +
    `拜访类型：${visit.visitType === 'audio' ? '语音记录' : '文字记录'}\n` +
    `拜访状态：${visitStatusLabel(visit.status)}\n` +
    `拜访时间：${formatVisitTime(visit)}\n` +
    `下次拜访：${visit.nextVisitDate || '--'}\n` +
    `备注：${visit.reminderNote || '--'}\n` +
    `拜访内容：${content}${audioInfo}`,
    '拜访详情',
    { confirmButtonText: '关闭' }
  )
}

// 工具函数
const maskPhone = (phone) => {
  if (!phone) return '--'
  return phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
}

const maskCreditCode = (code) => {
  if (!code) return '--'
  return code.length > 4 ? code.slice(0, -4) + '****' : code
}

const getFieldValue = (val) => {
  if (val === null || val === undefined || val === '') return '--'
  return val
}

const formatCapital = (val) => {
  if (val === null || val === undefined || val === '') return '--'
  const num = Number(val)
  if (isNaN(num)) return '--'
  return num.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 }) + '万元'
}

const formatAmount = (val) => {
  if (val === null || val === undefined || val === '') return '--'
  const num = Number(val)
  if (isNaN(num)) return '--'
  return num.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 }) + '元'
}

const truncateContent = (content) => {
  if (!content) return '未填写拜访内容'
  return content.length > 50 ? content.slice(0, 50) + '...' : content
}

const formatVisitTime = (visit) => {
  if (visit.visitTime) return visit.visitTime.replace('T', ' ')
  if (visit.visitDate) return visit.visitDate
  return '--'
}

const formatDuration = (seconds) => {
  if (!seconds) return '--'
  const m = Math.floor(seconds / 60)
  const s = seconds % 60
  return `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`
}

const isExpiringSoon = (product) => {
  if (!product.endDate || product.status !== 'active') return false
  const endDate = new Date(product.endDate)
  const now = new Date()
  const diffDays = Math.ceil((endDate - now) / (1000 * 60 * 60 * 24))
  return diffDays > 0 && diffDays <= 30
}

const isNextVisitSoon = (date) => {
  if (!date) return false
  const visitDate = new Date(date)
  const now = new Date()
  const diffDays = Math.ceil((visitDate - now) / (1000 * 60 * 60 * 24))
  return diffDays >= 0 && diffDays <= 3
}

// 标签映射
const productTypeLabel = (type) => {
  const labels = { loan: '贷款', deposit: '存款', settlement: '结算', guarantee: '担保', wealth: '理财' }
  return labels[type] || type || '--'
}

const productStatusLabel = (status) => {
  const labels = { active: '生效中', expired: '已到期', cancelled: '已注销' }
  return labels[status] || status || '--'
}

const visitStatusLabel = (status) => {
  const labels = { intention: '有意向', follow_up: '跟进中', completed: '已完成', cancelled: '已取消' }
  return labels[status] || status || '--'
}

const getProductTagType = (type) => {
  const types = { loan: 'danger', deposit: 'success', settlement: '', guarantee: 'warning', wealth: 'info' }
  return types[type] || ''
}

const getProductStatusTagType = (status) => {
  const types = { active: 'success', expired: 'info', cancelled: 'danger' }
  return types[status] || 'info'
}

const getVisitStatusTagType = (status) => {
  const types = { intention: 'warning', follow_up: '', completed: 'success', cancelled: 'info' }
  return types[status] || 'info'
}
</script>

<style scoped>
/* ===== 全局 ===== */
.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: #f5f6fa;
  min-height: 0;
}

.page-container {
  min-height: 100%;
}

/* ===== 顶栏 ===== */
.header {
  background: #fff;
  padding: 0 24px;
  height: 52px;
  display: flex;
  align-items: center;
  gap: 12px;
  border-bottom: 1px solid #e5e7eb;
  position: sticky;
  top: 0;
  z-index: 10;
  flex-shrink: 0;
}

.back-btn {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  cursor: pointer;
  color: #6b7280;
  padding: 5px 8px;
  border-radius: 6px;
  font-size: 13px;
  transition: background 0.15s, color 0.15s;
}

.back-btn:hover {
  background: #f3f4f6;
  color: #1a73e8;
}

.header-title h1 {
  font-size: 16px;
  color: #1f2937;
  margin: 0;
  font-weight: 600;
}

.header-actions {
  margin-left: auto;
}

.header-edit-btn {
  border-radius: 8px;
  font-weight: 500;
  letter-spacing: 0.3px;
  padding: 6px 16px;
}

.header-edit-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 2px 6px rgba(26, 115, 232, 0.35);
}

/* 区域操作按钮 */
.section-edit-btn {
  border-radius: 6px;
  color: #6b7280;
  border-color: #d1d5db;
  background: #fff;
  transition: all 0.15s;
}

.section-edit-btn:hover {
  color: #1a73e8;
  border-color: #1a73e8;
  background: #f0f5ff;
}

.section-save-btn {
  border-radius: 6px;
  font-weight: 500;
}

.section-cancel-btn {
  border-radius: 6px;
}

/* ===== 加载/错误 ===== */
.loading-container,
.error-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 24px;
  background: #fff;
  margin: 16px;
  border-radius: 12px;
  color: #9ca3af;
  gap: 12px;
}

.loading-icon {
  font-size: 32px;
  color: #1a73e8;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.error-container p {
  color: #dc2626;
  font-size: 14px;
}

/* ===== 双栏布局 ===== */
.detail-layout {
  display: flex;
  gap: 16px;
  padding: 16px 24px 24px;
  flex: 1;
  min-height: 0;
  align-items: flex-start;
}

/* ===== 左侧面板 ===== */
.left-panel {
  width: 320px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  gap: 12px;
  position: sticky;
  top: 68px;
}

/* 客户头像区 */
.profile-card {
  background: #fff;
  border-radius: 12px;
  border: 1px solid #e5e7eb;
  overflow: hidden;
}

.profile-gradient-bar {
  height: 4px;
  background: linear-gradient(90deg, #1565c0, #1e88e5, #42a5f5);
}

.profile-body {
  padding: 16px 18px;
}

.profile-type-row {
  display: flex;
  gap: 6px;
  margin-bottom: 10px;
}

.customer-type-tag {
  font-weight: 500;
}

.profile-name {
  font-size: 20px;
  font-weight: 700;
  color: #1f2937;
  margin: 0 0 4px;
  line-height: 1.3;
}

.profile-short-name {
  font-size: 13px;
  color: #6b7280;
  margin: 0 0 10px;
}

.profile-tags {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
  margin-bottom: 10px;
}

.profile-tag-item {
  display: inline-block;
  padding: 2px 10px;
  background: #f3f4f6;
  border-radius: 10px;
  font-size: 12px;
  color: #4b5563;
}

.profile-address {
  display: flex;
  align-items: flex-start;
  gap: 4px;
  font-size: 13px;
  color: #6b7280;
  line-height: 1.5;
}

.profile-address .el-icon {
  margin-top: 2px;
  flex-shrink: 0;
  color: #9ca3af;
}

/* 信息卡片 */
.info-card {
  background: #fff;
  border-radius: 12px;
  border: 1px solid #e5e7eb;
  padding: 14px 18px;
}

.info-card-title {
  font-size: 13px;
  font-weight: 600;
  color: #6b7280;
  margin-bottom: 10px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.key-info-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.key-info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 13px;
}

.key-label {
  color: #9ca3af;
  flex-shrink: 0;
}

.key-value {
  color: #1f2937;
  font-weight: 500;
  text-align: right;
  word-break: break-all;
}

.key-value.mono {
  font-family: 'SF Mono', 'Consolas', monospace;
  font-size: 12px;
  color: #6b7280;
}

.contact-phone-row {
  cursor: pointer;
  padding: 4px 0;
  border-radius: 4px;
  transition: background 0.12s;
}

.contact-phone-row:hover {
  background: #f8fafd;
}

.phone-value {
  color: #1a73e8;
  display: flex;
  align-items: center;
  gap: 4px;
}

.phone-icon {
  font-size: 14px;
  color: #1a73e8;
}

/* 快捷操作 */
.quick-actions {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.mobile-only {
  display: none;
}

@media (max-width: 768px) {
  .mobile-only {
    display: flex;
  }
}

.action-btn {
  width: 100%;
  justify-content: flex-start;
}

/* ===== 右侧主内容区 ===== */
.right-content {
  flex: 1;
  min-width: 0;
  background: #fff;
  border-radius: 12px;
  border: 1px solid #e5e7eb;
  overflow: hidden;
}

/* Tab导航 */
.tab-nav {
  display: flex;
  border-bottom: 1px solid #e5e7eb;
  padding: 0 4px;
  background: #fafbfc;
}

.tab-item {
  padding: 13px 20px;
  font-size: 14px;
  color: #6b7280;
  cursor: pointer;
  border-bottom: 2px solid transparent;
  margin-bottom: -1px;
  transition: color 0.2s, border-color 0.2s;
  font-weight: 500;
}

.tab-item:hover {
  color: #1a73e8;
}

.tab-item.active {
  color: #1a73e8;
  border-bottom-color: #1a73e8;
  font-weight: 600;
}

/* Tab面板 */
.tab-panel {
  padding: 0;
}

/* 区域标题 */
.section-header {
  padding: 14px 20px;
  border-bottom: 1px solid #e5e7eb;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.section-header h2 {
  margin: 0;
  font-size: 15px;
  color: #1f2937;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 8px;
}

.section-header h2::before {
  content: '';
  display: inline-block;
  width: 3px;
  height: 14px;
  background: #1a73e8;
  border-radius: 2px;
}

/* ===== 信息分组 ===== */
.info-groups {
  padding: 12px 0;
}

.info-group {
  margin-bottom: 4px;
}

.info-group:last-child {
  margin-bottom: 0;
}

.info-group-title {
  font-size: 12px;
  font-weight: 600;
  color: #9ca3af;
  padding: 8px 20px 6px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.info-grid-2col {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 0;
}

.info-item {
  display: flex;
  padding: 10px 20px;
  border-bottom: 1px solid #f3f4f6;
  transition: background 0.12s;
}

.info-item:hover {
  background: #f9fafb;
}

.info-item.span-full {
  grid-column: 1 / -1;
}

.info-item .label {
  font-size: 13px;
  color: #9ca3af;
  flex-shrink: 0;
  width: 120px;
  line-height: 1.5;
}

.info-item .value {
  font-size: 14px;
  color: #1f2937;
  word-break: break-all;
  line-height: 1.5;
  font-weight: 500;
}

.info-item .value.mono {
  font-family: 'SF Mono', 'Consolas', monospace;
  font-size: 13px;
  color: #6b7280;
  font-weight: 400;
}

/* ===== 编辑表单 ===== */
.edit-form {
  padding: 16px 20px;
}

.form-group {
  margin-bottom: 16px;
}

.form-group:last-child {
  margin-bottom: 0;
}

.form-group-title {
  font-size: 12px;
  font-weight: 600;
  color: #9ca3af;
  padding: 0 0 10px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  border-bottom: 1px solid #f3f4f6;
  margin-bottom: 12px;
}

/* ===== 产品统计卡片 ===== */
.product-stat-cards {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  gap: 12px;
  padding: 16px 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 16px;
  border-radius: 10px;
  border: 1px solid #e5e7eb;
  transition: box-shadow 0.15s;
}

.stat-card:hover {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.stat-card.stat-loan {
  background: linear-gradient(135deg, #fef2f2, #fff);
  border-color: #fecaca;
}

.stat-card.stat-deposit {
  background: linear-gradient(135deg, #f0fdf4, #fff);
  border-color: #bbf7d0;
}

.stat-card.stat-settlement {
  background: linear-gradient(135deg, #f0f9ff, #fff);
  border-color: #bae6fd;
}

.stat-card.stat-guarantee {
  background: linear-gradient(135deg, #fffbeb, #fff);
  border-color: #fde68a;
}

.stat-card.stat-wealth {
  background: linear-gradient(135deg, #faf5ff, #fff);
  border-color: #e9d5ff;
}

.stat-card-icon {
  font-size: 28px;
  flex-shrink: 0;
}

.stat-card-info {
  min-width: 0;
}

.stat-card-label {
  font-size: 12px;
  color: #6b7280;
  margin-bottom: 2px;
}

.stat-card-value {
  font-size: 15px;
  color: #1f2937;
  font-weight: 700;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* 产品表格 */
.product-table {
  border-top: 1px solid #e5e7eb;
}

/* ===== 过期/预警 ===== */
.expired-date {
  color: #dc2626;
  font-weight: 500;
}

.expiry-warning {
  display: inline-block;
  margin-left: 6px;
  font-size: 11px;
  color: #dc2626;
  background: #fef2f2;
  padding: 1px 8px;
  border-radius: 10px;
  font-weight: 500;
}

.next-visit-soon {
  color: #d97706;
  font-weight: 600;
}

/* ===== 拜访筛选 ===== */
.visit-filter {
  display: flex;
  gap: 8px;
  padding: 12px 20px;
  flex-wrap: wrap;
  border-bottom: 1px solid #e5e7eb;
  background: #fafbfc;
  align-items: center;
}

.visit-table-wrapper {
  padding: 0;
}

.visit-pagination {
  display: flex;
  justify-content: flex-end;
  padding: 12px 20px;
  border-top: 1px solid #e5e7eb;
}

/* ===== 空状态 ===== */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 60px 24px;
  color: #9ca3af;
  gap: 10px;
  font-size: 14px;
}

.empty-state .el-icon {
  font-size: 48px;
  opacity: 0.4;
}

/* ===== 响应式 ===== */
@media (max-width: 1200px) {
  .detail-layout {
    flex-direction: column;
    padding: 12px 16px 20px;
  }

  .left-panel {
    width: 100%;
    position: static;
    flex-direction: row;
    flex-wrap: wrap;
    gap: 12px;
  }

  .profile-card {
    flex: 1;
    min-width: 280px;
  }

  .info-card {
    flex: 1;
    min-width: 200px;
  }

  .quick-actions {
    flex-direction: row;
    flex: 1;
    min-width: 280px;
  }

  .action-btn {
    width: auto;
    flex: 1;
    justify-content: center;
  }
}

@media (max-width: 768px) {
  .header {
    padding: 0 16px;
    height: 48px;
  }

  .header-title h1 {
    font-size: 15px;
  }

  .detail-layout {
    padding: 8px 12px 16px;
  }

  .left-panel {
    flex-direction: column;
  }

  .profile-card,
  .info-card {
    min-width: 0;
  }

  .quick-actions {
    flex-direction: row;
    min-width: 0;
  }

  .info-grid-2col {
    grid-template-columns: 1fr;
  }

  .info-item .label {
    width: 100px;
    font-size: 12px;
  }

  .info-item .value {
    font-size: 13px;
  }

  .product-stat-cards {
    grid-template-columns: repeat(2, 1fr);
    padding: 12px 16px;
  }

  .visit-filter {
    padding: 10px 16px;
  }
}
</style>