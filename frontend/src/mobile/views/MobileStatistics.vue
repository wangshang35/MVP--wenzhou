<template>
  <div class="mobile-statistics">
    <!-- Time Range Selector -->
    <div class="time-selector">
      <van-dropdown-menu active-color="var(--primary-color)">
        <van-dropdown-item v-model="timeRange" :options="timeOptions" @change="onTimeChange" />
      </van-dropdown-menu>
    </div>

    <!-- Overview Cards -->
    <div class="overview-cards">
      <div class="overview-card">
        <div class="card-icon" style="background: var(--primary-bg); color: var(--primary-color);">
          <van-icon name="records-o" size="20" />
        </div>
        <div class="card-info">
          <span class="card-value">{{ stats.totalVisits }}</span>
          <span class="card-label">总拜访</span>
        </div>
      </div>
      <div class="overview-card">
        <div class="card-icon" style="background: #E8F5E9; color: #2E7D32;">
          <van-icon name="friends-o" size="20" />
        </div>
        <div class="card-info">
          <span class="card-value">{{ stats.newCustomers }}</span>
          <span class="card-label">新增客户</span>
        </div>
      </div>
      <div class="overview-card">
        <div class="card-icon" style="background: #FFF3E0; color: #F57C00;">
          <van-icon name="gold-coin-o" size="20" />
        </div>
        <div class="card-info">
          <span class="card-value">{{ stats.revenue }}</span>
          <span class="card-label">业务额</span>
        </div>
      </div>
      <div class="overview-card">
        <div class="card-icon" style="background: #FCE4EC; color: #C2185B;">
          <van-icon name="chart-trending-o" size="20" />
        </div>
        <div class="card-info">
          <span class="card-value">{{ stats.conversionRate }}%</span>
          <span class="card-label">转化率</span>
        </div>
      </div>
    </div>

    <!-- Bar Chart (CSS Only) -->
    <div class="section-card">
      <div class="section-title">拜访趋势</div>
      <div class="bar-chart">
        <div v-for="(item, index) in visitTrend" :key="index" class="bar-item">
          <div class="bar-wrapper">
            <div class="bar" :style="{ height: item.percent + '%' }"></div>
          </div>
          <span class="bar-label">{{ item.label }}</span>
        </div>
      </div>
    </div>

    <!-- Team Ranking -->
    <div class="section-card">
      <div class="section-title">团队排行</div>
      <div class="ranking-list">
        <div
          v-for="(member, index) in teamRanking"
          :key="member.id"
          class="ranking-item"
        >
          <div class="rank-badge" :class="{ 'top-three': index < 3 }">
            {{ index + 1 }}
          </div>
          <div class="ranking-info">
            <span class="ranking-name">{{ member.name }}</span>
            <div class="ranking-progress">
              <div class="progress-bar">
                <div class="progress-fill" :style="{ width: member.completionRate + '%' }"></div>
              </div>
              <span class="progress-text">{{ member.completionRate }}%</span>
            </div>
          </div>
          <div class="ranking-stats">
            <span class="ranking-visits">{{ member.visits }}次</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../../utils/api.js'

var timeRange = ref('month')
var timeOptions = [
  { text: '本周', value: 'week' },
  { text: '本月', value: 'month' },
  { text: '本季度', value: 'quarter' },
  { text: '本年', value: 'year' }
]

var stats = ref({
  totalVisits: 342,
  newCustomers: 45,
  revenue: '235万',
  conversionRate: 28,
  totalCustomers: 128
})

var visitTrend = ref([
  { label: '周一', percent: 75 },
  { label: '周二', percent: 63 },
  { label: '周三', percent: 87 },
  { label: '周四', percent: 80 },
  { label: '周五', percent: 58 },
  { label: '周六', percent: 47 },
  { label: '周日', percent: 37 }
])

var teamRanking = ref([
  { id: 1, name: '王主管', visits: 45, completionRate: 95, newCustomers: 12, revenue: '58万' },
  { id: 2, name: '赵经理', visits: 38, completionRate: 88, newCustomers: 8, revenue: '42万' },
  { id: 3, name: '陈经理', visits: 35, completionRate: 92, newCustomers: 10, revenue: '39万' },
  { id: 4, name: '李经理', visits: 32, completionRate: 85, newCustomers: 7, revenue: '35万' },
  { id: 5, name: '张经理', visits: 28, completionRate: 80, newCustomers: 5, revenue: '28万' },
  { id: 6, name: '刘经理', visits: 25, completionRate: 75, newCustomers: 3, revenue: '23万' }
])

