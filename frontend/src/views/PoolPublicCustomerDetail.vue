<template>
  <div class="page-content">
    <header class="page-header">
        <div class="header-left">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/pool/public' }">公共客户池</el-breadcrumb-item>
            <el-breadcrumb-item>客户详情</el-breadcrumb-item>
          </el-breadcrumb>
          <h1>{{ customer.name }}</h1>
        </div>
      </header>

      <div class="detail-container">
        <div class="detail-layout">
          <!-- 左栏 -->
          <div class="detail-left">
            <!-- 客户基本信息 -->
            <el-card class="section-card" shadow="never">
              <template #header>
                <span class="section-title">客户基本信息</span>
              </template>
              <el-descriptions :column="2" border size="default">
                <el-descriptions-item label="企业名称" :span="2">{{ customer.name }}</el-descriptions-item>
                <el-descriptions-item label="行业">{{ customer.industry }}</el-descriptions-item>
                <el-descriptions-item label="区域">{{ customer.region }}</el-descriptions-item>
                <el-descriptions-item label="统一社会信用代码" :span="2">{{ customer.creditCode }}</el-descriptions-item>
                <el-descriptions-item label="注册地址" :span="2">{{ customer.address }}</el-descriptions-item>
                <el-descriptions-item label="注册资本">{{ customer.registeredCapital }}</el-descriptions-item>
                <el-descriptions-item label="成立日期">{{ customer.establishedDate }}</el-descriptions-item>
                <el-descriptions-item label="法定代表人">{{ customer.legalPerson }}</el-descriptions-item>
                <el-descriptions-item label="联系电话">{{ customer.phone }}</el-descriptions-item>
              </el-descriptions>
            </el-card>

            <!-- 认领/退回历史 -->
            <el-card class="section-card" shadow="never">
              <template #header>
                <span class="section-title">认领 / 退回历史</span>
              </template>
              <el-timeline>
                <el-timeline-item
                  v-for="(event, idx) in customer.claimHistory"
                  :key="idx"
                  :timestamp="event.date"
                  :type="getTimelineType(event.type)"
                  placement="top"
                >
                  <div class="timeline-event">
                    <div class="event-header">
                      <span class="event-type">{{ event.typeLabel }}</span>
                      <span v-if="event.reason" class="event-reason">{{ event.reason }}</span>
                    </div>
                    <div class="event-flow">
                      <span class="flow-from">{{ event.from }}</span>
                      <el-icon size="14" color="var(--text-hint)"><component :is="Right" /></el-icon>
                      <span class="flow-to">{{ event.to }}</span>
                    </div>
                  </div>
                </el-timeline-item>
              </el-timeline>
              <el-empty v-if="customer.claimHistory.length === 0" description="暂无历史记录" :image-size="60" />
            </el-card>
          </div>

          <!-- 右栏 -->
          <div class="detail-right">
            <!-- 池信息 -->
            <el-card class="section-card" shadow="never">
              <template #header>
                <span class="section-title">池信息</span>
              </template>
              <el-descriptions :column="1" border size="default">
                <el-descriptions-item label="当前状态">
                  <StatusTag type="pool" value="public" />
                </el-descriptions-item>
                <el-descriptions-item label="入池时间">{{ customer.returnedAt }}</el-descriptions-item>
                <el-descriptions-item label="入池原因">{{ customer.returnReason }}</el-descriptions-item>
                <el-descriptions-item label="原归属经理">{{ customer.previousManager }}</el-descriptions-item>
                <el-descriptions-item label="上次拜访">{{ customer.lastVisitAt || '-' }}</el-descriptions-item>
                <el-descriptions-item label="冷却期">
                  <template v-if="customer.coolingUntil && new Date(customer.coolingUntil) > new Date()">
                    <el-tag type="warning" size="small">冷却中</el-tag>
                    <span style="margin-left: 6px; font-size: 12px; color: var(--warning-color);">至 {{ customer.coolingUntil }}</span>
                  </template>
                  <span v-else style="color: var(--text-hint);">无冷却</span>
                </el-descriptions-item>
                <el-descriptions-item label="企业状态">
                  <el-tag type="success" size="small">{{ customer.businessStatus }}</el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="创建时间">{{ customer.createdAt }}</el-descriptions-item>
              </el-descriptions>
            </el-card>

            <!-- 操作 -->
            <el-card class="section-card action-card" shadow="never">
              <template #header>
                <span class="section-title">操作</span>
              </template>
              <div class="action-body">
                <el-button
                  type="primary"
                  size="large"
                  :disabled="isCooling"
                  @click="onClaim"
                  style="width: 100%;"
                >
                  <template v-if="isCooling">
                    冷却中（可认领：{{ customer.coolingUntil }}）
                  </template>
                  <template v-else>
                    认领该客户
                  </template>
                </el-button>
                <p class="action-hint">认领后您将作为主要跟进人，客户进入15天保护期。</p>
              </div>
            </el-card>

            <!-- 企业图谱 -->
            <el-card class="section-card" shadow="never">
              <template #header>
                <span class="section-title">企业图谱</span>
              </template>
              <div class="relation-tree">
                <div class="relation-node parent-node" v-if="parentCompany">
                  <div class="node-icon"><el-icon size="18"><component :is="OfficeBuilding" /></el-icon></div>
                  <div class="node-info">
                    <span class="node-name">{{ parentCompany.name }}</span>
                    <span class="node-type">{{ parentCompany.relationType }}</span>
                  </div>
                </div>
                <div class="relation-connector" v-if="parentCompany">
                  <div class="connector-line"></div>
                </div>
                <div class="relation-node current-node">
                  <div class="node-icon self"><el-icon size="20"><component :is="Shop" /></el-icon></div>
                  <div class="node-info">
                    <span class="node-name">{{ customer.name }}</span>
                    <span class="node-type">本企业</span>
                  </div>
                </div>
                <div class="relation-connector" v-if="childCompanies.length > 0">
                  <div class="connector-line"></div>
                  <div class="connector-branch" v-if="childCompanies.length > 1"></div>
                </div>
                <div class="child-nodes" v-if="childCompanies.length > 0">
                  <div class="relation-node child-node" v-for="child in childCompanies" :key="child.id">
                    <div class="node-icon"><el-icon size="16"><component :is="OfficeBuilding" /></el-icon></div>
                    <div class="node-info">
                      <span class="node-name">{{ child.name }}</span>
                      <span class="node-type">{{ child.relationType }}</span>
                    </div>
                  </div>
                </div>
              </div>
              <el-empty v-if="customer.relatedCompanies.length === 0" description="暂无关联企业" :image-size="60" />
            </el-card>
          </div>
        </div>
      </div>

      <!-- 认领确认弹窗 -->
      <el-dialog v-model="showClaimDialog" title="确认认领客户" width="480px" :close-on-click-modal="false">
        <div class="claim-dialog-body">
          <p>确认认领客户"<strong>{{ customer.name }}</strong>"？</p>
          <el-alert type="warning" :closable="false" show-icon style="margin-top: 12px;">
            <template #title>
              <div style="font-size: 13px; line-height: 1.8;">
                认领后进入 15 天保护期，他人不可认领。<br/>
                保护期内完成有效拜访，保护期自动顺延。<br/>
                保护期上限 90 天，到期未动作自动退回公共池。
              </div>
            </template>
          </el-alert>
        </div>
        <template #footer>
          <el-button @click="showClaimDialog = false">取消</el-button>
          <el-button type="primary" @click="executeClaim" :loading="claiming">确认认领</el-button>
        </template>
      </el-dialog>

      <!-- 认领成功 -->
      <el-dialog v-model="showClaimResult" title="认领成功" width="420px" :close-on-click-modal="false">
        <el-result icon="success" title="认领成功" :sub-title="'保护期至 ' + protectionEndDate">
          <template #extra>
            <el-button type="primary" @click="goToMyCustomer">查看客户详情</el-button>
            <el-button @click="showClaimResult = false; router.push('/pool/public')">返回公共池</el-button>
          </template>
        </el-result>
      </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Right, OfficeBuilding, Shop } from '@element-plus/icons-vue'
