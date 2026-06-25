<template>
  <div class="statistics-dashboard">
    <div class="stats-row">
      <StatCard
        title="名下客户"
        :value="dashboardStats.myCustomers"
        :icon="UserFilled"
        color="#4A7CF7"
        :trend="dashboardStats.visitTrendWeekOnWeek"
        trendType="positive"
        clickable
        @click="handleCardClick('customers')"
      />
      <StatCard
        title="今日拜访"
        :value="dashboardStats.todayVisits"
        :icon="Calendar"
        color="#67C23A"
        :trend="dashboardStats.visitTrendWeekOnWeek"
        trendType="positive"
        clickable
        @click="handleCardClick('visits')"
      />
      <StatCard
        title="待办任务"
        :value="dashboardStats.pendingTasks"
        :icon="Notebook"
        color="#E6A23C"
        clickable
        @click="handleCardClick('tasks')"
      />
      <StatCard
        title="保护期客户"
        :value="dashboardStats.protectionCustomers"
        :icon="Lock"
        color="#F56C6C"
        clickable
        @click="handleCardClick('protection')"
      />
    </div>

    <div class="section-card">
      <div class="section-header">
        <h3 class="section-title">本周拜访趋势</h3>
        <span class="week-comparison">环比 {{ dashboardStats.visitTrendWeekOnWeek }}</span>
      </div>
      <div ref="visitChartRef" class="chart-container"></div>
    </div>

    <div class="charts-row">
      <div class="section-card">
        <h3 class="section-title">客户意向分布</h3>
        <div ref="intentionChartRef" class="chart-container"></div>
      </div>

      <div class="section-card">
        <h3 class="section-title">待办任务列表</h3>
        <div class="task-list">
          <div
            v-for="task in pendingTasks"
            :key="task.id"
            class="task-item"
          >
            <el-tag
              :type="priorityTagType(task.priority)"
              size="small"
              class="task-priority"
            >
              {{ priorityLabel(task.priority) }}
            </el-tag>
            <span class="task-title">{{ task.title }}</span>
            <span class="task-due">{{ task.dueDate }}</span>
          </div>
        </div>
      </div>
    </div>

    <div class="quick-actions">
      <el-button type="primary" @click="handleAction('addVisit')">新增拜访</el-button>
      <el-button type="primary" @click="handleAction('claimCustomer')">认领客户</el-button>
      <el-button type="primary" @click="handleAction('createTask')">创建任务</el-button>
      <el-button type="primary" @click="handleAction('viewReport')">查看报表</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import { UserFilled, Calendar, Notebook, Lock } from '@element-plus/icons-vue'
import StatCard from '../../components/StatCard.vue'
import { dashboardStats, visitTrendData, customerIntentionDistribution, pendingTasks } from '../../utils/mockStatistics.js'

const visitChartRef = ref(null)
const intentionChartRef = ref(null)
let visitChartInstance = null
let intentionChartInstance = null

const priorityTagType = (priority) => {
  const map = { high: 'danger', medium: 'warning', low: 'success' }
  return map[priority] || 'info'
}

const priorityLabel = (priority) => {
  const map = { high: '高', medium: '中', low: '低' }
  return map[priority] || priority
}

const handleCardClick = (type) => {
  console.log('card click:', type)
}

const handleAction = (action) => {
  console.log('quick action:', action)
}

function initVisitChart() {
  if (!visitChartRef.value) return
  visitChartInstance = echarts.init(visitChartRef.value)
  const { labels, current, previous } = visitTrendData.week
  visitChartInstance.setOption({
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

function initIntentionChart() {
  if (!intentionChartRef.value) return
  intentionChartInstance = echarts.init(intentionChartRef.value)
  intentionChartInstance.setOption({
    tooltip: {
      trigger: 'item',
      backgroundColor: '#fff',
      borderColor: '#e4e7ed',
      borderWidth: 1,
      textStyle: { color: '#303133' },
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: '5%',
      top: 'center',
      textStyle: { color: '#606266', fontSize: 12 },
      itemWidth: 10,
      itemHeight: 10,
      itemGap: 14
    },
    series: [
      {
        type: 'pie',
        radius: ['45%', '70%'],
        center: ['35%', '50%'],
        avoidLabelOverlap: false,
        label: { show: false },
        emphasis: {
          label: { show: true, fontSize: 14, fontWeight: 'bold' }
        },
        labelLine: { show: false },
        data: customerIntentionDistribution.map(item => ({
          name: item.name,
          value: item.value,
          itemStyle: { color: item.color }
        }))
      }
    ]
  })
}

onMounted(() => {
  initVisitChart()
  initIntentionChart()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  visitChartInstance?.dispose()
  intentionChartInstance?.dispose()
  window.removeEventListener('resize', handleResize)
})

function handleResize() {
  visitChartInstance?.resize()
  intentionChartInstance?.resize()
}
</script>

<style scoped>
.statistics-dashboard {
  padding: 20px;
}

.stats-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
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
  margin-bottom: 12px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a2e;
  margin: 0 0 12px 0;
}

.section-header .section-title {
  margin: 0;
}

.week-comparison {
  font-size: 13px;
  color: #67C23A;
  font-weight: 500;
}

.chart-container {
  height: 280px;
}

.charts-row {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
  margin-bottom: 16px;
}

.task-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.task-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 0;
  border-bottom: 1px solid #f0f2f5;
}

.task-item:last-child {
  border-bottom: none;
}

.task-priority {
  flex-shrink: 0;
}

.task-title {
  flex: 1;
  font-size: 14px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.task-due {
  flex-shrink: 0;
  font-size: 12px;
  color: #909399;
}

.quick-actions {
  display: flex;
  gap: 12px;
}
</style>
