<template>
  <div class="mobile-customer-detail">
    <!-- 导航栏 -->
    <van-nav-bar
      title="客户360视图"
      left-text="返回"
      left-arrow
      @click-left="goBack"
      fixed
      placeholder
    />

    <!-- 加载状态 -->
    <van-loading v-if="loading" class="loading-center" type="spinner" size="32" />

    <!-- 错误状态 -->
    <div v-else-if="loadError" class="error-box">
      <van-empty description="加载失败" />
      <p class="error-text">{{ loadError }}</p>
      <van-button type="primary" block @click="loadCustomerProfile">重新加载</van-button>
    </div>

    <!-- 内容 -->
    <div v-else class="detail-body">
      <!-- 客户概览卡片 -->
      <div class="overview-card">
        <div class="overview-main">
          <van-tag :type="isBankCustomer ? 'success' : 'warning'" size="medium">
            {{ isBankCustomer ? '本行客户' : '外部客户' }}
          </van-tag>
          <span class="customer-name">{{ basicInfo.customerName || '--' }}</span>
          <span v-if="basicInfo.shortName" class="short-name">（{{ basicInfo.shortName }}）</span>
        </div>
        <div class="overview-meta">
          <span>{{ basicInfo.industry || '--' }} | {{ basicInfo.region || '--' }}</span>
        </div>
        <div class="overview-address">
          <van-icon name="location-o" />
          <span>{{ basicInfo.address || '--' }}</span>
        </div>
        <div class="overview-footer">
          <span>合作状态：{{ statusLabel }}</span>
          <span>负责：{{ basicInfo.managerName || '--' }}</span>
        </div>
      </div>

      <!-- 基本信息折叠面板 -->
      <van-collapse v-model="activePanel" class="detail-collapse">
        <van-collapse-item title="基本信息" name="basic">
          <div class="info-list">
            <div class="info-row">
              <span class="label">客户编号</span>
              <span class="value">{{ basicInfo.customerNo || '--' }}</span>
            </div>
            <div class="info-row">
              <span class="label">企业名称</span>
              <span class="value">{{ basicInfo.customerName || '--' }}</span>
            </div>
            <div class="info-row">
              <span class="label">企业简称</span>
              <span class="value">{{ basicInfo.shortName || '--' }}</span>
            </div>
            <div class="info-row">
              <span class="label">所属行业</span>
              <span class="value">{{ basicInfo.industry || '--' }}</span>
            </div>
            <div class="info-row">
              <span class="label">所属区域</span>
              <span class="value">{{ basicInfo.region || '--' }}</span>
            </div>
            <div class="info-row">
              <span class="label">详细地址</span>
              <span class="value">{{ basicInfo.address || '--' }}</span>
            </div>
            <div class="info-row">
              <span class="label">联系人</span>
              <span class="value">{{ basicInfo.contactName || '--' }}</span>
            </div>
            <div class="info-row">
              <span class="label">联系电话</span>
              <span class="value">{{ maskPhone(basicInfo.contactPhone) }}</span>
            </div>
            <div class="info-row">
              <span class="label">联系人职位</span>
              <span class="value">{{ basicInfo.contactPosition || '--' }}</span>
            </div>
            <div class="info-row">
              <span class="label">信用代码</span>
              <span class="value">{{ maskCreditCode(basicInfo.creditCode) }}</span>
            </div>
            <div class="info-row">
              <span class="label">法定代表人</span>
              <span class="value">{{ getFieldValue(basicInfo.legalPerson) }}</span>
            </div>
            <div class="info-row">
              <span class="label">注册资本</span>
              <span class="value">{{ formatCapital(basicInfo.registeredCapital) }}</span>
            </div>
            <div class="info-row">
              <span class="label">成立日期</span>
              <span class="value">{{ getFieldValue(basicInfo.establishDate) }}</span>
            </div>
            <div class="info-row">
              <span class="label">客户来源</span>
              <span class="value">{{ basicInfo.source || '--' }}</span>
            </div>
            <div class="info-row">
              <span class="label">所属机构</span>
              <span class="value">{{ basicInfo.orgName || '--' }}</span>
            </div>
          </div>
        </van-collapse-item>

        <!-- 产品持有（仅行内客户） -->
        <van-collapse-item v-if="isBankCustomer" title="产品持有" name="products">
          <div v-if="productList.length === 0" class="empty-tip">暂无产品持有记录</div>
          <div v-else>
            <!-- 产品汇总 -->
            <div class="product-summary-mobile">
              <div class="summary-row">
                <span class="summary-label">总金额</span>
                <span class="summary-value">{{ formatAmount(productSummary.total) }}</span>
              </div>
              <div
                v-for="(amount, type) in productSummary"
                :key="type"
                class="summary-row"
              >
                <template v-if="type !== 'total'">
                  <span class="summary-label">{{ productTypeLabel(type) }}</span>
                  <span class="summary-value">{{ formatAmount(amount) }}</span>
                </template>
              </div>
            </div>
            <div
              v-for="product in productList"
              :key="product.id"
              class="product-item"
            >
              <div class="product-header">
                <van-tag :type="getProductTagType(product.productType)" size="medium">
                  {{ productTypeLabel(product.productType) }}
                </van-tag>
                <span class="product-name">{{ product.productName }}</span>
                <van-tag :type="getProductStatusTagType(product.status)" size="medium">
                  {{ productStatusLabel(product.status) }}
                </van-tag>
                <van-tag
                  v-if="isExpiringSoon(product)"
                  type="danger"
                  size="medium"
                  plain
                >
                  即将到期
                </van-tag>
              </div>
              <div class="product-meta">
                <span>{{ formatAmount(product.amount) }}</span>
                <span class="product-date">{{ product.startDate || '--' }} ~ {{ product.endDate || '--' }}</span>
              </div>
            </div>
          </div>
        </van-collapse-item>

        <!-- 拜访记录 -->
        <van-collapse-item title="拜访记录" name="visits">
          <div v-if="visitList.length === 0" class="empty-tip">暂无拜访记录</div>
          <div v-else>
            <div
              v-for="visit in visitList"
              :key="visit.id"
              class="visit-item"
              @click="showVisitDetail(visit)"
            >
              <div class="visit-header">
                <span class="visit-manager">{{ visit.managerName || '--' }}</span>
                <van-tag :type="getVisitStatusTagType(visit.status)" size="medium">
                  {{ visitStatusLabel(visit.status) }}
                </van-tag>
              </div>
              <div class="visit-time">{{ formatVisitTime(visit) }}</div>
              <div class="visit-content">{{ truncateContent(visit.content) }}</div>
              <div v-if="visit.nextVisitDate" class="visit-next">
                下次拜访：<span :class="{ 'next-visit-soon': isNextVisitSoon(visit.nextVisitDate) }">{{ visit.nextVisitDate }}</span>
              </div>
            </div>
            <!-- 加载更多 -->
            <div v-if="visitPagination.page < visitPagination.totalPages" class="load-more">
              <van-button size="small" plain @click="loadMoreVisits">加载更多</van-button>
            </div>
          </div>
        </van-collapse-item>
      </van-collapse>
    </div>

    <!-- 底部操作栏 -->
    <div class="bottom-bar">
      <div class="bottom-action" @click="handleCall">
        <van-icon name="phone-o" />
        <span>拨打电话</span>
      </div>
      <div class="bottom-action" @click="handleNavigate">
        <van-icon name="guide-o" />
        <span>导航</span>
      </div>
      <div class="bottom-action primary" @click="handleAddVisit">
        <van-icon name="add-o" />
        <span>新增拜访</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { showToast, showDialog } from 'vant'