import StatusTag from '../components/StatusTag.vue'
import { mockPublicPoolCustomerDetail, mockPublicPoolCustomers } from '../utils/mockPool.js'

var router = useRouter()
var route = useRoute()

var customer = ref(Object.assign({}, mockPublicPoolCustomerDetail))
var showClaimDialog = ref(false)
var claiming = ref(false)
var showClaimResult = ref(false)
var protectionEndDate = ref('')

var isCooling = computed(function() {
  return customer.value.coolingUntil && new Date(customer.value.coolingUntil) > new Date()
})

var parentCompany = computed(function() {
  return customer.value.relatedCompanies.find(function(c) { return c.relationType === '母公司' }) || null
})

var childCompanies = computed(function() {
  return customer.value.relatedCompanies.filter(function(c) { return c.relationType === '子公司' })
})

onMounted(function() {
  loadCustomerDetail()
})

function loadCustomerDetail() {
  var id = route.params.id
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

function getTimelineType(type) {
  var map = { claim: 'primary', auto_return: 'danger', force_return: 'danger', init: 'info', release: 'warning', reassign: 'warning' }
  return map[type] || 'info'
}

function onClaim() {
  if (isCooling.value) {
    ElMessage.warning('该客户处于冷却期，可认领至 ' + customer.value.coolingUntil)
    return
  }
  showClaimDialog.value = true
}

function executeClaim() {
  claiming.value = true
  setTimeout(function() {
    claiming.value = false
    showClaimDialog.value = false

    var expire = new Date()
    expire.setDate(expire.getDate() + 15)
    protectionEndDate.value = expire.toISOString().slice(0, 10)

    showClaimResult.value = true
  }, 600)
}

function goToMyCustomer() {
  showClaimResult.value = false
  router.push('/customer/' + customer.value.id)
}
</script>

<style scoped>
.page-content {
  height: 100%;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.page-header {
  padding: 20px 24px;
  background: white;
  border-bottom: 1px solid var(--border-color);
}

.header-left h1 {
  margin: 8px 0 0;
  font-size: 20px;
  color: var(--text-primary);
}

.detail-container {
  flex: 1;
  padding: 20px 24px;
  overflow-y: auto;
}

.detail-layout {
  display: flex;
  gap: 20px;
  align-items: flex-start;
}

.detail-left {
  flex: 3;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.detail-right {
  flex: 2;
  min-width: 320px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.section-card {
  border-radius: var(--radius-md);
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
}

.timeline-event {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.event-header {
  display: flex;
  align-items: center;
  gap: 8px;
}

.event-type {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
}

.event-reason {
  font-size: 13px;
  color: var(--text-secondary);
}

.event-flow {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: var(--text-hint);
}

.flow-from,
.flow-to {
  color: var(--text-secondary);
}

.action-body {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.action-hint {
  font-size: 12px;
  color: var(--text-hint);
  text-align: center;
  margin: 0;
}

.relation-tree {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 12px 0;
}

.relation-node {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 16px;
  background: var(--bg-color);
  border-radius: var(--radius-sm);
  border: 1px solid var(--border-color);
  width: 100%;
  max-width: 280px;
}

.relation-node.current-node {
  border-color: var(--primary-color);
  background: var(--primary-bg);
}

.node-icon {
  width: 36px;
  height: 36px;
  border-radius: var(--radius-xs);
  display: flex;
  align-items: center;
  justify-content: center;
  background: #EBF0FF;
  color: var(--primary-color);
  flex-shrink: 0;
}

.node-icon.self {
  background: var(--primary-color);
  color: white;
}

.node-info {
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.node-name {
  font-size: 13px;
  font-weight: 600;
  color: var(--text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.node-type {
  font-size: 11px;
  color: var(--text-hint);
}

.relation-connector {
  display: flex;
  justify-content: center;
  height: 24px;
  position: relative;
}

.connector-line {
  width: 2px;
  height: 100%;
  background: var(--border-color);
}

.child-nodes {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  justify-content: center;
  width: 100%;
}

.child-nodes .relation-node {
  max-width: 200px;
}

.claim-dialog-body p {
  font-size: 14px;
  color: var(--text-primary);
  margin: 0;
}
</style>
