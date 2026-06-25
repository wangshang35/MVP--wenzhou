<template>
  <div class="statistics-org">
    <div class="filter-bar">
      <el-select v-model="filterInstitution" placeholder="选择机构" style="width: 180px">
        <el-option label="全行" value="all" />
        <el-option label="鹿城支行" value="lucheng" />
        <el-option label="瓯海支行" value="ouhai" />
        <el-option label="龙湾支行" value="longwan" />
        <el-option label="乐清支行" value="yueqing" />
        <el-option label="瑞安支行" value="ruian" />
      </el-select>
      <el-select v-model="filterTeam" placeholder="选择团队" style="width: 160px">
        <el-option label="全部团队" value="all" />
        <el-option label="第一团队" value="team1" />
        <el-option label="第二团队" value="team2" />
        <el-option label="第三团队" value="team3" />
        <el-option label="第四团队" value="team4" />
      </el-select>
      <el-select v-model="filterTimeRange" placeholder="时间范围" style="width: 140px">
        <el-option label="今日" value="today" />
        <el-option label="本周" value="week" />
        <el-option label="本月" value="month" />
        <el-option label="本季度" value="quarter" />
        <el-option label="本年" value="year" />
      </el-select>
      <el-button :icon="Refresh" @click="handleRefresh">刷新</el-button>
    </div>

    <div class="stats-row">
      <StatCard title="总客户数" :value="orgOverview.totalCustomers" :icon="UserFilled" color="#4A7CF7" />
      <StatCard title="总拜访数" :value="orgOverview.totalVisits" :icon="Calendar" color="#67C23A" />
      <StatCard title="新增客户" :value="orgOverview.newCustomers" :icon="Plus" color="#E6A23C" />
      <StatCard title="任务完成率" :value="orgOverview.taskCompletionRate + '%'" :icon="CircleCheck" color="#F56C6C" />
      <StatCard title="公共池数" :value="orgOverview.publicPoolCount" :icon="Collection" color="#909399" />
    </div>

    <div class="charts-row">
      <div class="section-card">
        <h3 class="section-title">机构客户分布</h3>
        <div ref="pieChartRef" class="chart-container"></div>
      </div>
      <div class="section-card">
        <h3 class="section-title">团队拜访完成率排行</h3>
        <div ref="barChartRef" class="chart-container"></div>
      </div>
    </div>

    <div class="section-card">
      <h3 class="section-title">客户池流转趋势</h3>
      <div ref="flowChartRef" class="chart-container"></div>
    </div>

    <div class="warning-card">
      <div class="warning-header">
        <el-icon :size="20" color="#E6A23C"><Bell /></el-icon>
        <span class="warning-title">预警提醒</span>
      </div>
      <div class="warning-messages">
        <div v-for="(warning, index) in orgWarnings" :key="index" class="warning-message">
          {{ warning.message }}
        </div>
      </div>
      <el-button type="primary" link>查看预警详情</el-button>
    </div>

    <div class="bottom-actions">
      <el-button :icon="Download" @click="handleExportPDF">导出PDF</el-button>
      <el-button :icon="Download" @click="handleExportExcel">导出Excel</el-button>
      <el-button :icon="Printer" @click="handlePrint">打印</el-button>
      <el-button :icon="Timer" @click="handleSubscribe">定时订阅</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { UserFilled, Calendar, Plus, CircleCheck, Collection, Refresh, Download, Printer, Bell, Timer } from '@element-plus/icons-vue'
import StatCard from '../../components/StatCard.vue'
import { orgOverview, orgCustomerDistribution, teamCompletionRanking, orgPoolFlowTrend, orgWarnings } from '../../utils/mockStatistics.js'

const filterInstitution = ref('all')
const filterTeam = ref('all')
const filterTimeRange = ref('month')

const pieChartRef = ref(null)
const barChartRef = ref(null)
const flowChartRef = ref(null)
let pieChartInstance = null
let barChartInstance = null
let flowChartInstance = null

const handleRefresh = () => {
  initAllCharts()
}

const handleExportPDF = () => {}
const handleExportExcel = () => {}
const handlePrint = () => {}
const handleSubscribe = () => {}

function initPieChart() {
  if (!pieChartRef.value) return
  if (pieChartInstance) pieChartInstance.dispose()
  pieChartInstance = echarts.init(pieChartRef.value)
  pieChartInstance.setOption({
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
        data: orgCustomerDistribution.map(item => ({
          name: item.name,
          value: item.value,
          itemStyle: { color: item.color }
        }))
      }
    ]
  })
}

