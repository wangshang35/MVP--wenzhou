<template>
  <div class="statistics-warning">
    <div class="warning-cards-row">
      <div
        v-for="card in warningCards"
        :key="card.key"
        class="warning-card"
        :style="{ borderLeftColor: card.color }"
      >
        <div class="warning-card-header">
          <el-icon :size="20" :style="{ color: card.color }">
            <component :is="card.icon" />
          </el-icon>
          <span class="warning-card-title">{{ card.title }}</span>
        </div>
        <div class="warning-card-value" :style="{ color: card.color }">{{ card.value }}</div>
        <div class="warning-card-action">
          <el-button size="small" @click="handleCardAction(card.key)">处理</el-button>
        </div>
      </div>
    </div>

    <div class="tabs-section">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="即将退回" name="returning">
          <el-table :data="returningSoonList" stripe>
            <el-table-column prop="customerName" label="客户名称" />
            <el-table-column prop="manager" label="归属经理" />
            <el-table-column prop="lastVisit" label="最后拜访" />
            <el-table-column prop="warningDate" label="预警时间" />
            <el-table-column label="操作" width="100">
              <template #default>
                <el-button type="primary" size="small" @click="handleRecall">召回</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="超期拜访" name="overdue">
          <el-table :data="overdueVisitList" stripe>
            <el-table-column prop="customerName" label="客户名称" />
            <el-table-column prop="manager" label="归属经理" />
            <el-table-column prop="lastVisit" label="最后拜访" />
            <el-table-column prop="overdueDays" label="超期天数" />
            <el-table-column label="操作" width="100">
              <template #default>
                <el-button type="warning" size="small" @click="handleArrangeVisit">安排拜访</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="保护期到期" name="protection">
          <el-table :data="protectionExpiringList" stripe>
            <el-table-column prop="customerName" label="客户名称" />
            <el-table-column prop="manager" label="归属经理" />
            <el-table-column prop="expireDate" label="到期日期" />
            <el-table-column prop="daysLeft" label="剩余天数" />
            <el-table-column label="操作" width="100">
              <template #default>
                <el-button type="primary" size="small" @click="handleRenew">续期</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="分配不均" name="distribution">
          <el-table :data="distributionImbalanceList" stripe>
            <el-table-column prop="manager" label="客户经理" />
            <el-table-column prop="customerCount" label="名下客户" />
            <el-table-column prop="teamAverage" label="团队平均" />
            <el-table-column prop="deviation" label="差异率" />
            <el-table-column label="操作" width="100">
              <template #default>
                <el-button type="primary" size="small" @click="handleBalance">调平</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="batch-action">
            <el-button type="primary" @click="handleBatchBalance">批量调平</el-button>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Warning, Clock, Lock, DataAnalysis } from '@element-plus/icons-vue'
import { warningOverview, returningSoonList, overdueVisitList, protectionExpiringList, distributionImbalanceList } from '../../utils/mockStatistics.js'

const activeTab = ref('returning')

const warningCards = [
  { key: 'returning', title: '即将退回', value: warningOverview.returningSoon, icon: Warning, color: '#F56C6C' },
  { key: 'overdue', title: '超期拜访', value: warningOverview.overdueVisit, icon: Clock, color: '#E6A23C' },
  { key: 'protection', title: '保护期到期', value: warningOverview.protectionExpiring, icon: Lock, color: '#4A7CF7' },
  { key: 'distribution', title: '分配不均', value: warningOverview.distributionImbalance, icon: DataAnalysis, color: '#909399' }
]

const handleCardAction = (key) => {
  activeTab.value = key
}

const handleRecall = () => {
  ElMessage.success('操作成功')
}

const handleArrangeVisit = () => {
  ElMessage.success('操作成功')
}

const handleRenew = () => {
  ElMessage.success('操作成功')
}

const handleBalance = () => {
  ElMessage.success('操作成功')
}

const handleBatchBalance = () => {
  ElMessage.success('操作成功')
}
</script>

<style scoped>
.statistics-warning {
  padding: 20px;
}

.warning-cards-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 16px;
}

.warning-card {
  background: #fff;
  border-radius: 12px;
  border-left: 4px solid;
  padding: 20px;
  display: flex;
  flex-direction: column;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.warning-card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
}

.warning-card-title {
  font-size: 14px;
  color: #606266;
}

.warning-card-value {
  font-size: 28px;
  font-weight: bold;
  margin-bottom: 12px;
}

.warning-card-action {
  display: flex;
  justify-content: flex-end;
}

.tabs-section {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.batch-action {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>
