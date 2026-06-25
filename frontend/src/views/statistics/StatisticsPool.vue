<template>
  <div class="statistics-pool">
    <div class="filter-bar">
      <el-select v-model="filterIndustry" placeholder="行业筛选" clearable style="width: 160px">
        <el-option label="批发零售" value="批发零售" />
        <el-option label="制造业" value="制造业" />
        <el-option label="信息技术" value="信息技术" />
        <el-option label="物流运输" value="物流运输" />
        <el-option label="餐饮服务" value="餐饮服务" />
      </el-select>
      <el-select v-model="filterRegion" placeholder="区域筛选" clearable style="width: 160px">
        <el-option label="鹿城区" value="鹿城区" />
        <el-option label="瓯海区" value="瓯海区" />
        <el-option label="龙湾区" value="龙湾区" />
        <el-option label="乐清市" value="乐清市" />
        <el-option label="瑞安市" value="瑞安市" />
      </el-select>
      <el-date-picker
        v-model="filterDateRange"
        type="daterange"
        range-separator="至"
        start-placeholder="入池开始日期"
        end-placeholder="入池结束日期"
        style="width: 280px"
      />
      <el-button type="primary" :icon="Refresh" @click="handleRefresh">刷新</el-button>
    </div>

    <div class="cards-row">
      <StatCard title="公共池总数" :value="poolStats.totalPool" :icon="Collection" color="#4A7CF7" clickable @click="handleCardClick('total')" />
      <StatCard title="今日新入池" :value="poolStats.todayNewEntry" :icon="Collection" color="#67C23A" clickable @click="handleCardClick('newEntry')" />
      <StatCard title="今日已认领" :value="poolStats.todayClaimed" :icon="Collection" color="#E6A23C" clickable @click="handleCardClick('claimed')" />
      <StatCard title="冷却期客户" :value="poolStats.coolingCustomers" :icon="Collection" color="#F56C6C" clickable @click="handleCardClick('cooling')" />
    </div>

    <div class="charts-row">
      <div class="chart-card">
        <div class="chart-card__header">入池原因分布</div>
        <div ref="reasonChartRef" class="chart-container"></div>
      </div>
      <div class="chart-card">
        <div class="chart-card__header">认领排行</div>
        <div class="ranking-table-wrapper">
          <table class="ranking-table">
            <thead>
              <tr>
                <th>排名</th>
                <th>客户经理</th>
                <th>认领数量</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in claimRanking" :key="item.rank">
                <td>
                  <span v-if="item.rank <= 3" class="rank-badge" :class="`rank-badge--${item.rank}`">{{ item.rank }}</span>
                  <span v-else class="rank-text">{{ item.rank }}</span>
                </td>
                <td>{{ item.name }}</td>
                <td>{{ item.count }}</td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>

    <div class="chart-card">
      <div class="chart-card__header chart-card__header--with-action">
        <span>公共池流转趋势</span>
        <el-radio-group v-model="flowTimeRange" size="small">
          <el-radio-button value="week">按周</el-radio-button>
          <el-radio-button value="month">按月</el-radio-button>
        </el-radio-group>
      </div>
      <div ref="flowChartRef" class="chart-container"></div>
    </div>

    <div class="export-bar">
      <el-button type="primary" :icon="Download" @click="handleExport">导出报表</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick, watch } from 'vue'
import * as echarts from 'echarts'
import { Collection, Refresh, Download } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import StatCard from '../../components/StatCard.vue'
import { poolStats, poolEntryReasonDistribution, claimRanking, poolFlowTrend } from '../../utils/mockStatistics.js'

const filterIndustry = ref('')
const filterRegion = ref('')
const filterDateRange = ref(null)

const reasonChartRef = ref(null)
const flowChartRef = ref(null)
let reasonChartInstance = null
let flowChartInstance = null

const flowTimeRange = ref('week')

const handleRefresh = () => {
  ElMessage.success('数据已刷新')
}

const handleCardClick = (type) => {
  ElMessage.info(`查看${type}详情`)
}

const handleExport = () => {
  ElMessage.success('报表导出中...')
}

