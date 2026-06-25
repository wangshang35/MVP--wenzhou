<template>
  <div class="statistics-team">
    <div class="page-header">
      <h2 class="page-title">团队统计</h2>
      <el-radio-group v-model="timeRange" size="default">
        <el-radio-button label="今日" />
        <el-radio-button label="本周" />
        <el-radio-button label="本月" />
        <el-radio-button label="近30天" />
      </el-radio-group>
    </div>

    <div class="overview-row">
      <StatCard title="团队成员" :value="teamOverview.memberCount" :icon="UserFilled" color="#4A7CF7" />
      <StatCard title="名下客户" :value="teamOverview.totalCustomers" :icon="Collection" color="#67C23A" />
      <StatCard title="今日拜访" :value="teamOverview.todayVisits" :icon="Calendar" color="#E6A23C" />
      <StatCard title="任务完成率" :value="teamOverview.taskCompletionRate + '%'" :icon="CircleCheck" color="#F56C6C" />
      <StatCard title="客户均衡度" :value="teamOverview.customerBalance + '%'" :icon="DataAnalysis" color="#909399" />
    </div>

    <div class="section-card">
      <div class="section-header">
        <h3 class="section-title">团队成员业绩排行</h3>
        <el-radio-group v-model="sortDimension" size="small">
          <el-radio-button label="拜访次数" />
          <el-radio-button label="新增客户" />
          <el-radio-button label="客户总数" />
        </el-radio-group>
      </div>
      <el-table :data="sortedRanking" style="width: 100%">
        <el-table-column label="排名" width="70" align="center">
          <template #default="{ row }">
            <span
              class="rank-badge"
              :class="rankClass(row.rank)"
            >{{ row.rank }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="客户经理" />
        <el-table-column prop="visits" label="拜访次数" align="center" />
        <el-table-column prop="newCustomers" label="新增客户" align="center" />
        <el-table-column prop="totalCustomers" label="客户总数" align="center" />
        <el-table-column label="完成率" width="160" align="center">
          <template #default="{ row }">
            <div class="progress-wrapper">
              <div class="progress-bar">
                <div
                  class="progress-fill"
                  :style="{ width: row.completionRate + '%' }"
                ></div>
              </div>
              <span class="progress-text">{{ row.completionRate }}%</span>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="section-card pool-flow-card">
      <div class="pool-flow-row">
        <div class="pool-flow-item">
          <span class="pool-flow-label">今日入池</span>
          <span class="pool-flow-value">{{ teamPoolFlow.todayEntry }}</span>
        </div>
        <div class="pool-flow-item">
          <span class="pool-flow-label">今日认领</span>
          <span class="pool-flow-value">{{ teamPoolFlow.todayClaim }}</span>
        </div>
        <div class="pool-flow-item">
          <span class="pool-flow-label">今日退回</span>
          <span class="pool-flow-value">{{ teamPoolFlow.todayReturn }}</span>
        </div>
        <div class="pool-flow-item">
          <span class="pool-flow-label">改派次数</span>
          <span class="pool-flow-value">{{ teamPoolFlow.reassignCount }}</span>
        </div>
        <div class="pool-flow-item">
          <span class="pool-flow-label">强制回收</span>
          <span class="pool-flow-value">{{ teamPoolFlow.forceReturnCount }}</span>
        </div>
      </div>
    </div>

    <div class="section-card">
      <div class="section-header">
        <h3 class="section-title">拜访趋势对比</h3>
      </div>
      <div ref="trendChartRef" class="chart-container"></div>
      <div class="week-comparison-text">本周同比：↑ 22%</div>
    </div>

    <div class="bottom-actions">
      <el-button :icon="Download" @click="handleExport">导出</el-button>
      <el-button type="primary" :icon="View" @click="handleViewDetails">查看详情</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { UserFilled, Collection, Calendar, CircleCheck, DataAnalysis, Download, View } from '@element-plus/icons-vue'
import StatCard from '../../components/StatCard.vue'
import { teamOverview, teamRanking, teamPoolFlow, visitTrendData } from '../../utils/mockStatistics.js'

const timeRange = ref('本周')
const sortDimension = ref('拜访次数')
const trendChartRef = ref(null)
let trendChartInstance = null

const sortedRanking = computed(() => {
  const keyMap = {
    '拜访次数': 'visits',
    '新增客户': 'newCustomers',
    '客户总数': 'totalCustomers'
  }
  const key = keyMap[sortDimension.value]
  return [...teamRanking].sort((a, b) => b[key] - a[key]).map((item, index) => ({
    ...item,
    rank: index + 1
  }))
})

const rankClass = (rank) => {
  if (rank === 1) return 'rank-gold'
  if (rank === 2) return 'rank-silver'
  if (rank === 3) return 'rank-bronze'
  return 'rank-normal'
}

function initTrendChart() {
  if (!trendChartRef.value) return
  trendChartInstance = echarts.init(trendChartRef.value)
  const { labels, current, previous } = visitTrendData.week
  trendChartInstance.setOption({
    tooltip: {
      trigger: 'axis',
      backgroundColor: '#fff',
      borderColor: '#e4e7ed',
      borderWidth: 1,
      textStyle: { color: '#303133' }
    },
    legend: {
      data: ['本周', '上周'],
      top: 0,
      right: 0,
      textStyle: { color: '#909399', fontSize: 12 }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: 36,
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: labels,
      axisLine: { lineStyle: { color: '#e4e7ed' } },
      axisTick: { show: false },
      axisLabel: { color: '#909399' }
    },
    yAxis: {
      type: 'value',
      axisLine: { show: false },
      axisTick: { show: false },
      splitLine: { lineStyle: { color: '#f0f2f5' } },
      axisLabel: { color: '#909399' }
    },
    series: [
      {
        name: '本周',
        type: 'line',
        data: current,
        smooth: true,
        symbol: 'circle',
        symbolSize: 6,
        lineStyle: { width: 2, color: '#4A7CF7' },
        itemStyle: { color: '#4A7CF7' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(74,124,247,0.25)' },
            { offset: 1, color: 'rgba(74,124,247,0.02)' }
          ])
        }
      },
      {
        name: '上周',
        type: 'line',
        data: previous,
        smooth: true,
        symbol: 'circle',
        symbolSize: 6,
        lineStyle: { width: 2, color: '#C0C4CC', type: 'dashed' },
        itemStyle: { color: '#C0C4CC' }
      }
    ]
  })
}

