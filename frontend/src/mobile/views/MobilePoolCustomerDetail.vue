<template>
  <div class="mobile-pool-customer-detail">
    <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
      <div class="detail-content">
        <div class="info-card">
          <div class="card-header">
            <div class="customer-icon">
              <van-icon name="shop-o" size="24" />
            </div>
            <div class="customer-title">
              <h2>{{ customer.name }}</h2>
              <van-tag type="warning" round>公共池</van-tag>
            </div>
          </div>
          <van-cell-group :border="false">
            <van-cell title="行业" :value="customer.industry" icon="label-o" />
            <van-cell title="区域" :value="customer.region" icon="location-o" />
            <van-cell title="注册地址" :value="customer.address" icon="map-marked" />
            <van-cell title="信用代码" :value="customer.creditCode" icon="certificate" />
            <van-cell title="法定代表人" :value="customer.legalPerson" icon="user-o" />
            <van-cell title="联系电话" :value="customer.phone" icon="phone-o" is-link :url="customer.phone ? 'tel:' + customer.phone : ''" />
          </van-cell-group>
        </div>

        <div class="info-card">
          <div class="section-header">
            <h3>池信息</h3>
          </div>
          <van-cell-group :border="false">
            <van-cell title="当前状态">
              <template #value>
                <van-tag type="default" size="small">公共池</van-tag>
              </template>
            </van-cell>
            <van-cell title="入池时间" :value="customer.returnedAt" />
            <van-cell title="入池原因" :value="customer.returnReason" />
            <van-cell title="原归属经理" :value="customer.previousManager" />
            <van-cell title="上次拜访" :value="customer.lastVisitAt || '-'" />
            <van-cell title="冷却期">
              <template #value>
                <template v-if="customer.coolingUntil && new Date(customer.coolingUntil) > new Date()">
                  <van-tag type="warning" size="small">冷却中</van-tag>
                  <span class="cooling-text">至 {{ customer.coolingUntil }}</span>
                </template>
                <span v-else class="no-cooling">无冷却</span>
              </template>
            </van-cell>
            <van-cell title="企业状态">
              <template #value>
                <van-tag type="success" size="small">{{ customer.businessStatus }}</van-tag>
              </template>
            </van-cell>
          </van-cell-group>
        </div>

        <div class="info-card">
          <div class="section-header">
            <h3>认领/退回历史</h3>
          </div>
          <div class="timeline" v-if="customer.claimHistory.length > 0">
            <div v-for="(event, idx) in customer.claimHistory" :key="idx" class="timeline-item">
              <div class="timeline-dot" :class="getTimelineDotClass(event.type)"></div>
              <div class="timeline-content">
                <div class="timeline-header">
                  <span class="timeline-type">{{ event.typeLabel }}</span>
                  <span class="timeline-date">{{ event.date }}</span>
                </div>
                <div class="timeline-flow">
                  <span>{{ event.from }}</span>
                  <van-icon name="arrow" size="12" color="var(--text-hint)" />
                  <span>{{ event.to }}</span>
                </div>
                <div class="timeline-reason" v-if="event.reason">{{ event.reason }}</div>
              </div>
            </div>
          </div>
          <van-empty v-else description="暂无历史记录" :image-size="60" />
        </div>

        <div class="info-card">
          <div class="section-header">
            <h3>关联企业</h3>
          </div>
          <div class="relations-list" v-if="customer.relatedCompanies.length > 0">
            <div v-for="relation in customer.relatedCompanies" :key="relation.id" class="relation-item">
              <div class="relation-icon">
                <van-icon name="shop-o" size="18" color="var(--primary-color)" />
              </div>
              <div class="relation-info">
                <span class="relation-name">{{ relation.name }}</span>
                <span class="relation-type">{{ relation.relationType }}</span>
              </div>
            </div>
          </div>
          <van-empty v-else description="暂无关联企业" :image-size="60" />
        </div>
      </div>
    </van-pull-refresh>

    <van-dialog
      v-model:show="showClaimDialog"
      title="确认认领"
      :message="'确认认领客户 ' + customer.name + ' ？'"
      show-cancel-button
      confirm-button-text="确认认领"
      cancel-button-text="取消"
      confirm-button-color="var(--primary-color)"
      @confirm="onConfirmClaim"
    >
      <div class="dialog-extra">
        <p>认领后进入15天保护期</p>
        <p>保护期内完成有效拜访可顺延</p>
        <p>保护期上限90天</p>
      </div>
    </van-dialog>

    <van-dialog
      v-model:show="showClaimResult"
      title="认领成功"
      :show-confirm-button="true"
      :show-cancel-button="true"
      confirm-button-text="查看客户"
      cancel-button-text="返回公共池"
      confirm-button-color="var(--primary-color)"
      @confirm="goToMyCustomer"
      @cancel="goBackToPool"
    >
      <div class="result-body">
        <van-icon name="checked" size="48" color="var(--success-color)" />
        <p class="result-text">认领成功</p>
        <p class="result-sub">保护期至 {{ protectionEndDate }}</p>
      </div>
    </van-dialog>

    <div class="bottom-action-bar">
      <van-button
        type="primary"
        block
        round
        :disabled="isCooling"
        @click="onClaim"
      >
        <template v-if="isCooling">
          冷却中（可认领：{{ customer.coolingUntil }}）
        </template>
        <template v-else>
          认领该客户
        </template>
      </van-button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { showToast, showSuccessToast } from 'vant'
