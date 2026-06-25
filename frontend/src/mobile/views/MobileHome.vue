<template>
  <div class="mobile-home">
    <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
      <div class="home-content">
        <!-- Welcome Section -->
        <div class="welcome-section">
          <div class="welcome-text">
            <h2 class="welcome-name">{{ managerName }}</h2>
            <p class="welcome-date">{{ currentDate }}</p>
          </div>
          <div class="welcome-avatar">
            <van-icon name="manager-o" size="28" color="var(--primary-color)" />
          </div>
        </div>

        <!-- Stats Grid -->
        <div class="stats-grid">
          <div class="stat-card" @click="$router.push('/m/map')">
            <div class="stat-icon" style="background: var(--primary-bg); color: var(--primary-color);">
              <van-icon name="location-o" size="24" />
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ customerCount }}</span>
              <span class="stat-label">周边客户</span>
            </div>
          </div>
          <div class="stat-card" @click="$router.push('/m/visits')">
            <div class="stat-icon" style="background: #E8F5E9; color: #2E7D32;">
              <van-icon name="records-o" size="24" />
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ todayVisits }}</span>
              <span class="stat-label">今日拜访</span>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon" style="background: #FFF3E0; color: #F57C00;">
              <van-icon name="chart-trending-o" size="24" />
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ conversionRate }}%</span>
              <span class="stat-label">转化率</span>
            </div>
          </div>
          <div class="stat-card" @click="$router.push('/m/team')">
            <div class="stat-icon" style="background: #F3E5F5; color: #7B1FA2;">
              <van-icon name="friends-o" size="24" />
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ teamCount }}</span>
              <span class="stat-label">团队成员</span>
            </div>
          </div>
        </div>

        <!-- Quick Actions -->
        <div class="section-title">快捷操作</div>
        <div class="quick-actions">
          <van-button
            icon="location-o"
            type="primary"
            size="small"
            round
            @click="$router.push('/m/map')"
          >
            查看周边客户
          </van-button>
          <van-button
            icon="edit"
            type="success"
            size="small"
            round
            @click="$router.push('/m/visits')"
          >
            新建拜访
          </van-button>
          <van-button
            icon="search"
            type="default"
            size="small"
            round
            @click="$router.push('/m/map')"
          >
            搜索客户
          </van-button>
        </div>

        <!-- More Functions -->
        <div class="section-title">更多功能</div>
        <div class="more-grid">
          <div class="more-item" @click="$router.push('/m/pool/public')">
            <div class="more-icon" style="background: #E3F2FD; color: #1976D2;">
              <van-icon name="friends-o" size="22" />
            </div>
            <span class="more-label">公共池</span>
          </div>
          <div class="more-item" @click="$router.push('/m/pool/rules')">
            <div class="more-icon" style="background: #FFF3E0; color: #F57C00;">
              <van-icon name="setting-o" size="22" />
            </div>
            <span class="more-label">退回规则</span>
          </div>
          <div class="more-item" @click="$router.push('/m/pool/monitor')">
            <div class="more-icon" style="background: #E8F5E9; color: #2E7D32;">
              <van-icon name="chart-trending-o" size="22" />
            </div>
            <span class="more-label">池监控</span>
          </div>
          <div class="more-item" @click="$router.push('/m/pool/intervention')">
            <div class="more-icon" style="background: #FCE4EC; color: #C2185B;">
              <van-icon name="exchange" size="22" />
            </div>
            <span class="more-label">管理干预</span>
          </div>
          <div class="more-item" @click="$router.push('/m/templates')">
            <div class="more-icon" style="background: #F3E5F5; color: #7B1FA2;">
              <van-icon name="description" size="22" />
            </div>
            <span class="more-label">模板管理</span>
          </div>
          <div class="more-item" @click="$router.push('/m/tasks')">
            <div class="more-icon" style="background: #E0F7FA; color: #00838F;">
              <van-icon name="todo-list-o" size="22" />
            </div>
            <span class="more-label">任务管理</span>
          </div>
          <div class="more-item" @click="$router.push('/m/system/users')">
            <div class="more-icon" style="background: #EFEBE9; color: #4E342E;">
              <van-icon name="manager-o" size="22" />
            </div>
            <span class="more-label">用户管理</span>
          </div>
          <div class="more-item" @click="$router.push('/m/system/logs')">
            <div class="more-icon" style="background: #ECEFF1; color: #546E7A;">
              <van-icon name="records-o" size="22" />
            </div>
            <span class="more-label">操作日志</span>
          </div>
        </div>

        <!-- Recent Visits -->
        <div class="section-title">最近拜访</div>
        <div class="visit-list">
          <div
            v-for="visit in recentVisits"
            :key="visit.id"
            class="visit-card"
            @click="goToVisit(visit)"
          >
            <div class="visit-card-header">
              <div class="visit-customer">
                <van-icon name="shop-o" size="18" color="var(--primary-color)" />
                <span class="visit-name">{{ visit.customerName }}</span>
              </div>
              <van-tag
                :type="getStatusTagType(visit.status)"
                size="medium"
                round
              >
                {{ getStatusText(visit.status) }}
              </van-tag>
            </div>
            <div class="visit-card-body">
              <div class="visit-info-row">
                <van-icon name="clock-o" size="14" />
                <span>{{ visit.visitDate }}</span>
              </div>
              <div class="visit-info-row" v-if="visit.purpose">
                <van-icon name="label-o" size="14" />
                <span>{{ visit.purpose }}</span>
              </div>
            </div>
          </div>
          <van-empty v-if="recentVisits.length === 0" description="暂无拜访记录" />
        </div>
      </div>
    </van-pull-refresh>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import api from '../../utils/api.js'