function handleResize() {
  trendChartInstance?.resize()
}

const handleExport = () => {}
const handleViewDetails = () => {}

onMounted(() => {
  nextTick(() => {
    initTrendChart()
  })
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  trendChartInstance?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
.statistics-team {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-title {
  font-size: 20px;
  font-weight: 600;
  color: #1a1a2e;
  margin: 0;
}

.overview-row {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 16px;
  margin-bottom: 16px;
}

.section-card {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  padding: 20px;
  margin-bottom: 16px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a2e;
  margin: 0;
}

.rank-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 28px;
  height: 28px;
  border-radius: 50%;
  font-size: 13px;
  font-weight: 600;
  color: #fff;
}

.rank-gold {
  background-color: #FFD700;
}

.rank-silver {
  background-color: #C0C0C0;
}

.rank-bronze {
  background-color: #CD7F32;
}

.rank-normal {
  background-color: #EBEEF5;
  color: #909399;
}

.progress-wrapper {
  display: flex;
  align-items: center;
  gap: 8px;
  justify-content: center;
}

.progress-bar {
  width: 80px;
  height: 6px;
  background-color: #EBEEF5;
  border-radius: 3px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  border-radius: 3px;
  background: linear-gradient(90deg, #4A7CF7, #6C9EFF);
}

.progress-text {
  font-size: 13px;
  color: #606266;
  min-width: 40px;
}

.pool-flow-card {
  padding: 20px;
}

.pool-flow-row {
  display: flex;
  justify-content: space-around;
  align-items: center;
}

.pool-flow-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.pool-flow-label {
  font-size: 13px;
  color: #909399;
}

.pool-flow-value {
  font-size: 20px;
  font-weight: 700;
  color: #303133;
}

.chart-container {
  height: 300px;
}

.week-comparison-text {
  margin-top: 8px;
  font-size: 13px;
  color: #67C23A;
  font-weight: 500;
}

.bottom-actions {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
}
</style>