import api from '../../utils/api.js'

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const loadError = ref('')
const activePanel = ref(['basic'])
const customerId = ref(null)

const basicInfo = ref({})
const productList = ref([])
const productSummary = ref({})
const visitList = ref([])

const visitPagination = ref({
  page: 1,
  pageSize: 10,
  total: 0,
  totalPages: 0
})

const isBankCustomer = computed(() => basicInfo.value.customerType === 'bank')

const statusLabel = computed(() => {
  const labels = { active: '活跃客户', inactive: '非活跃客户', potential: '潜在客户' }
  return labels[basicInfo.value.status] || basicInfo.value.status || '--'
})

onMounted(() => {
  customerId.value = route.params.id
  if (customerId.value) {
    loadCustomerProfile()
  }
})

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
      visitPagination.value.page = 1
      visitPagination.value.totalPages = 1
    }
  } catch (error) {
    loadError.value = error.message || '加载客户信息失败'
  } finally {
    loading.value = false
  }
}

const loadMoreVisits = async () => {
  const nextPage = visitPagination.value.page + 1
  try {
    const params = { page: nextPage, pageSize: 10 }
    const data = await api.get(`/customers/${customerId.value}/visits`, { params })
    if (data && data.items) {
      const newItems = data.items.map(v => ({
        ...v,
        managerName: basicInfo.value.managerName || '--'
      }))
      visitList.value = [...visitList.value, ...newItems]
      visitPagination.value.page = nextPage
      visitPagination.value.totalPages = data.totalPages || 0
    }
  } catch (error) {
    showToast('加载失败')
  }
}

