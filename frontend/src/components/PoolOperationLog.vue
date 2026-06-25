<template>
  <div class="pool-log">
    <el-table :data="paginatedLogs" stripe size="small" v-if="!isMobile" empty-text="暂无操作日志">
      <el-table-column prop="time" label="时间" width="150" />
      <el-table-column prop="customerName" label="客户" min-width="150" />
      <el-table-column label="操作类型" width="100">
        <template #default="{ row }">
          <el-tag :type="getOpTagType(row.operationType)" size="small">{{ row.operationTypeLabel }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="operatorName" label="操作人" width="100" />
      <el-table-column prop="detail" label="详情" min-width="200" show-overflow-tooltip />
      <el-table-column prop="fromManager" label="操作前归属" width="100" />
      <el-table-column prop="toManager" label="操作后归属" width="100" />
    </el-table>

    <div class="mobile-log-list" v-else>
      <div v-for="log in paginatedLogs" :key="log.id" class="log-item">
        <div class="log-header">
          <span class="log-type-tag" :style="getMobileTagStyle(log.operationType)">{{ log.operationTypeLabel }}</span>
          <span class="log-time">{{ log.time }}</span>
        </div>
        <div class="log-body">
          <div class="log-customer">{{ log.customerName }}</div>
          <div class="log-detail">{{ log.detail }}</div>
          <div class="log-meta">
            <span>{{ log.operatorName }}</span>
            <van-icon name="arrow" size="12" color="var(--text-hint)" />
            <span>{{ log.fromManager }}</span>
            <van-icon name="arrow" size="12" color="var(--text-hint)" />
            <span>{{ log.toManager }}</span>
          </div>
        </div>
      </div>
    </div>

    <div class="log-pagination">
      <el-pagination
        v-if="!isMobile"
        small
        background
        layout="total, prev, pager, next"
        :total="logs.length"
        :page-size="pageSize"
        v-model:current-page="currentPage"
      />
      <van-pagination
        v-else
        v-model="currentPage"
        :total-items="logs.length"
        :items-per-page="pageSize"
        mode="simple"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useDevice } from '../utils/device.js'

const { isMobile } = useDevice()

const props = defineProps({
  logs: {
    type: Array,
    default: () => []
  }
})

const pageSize = ref(10)
const currentPage = ref(1)

const paginatedLogs = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return props.logs.slice(start, start + pageSize.value)
})

function getOpTagType(type) {
  const map = { claim: 'success', auto_return: 'danger', force_return: 'danger', reassign: 'warning', status_change: 'info', release: 'primary', resign_return: 'danger' }
  return map[type] || 'info'
}

function getMobileTagStyle(type) {
  const colorMap = { claim: { bg: '#E8F5E9', color: '#2E7D32' }, auto_return: { bg: '#FFEBEE', color: '#C62828' }, force_return: { bg: '#FFEBEE', color: '#C62828' }, reassign: { bg: '#FFF3E0', color: '#F57C00' }, status_change: { bg: '#E3F2FD', color: '#1976D2' }, release: { bg: '#EBF0FF', color: '#4A7CF7' }, resign_return: { bg: '#FFEBEE', color: '#C62828' } }
  return colorMap[type] || { bg: '#F3F4F6', color: '#6B7280' }
}
</script>

<style scoped>
.pool-log {
  width: 100%;
}

.mobile-log-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.log-item {
  background: var(--card-bg);
  border-radius: var(--radius-sm);
  padding: 12px;
  box-shadow: var(--shadow-sm);
}

.log-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}

.log-type-tag {
  font-size: 11px;
  padding: 1px 8px;
  border-radius: 9999px;
  font-weight: 500;
}

.log-time {
  font-size: var(--font-xs);
  color: var(--text-hint);
}

.log-customer {
  font-size: var(--font-md);
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 4px;
}

.log-detail {
  font-size: var(--font-sm);
  color: var(--text-secondary);
  margin-bottom: 6px;
}

.log-meta {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: var(--font-xs);
  color: var(--text-hint);
}

.log-pagination {
  margin-top: 16px;
  display: flex;
  justify-content: center;
}
</style>