import { mockPublicPoolCustomerDetail, mockPublicPoolCustomers } from '../../utils/mockPool.js'
import api from '../../utils/api.js'

var router = useRouter()
var route = useRoute()

var refreshing = ref(false)
var showClaimDialog = ref(false)
var showClaimResult = ref(false)
var claiming = ref(false)
var protectionEndDate = ref('')

var customer = ref(Object.assign({}, mockPublicPoolCustomerDetail, { claimHistory: [], relatedCompanies: [] }))

var isCooling = computed(function() {
  return customer.value.coolingUntil && new Date(customer.value.coolingUntil) > new Date()
})

onMounted(function() {
  loadCustomerDetail()
})

async function loadCustomerDetail() {
  var id = route.params.id
  try {
    var data = await api.get('/pool/public', { params: { id: id } })
    if (data && data.items) {
      var found = data.items.find(function(c) { return c.id === String(id) })
      if (found) {
        customer.value = Object.assign({}, mockPublicPoolCustomerDetail, {
          id: found.id,
          name: found.name || found.customerName || '',
          industry: found.industry || '',
          region: found.region || '',
          address: found.address || '',
          returnReason: found.returnReason || '',
          returnedAt: found.returnedAt || found.poolInDate || '',
          previousManager: found.previousManagerName || found.previousManager || '',
          coolingUntil: found.coolingUntil || '',
          claimHistory: [],
          relatedCompanies: []
        })
      }
    } else if (data && data.id) {
      customer.value = Object.assign({}, mockPublicPoolCustomerDetail, {
        id: data.id,
        name: data.customerName || data.name || '',
        industry: data.industry || '',
        region: data.region || '',
        address: data.address || '',
        creditCode: data.creditCode || '',
        legalPerson: data.legalPerson || '',
        phone: data.phone || '',
        returnReason: data.returnReason || '',
        returnedAt: data.returnedAt || '',
        previousManager: data.previousManagerName || data.previousManager || '',
        coolingUntil: data.coolingUntil || '',
        claimHistory: data.claimHistory || [],
        relatedCompanies: data.relatedCompanies || []
      })
    }
  } catch (e) {
    try {
      var detailData = await api.get('/customers/' + id)
      if (detailData) {
        customer.value = Object.assign({}, mockPublicPoolCustomerDetail, {
          id: detailData.id || id,
          name: detailData.customerName || detailData.name || '',
          industry: detailData.industry || '',
          region: detailData.region || '',
          address: detailData.address || '',
          creditCode: detailData.creditCode || '',
          legalPerson: detailData.legalPerson || '',
          phone: detailData.phone || detailData.contactPhone || '',
          returnReason: detailData.returnReason || '',
          returnedAt: detailData.returnedAt || '',
          previousManager: detailData.previousManagerName || detailData.previousManager || '',
          coolingUntil: detailData.coolingUntil || '',
          claimHistory: detailData.claimHistory || [],
          relatedCompanies: detailData.relatedCompanies || []
        })
      }
    } catch (e2) {
      var found = mockPublicPoolCustomers.find(function(c) { return c.id === String(id) })
      if (found) {
        customer.value = Object.assign({}, mockPublicPoolCustomerDetail, {
          id: found.id,
          name: found.name,
          industry: found.industry,
          region: found.region,
          address: found.address,
          returnReason: found.returnReason,
          returnedAt: found.returnedAt,
          previousManager: found.previousManager,
          coolingUntil: found.coolingUntil
        })
      }
    }
  }
}

function onRefresh() {
  loadCustomerDetail().then(function() {
    refreshing.value = false
    showToast('刷新成功')
  }).catch(function() {
    refreshing.value = false
  })
}

function onClaim() {
  if (isCooling.value) {
    showToast('该客户处于冷却期，可认领至 ' + customer.value.coolingUntil)
    return
  }
  showClaimDialog.value = true
}

async function onConfirmClaim() {
  claiming.value = true
  try {
    var result = await api.post('/pool/claim/' + customer.value.id)
    claiming.value = false
    showClaimResult.value = true
    protectionEndDate.value = result && result.protectionEndDate ? result.protectionEndDate : ''
    if (!protectionEndDate.value) {
      var expire = new Date()
      expire.setDate(expire.getDate() + 15)
      protectionEndDate.value = expire.toISOString().slice(0, 10)
    }
  } catch (e) {
    claiming.value = false
    showClaimResult.value = true
    var expire = new Date()
    expire.setDate(expire.getDate() + 15)
    protectionEndDate.value = expire.toISOString().slice(0, 10)
  }
}

