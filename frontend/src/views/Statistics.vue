<template>
  <div class="statistics-page">
    <div class="statistics-header">
      <h2>数据统计</h2>
    </div>
    <div class="statistics-tabs">
      <el-tabs v-model="activeTab" type="card" @tab-change="handleTabChange">
        <el-tab-pane label="首页仪表盘" name="dashboard">
          <StatisticsDashboard />
        </el-tab-pane>
        <el-tab-pane label="公共池统计" name="pool">
          <StatisticsPool />
        </el-tab-pane>
        <el-tab-pane label="团队统计" name="team">
          <StatisticsTeam />
        </el-tab-pane>
        <el-tab-pane label="机构统计" name="org">
          <StatisticsOrg />
        </el-tab-pane>
        <el-tab-pane label="预警监控" name="warning">
          <StatisticsWarning />
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import StatisticsDashboard from './statistics/StatisticsDashboard.vue'
import StatisticsPool from './statistics/StatisticsPool.vue'
import StatisticsTeam from './statistics/StatisticsTeam.vue'
import StatisticsOrg from './statistics/StatisticsOrg.vue'
import StatisticsWarning from './statistics/StatisticsWarning.vue'

const route = useRoute()
const router = useRouter()
const activeTab = ref('dashboard')

onMounted(() => {
  const tab = route.query.tab
  if (tab && ['dashboard', 'pool', 'team', 'org', 'warning'].includes(tab)) {
    activeTab.value = tab
  }
})

const handleTabChange = (tab) => {
  router.replace({ path: '/statistics', query: { tab } })
}
</script>

<style scoped>
.statistics-page {
  height: 100%;
  display: flex;
  flex-direction: column;
  background: #f5f7fa;
}

.statistics-header {
  background: #fff;
  padding: 16px 24px;
  border-bottom: 1px solid #ebeef5;
  flex-shrink: 0;
}

.statistics-header h2 {
  margin: 0;
  font-size: 18px;
  color: #303133;
  font-weight: 600;
}

.statistics-tabs {
  flex: 1;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.statistics-tabs :deep(.el-tabs) {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.statistics-tabs :deep(.el-tabs__header) {
  margin: 0;
  padding: 0 24px;
  background: #fff;
  border-bottom: 1px solid #ebeef5;
}

.statistics-tabs :deep(.el-tabs__content) {
  flex: 1;
  overflow-y: auto;
  padding: 0;
}

.statistics-tabs :deep(.el-tabs__nav-wrap::after) {
  display: none;
}

.statistics-tabs :deep(.el-tab-pane) {
  height: 100%;
}

.statistics-tabs :deep(.el-tabs__item) {
  height: 44px;
  line-height: 44px;
  font-size: 14px;
}

.statistics-tabs :deep(.el-tabs__item.is-active) {
  font-weight: 600;
}
</style>