const initReasonChart = () => {
  if (!reasonChartRef.value) return
  reasonChartInstance = echarts.init(reasonChartRef.value)
  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: 20,
      top: 'center',
      itemWidth: 12,
      itemHeight: 12,
      textStyle: {
        fontSize: 13,
        color: '#606266'
      }
    },
    series: [
      {
        type: 'pie',
        radius: ['45%', '70%'],
        center: ['35%', '50%'],
        avoidLabelOverlap: false,
        label: {
          show: false
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 14,
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: false
        },
        data: poolEntryReasonDistribution.map(item => ({
          name: item.name,
          value: item.value,
          itemStyle: { color: item.color }
        }))
      }
    ]
  }
  reasonChartInstance.setOption(option)
}

const initFlowChart = () => {
  if (!flowChartRef.value) return
  flowChartInstance = echarts.init(flowChartRef.value)
  updateFlowChart()
}

const updateFlowChart = () => {
  if (!flowChartInstance) return
  const data = poolFlowTrend[flowTimeRange.value]
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    legend: {
      data: ['入池', '认领'],
      top: 0,
      right: 0,
      itemWidth: 12,
      itemHeight: 12,
      textStyle: {
        fontSize: 13,
        color: '#606266'
      }
    },
    grid: {
      left: 40,
      right: 20,
      top: 40,
      bottom: 30
    },
    xAxis: {
      type: 'category',
      data: data.labels,
      axisTick: { show: false },
      axisLine: { lineStyle: { color: '#DCDFE6' } },
      axisLabel: { color: '#606266', fontSize: 12 }
    },
    yAxis: {
      type: 'value',
      axisLine: { show: false },
      axisTick: { show: false },
      splitLine: { lineStyle: { color: '#EBEEF5', type: 'dashed' } },
      axisLabel: { color: '#909399', fontSize: 12 }
    },
    series: [
      {
        name: '入池',
        type: 'bar',
        barWidth: 20,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#4A7CF7' },
            { offset: 1, color: '#4A7CF780' }
          ]),
          borderRadius: [4, 4, 0, 0]
        },
        data: data.entry
      },
      {
        name: '认领',
        type: 'bar',
        barWidth: 20,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#67C23A' },
            { offset: 1, color: '#67C23A80' }
          ]),
          borderRadius: [4, 4, 0, 0]
        },
        data: data.claim
      }
    ]
  }
  flowChartInstance.setOption(option, true)
}

watch(flowTimeRange, () => {
  updateFlowChart()
})

const handleResize = () => {
  reasonChartInstance?.resize()
  flowChartInstance?.resize()
}

onMounted(() => {
  nextTick(() => {
    initReasonChart()
    initFlowChart()
  })
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  reasonChartInstance?.dispose()
  flowChartInstance?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
.statistics-pool {
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.filter-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 20px;
  background: #ffffff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.cards-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.charts-row {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.chart-card {
  background: #ffffff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  padding: 20px;
}

.chart-card__header {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
}

.chart-card__header--with-action {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.chart-container {
  width: 100%;
  height: 300px;
}

.ranking-table-wrapper {
  padding: 0;
}

.ranking-table {
  width: 100%;
  border-collapse: collapse;
}

.ranking-table thead th {
  padding: 12px 16px;
  text-align: left;
  font-size: 13px;
  font-weight: 600;
  color: #909399;
  border-bottom: 1px solid #EBEEF5;
  background: #FAFAFA;
}

.ranking-table thead th:first-child {
  border-radius: 6px 0 0 0;
}

.ranking-table thead th:last-child {
  border-radius: 0 6px 0 0;
}

.ranking-table tbody td {
  padding: 12px 16px;
  font-size: 14px;
  color: #606266;
  border-bottom: 1px solid #F2F6FC;
}

.ranking-table tbody tr:hover {
  background: #F5F7FA;
}

.ranking-table tbody tr:last-child td {
  border-bottom: none;
}

.rank-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  font-size: 12px;
  font-weight: 700;
  color: #ffffff;
}

.rank-badge--1 {
  background: #FFD700;
  color: #8B6914;
}

.rank-badge--2 {
  background: #C0C0C0;
  color: #555555;
}

.rank-badge--3 {
  background: #CD7F32;
  color: #ffffff;
}

.rank-text {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 24px;
  height: 24px;
  font-size: 13px;
  color: #909399;
  font-weight: 500;
}

.export-bar {
  display: flex;
  justify-content: flex-end;
}
</style>