var router = useRouter()

var refreshing = ref(false)
var managerName = ref('客户经理')
var customerCount = ref(0)
var todayVisits = ref(0)
var conversionRate = ref(0)
var teamCount = ref(0)

var recentVisits = ref([])

var currentDate = computed(function() {
  var date = new Date()
  return date.toLocaleDateString('zh-CN', { year: 'numeric', month: 'long', day: 'numeric', weekday: 'long' })
})

onMounted(function() {
  var manager = localStorage.getItem('manager')
  if (manager) {
    try {
      managerName.value = JSON.parse(manager).userName || '客户经理'
    } catch (e) {
      // ignore
    }
  }
  loadHomeData()
})

async function loadHomeData() {
  try {
    var statsData = await api.get('/statistics')
    if (statsData) {
      customerCount.value = statsData.totalCustomers || 0
      todayVisits.value = statsData.todayVisits || 0
      conversionRate.value = statsData.conversionRate || 0
    }
  } catch (e) {
    customerCount.value = 128
    todayVisits.value = 15
    conversionRate.value = 32
  }

  try {
    var visitApiResponse = await api.get('/visits', { params: { page: 1, pageSize: 5 } })
    var visitData = visitApiResponse.data
    if (visitData && visitData.items && visitData.items.length > 0) {
      recentVisits.value = visitData.items.map(function(v) {
        return {
          id: v.id,
          customerName: v.customerName || '-',
          visitDate: v.visitDate || '-',
          status: v.status || 'pending',
          purpose: v.purpose || ''
        }
      })
    }
  } catch (e) {
    recentVisits.value = []
  }

  try {
    var teamData = await api.get('/system/teams', { params: { page: 1, pageSize: 100 } })
    if (teamData && teamData.items) {
      var totalMembers = 0
      for (var i = 0; i < teamData.items.length; i++) {
        try {
          var members = await api.get('/system/teams/' + teamData.items[i].teamId + '/members')
          if (members) totalMembers += members.length || 0
        } catch (e2) {
          // ignore
        }
      }
      teamCount.value = totalMembers
    }
  } catch (e) {
    teamCount.value = 8
  }
}

function onRefresh() {
  loadHomeData().then(function() {
    refreshing.value = false
  }).catch(function() {
    refreshing.value = false
  })
}

function getStatusTagType(status) {
  var types = { completed: 'success', follow_up: 'warning', intention: 'primary', cancelled: 'danger', pending: 'warning', in_progress: 'primary' }
  return types[status] || 'default'
}

function getStatusText(status) {
  var texts = { completed: '已完成', follow_up: '跟进中', intention: '有意向', cancelled: '已取消', pending: '待拜访', in_progress: '跟进中' }
  return texts[status] || status
}

function goToVisit(visit) {
  router.push('/m/visits')
}
</script>

<style scoped>
.mobile-home {
  min-height: 100%;
  background: var(--bg-color);
}

.home-content {
  padding: 16px;
}

.welcome-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-dark) 100%);
  border-radius: var(--radius-lg);
  margin-bottom: 16px;
  color: #FFFFFF;
}

.welcome-name {
  font-size: var(--font-lg);
  font-weight: 700;
  margin: 0 0 4px;
}

.welcome-date {
  font-size: var(--font-sm);
  margin: 0;
  opacity: 0.8;
}

.welcome-avatar {
  width: 48px;
  height: 48px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.welcome-avatar :deep(.van-icon) {
  color: #FFFFFF !important;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
  margin-bottom: 20px;
}

.stat-card {
  background: var(--card-bg);
  border-radius: var(--radius-md);
  padding: 16px;
  display: flex;
  align-items: center;
  box-shadow: var(--shadow-sm);
  cursor: pointer;
  transition: transform 0.2s;
  min-height: 72px;
}

.stat-card:active {
  transform: scale(0.97);
}

.stat-icon {
  width: 44px;
  height: 44px;
  border-radius: var(--radius-sm);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 12px;
  flex-shrink: 0;
}

.stat-value {
  display: block;
  font-size: var(--font-lg);
  font-weight: 700;
  color: var(--text-primary);
}

.stat-label {
  display: block;
  font-size: var(--font-xs);
  color: var(--text-secondary);
  margin-top: 2px;
}

.section-title {
  font-size: var(--font-md);
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 12px;
}

.quick-actions {
  display: flex;
  gap: 8px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.quick-actions :deep(.van-button) {
  flex: 1;
  min-width: 0;
  height: 40px;
}

.visit-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.visit-card {
  background: var(--card-bg);
  border-radius: var(--radius-md);
  padding: 14px 16px;
  box-shadow: var(--shadow-sm);
  cursor: pointer;
  transition: transform 0.2s;
}

.visit-card:active {
  transform: scale(0.98);
}

.visit-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.visit-customer {
  display: flex;
  align-items: center;
  gap: 8px;
}

.visit-name {
  font-size: var(--font-md);
  font-weight: 600;
  color: var(--text-primary);
}

.visit-card-body {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.visit-info-row {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: var(--font-sm);
  color: var(--text-secondary);
}

.more-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
  margin-bottom: 20px;
}

.more-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  transition: transform 0.2s;
}

.more-item:active {
  transform: scale(0.95);
}

.more-icon {
  width: 48px;
  height: 48px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
}

.more-label {
  font-size: var(--font-xs);
  color: var(--text-secondary);
  text-align: center;
}
</style>
