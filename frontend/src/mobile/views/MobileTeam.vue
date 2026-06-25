<template>
  <div class="mobile-team">
    <!-- 统计卡片 -->
    <div class="team-stats">
      <div class="stat-card">
        <div class="stat-icon" style="background: var(--primary-bg); color: var(--primary-color);">
          <van-icon name="friends-o" size="22" />
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ teamMembers.length }}</span>
          <span class="stat-label">团队成员</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: var(--success-light); color: var(--success-color);">
          <van-icon name="checked" size="22" />
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ onlineCount }}</span>
          <span class="stat-label">在线成员</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: var(--warning-light); color: var(--warning-color);">
          <van-icon name="aim" size="22" />
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ avgVisits }}</span>
          <span class="stat-label">人均拜访</span>
        </div>
      </div>
    </div>

    <!-- 成员列表 -->
    <div class="section-title">团队成员</div>
    <div class="member-list">
      <div
        v-for="member in teamMembers"
        :key="member.id"
        class="member-card"
        @click="viewMemberDetail(member)"
      >
        <div class="member-avatar">
          <van-icon name="manager-o" size="24" color="var(--primary-color)" />
          <div class="status-dot" :class="member.status"></div>
        </div>
        <div class="member-info">
          <div class="member-header">
            <span class="member-name">{{ member.name }}</span>
            <van-tag v-if="member.role === 'supervisor'" type="danger" size="small" round>主管</van-tag>
            <van-tag v-else-if="member.role === 'manager'" type="primary" size="small" round>客户经理</van-tag>
            <van-tag v-else-if="member.role === 'assistant'" type="success" size="small" round>助理</van-tag>
          </div>
          <span class="member-title">{{ member.title }}</span>
        </div>
        <div class="member-stats">
          <div class="mini-stat">
            <span class="value">{{ member.totalVisits }}</span>
            <span class="label">总拜访</span>
          </div>
          <div class="mini-stat">
            <span class="value">{{ member.completedVisits }}</span>
            <span class="label">已完成</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 成员详情弹窗 -->
    <van-popup
      v-model:show="showDetail"
      position="bottom"
      round
      :style="{ maxHeight: '70vh' }"
    >
      <div class="detail-content" v-if="selectedMember">
        <div class="detail-header">
          <div class="detail-avatar">
            <van-icon name="manager-o" size="32" color="#fff" />
          </div>
          <div class="detail-name-section">
            <h3>{{ selectedMember.name }}</h3>
            <div class="detail-tags">
              <van-tag v-if="selectedMember.role === 'supervisor'" type="danger" round>主管</van-tag>
              <van-tag v-else-if="selectedMember.role === 'manager'" type="primary" round>客户经理</van-tag>
              <van-tag v-else-if="selectedMember.role === 'assistant'" type="success" round>助理</van-tag>
              <van-tag :type="selectedMember.status === 'online' ? 'success' : 'default'" round>
                {{ selectedMember.status === 'online' ? '在线' : '离线' }}
              </van-tag>
            </div>
          </div>
        </div>

        <!-- 客户统计 -->
        <div class="detail-stats">
          <div class="detail-stat-item">
            <span class="detail-stat-value">{{ selectedMember.totalVisits }}</span>
            <span class="detail-stat-label">总拜访</span>
          </div>
          <div class="detail-stat-item">
            <span class="detail-stat-value">{{ selectedMember.completedVisits }}</span>
            <span class="detail-stat-label">已完成</span>
          </div>
          <div class="detail-stat-item">
            <span class="detail-stat-value">{{ selectedMember.customerCount || 0 }}</span>
            <span class="detail-stat-label">客户数</span>
          </div>
          <div class="detail-stat-item">
            <span class="detail-stat-value">{{ selectedMember.newCustomerCount || 0 }}</span>
            <span class="detail-stat-label">新增客户</span>
          </div>
        </div>

        <van-cell-group :border="false" class="detail-cells">
          <van-cell title="手机号" :value="selectedMember.phone" icon="phone-o" is-link :url="'tel:' + selectedMember.phone" />
          <van-cell title="职位" :value="selectedMember.title" icon="contact" />
          <van-cell title="状态" :value="selectedMember.status === 'online' ? '在线' : '离线'" icon="checked" />
          <van-cell title="完成率" :value="getCompletionRate(selectedMember)" icon="chart-trending-o" />
        </van-cell-group>

        <div class="detail-actions">
          <van-button type="primary" block round @click="showDetail = false">关闭</van-button>
        </div>
      </div>
    </van-popup>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import api from '../../utils/api.js'

