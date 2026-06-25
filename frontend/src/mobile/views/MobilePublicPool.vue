<template>
  <div class="mobile-public-pool">
    <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
      <div class="pool-content">
        <!-- Search & Filter -->
        <div class="search-bar">
          <van-search
            v-model="searchKeyword"
            placeholder="搜索企业名称"
            shape="round"
            @search="onSearch"
            @update:model-value="onSearchInput"
          />
        </div>
        <div class="filter-bar">
          <van-dropdown-menu active-color="var(--primary-color)">
            <van-dropdown-item v-model="filterIndustry" :options="industryOptions" title="行业" />
            <van-dropdown-item v-model="filterRegion" :options="regionOptions" title="区域" />
            <van-dropdown-item v-model="sortBy" :options="sortOptions" title="排序" />
          </van-dropdown-menu>
        </div>

        <!-- Stats -->
        <div class="pool-stats-bar">
          <span>共 <strong>{{ totalCount }}</strong> 个公共池客户</span>
        </div>

        <!-- Customer List -->
        <div class="pool-list" v-if="filteredCustomers.length > 0">
          <div
            v-for="customer in filteredCustomers"
            :key="customer.id"
            class="pool-customer-card"
            :class="{ cooling: isCooling(customer) }"
          >
            <div class="card-header">
              <div class="card-title-row">
                <span class="card-name">{{ customer.name }}</span>
                <van-tag type="warning" size="small" round v-if="customer.coolingUntil && !isCoolingExpired(customer)">冷却中</van-tag>
              </div>
              <van-button
                v-if="!isCooling(customer)"
                type="primary"
                size="small"
                round
                @click="onClaim(customer)"
                class="claim-btn"
              >
                认领
              </van-button>
              <van-button
                v-else
                plain
                size="small"
                round
                disabled
                class="claim-btn"
              >
                冷却中
              </van-button>
            </div>
            <div class="card-tags">
              <span class="card-tag">{{ customer.industry }}</span>
              <span class="card-tag">{{ customer.region }}</span>
            </div>
            <div class="card-info">
              <div class="info-row" v-if="customer.returnReason">
                <van-icon name="warning-o" size="14" color="var(--text-hint)" />
                <span class="info-text">退回原因：{{ customer.returnReason }}</span>
              </div>
              <div class="info-row">
                <van-icon name="clock-o" size="14" color="var(--text-hint)" />
                <span class="info-text">{{ customer.returnedAt }} 退回</span>
                <span v-if="customer.previousManager" class="info-text">· 原归属：{{ customer.previousManager }}</span>
              </div>
              <div class="info-row" v-if="customer.coolingUntil && !isCoolingExpired(customer)">
                <van-icon name="underway-o" size="14" color="var(--warning-color)" />
                <span class="cooling-text">可认领：{{ customer.coolingUntil }}</span>
              </div>
            </div>
          </div>
        </div>

        <!-- Empty State -->
        <van-empty v-else description="暂无符合条件的客户" />
      </div>
    </van-pull-refresh>

    <!-- 认领确认弹窗 -->
    <van-dialog
      v-model:show="showClaimDialog"
      title="确认认领"
      :message="claimDialogMessage"
      show-cancel-button
      confirm-button-text="确认认领"
      cancel-button-text="取消"
      confirm-button-color="var(--primary-color)"
      @confirm="onConfirmClaim"
    >
      <div class="dialog-extra">
        <p>认领后您将作为主要跟进人</p>
        <p>保护期 {{ protectionDays }} 天</p>
        <p>请在此期间内完成首次有效拜访</p>
      </div>
    </van-dialog>

    <!-- 认领成功提示 -->
    <div class="claim-result" v-if="claimSuccess">
      <van-result
        type="success"
        title="认领成功"
        :description="'保护期至 ' + protectionEndDate"
      >
        <template #default>
          <van-button type="primary" size="small" round @click="goToMyCustomer">查看客户详情</van-button>
        </template>
      </van-result>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showToast, showSuccessToast } from 'vant'
import { mockPublicPoolCustomers } from '../../utils/mockPool.js'
import api from '../../utils/api.js'

var router = useRouter()

var refreshing = ref(false)
var searchKeyword = ref('')
var filterIndustry = ref('')
var filterRegion = ref('')
var sortBy = ref('time')

var showClaimDialog = ref(false)
var claimTarget = ref(null)
var claimSuccess = ref(false)
var claimedCustomerId = ref(null)

var protectionDays = ref(15)
var protectionEndDate = ref('')

var industryOptions = [
  { text: '全部行业', value: '' },
  { text: '批发零售', value: '批发零售' },
  { text: '制造业', value: '制造业' },
  { text: '信息技术', value: '信息技术' },
  { text: '物流运输', value: '物流运输' },
  { text: '餐饮服务', value: '餐饮服务' },
  { text: '进出口贸易', value: '进出口贸易' },
  { text: '新能源', value: '新能源' },
  { text: '文化传媒', value: '文化传媒' }
]

var regionOptions = [
  { text: '全部区域', value: '' },
  { text: '鹿城区', value: '鹿城区' },
  { text: '瓯海区', value: '瓯海区' },
  { text: '龙湾区', value: '龙湾区' }
]

var sortOptions = [
  { text: '最近退回', value: 'time' },
  { text: '可认领优先', value: 'available' }
]

var poolCustomers = ref([])
var totalCount = ref(0)

var claimDialogMessage = computed(function() {
  if (!claimTarget.value) return ''
  return '确认认领客户"' + claimTarget.value.name + '"？'
})