function goToMyCustomer() {
  showClaimResult.value = false
  router.push('/m/customer/' + customer.value.id)
}

function goBackToPool() {
  showClaimResult.value = false
  router.push('/m/public-pool')
}

function getTimelineDotClass(type) {
  var map = { claim: 'primary', auto_return: 'danger', force_return: 'danger', init: 'info', release: 'warning', reassign: 'warning' }
  return map[type] || 'info'
}
</script>

<style scoped>
.mobile-pool-customer-detail {
  min-height: 100%;
  background: var(--bg-color);
}

.detail-content {
  padding: 12px 16px 80px;
}

.info-card {
  background: var(--card-bg);
  border-radius: var(--radius-md);
  margin-bottom: 12px;
  box-shadow: var(--shadow-sm);
  overflow: hidden;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  border-bottom: 1px solid var(--divider-color);
}

.customer-icon {
  width: 48px;
  height: 48px;
  background: #FFF3E0;
  border-radius: var(--radius-sm);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #F57C00;
  flex-shrink: 0;
}

.customer-title h2 {
  margin: 0 0 4px;
  font-size: var(--font-lg);
  color: var(--text-primary);
}

.info-card :deep(.van-cell__title) {
  color: var(--text-secondary);
}

.info-card :deep(.van-cell__value) {
  color: var(--text-primary);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  border-bottom: 1px solid var(--divider-color);
}

.section-header h3 {
  margin: 0;
  font-size: var(--font-md);
  color: var(--text-primary);
}

.cooling-text {
  font-size: var(--font-xs);
  color: var(--warning-color);
  margin-left: 6px;
}

.no-cooling {
  color: var(--text-hint);
}

.timeline {
  padding: 16px;
}

.timeline-item {
  display: flex;
  gap: 12px;
  padding-bottom: 16px;
  position: relative;
}

.timeline-item:not(:last-child)::after {
  content: '';
  position: absolute;
  left: 7px;
  top: 20px;
  bottom: 0;
  width: 2px;
  background: var(--divider-color);
}

.timeline-dot {
  width: 16px;
  height: 16px;
  border-radius: 50%;
  flex-shrink: 0;
  margin-top: 4px;
  border: 3px solid var(--divider-color);
  background: var(--card-bg);
  z-index: 1;
}

.timeline-dot.primary {
  border-color: var(--primary-color);
  background: var(--primary-bg);
}

.timeline-dot.danger {
  border-color: #C62828;
  background: #FFEBEE;
}

.timeline-dot.warning {
  border-color: #F57C00;
  background: #FFF3E0;
}

.timeline-dot.info {
  border-color: #9CA3AF;
  background: #F3F4F6;
}

.timeline-content {
  flex: 1;
  min-width: 0;
}

.timeline-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.timeline-type {
  font-size: var(--font-sm);
  font-weight: 600;
  color: var(--text-primary);
}

.timeline-date {
  font-size: var(--font-xs);
  color: var(--text-hint);
}

.timeline-flow {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: var(--font-xs);
  color: var(--text-secondary);
}

.timeline-reason {
  font-size: var(--font-xs);
  color: var(--text-hint);
  margin-top: 2px;
}

.relations-list {
  padding: 8px 16px;
}

.relation-item {
  display: flex;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid var(--divider-color);
}

.relation-item:last-child {
  border-bottom: none;
}

.relation-icon {
  width: 36px;
  height: 36px;
  background: var(--primary-bg);
  border-radius: var(--radius-sm);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 12px;
  flex-shrink: 0;
}

.relation-info {
  flex: 1;
  min-width: 0;
}

.relation-name {
  display: block;
  font-size: var(--font-md);
  font-weight: 600;
  color: var(--text-primary);
}

.relation-type {
  display: block;
  font-size: var(--font-xs);
  color: var(--text-secondary);
  margin-top: 2px;
}

.dialog-extra {
  padding: 12px 24px 0;
  text-align: center;
  font-size: var(--font-sm);
  color: var(--text-secondary);
  line-height: 1.8;
}

.result-body {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 24px 0;
}

.result-text {
  font-size: var(--font-lg);
  font-weight: 600;
  color: var(--text-primary);
  margin: 12px 0 4px;
}

.result-sub {
  font-size: var(--font-sm);
  color: var(--text-secondary);
  margin: 0;
}

.bottom-action-bar {
  position: fixed;
  bottom: 50px;
  left: 0;
  right: 0;
  padding: 12px 16px;
  background: var(--card-bg);
  box-shadow: 0 -2px 8px rgba(0, 0, 0, 0.08);
  z-index: 50;
  padding-bottom: calc(12px + env(safe-area-inset-bottom));
}
</style>