var teamMembers = ref([])
var showDetail = ref(false)
var selectedMember = ref(null)

var onlineCount = computed(function() {
  return teamMembers.value.filter(function(m) { return m.status === 'online' }).length
})

var avgVisits = computed(function() {
  if (teamMembers.value.length === 0) return 0
  var total = teamMembers.value.reduce(function(sum, m) { return sum + m.totalVisits }, 0)
  return Math.round(total / teamMembers.value.length)
})

onMounted(function() {
  loadTeamMembers()
})

async function loadTeamMembers() {
  try {
    var data = await api.get('/system/teams', { params: { page: 1, pageSize: 100 } })
    if (data && data.items && data.items.length > 0) {
      var allMembers = []
      for (var i = 0; i < data.items.length; i++) {
        try {
          var members = await api.get('/system/teams/' + data.items[i].teamId + '/members')
          if (members && members.length) {
            allMembers = allMembers.concat(members.map(function(m) {
              return {
                id: m.id || m.userId,
                name: m.userName || m.name,
                phone: m.mobile || m.phone || '',
                title: m.position || m.title || '客户经理',
                role: m.role || (m.isLeader ? 'supervisor' : 'manager'),
                status: m.status || 'offline',
                totalVisits: m.totalVisits || 0,
                completedVisits: m.completedVisits || 0,
                customerCount: m.customerCount || 0,
                newCustomerCount: m.newCustomerCount || 0
              }
            }))
          }
        } catch (e) { /* skip */ }
      }
      if (allMembers.length > 0) {
        teamMembers.value = allMembers
      } else {
        loadMockMembers()
      }
    } else {
      loadMockMembers()
    }
  } catch (e) {
    loadMockMembers()
  }
}

function loadMockMembers() {
  teamMembers.value = [
    { id: 1, name: '王建国', phone: '13800138001', title: '团队主管', role: 'supervisor', status: 'online', totalVisits: 156, completedVisits: 142, customerCount: 48, newCustomerCount: 12 },
    { id: 2, name: '李明华', phone: '13900139002', title: '客户经理', role: 'manager', status: 'online', totalVisits: 89, completedVisits: 82, customerCount: 35, newCustomerCount: 8 },
    { id: 3, name: '张秀英', phone: '13700137003', title: '客户经理', role: 'manager', status: 'offline', totalVisits: 76, completedVisits: 70, customerCount: 28, newCustomerCount: 5 },
    { id: 4, name: '陈志强', phone: '13600136004', title: '客户经理', role: 'manager', status: 'online', totalVisits: 92, completedVisits: 88, customerCount: 31, newCustomerCount: 9 },
    { id: 5, name: '刘芳芳', phone: '13500135005', title: '团队助理', role: 'assistant', status: 'offline', totalVisits: 68, completedVisits: 65, customerCount: 22, newCustomerCount: 3 },
    { id: 6, name: '赵文博', phone: '13400134006', title: '客户经理', role: 'manager', status: 'online', totalVisits: 105, completedVisits: 98, customerCount: 40, newCustomerCount: 11 },
    { id: 7, name: '孙丽萍', phone: '13300133007', title: '团队助理', role: 'assistant', status: 'online', totalVisits: 54, completedVisits: 50, customerCount: 18, newCustomerCount: 4 }
  ]
}

function viewMemberDetail(member) {
  selectedMember.value = member
  showDetail.value = true
}