function initBarChart() {
  if (!barChartRef.value) return
  if (barChartInstance) barChartInstance.dispose()
  barChartInstance = echarts.init(barChartRef.value)
  const names = teamCompletionRanking.map(item => item.name)
  const rates = teamCompletionRanking.map(item => item.rate)
  const colors = teamCompletionRanking.map(item => item.color)
  barChartInstance.setOption({
    tooltip: {
      trigger: 'axis',
      backgroundColor: '#fff',
      borderColor: '#e4e7ed',
      borderWidth: 1,
      textStyle: { color: '#303133' },
      formatter: (params) => {
        const p = params[0]
        return `${p.name}<br/>完成率: ${p.value}%`
      }
    },
    grid: {
      left: '3%',
      right: '8%',
      bottom: '3%',
      top: 12,
      containLabel: true
    },
    xAxis: {
      type: 'value',
      max: 100,
      axisLine: { show: false },
      axisTick: { show: false },
      splitLine: { lineStyle: { color: '#f0f2f5' } },
      axisLabel: { color: '#909399', formatter: '{value}%' }
    },
    yAxis: {
      type: 'category',
      data: names,
      axisLine: { lineStyle: { color: '#e4e7ed' } },
      axisTick: { show: false },
      axisLabel: { color: '#606266', fontSize: 13 }
    },
    series: [
      {
        type: 'bar',
        data: rates.map((val, idx) => ({
          value: val,
          itemStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
              { offset: 0, color: colors[idx] + '80' },
              { offset: 1, color: colors[idx] }
            ]),
            borderRadius: [0, 4, 4, 0]
          }
        })),
        barWidth: 24,
        label: {
          show: true,
          position: 'right',
          formatter: '{c}%',
          color: '#606266',
          fontSize: 12
        }
      }
    ]
  })
}

function initFlowChart() {
  if (!flowChartRef.value) return
  if (flowChartInstance) flowChartInstance.dispose()
  flowChartInstance = echarts.init(flowChartRef.value)
  const labels = orgPoolFlowTrend.labels
  const entryData = orgPoolFlowTrend.entry
  const claimData = orgPoolFlowTrend.claim
  const netChange = entryData.map((e, i) => e - claimData[i])
  flowChartInstance.setOption({
    tooltip: {
      trigger: 'axis',
      backgroundColor: '#fff',
      borderColor: '#e4e7ed',
      borderWidth: 1,
      textStyle: { color: '#303133' }
    },
    legend: {
      data: ['流入', '认领', '净变化'],
      top: 0,
      right: 0,
      textStyle: { color: '#909399', fontSize: 12 }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: 40,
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
        name: '流入',
        type: 'bar',
        data: entryData,
        barWidth: 20,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#4A7CF7' },
            { offset: 1, color: '#4A7CF780' }
          ]),
          borderRadius: [4, 4, 0, 0]
        }
      },
      {
        name: '认领',
        type: 'bar',
        data: claimData,
        barWidth: 20,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#67C23A' },
            { offset: 1, color: '#67C23A80' }
          ]),
          borderRadius: [4, 4, 0, 0]
        }
      },
      {
        name: '净变化',
        type: 'line',
        data: netChange,
        smooth: true,
        symbol: 'circle',
        symbolSize: 6,
        lineStyle: { width: 2, color: '#E6A23C' },
        itemStyle: { color: '#E6A23C' }
      }
    ]
  })
}

function initAllCharts() {
  nextTick(() => {
    initPieChart()
    initBarChart()
    initFlowChart()
  })
}

function handleResize() {
  pieChartInstance?.resize()
  barChartInstance?.resize()
  flowChartInstance?.resize()
}

onMounted(() => {
  initAllCharts()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  pieChartInstance?.dispose()
  barChartInstance?.dispose()
  flowChartInstance?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
.statistics-org {
  padding: 20px;
}

.filter-bar {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  padding: 16px 20px;
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.stats-row {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 16px;
  margin-bottom: 16px;
}

.charts-row {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
  margin-bottom: 16px;
}

.section-card {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  padding: 20px;
  margin-bottom: 16px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a2e;
  margin: 0 0 12px 0;
}

.chart-container {
  height: 300px;
}

.warning-card {
  background: #FDF6EC;
  border-left: 4px solid #E6A23C;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 16px;
}

.warning-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
}

.warning-title {
  font-size: 16px;
  font-weight: 600;
  color: #E6A23C;
}

.warning-messages {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 12px;
}

.warning-message {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
}

.bottom-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}
</style>