const goBack = () => router.back()

const handleAddVisit = () => {
  localStorage.setItem('selectedCustomer', JSON.stringify({
    id: customerId.value,
    name: basicInfo.value.customerName
  }))
  router.push('/m/visits')
}

const handleCall = () => {
  const phone = basicInfo.value.contactPhone
  if (!phone) {
    showToast('暂无有效联系方式')
    return
  }
  window.location.href = `tel:${phone}`
}

const handleNavigate = () => {
  const address = basicInfo.value.address
  if (!address) {
    showToast('暂无有效地址信息')
    return
  }
  showToast('正在打开导航...')
}

const showVisitDetail = (visit) => {
  const content = visit.content || '未填写拜访内容'
  const audioInfo = visit.visitType === 'audio' && visit.audioUrl
    ? `\n语音时长：${formatDuration(visit.audioDuration)}`
    : ''
  showDialog({
    title: '拜访详情',
    message:
      `拜访编号：${visit.visitNo || '--'}\n` +
      `拜访类型：${visit.visitType === 'audio' ? '语音记录' : '文字记录'}\n` +
      `拜访状态：${visitStatusLabel(visit.status)}\n` +
      `拜访时间：${formatVisitTime(visit)}\n` +
      `下次拜访：${visit.nextVisitDate || '--'}\n` +
      `备注：${visit.reminderNote || '--'}\n` +
      `拜访内容：${content}${audioInfo}`
  })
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
.mobile-customer-detail {
  min-height: 100vh;
  background: #f0f2f5;
  padding-bottom: 68px;
}

.loading-center {
  display: flex;
  justify-content: center;
  padding: 80px 0;
}

.error-box {
  padding: 60px 24px;
  text-align: center;
}

.error-text {
  color: #d93025;
  font-size: 14px;
  margin: 16px 0;
}

.detail-body {
  padding: 0 14px;
}

/* ===== 概览卡片 ===== */
.overview-card {
  background: linear-gradient(135deg, #1565c0 0%, #1e88e5 50%, #42a5f5 100%);
  color: #fff;
  padding: 20px;
  border-radius: 14px;
  margin: 14px 0;
  box-shadow: 0 4px 16px rgba(21, 101, 192, 0.22);
  position: relative;
  overflow: hidden;
}

.overview-card::before {
  content: '';
  position: absolute;
  top: -30px;
  right: -30px;
  width: 120px;
  height: 120px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.06);
}

.overview-card::after {
  content: '';
  position: absolute;
  bottom: -20px;
  right: 40px;
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.04);
}

.overview-main {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 10px;
  flex-wrap: wrap;
  position: relative;
  z-index: 1;
}

.customer-name {
  font-size: 18px;
  font-weight: 700;
  letter-spacing: -0.2px;
}

.short-name {
  font-size: 14px;
  opacity: 0.8;
}