function getCompletionRate(member) {
  if (!member.totalVisits || member.totalVisits === 0) return '0%'
  return Math.round((member.completedVisits / member.totalVisits) * 100) + '%'
}
</script>

<style scoped>
.mobile-team {
  padding: var(--spacing-lg) var(--spacing-md) 80px;
  min-height: 100%;
  background: var(--bg-color);
}

.team-stats {
  display: flex;
  gap: 10px;
  margin-bottom: var(--spacing-lg);
}

.stat-card {
  flex: 1;
  background: var(--card-bg);
  border-radius: var(--radius-md);
  padding: var(--spacing-lg) 10px;
  display: flex;
  flex-direction: column;
  align-items: center;
  box-shadow: var(--shadow-sm);
}

.stat-icon {
  width: 40px;
  height: 40px;
  border-radius: var(--radius-sm);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 10px;
}

.stat-value {
  display: block;
  font-size: var(--font-xl);
  font-weight: 700;
  color: var(--text-primary);
  text-align: center;
  line-height: 1.2;
}

.stat-label {
  display: block;
  font-size: var(--font-xs);
  color: var(--text-hint);
  text-align: center;
  margin-top: 4px;
}

.section-title {
  font-size: var(--font-md);
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: var(--spacing-md);
  margin-top: var(--spacing-xs);
}

.member-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.member-card {
  background: var(--card-bg);
  border-radius: var(--radius-md);
  padding: 14px 16px;
  display: flex;
  align-items: center;
  box-shadow: var(--shadow-sm);
  cursor: pointer;
  transition: transform 0.2s;
  min-height: 44px;
}

.member-card:active {
  transform: scale(0.98);
}

.member-avatar {
  width: 44px;
  height: 44px;
  background: var(--primary-bg);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  margin-right: 12px;
  flex-shrink: 0;
}

.status-dot {
  position: absolute;
  bottom: 1px;
  right: 1px;
  width: 12px;
  height: 12px;
  border-radius: 50%;
  border: 2px solid var(--card-bg);
}

.status-dot.online {
  background: var(--success-color);
}

.status-dot.offline {
  background: var(--text-hint);
}

.member-info {
  flex: 1;
  min-width: 0;
}

.member-header {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 2px;
}

.member-name {
  font-size: var(--font-md);
  font-weight: 600;
  color: var(--text-primary);
}

.member-title {
  font-size: var(--font-sm);
  color: var(--text-secondary);
}

.member-stats {
  display: flex;
  gap: 16px;
  flex-shrink: 0;
}

.mini-stat {
  text-align: center;
}

.mini-stat .value {
  display: block;
  font-size: var(--font-md);
  font-weight: 700;
  color: var(--text-primary);
}

.mini-stat .label {
  display: block;
  font-size: var(--font-xs);
  color: var(--text-secondary);
}

/* 详情弹窗样式 */
.detail-content {
  padding: 0 0 16px;
  background: var(--card-bg);
}

.detail-header {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 24px 16px 16px;
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-dark) 100%);
  border-radius: var(--radius-lg) var(--radius-lg) 0 0;
  color: #FFFFFF;
}

.detail-avatar {
  width: 56px;
  height: 56px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.detail-name-section h3 {
  margin: 0 0 6px;
  font-size: var(--font-lg);
  color: #FFFFFF;
}

.detail-tags {
  display: flex;
  gap: 6px;
}

.detail-stats {
  display: flex;
  padding: 16px;
  gap: 0;
  border-bottom: 1px solid var(--divider-color);
}

.detail-stat-item {
  flex: 1;
  text-align: center;
  padding: 8px 0;
}

.detail-stat-value {
  display: block;
  font-size: var(--font-lg);
  font-weight: 700;
  color: var(--primary-color);
  line-height: 1.3;
}

.detail-stat-label {
  display: block;
  font-size: var(--font-xs);
  color: var(--text-hint);
  margin-top: 2px;
}

.detail-cells {
  margin-top: 0;
}

.detail-actions {
  padding: 16px;
}
</style>