onMounted(function() {
  loadStatistics()
})

function onTimeChange() {
  loadStatistics()
}

async function loadStatistics() {
  try {
    var data = await api.get('/statistics', { params: { timeRange: timeRange.value } })
    if (data) {
      stats.value = {
        totalVisits: data.totalVisits || 0,
        newCustomers: data.newCustomers || 0,
        revenue: data.revenue || '0',
        conversionRate: data.conversionRate || 0,
        totalCustomers: data.totalCustomers || 0
      }
      if (data.visitTrend && data.visitTrend.length > 0) {
        visitTrend.value = data.visitTrend
      }
      if (data.teamRanking && data.teamRanking.length > 0) {
        teamRanking.value = data.teamRanking
      }
    }
  } catch (e) {
    console.log('使用模拟数据')
  }
}
</script>

<style scoped>
.mobile-statistics {
  min-height: 100%;
  background: var(--bg-color);
}

.time-selector {
  position: relative;
  z-index: 10;
}

.time-selector :deep(.van-dropdown-menu__bar) {
  background: var(--card-bg);
  box-shadow: none;
}

.time-selector :deep(.van-dropdown-menu__title) {
  color: var(--text-primary);
}

.overview-cards {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
  padding: 12px 16px;
}

.overview-card {
  background: var(--card-bg);
  border-radius: var(--radius-md);
  padding: 14px;
  display: flex;
  align-items: center;
  box-shadow: var(--shadow-sm);
}

.card-icon {
  width: 40px;
  height: 40px;
  border-radius: var(--radius-sm);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 10px;
  flex-shrink: 0;
}

.card-value {
  display: block;
  font-size: var(--font-lg);
  font-weight: 700;
  color: var(--text-primary);
}

.card-label {
  display: block;
  font-size: var(--font-xs);
  color: var(--text-secondary);
  margin-top: 2px;
}

.section-card {
  background: var(--card-bg);
  border-radius: var(--radius-md);
  margin: 12px 16px;
  padding: 16px;
  box-shadow: var(--shadow-sm);
}

.section-title {
  font-size: var(--font-md);
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 16px;
}

.bar-chart {
  display: flex;
  justify-content: space-around;
  align-items: flex-end;
  height: 160px;
  padding: 0 8px;
}

.bar-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 10%;
}

.bar-wrapper {
  width: 100%;
  height: 130px;
  display: flex;
  align-items: flex-end;
  justify-content: center;
}

.bar {
  width: 70%;
  background: linear-gradient(180deg, var(--primary-color) 0%, var(--primary-dark) 100%);
  border-radius: 4px 4px 0 0;
  min-height: 6px;
  transition: height 0.5s ease;
}

.bar-label {
  font-size: var(--font-xs);
  color: var(--text-secondary);
  margin-top: 6px;
}

.ranking-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.ranking-item {
  display: flex;
  align-items: center;
  gap: 12px;
  min-height: 44px;
}

.rank-badge {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: var(--divider-color);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: var(--font-sm);
  font-weight: 700;
  color: var(--text-secondary);
  flex-shrink: 0;
}

.rank-badge.top-three {
  background: linear-gradient(135deg, #FFD700 0%, #FFB700 100%);
  color: #8B4513;
}

.ranking-info {
  flex: 1;
  min-width: 0;
}

.ranking-name {
  display: block;
  font-size: var(--font-md);
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 4px;
}

.ranking-progress {
  display: flex;
  align-items: center;
  gap: 8px;
}

.progress-bar {
  flex: 1;
  height: 6px;
  background: var(--divider-color);
  border-radius: 3px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, var(--primary-color) 0%, var(--primary-dark) 100%);
  border-radius: 3px;
  transition: width 0.5s ease;
}

.progress-text {
  font-size: var(--font-xs);
  color: var(--text-secondary);
  flex-shrink: 0;
  width: 36px;
  text-align: right;
}

.ranking-stats {
  flex-shrink: 0;
}

.ranking-visits {
  font-size: var(--font-sm);
  font-weight: 600;
  color: var(--primary-color);
}
</style>