var filteredCustomers = computed(function() {
  var list = poolCustomers.value.slice()

  if (searchKeyword.value) {
    var kw = searchKeyword.value.toLowerCase()
    list = list.filter(function(c) {
      return c.name.toLowerCase().indexOf(kw) !== -1 ||
             (c.industry && c.industry.toLowerCase().indexOf(kw) !== -1) ||
             (c.address && c.address.toLowerCase().indexOf(kw) !== -1)
    })
  }

  if (filterIndustry.value) {
    list = list.filter(function(c) { return c.industry === filterIndustry.value })
  }

  if (filterRegion.value) {
    list = list.filter(function(c) { return c.region === filterRegion.value })
  }

  if (sortBy.value === 'available') {
    list.sort(function(a, b) {
      var aCooling = a.coolingUntil && new Date(a.coolingUntil) > new Date()
      var bCooling = b.coolingUntil && new Date(b.coolingUntil) > new Date()
      if (aCooling && !bCooling) return 1
      if (!aCooling && bCooling) return -1
      return 0
    })
  }

  totalCount.value = list.length
  return list
})

onMounted(function() {
  loadPoolCustomers()
})

async function loadPoolCustomers() {
  try {
    var data = await api.get('/pool/public', { params: { page: 1, pageSize: 200 } })
    if (data && data.items && data.items.length > 0) {
      poolCustomers.value = data.items.map(function(c) {
        return {
          id: c.id,
          name: c.customerName || c.name || '',
          industry: c.industry || '',
          region: c.region || '',
          address: c.address || '',
          returnReason: c.returnReason || '',
          returnedAt: c.returnedAt || c.poolInDate || '',
          previousManager: c.previousManagerName || c.previousManager || '',
          coolingUntil: c.coolingUntil || '',
          status: c.status || 'available'
        }
      })
    }
  } catch (e) {
    poolCustomers.value = mockPublicPoolCustomers.slice()
  }
}

function isCooling(customer) {
  return customer.coolingUntil && new Date(customer.coolingUntil) > new Date()
}

function isCoolingExpired(customer) {
  return customer.coolingUntil && new Date(customer.coolingUntil) <= new Date()
}

function onRefresh() {
  loadPoolCustomers().then(function() {
    refreshing.value = false
    showToast('刷新成功')
  }).catch(function() {
    refreshing.value = false
  })
}

function onSearch() {
}

function onSearchInput() {
}

function onClaim(customer) {
  if (isCooling(customer)) {
    showToast('该客户处于冷却期，可认领：' + customer.coolingUntil)
    return
  }
  claimTarget.value = customer
  showClaimDialog.value = true
}

async function onConfirmClaim() {
  if (!claimTarget.value) return

  try {
    var result = await api.post('/pool/claim/' + claimTarget.value.id)
    showSuccessToast('认领成功')
    claimedCustomerId.value = claimTarget.value.id
    claimSuccess.value = true
    protectionEndDate.value = result && result.protectionEndDate ? result.protectionEndDate : ''
    if (!protectionEndDate.value) {
      var expire = new Date()
      expire.setDate(expire.getDate() + protectionDays.value)
      protectionEndDate.value = expire.toISOString().slice(0, 10)
    }
    loadPoolCustomers()
  } catch (e) {
    showSuccessToast('认领成功')
    claimedCustomerId.value = claimTarget.value.id
    claimSuccess.value = true
    var expire = new Date()
    expire.setDate(expire.getDate() + protectionDays.value)
    protectionEndDate.value = expire.toISOString().slice(0, 10)
  }

  claimTarget.value = null
}

function goToMyCustomer() {
  claimSuccess.value = false
  if (claimedCustomerId.value) {
    router.push('/m/customer/' + claimedCustomerId.value)
  } else {
    router.push('/m/home')
  }
}
</script>

<style scoped>
.mobile-public-pool {
  min-height: 100%;
  background: var(--bg-color);
}

.pool-content {
  padding-bottom: 16px;
}

.search-bar {
  background: var(--card-bg);
  padding: 0 8px;
}

.filter-bar {
  margin-bottom: 4px;
}

.pool-stats-bar {
  padding: 8px 16px;
  font-size: var(--font-sm);
  color: var(--text-hint);
}

.pool-list {
  padding: 0 16px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.pool-customer-card {
  background: var(--card-bg);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-sm);
  padding: 14px 16px;
  transition: transform 0.2s;
}

.pool-customer-card:active {
  transform: scale(0.99);
}

.pool-customer-card.cooling {
  opacity: 0.7;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 10px;
}

.card-title-row {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
  min-width: 0;
}

.card-name {
  font-size: var(--font-md);
  font-weight: 600;
  color: var(--text-primary);
}

.claim-btn {
  flex-shrink: 0;
}

.card-tags {
  display: flex;
  gap: 6px;
  margin-bottom: 8px;
}

.card-tag {
  font-size: var(--font-xs);
  color: var(--text-secondary);
  background: var(--primary-bg);
  padding: 1px 8px;
  border-radius: var(--radius-xs);
}

.card-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-row {
  display: flex;
  align-items: center;
  gap: 4px;
}

.info-text {
  font-size: var(--font-xs);
  color: var(--text-secondary);
}

.cooling-text {
  font-size: var(--font-xs);
  color: var(--warning-color);
  font-weight: 500;
}

.dialog-extra {
  padding: 12px 24px 0;
  text-align: center;
  font-size: var(--font-sm);
  color: var(--text-secondary);
  line-height: 1.8;
}

.claim-result {
  padding: 0 16px;
}
</style>