.overview-meta {
  font-size: 13px;
  opacity: 0.92;
  margin-bottom: 8px;
  position: relative;
  z-index: 1;
}

.overview-address {
  font-size: 13px;
  opacity: 0.85;
  margin-bottom: 8px;
  display: flex;
  align-items: center;
  gap: 4px;
  position: relative;
  z-index: 1;
}

.overview-footer {
  font-size: 12px;
  opacity: 0.75;
  display: flex;
  justify-content: space-between;
  position: relative;
  z-index: 1;
}

/* ===== 折叠面板 ===== */
.detail-collapse {
  margin: 0;
  border-radius: 12px;
  overflow: hidden;
}

:deep(.van-collapse-item__title) {
  font-weight: 600;
  font-size: 15px;
  color: #202124;
  background: #fff;
}

:deep(.van-collapse-item__content) {
  padding: 0 16px 16px;
  background: #fff;
}

/* ===== 信息列表 ===== */
.info-list {
  padding: 4px 0;
}

.info-row {
  display: flex;
  padding: 11px 0;
  border-bottom: 1px solid #f1f3f4;
  font-size: 14px;
}

.info-row:last-child {
  border-bottom: none;
}

.info-row .label {
  color: #80868b;
  flex-shrink: 0;
  width: 88px;
  font-size: 13px;
  line-height: 1.5;
}

.info-row .value {
  color: #202124;
  word-break: break-all;
  flex: 1;
  font-weight: 500;
  line-height: 1.5;
}

/* ===== 产品持有 ===== */
.product-summary-mobile {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 14px;
  padding: 4px 0;
}

.summary-row {
  background: #f0f4ff;
  padding: 7px 14px;
  border-radius: 8px;
  font-size: 12px;
}

.summary-label {
  color: #80868b;
  margin-right: 4px;
}

.summary-value {
  color: #202124;
  font-weight: 700;
  font-size: 13px;
}

.product-item {
  padding: 14px 0;
  border-bottom: 1px solid #f1f3f4;
}

.product-item:last-child {
  border-bottom: none;
}

.product-header {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
  margin-bottom: 8px;
}

.product-name {
  font-size: 15px;
  color: #202124;
  font-weight: 600;
}

.product-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 13px;
  color: #5f6368;
}

.product-meta > span:first-child {
  font-weight: 600;
  color: #202124;
}

.product-date {
  color: #9aa0a6;
  font-size: 12px;
}

/* ===== 拜访记录 ===== */
.visit-item {
  padding: 14px 0;
  border-bottom: 1px solid #f1f3f4;
  cursor: pointer;
  transition: background 0.12s;
}

.visit-item:last-child {
  border-bottom: none;
}

.visit-item:active {
  background: #f8f9fa;
}

.visit-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}

.visit-manager {
  font-size: 15px;
  font-weight: 600;
  color: #202124;
}

.visit-time {
  font-size: 12px;
  color: #9aa0a6;
  margin-bottom: 6px;
}

.visit-content {
  font-size: 14px;
  color: #5f6368;
  line-height: 1.6;
}

.visit-next {
  font-size: 12px;
  color: #9aa0a6;
  margin-top: 6px;
}

.next-visit-soon {
  color: #e37400;
  font-weight: 600;
}

.load-more {
  text-align: center;
  padding: 14px 0 4px;
}

.empty-tip {
  text-align: center;
  color: #9aa0a6;
  padding: 40px 0;
  font-size: 14px;
}

/* ===== 底部操作栏 ===== */
.bottom-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  display: flex;
  background: #fff;
  border-top: 1px solid #e8ecf0;
  padding: 6px 0 env(safe-area-inset-bottom, 6px);
  z-index: 100;
  box-shadow: 0 -2px 8px rgba(0, 0, 0, 0.04);
}

.bottom-action {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 2px;
  font-size: 11px;
  color: #5f6368;
  cursor: pointer;
  padding: 6px 0;
  transition: color 0.12s;
}

.bottom-action:active {
  color: #1a73e8;
}

.bottom-action.primary {
  color: #1a73e8;
}

.bottom-action .van-icon {
  font-size: 22px;
}
</style>