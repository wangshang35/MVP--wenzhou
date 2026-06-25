<template>
  <div class="trajectory-page">
    <div class="page-header">
      <div class="header-left">
        <h2>团队轨迹</h2>
        <div class="online-status">
          <span class="online-dot"></span>
          <span class="online-text">{{ onlineCount }}/{{ teamMembers.filter(m => m.id !== 'all').length }} 人在线</span>
        </div>
      </div>
      <div class="header-actions">
        <el-date-picker
          v-model="selectedDateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          format="YYYY-MM-DD"
          value-format="YYYY-MM-DD"
          :shortcuts="dateShortcuts"
          @change="onDateRangeChange"
        />
      </div>
    </div>

    <div class="content-wrapper">
      <div class="sidebar">
        <div class="team-members">
          <div class="module-header">
            <h3>团队成员</h3>
          </div>
          <div class="module-body">
            <div class="member-list">
              <div
                v-for="member in teamMembers"
                :key="member.id"
                class="member-item"
                :class="{ active: selectedMember === member.id, 'is-all': member.id === 'all' }"
                @click="selectMember(member.id)"
              >
                <el-avatar :size="member.id === 'all' ? 44 : 40" :src="member.avatar">
                  {{ member.name.charAt(0) }}
                </el-avatar>
                <div class="member-info">
                  <div class="member-name" :class="{ 'is-all-name': member.id === 'all' }">{{ member.name }}</div>
                  <div class="member-role">{{ member.role }}</div>
                </div>
                <div v-if="member.id !== 'all'" class="member-status" :class="member.status"></div>
              </div>
            </div>
          </div>
        </div>

        <div class="alert-section">
          <div class="module-header">
            <h3>异常预警</h3>
          </div>
          <div class="module-body">
            <div class="alert-list">
              <div v-for="alert in alerts" :key="alert.id" class="alert-item">
                <el-icon :size="16" :color="getAlertColor(alert.type)">
                  <component :is="getAlertIcon(alert.type)" />
                </el-icon>
                <div class="alert-content">
                  <div class="alert-title">{{ alert.title }}</div>
                  <div class="alert-time">{{ alert.time }}</div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="map-section">
        <div class="map-container" ref="mapContainer">
          <div class="stats-card">
            <div class="stat-item">
              <div class="stat-icon customer-icon">
                <el-icon :size="16" color="#fff"><OfficeBuilding /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-value">{{ currentStats.customerCount }}</div>
                <div class="stat-label">客户数</div>
              </div>
            </div>
            <div class="stat-divider"></div>
            <div class="stat-item">
              <div class="stat-icon distance-icon">
                <el-icon :size="16" color="#fff"><Position /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-value">{{ currentStats.distance }}</div>
                <div class="stat-label">里程</div>
              </div>
            </div>
            <div class="stat-divider"></div>
            <div class="stat-item">
              <div class="stat-icon time-icon">
                <el-icon :size="16" color="#fff"><Calendar /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-value">{{ currentStats.stayTime }}</div>
                <div class="stat-label">时长</div>
              </div>
            </div>
          </div>
          <div class="map-controls">
            <div class="roadnet-toggle">
              <el-switch
                v-model="roadNetVisible"
                active-text="路网"
                size="small"
                @change="onRoadNetToggle"
              />
            </div>
            <div class="map-type-toggle">
              <el-radio-group v-model="mapType" size="small" @change="onMapTypeChange">
                <el-radio-button label="standard">标准</el-radio-button>
                <el-radio-button label="satellite">卫星</el-radio-button>
              </el-radio-group>
            </div>
          </div>
          <div v-if="mapLoading" class="map-loading">
            <el-icon class="is-loading" :size="32"><Loading /></el-icon>
            <span>地图加载中...</span>
          </div>
          <div v-if="mapError" class="map-error">
            <el-icon :size="48" color="#909399"><MapLocation /></el-icon>
            <p class="error-title">{{ mapError }}</p>
            <p class="error-desc">{{ errorDescription }}</p>
            <el-button type="primary" plain size="small" @click="retryLoadMap">
              <el-icon><RefreshRight /></el-icon>
              重新加载
            </el-button>
          </div>

          <transition name="timeline-slide">
            <div v-if="timelineVisible" class="timeline-panel" :style="panelWidth ? { width: panelWidth } : {}">
              <div class="timeline-drag-handle" @mousedown="onDragStart">
                <div class="drag-indicator"></div>
              </div>
              <div class="timeline-content-area">
              <div class="timeline-header">
                <div class="timeline-title">
                  <el-icon :size="16" color="var(--primary-color)"><Position /></el-icon>
                  <span>{{ timelineMemberName }} - 行动轨迹</span>
                  <span class="node-count-badge">{{ timelineNodes.length }}个节点</span>
                </div>
                <div class="timeline-actions">
                  <el-button size="small" text @click="closeTimeline">
                    <el-icon :size="14"><Close /></el-icon>
                  </el-button>
                </div>
              </div>
              <div class="timeline-body">
                <div class="timeline-scroll">
                  <div class="timeline-track">
                    <div v-for="(group, gIdx) in groupedTimelineNodes" :key="gIdx" class="time-period-group" :class="'period-' + group.period">
                      <div v-if="group.isFirstInDate && group.date" class="date-divider">
                        <div class="date-divider-line"></div>
                        <div class="date-divider-label">{{ group.dateLabel }}</div>
                        <div class="date-divider-line"></div>
                      </div>
                      <div class="period-header">
                        <div class="period-badge" :class="'badge-' + group.period">
                          <span class="period-dot"></span>
                          <span class="period-label">{{ group.label }}</span>
                          <span class="period-count">{{ group.nodes.length }}个节点</span>
                        </div>
                      </div>
                      <div class="period-nodes">
                    <div
                      v-for="(node, nIdx) in group.nodes"
                      :key="nIdx"
                      class="timeline-node"
                      :class="{ 'has-visit': node.visit, 'is-start': node.originalIdx === 0, 'is-end': node.originalIdx === timelineNodes.length - 1 }"
                      :style="{ animationDelay: Math.min(node.originalIdx * 60, 1200) + 'ms' }"
                    >
                      <div class="node-line">
                        <div class="node-dot" :class="getNodeDotClass(node, node.originalIdx)">
                          <el-icon v-if="node.originalIdx === 0" :size="10" color="#fff"><Promotion /></el-icon>
                          <el-icon v-else-if="node.originalIdx === timelineNodes.length - 1" :size="10" color="#fff"><Flag /></el-icon>
                          <el-icon v-else-if="node.visit" :size="10" color="#fff"><OfficeBuilding /></el-icon>
                        </div>
                        <div v-if="node.originalIdx < timelineNodes.length - 1" class="node-connector" :class="getConnectorClass(node, node.originalIdx)"></div>
                      </div>
                      <div class="node-content">
                        <div class="node-inner-card" @click="onNodeClick(node, node.originalIdx)">
                          <div class="node-header">
                            <div class="node-time">{{ node.time }}</div>
                            <div class="node-label">
                              <span v-if="node.originalIdx === 0" class="node-tag tag-start">起点</span>
                              <span v-else-if="node.originalIdx === timelineNodes.length - 1" class="node-tag tag-end">终点</span>
                              <span v-if="node.visit" class="node-tag tag-visit">
                                <el-icon :size="10"><OfficeBuilding /></el-icon>
                                拜访客户
                              </span>
                              <span v-else-if="node.originalIdx !== 0 && node.originalIdx !== timelineNodes.length - 1" class="node-tag tag-transit">移动中</span>
                              <span class="node-address">{{ node.address || '未知位置' }}</span>
                            </div>
                            <el-icon v-if="node.visit" :size="12" class="expand-icon" :class="{ expanded: node.expanded }">
                              <ArrowRight />
                            </el-icon>
                          </div>
                        </div>
                        <transition name="visit-expand">
                          <div v-if="node.visit && node.expanded" class="visit-detail">
                            <div class="visit-card">
                              <div class="visit-card-header">
                                <div class="customer-name-row">
                                  <span class="customer-name">{{ node.visit.customerName }}</span>
                                  <el-tag :type="node.visit.customerType === 'bank' ? 'success' : 'warning'" size="small" round>
                                    {{ node.visit.customerType === 'bank' ? '本行客户' : '外部客户' }}
                                  </el-tag>
                                </div>
                                <el-tag :type="getVisitStatusType(node.visit.status)" size="small" effect="light">
                                  {{ getVisitStatusText(node.visit.status) }}
                                </el-tag>
                              </div>
                              <div class="visit-card-body">
                                <div class="visit-info-row">
                                  <el-icon :size="14" color="var(--primary-color)"><Location /></el-icon>
                                  <span>{{ node.visit.address || '暂无地址' }}</span>
                                </div>
                                <div class="visit-info-row">
                                  <el-icon :size="14" color="var(--info-color)"><OfficeBuilding /></el-icon>
                                  <span>{{ node.visit.industry || '暂无行业信息' }}</span>
                                </div>
                                <div class="visit-info-row">
                                  <el-icon :size="14" color="var(--success-color)"><Calendar /></el-icon>
                                  <span>拜访时间：{{ formatVisitTime(node.visit.visitDate) }}</span>
                                </div>
                                <div v-if="node.visit.contactName || node.visit.contactPhone" class="visit-info-row">
                                  <el-icon :size="14" color="var(--primary-color)"><MapLocation /></el-icon>
                                  <span>{{ node.visit.contactName || '' }} {{ node.visit.contactPhone || '' }}</span>
                                </div>
                                <div v-if="node.visit.content" class="visit-content">
                                  <div class="visit-content-label">拜访内容</div>
                                  <div class="visit-content-text">{{ node.visit.content }}</div>
                                </div>
                                <div v-if="node.visit.nextVisitDate" class="visit-info-row highlight-row">
                                  <el-icon :size="14" color="var(--accent-color)"><Calendar /></el-icon>
                                  <span>下次拜访：{{ node.visit.nextVisitDate }}</span>
                                </div>
                                <div v-if="node.visit.reminderNote" class="visit-info-row reminder-row">
                                  <el-icon :size="14" color="var(--danger-color)"><Warning /></el-icon>
                                  <span>{{ node.visit.reminderNote }}</span>
                                </div>
                              </div>
                            </div>
                          </div>
                        </transition>
                      </div>
                    </div>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
              </div>
            </div>
          </transition>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick, watch, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { MapLocation, Loading, RefreshRight, Warning, Timer, Location, OfficeBuilding, Position, Calendar, ArrowRight, Close, Promotion, Flag } from '@element-plus/icons-vue'
import AMapLoader from '@amap/amap-jsapi-loader'
import { getTeamMembers, getTeamTrajectory, getMemberTrajectory, getTrajectoryStats, getAnomalyAlerts, getManagerVisits } from '@/api/trajectory'

const DEFAULT_TEAM_ID = 'TEAM001'

let mapInstance = null
let AMapInstance = null
let currentPolylines = []
let currentMarkers = []
let roadNetLayer = null
let baseMapLayer = null
let infoWindow = null

const mapContainer = ref(null)
const mapLoading = ref(true)
const mapError = ref('')
const errorDescription = ref('')
const selectedDateRange = ref([])
const selectedMember = ref('all')
const roadNetVisible = ref(false)
const mapType = ref('standard')

const onlineCount = ref(0)
const currentStats = ref({
  customerCount: 0,
  distance: '0 km',
  stayTime: '0h 0m'
})

const dataLoading = ref(false)

const dateShortcuts = [
  { text: '今天', value: () => { const d = new Date(); return [d, d] } },
  { text: '昨天', value: () => { const d = new Date(); d.setTime(d.getTime() - 3600 * 1000 * 24); return [d, d] } },
  { text: '近7天', value: () => { const d = new Date(); d.setTime(d.getTime() - 3600 * 1000 * 24 * 7); return [d, new Date()] } },
  { text: '近30天', value: () => { const d = new Date(); d.setTime(d.getTime() - 3600 * 1000 * 24 * 30); return [d, new Date()] } }
]

const teamMembers = ref([
  { id: 'all', name: '全部成员', role: '团队', status: 'online', avatar: '', color: '' }
])

const alerts = ref([])

const trajectoryData = ref({})

const memberColorMap = ref({})

const memberNameMap = ref({})

const timelineVisible = ref(false)
const timelineMemberName = ref('')
const timelineNodes = ref([])
const panelWidth = ref(null)
const isDragging = ref(false)

function closeTimeline() {
  timelineVisible.value = false
  timelineNodes.value = []
}

function toggleNodeExpand(idx) {
  if (timelineNodes.value[idx] && timelineNodes.value[idx].visit) {
    // 自动收起其他已展开的节点
    timelineNodes.value.forEach((n, i) => {
      if (i !== idx && n.expanded) n.expanded = false
    })
    timelineNodes.value[idx].expanded = !timelineNodes.value[idx].expanded
  }
}

function getNodeDotClass(node, idx) {
  if (idx === 0) return 'dot-start'
  if (idx === timelineNodes.value.length - 1) return 'dot-end'
  if (node.visit) return 'dot-visit'
  return 'dot-transit'
}

function getConnectorClass(node, idx) {
  const nextNode = timelineNodes.value[idx + 1]
  if (node.visit || (nextNode && nextNode.visit)) return 'connector-active'
  return 'connector-inactive'
}

function getTimePeriod(timeStr) {
  if (!timeStr) return 'other'
  const hour = parseInt(timeStr.split(':')[0], 10)
  if (isNaN(hour)) return 'other'
  if (hour >= 6 && hour < 12) return 'morning'
  if (hour >= 12 && hour < 14) return 'noon'
  if (hour >= 14 && hour < 18) return 'afternoon'
  if (hour >= 18 && hour < 22) return 'evening'
  return 'night'
}

function getTimePeriodLabel(period) {
  const labels = { morning: '上午', noon: '中午', afternoon: '下午', evening: '傍晚', night: '夜间', other: '' }
  return labels[period] || ''
}

function getTimePeriodIcon(period) {
  const icons = { morning: 'Sunny', noon: 'PartlyCloudy', afternoon: 'Sunny', evening: 'Sunset', night: 'Moon' }
  return icons[period] || ''
}

function extractDateTime(reportTime) {
  if (!reportTime) return { date: '', time: '' }
  if (reportTime.includes('T')) {
    const parts = reportTime.split('T')
    return { date: parts[0] || '', time: parts[1]?.substring(0, 5) || '' }
  }
  if (reportTime.includes(' ')) {
    const parts = reportTime.split(' ')
    return { date: parts[0] || '', time: parts[1]?.substring(0, 5) || '' }
  }
  return { date: '', time: reportTime }
}

function formatDateLabel(dateStr) {
  if (!dateStr) return ''
  const d = new Date(dateStr + 'T00:00:00')
  if (isNaN(d.getTime())) return dateStr
  const weekDays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
  const month = d.getMonth() + 1
  const day = d.getDate()
  const weekDay = weekDays[d.getDay()]
  const today = new Date()
  const todayStr = `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, '0')}-${String(today.getDate()).padStart(2, '0')}`
  const yesterday = new Date(today)
  yesterday.setDate(yesterday.getDate() - 1)
  const yesterdayStr = `${yesterday.getFullYear()}-${String(yesterday.getMonth() + 1).padStart(2, '0')}-${String(yesterday.getDate()).padStart(2, '0')}`
  if (dateStr === todayStr) return `今天 ${month}月${day}日 ${weekDay}`
  if (dateStr === yesterdayStr) return `昨天 ${month}月${day}日 ${weekDay}`
  return `${month}月${day}日 ${weekDay}`
}

const groupedTimelineNodes = computed(() => {
  const nodes = timelineNodes.value
  if (!nodes || nodes.length === 0) return []

  const groups = []
  let currentPeriod = null
  let currentDate = null
  let currentGroup = null

  nodes.forEach((node, idx) => {
    const period = getTimePeriod(node.time)
    const nodeDate = node.date || ''
    // 日期变化或时段变化时，开始新的分组
    if (nodeDate !== currentDate || period !== currentPeriod) {
      if (currentGroup) {
        groups.push(currentGroup)
      }
      currentDate = nodeDate
      currentPeriod = period
      currentGroup = {
        period,
        label: getTimePeriodLabel(period),
        date: nodeDate,
        dateLabel: formatDateLabel(nodeDate),
        isFirstInDate: true,
        nodes: [{ ...node, originalIdx: idx }]
      }
    } else {
      currentGroup.nodes.push({ ...node, originalIdx: idx })
    }
  })

  if (currentGroup) {
    groups.push(currentGroup)
  }

  // 标记每个日期的首次出现
  const seenDates = new Set()
  groups.forEach(g => {
    if (seenDates.has(g.date)) {
      g.isFirstInDate = false
    } else {
      g.isFirstInDate = true
      seenDates.add(g.date)
    }
  })

  return groups
})

function getVisitStatusType(status) {
  const map = { pending: 'warning', in_progress: '', completed: 'success', cancelled: 'danger' }
  return map[status] || 'info'
}

function getVisitStatusText(status) {
  const map = { pending: '待拜访', in_progress: '跟进中', completed: '已完成', cancelled: '已取消' }
  return map[status] || '未知'
}

function formatVisitTime(timeStr) {
  if (!timeStr) return ''
  if (timeStr.includes('T')) {
    const d = new Date(timeStr)
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
  }
  return timeStr
}

async function buildTimeline(managerId) {
  const points = trajectoryData.value[managerId] || []
  if (points.length === 0) {
    timelineVisible.value = false
    return
  }

  timelineMemberName.value = memberNameMap.value[managerId] || ''

  let visitList = []
  try {
    const { startDate, endDate } = getDateRange()
    const resp = await getManagerVisits(managerId, startDate, endDate)
    if (resp && resp.items) {
      visitList = resp.items
    }
  } catch (e) {
    console.warn('加载拜访记录失败:', e.message)
  }

  // 前端显式按日期+时间升序排序，不依赖后端排序
  const sortedPoints = [...points].sort((a, b) => {
    const da = (a.date || '') + (a.time || '')
    const db = (b.date || '') + (b.time || '')
    return da.localeCompare(db)
  })

  const nodes = sortedPoints.map((p) => {
    const matchedVisit = findMatchingVisit(p, visitList)
    return {
      time: p.time,
      date: p.date || '',
      lng: p.lng,
      lat: p.lat,
      address: matchedVisit ? matchedVisit.address : '',
      visit: matchedVisit ? {
        ...matchedVisit,
        customerType: matchedVisit.customerType || 'external',
        expanded: false
      } : null,
      expanded: false
    }
  })

  timelineNodes.value = nodes
  timelineVisible.value = true
}

function findMatchingVisit(point, visitList) {
  if (!visitList || visitList.length === 0) return null

  for (const v of visitList) {
    if (v.longitude && v.latitude) {
      const vLng = Number(v.longitude)
      const vLat = Number(v.latitude)
      const dist = Math.sqrt(Math.pow(point.lng - vLng, 2) + Math.pow(point.lat - vLat, 2))
      if (dist < 0.003) return v
    }

    if (v.visitDate && point.time) {
      const visitTime = v.visitDate
      if (visitTime.includes('T')) {
        const vHour = visitTime.split('T')[1]?.substring(0, 5) || ''
        if (vHour === point.time) return v
      }
    }
  }
  return null
}

function getAlertColor(type) {
  const colors = { warning: '#E6A23C', timeout: '#F56C6C', location: '#909399' }
  return colors[type] || '#909399'
}

function getAlertIcon(type) {
  const icons = { warning: Warning, timeout: Timer, location: Location }
  return icons[type] || Warning
}

function selectMember(id) {
  selectedMember.value = id
  loadTrajectoryData()
  loadStats()
  if (id !== 'all') {
    nextTick(() => {
      setTimeout(() => buildTimeline(id), 300)
    })
  } else {
    closeTimeline()
  }
}

function updateOnlineCount() {
  onlineCount.value = teamMembers.value.filter(m => m.id !== 'all' && m.status === 'online').length
}

function updateStats() {
  loadStats()
}

function getDateRange() {
  if (!selectedDateRange.value || selectedDateRange.value.length !== 2) {
    const d = new Date()
    const dateStr = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
    return { startDate: dateStr, endDate: dateStr }
  }
  const s = selectedDateRange.value[0]
  const e = selectedDateRange.value[1]
  const format = (d) => {
    if (typeof d === 'string') return d
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
  }
  return {
    startDate: format(s),
    endDate: format(e)
  }
}

async function loadTeamMembers() {
  try {
    const data = await getTeamMembers(DEFAULT_TEAM_ID)
    if (data && data.members) {
      const allItem = { id: 'all', name: '全部成员', role: '团队', status: 'online', avatar: '', color: '' }
      teamMembers.value = [allItem, ...data.members]

      const colorMap = {}
      const nameMap = {}
      data.members.forEach(m => {
        colorMap[m.id] = m.color || '#409EFF'
        nameMap[m.id] = m.name
      })
      memberColorMap.value = colorMap
      memberNameMap.value = nameMap

      onlineCount.value = data.onlineCount || 0
    }
  } catch (e) {
    console.warn('加载团队成员失败:', e.message)
    const fallback = [
      { id: 'all', name: '全部成员', role: '团队', status: 'online', avatar: '', color: '' }
    ]
    teamMembers.value = fallback
    onlineCount.value = 0
  }
}

async function loadTrajectoryData() {
  if (!mapInstance || !AMapInstance) return

  dataLoading.value = true
  const { startDate, endDate } = getDateRange()

  try {
    if (selectedMember.value === 'all') {
      const data = await getTeamTrajectory(DEFAULT_TEAM_ID, startDate, endDate)
      const grouped = {}
      if (Array.isArray(data)) {
        data.forEach(item => {
          const pts = (item.points || []).map(p => {
            const { date, time } = extractDateTime(p.reportTime)
            return {
              lng: Number(p.longitude),
              lat: Number(p.latitude),
              time,
              date,
              name: ''
            }
          })
          // 按日期+时间升序排序
          pts.sort((a, b) => ((a.date || '') + (a.time || '')).localeCompare((b.date || '') + (b.time || '')))
          grouped[item.managerId] = pts
        })
      }
      trajectoryData.value = grouped
    } else {
      const data = await getMemberTrajectory(selectedMember.value, startDate, endDate)
      const points = (Array.isArray(data) ? data : []).map(p => {
        const { date, time } = extractDateTime(p.reportTime)
        return {
          lng: Number(p.longitude),
          lat: Number(p.latitude),
          time,
          date,
          name: ''
        }
      })
      // 按日期+时间升序排序
      points.sort((a, b) => ((a.date || '') + (a.time || '')).localeCompare((b.date || '') + (b.time || '')))
      trajectoryData.value = { [selectedMember.value]: points }
    }

    renderTrajectory()
  } catch (e) {
    console.warn('加载轨迹数据失败:', e.message)
    trajectoryData.value = {}
    clearTrajectory()
  } finally {
    dataLoading.value = false
  }
}

async function loadStats() {
  const { startDate, endDate } = getDateRange()
  try {
    const managerId = selectedMember.value === 'all' ? null : selectedMember.value
    const data = await getTrajectoryStats(DEFAULT_TEAM_ID, managerId, startDate, endDate)
    if (data) {
      currentStats.value = {
        customerCount: data.customerCount || 0,
        distance: data.distance || '0 km',
        stayTime: data.stayTime || '0h 0m'
      }
    }
  } catch (e) {
    console.warn('加载统计数据失败:', e.message)
    currentStats.value = { customerCount: 0, distance: '0 km', stayTime: '0h 0m' }
  }
}

async function loadAlerts() {
  try {
    const data = await getAnomalyAlerts(DEFAULT_TEAM_ID)
    alerts.value = Array.isArray(data) ? data : []
  } catch (e) {
    console.warn('加载异常预警失败:', e.message)
    alerts.value = []
  }
}

function onDateRangeChange() {
  loadTrajectoryData()
  loadStats()
}

watch(selectedMember, () => {
  loadTrajectoryData()
  loadStats()
})

async function initMap() {
  if (!mapContainer.value) return

  try {
    mapLoading.value = true
    mapError.value = ''
    errorDescription.value = ''

    const AMap = await AMapLoader.load({
      key: 'b86f1f1d74c094cf74885dbeca118724',
      version: '2.0',
      plugins: ['AMap.Marker', 'AMap.Scale', 'AMap.ToolBar', 'AMap.InfoWindow']
    })

    AMapInstance = AMap

    await nextTick()

    if (!mapContainer.value) {
      mapLoading.value = false
      return
    }

    baseMapLayer = new AMap.TileLayer()

    mapInstance = new AMap.Map(mapContainer.value, {
      zoom: 13,
      center: [120.6508, 28.0189],
      resizeEnable: true,
      dragEnable: true,
      zoomEnable: true,
      scrollWheel: true,
      doubleClickZoom: true,
      touchZoom: true,
      zooms: [3, 18],
      layers: [baseMapLayer],
      animateEnable: false
    })

    mapInstance.on('complete', () => {
      mapInstance.set('animateEnable', true)

      AMap.plugin(['AMap.Scale', 'AMap.ToolBar'], () => {
        try {
          if (mapInstance && typeof mapInstance.addControl === 'function') {
            mapInstance.addControl(new AMap.Scale())
            mapInstance.addControl(new AMap.ToolBar({ position: 'RT' }))
          }
        } catch (e) {
          console.warn('控件加载失败:', e.message)
        }
      })

      mapLoading.value = false
      loadTrajectoryData()
      loadStats()
    })

    mapInstance.on('error', (e) => {
      if (e && e.type === 'TileLoadError') {
        console.warn('瓦片加载失败:', e)
      }
    })
  } catch (error) {
    console.error('地图加载失败:', error)
    mapLoading.value = false
    if (error.name === 'AbortError' || error.message?.includes('ERR_ABORTED')) {
      return
    }
    if (error.message?.includes('无效的Key') || error.message?.includes('Invalid key')) {
      mapError.value = '地图服务配置异常'
      errorDescription.value = '高德地图 API Key 无效或已过期，请联系管理员检查配置'
    } else if (error.message?.includes('network') || error.message?.includes('Network')) {
      mapError.value = '网络连接失败'
      errorDescription.value = '无法连接高德地图服务器，请检查网络后重试'
    } else {
      mapError.value = '地图加载失败'
      errorDescription.value = '高德地图服务暂时不可用，请稍后重试或检查网络连接'
    }
  }
}

function renderTrajectory() {
  if (!mapInstance || !AMapInstance) return

  clearTrajectory()

  const data = trajectoryData.value
  if (selectedMember.value === 'all') {
    Object.keys(data).forEach(memberId => {
      renderMemberTrajectory(memberId)
    })
  } else {
    renderMemberTrajectory(selectedMember.value)
  }

  const allPoints = Object.values(data).flat()
  if (allPoints.length > 0) {
    mapInstance.setFitView(null, false, [80, 80, 100, 80])
  }
}

function renderMemberTrajectory(memberId) {
  const data = trajectoryData.value
  const points = data[memberId] || []
  if (points.length === 0) return

  const color = memberColorMap.value[memberId] || '#409EFF'
  const name = memberNameMap.value[memberId] || ''

  const path = points.map(p => [p.lng, p.lat])

  const polyline = new AMapInstance.Polyline({
    path: path,
    strokeColor: color,
    strokeWeight: 5,
    strokeOpacity: 0.9,
    lineJoin: 'round',
    lineCap: 'round',
    showDir: true,
    dirColor: '#fff'
  })
  mapInstance.add(polyline)
  currentPolylines.push(polyline)

  points.forEach((point, index) => {
    const isFirst = index === 0
    const isLast = index === points.length - 1
    let markerColor = color
    if (isFirst) markerColor = '#67C23A'
    if (isLast) markerColor = '#F56C6C'

    const marker = new AMapInstance.Marker({
      position: [point.lng, point.lat],
      content: `
        <div style="position: relative;">
          <div style="
            width: 14px;
            height: 14px;
            background: ${markerColor};
            border-radius: 50%;
            border: 2px solid #fff;
            box-shadow: 0 2px 8px rgba(0,0,0,0.35);
          "></div>
          <div style="
            position: absolute;
            top: 18px;
            left: 50%;
            transform: translateX(-50%);
            background: rgba(0,0,0,0.72);
            color: #fff;
            padding: 2px 6px;
            border-radius: 5px;
            font-size: 11px;
            font-weight: 500;
            white-space: nowrap;
          ">${point.time}</div>
        </div>
      `,
      offset: new AMapInstance.Pixel(-7, -7)
    })
    mapInstance.add(marker)
    currentMarkers.push(marker)
  })

  if (selectedMember.value === 'all' && name) {
    const midIndex = Math.floor(points.length / 2)
    const midPoint = points[midIndex]
    const labelMarker = new AMapInstance.Marker({
      position: [midPoint.lng + 0.015, midPoint.lat],
      content: `
        <div style="
          background: ${color};
          color: #fff;
          padding: 4px 10px;
          border-radius: 12px;
          font-size: 12px;
          font-weight: 500;
          box-shadow: 0 2px 8px rgba(0,0,0,0.25);
          white-space: nowrap;
        ">${name}</div>
      `,
      offset: new AMapInstance.Pixel(-20, -10)
    })
    mapInstance.add(labelMarker)
    currentMarkers.push(labelMarker)
  }
}

function clearTrajectory() {
  currentPolylines.forEach(polyline => {
    mapInstance.remove(polyline)
  })
  currentPolylines = []
  currentMarkers.forEach(marker => {
    mapInstance.remove(marker)
  })
  currentMarkers = []
}

function refreshMap() {
  if (mapInstance) {
    loadTrajectoryData()
    loadStats()
  }
}

function onDragStart(e) {
  isDragging.value = true
  const startX = e.clientX
  const startWidth = e.currentTarget.parentElement.offsetWidth

  const onMove = (ev) => {
    const delta = startX - ev.clientX
    const maxWidth = Math.min(400, window.innerWidth * 0.4)
    const newWidth = Math.max(200, Math.min(maxWidth, startWidth + delta))
    panelWidth.value = newWidth + 'px'
  }

  const onUp = () => {
    isDragging.value = false
    document.removeEventListener('mousemove', onMove)
    document.removeEventListener('mouseup', onUp)
  }

  document.addEventListener('mousemove', onMove)
  document.addEventListener('mouseup', onUp)
}

function onNodeClick(node, idx) {
  toggleNodeExpand(idx)

  if (node.lng && node.lat && mapInstance) {
    mapInstance.setZoomAndCenter(15, [node.lng, node.lat], false, 600)
    const infoContent = node.visit
      ? `<div style="padding:8px;font-size:13px;"><b>${node.visit.customerName}</b><br/>${node.address || ''}</div>`
      : `<div style="padding:8px;font-size:13px;">${node.time}<br/>${node.address || '移动中'}</div>`
    openMapInfoWindow(node.lng, node.lat, infoContent)
  }
}

function openMapInfoWindow(lng, lat, content) {
  if (!AMapInstance || !mapInstance) return
  if (!infoWindow) {
    infoWindow = new AMapInstance.InfoWindow({
      offset: new AMapInstance.Pixel(0, -20)
    })
  }
  infoWindow.setContent(content)
  infoWindow.open(mapInstance, [lng, lat])
}

function onRoadNetToggle(val) {
  if (!mapInstance || !AMapInstance) return
  if (val) {
    if (!roadNetLayer) {
      try {
        roadNetLayer = new AMapInstance.TileLayer.RoadNet({
          zIndex: 5,
          opacity: 1
        })
      } catch (e) {
        console.warn('创建路网图层失败:', e.message)
        return
      }
    }
    if (roadNetLayer) {
      mapInstance.add(roadNetLayer)
    }
  } else {
    if (roadNetLayer) {
      mapInstance.remove(roadNetLayer)
    }
  }
}

function onMapTypeChange() {
  if (!mapInstance || !AMapInstance) return

  const currentCenter = mapInstance.getCenter()
  const currentZoom = mapInstance.getZoom()

  if (baseMapLayer) {
    mapInstance.remove(baseMapLayer)
  }

  if (mapType.value === 'satellite') {
    baseMapLayer = new AMapInstance.TileLayer.Satellite()
  } else {
    baseMapLayer = new AMapInstance.TileLayer()
  }

  mapInstance.add(baseMapLayer)

  mapInstance.setCenter(currentCenter)
  mapInstance.setZoom(currentZoom)

  if (roadNetVisible.value) {
    if (!roadNetLayer) {
      try {
        roadNetLayer = new AMapInstance.TileLayer.RoadNet({
          zIndex: 5,
          opacity: 1
        })
      } catch (e) {
        console.warn('创建路网图层失败:', e.message)
        return
      }
    }
    mapInstance.add(roadNetLayer)
  }
}

function retryLoadMap() {
  mapError.value = ''
  errorDescription.value = ''
  if (mapInstance) {
    mapInstance.destroy()
    mapInstance = null
  }
  initMap()
}

onMounted(async () => {
  const d = new Date()
  const dateStr = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
  selectedDateRange.value = [dateStr, dateStr]

  await loadTeamMembers()
  await loadAlerts()

  initMap()
})

onUnmounted(() => {
  clearTrajectory()
  if (infoWindow) {
    infoWindow.close()
    infoWindow = null
  }
  if (roadNetLayer) {
    roadNetLayer = null
  }
  if (mapInstance) {
    mapInstance.destroy()
    mapInstance = null
  }
  AMapInstance = null
})
</script>

<style scoped>
.trajectory-page {
  height: 100%;
  display: flex;
  flex-direction: column;
  background: #f5f7fa;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
}

.page-header h2 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.header-left {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.online-status {
  display: flex;
  align-items: center;
  gap: 6px;
}

.online-dot {
  width: 8px;
  height: 8px;
  background: #67C23A;
  border-radius: 50%;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% {
    opacity: 1;
    transform: scale(1);
  }
  50% {
    opacity: 0.6;
    transform: scale(1.1);
  }
}

.online-text {
  font-size: 12px;
  color: #67C23A;
  font-weight: 500;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.content-wrapper {
  flex: 1;
  display: flex;
  gap: 20px;
  padding: 20px;
  overflow: hidden;
}

.sidebar {
  width: 320px;
  display: flex;
  flex-direction: column;
  gap: 20px;
  flex-shrink: 0;
  overflow: hidden;
}

.team-members,
.alert-section {
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.team-members {
  flex: 6 0 0;
  min-height: 0;
}

.alert-section {
  flex: 4 0 0;
  min-height: 0;
}

.module-header {
  flex-shrink: 0;
  padding: 16px 16px 12px;
  border-bottom: 1px solid #f0f2f5;
}

.team-members h3,
.alert-section h3 {
  margin: 0;
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

.module-body {
  flex: 1;
  min-height: 0;
  overflow-y: scroll;
  padding: 12px 16px 16px;
  scrollbar-width: thin;
  scrollbar-color: #c0c4cc transparent;
}

.module-body::-webkit-scrollbar {
  width: 6px;
}

.module-body::-webkit-scrollbar-track {
  background: transparent;
  border-radius: 3px;
}

.module-body::-webkit-scrollbar-thumb {
  background: #c0c4cc;
  border-radius: 3px;
}

.module-body::-webkit-scrollbar-thumb:hover {
  background: #909399;
}

.member-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.member-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
}

.member-item:hover {
  background: #f5f7fa;
}

.member-item.active {
  background: #ecf5ff;
}

.member-info {
  flex: 1;
}

.member-name {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.member-item.is-all {
  background: linear-gradient(135deg, #409EFF 0%, #67C23A 100%);
  border: 2px solid rgba(255, 255, 255, 0.3);
}

.member-item.is-all:hover {
  background: linear-gradient(135deg, #66B1FF 0%, #85CE61 100%);
}

.member-item.is-all.active {
  background: linear-gradient(135deg, #67C23A 0%, #409EFF 100%);
}

.member-item.is-all .member-name {
  font-weight: 600;
  color: #fff;
}

.member-item.is-all .member-role {
  color: rgba(255, 255, 255, 0.85);
}

.member-item.is-all :deep(.el-avatar) {
  background: rgba(255, 255, 255, 0.25);
  border: 2px solid rgba(255, 255, 255, 0.5);
  color: #fff;
  font-weight: 600;
}

.member-role {
  font-size: 12px;
  color: #909399;
  margin-top: 2px;
}

.member-status {
  width: 10px;
  height: 10px;
  border-radius: 50%;
}

.member-status.online {
  background: #67C23A;
}

.member-status.offline {
  background: #909399;
}

.member-status.busy {
  background: #E6A23C;
}

.alert-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.alert-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 10px;
  background: #fafafa;
  border-radius: 6px;
}

.alert-content {
  flex: 1;
}

.alert-title {
  font-size: 13px;
  color: #303133;
}

.alert-time {
  font-size: 12px;
  color: #909399;
  margin-top: 2px;
}

.map-section {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.map-container {
  flex: 1;
  position: relative;
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.map-controls {
  position: absolute;
  top: 12px;
  right: 80px;
  z-index: 10;
  display: flex;
  flex-direction: row;
  gap: 10px;
}

.roadnet-toggle {
  background: rgba(255, 255, 255, 0.94);
  padding: 6px 14px;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  backdrop-filter: blur(4px);
  display: flex;
  align-items: center;
  gap: 6px;
}

.roadnet-toggle :deep(.el-switch__label) {
  font-size: 13px;
  color: #606266;
  font-weight: 500;
}

.roadnet-toggle :deep(.el-switch__label.is-active) {
  color: #409EFF;
}

.map-type-toggle {
  background: rgba(255, 255, 255, 0.94);
  padding: 6px 10px;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  backdrop-filter: blur(4px);
  display: flex;
  align-items: center;
}

.map-loading {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 12px;
  background: rgba(255, 255, 255, 0.9);
  z-index: 5;
}

.map-loading span {
  font-size: 14px;
  color: #606266;
}

.map-error {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 12px;
  background: linear-gradient(180deg, #f8fafc 0%, #eef2f7 100%);
  z-index: 5;
}

.error-title {
  font-size: 18px;
  font-weight: 600;
  color: #374151;
  margin: 0;
}

.error-desc {
  font-size: 14px;
  color: #6b7280;
  margin: 0;
  max-width: 320px;
  text-align: center;
  line-height: 1.5;
}

.stats-card {
  position: absolute;
  top: 12px;
  left: 12px;
  z-index: 10;
  background: rgba(255, 255, 255, 0.94);
  border-radius: 8px;
  padding: 8px 12px;
  display: flex;
  align-items: center;
  gap: 14px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  backdrop-filter: blur(4px);
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 6px;
}

.stat-icon {
  width: 28px;
  height: 28px;
  border-radius: 7px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.stat-icon.customer-icon {
  background: linear-gradient(135deg, #409EFF 0%, #67C23A 100%);
}

.stat-icon.distance-icon {
  background: linear-gradient(135deg, #67C23A 0%, #85CE61 100%);
}

.stat-icon.time-icon {
  background: linear-gradient(135deg, #E6A23C 0%, #F5A623 100%);
}

.stat-content {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.stat-label {
  font-size: 11px;
  color: #909399;
  margin-top: 1px;
}

.stat-divider {
  width: 1px;
  height: 24px;
  background: #e4e7ed;
}

:deep(.amap-copyright),
:deep(.amap-logo) {
  display: none !important;
}

@media (max-width: 768px) {
  .content-wrapper {
    flex-direction: column;
    padding: 12px;
    gap: 12px;
  }

  .sidebar {
    width: 100%;
    flex-direction: row;
    gap: 12px;
  }

  .team-members,
  .alert-section {
    flex: 1;
    height: 360px;
  }

  .map-section {
    min-height: 400px;
  }

  .timeline-panel {
    width: 100% !important;
    max-width: 100% !important;
    height: 50vh !important;
    top: auto !important;
    bottom: 0 !important;
    right: 0 !important;
    left: 0 !important;
    border-radius: var(--radius-lg) var(--radius-lg) 0 0 !important;
  }

  .timeline-drag-handle {
    display: none !important;
  }
}

.timeline-panel {
  position: absolute;
  top: 0;
  right: 0;
  bottom: 0;
  width: 360px;
  max-width: 40%;
  min-width: 280px;
  background: var(--card-bg);
  border-radius: var(--radius-lg) 0 0 var(--radius-lg);
  box-shadow: -4px 0 24px rgba(0, 0, 0, 0.12);
  z-index: 20;
  display: flex;
  flex-direction: row;
  overflow: hidden;
  transition: width 0.35s cubic-bezier(0.32, 0.72, 0, 1);
}

.timeline-panel::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  bottom: 0;
  width: 3px;
  background: linear-gradient(180deg, var(--primary-color), var(--accent-color), var(--primary-color));
  z-index: 3;
}

.timeline-drag-handle {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  width: 12px;
  padding: 0;
  cursor: ew-resize;
  flex-shrink: 0;
  z-index: 2;
}

.drag-indicator {
  width: 4px;
  height: 36px;
  background: var(--border-color);
  border-radius: var(--radius-full);
  transition: background 0.2s, height 0.2s;
}

.timeline-drag-handle:hover .drag-indicator {
  background: var(--primary-color);
  height: 48px;
}

.timeline-content-area {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.node-count-badge {
  display: inline-flex;
  align-items: center;
  padding: 2px 10px;
  border-radius: var(--radius-full);
  font-size: var(--font-xs);
  font-weight: 500;
  background: var(--primary-bg);
  color: var(--primary-color);
  border: 1px solid var(--primary-light);
}

.timeline-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--spacing-md) var(--spacing-lg);
  border-bottom: 1px solid var(--divider-color);
  flex-shrink: 0;
  user-select: none;
}

.timeline-title {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  font-size: var(--font-md);
  font-weight: 600;
  color: var(--text-primary);
}

.timeline-actions {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
}

.timeline-actions .el-button:hover {
  background: var(--primary-bg);
}

.timeline-body {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  scrollbar-width: thin;
  scrollbar-color: var(--border-color) transparent;
}

.timeline-body::-webkit-scrollbar {
  width: 6px;
}

.timeline-body::-webkit-scrollbar-track {
  background: transparent;
}

.timeline-body::-webkit-scrollbar-thumb {
  background: var(--border-color);
  border-radius: var(--radius-full);
}

.timeline-body::-webkit-scrollbar-thumb:hover {
  background: var(--text-hint);
}

.timeline-scroll {
  padding: var(--spacing-md) var(--spacing-lg);
}

.timeline-track {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-md);
}

.time-period-group {
  display: flex;
  flex-direction: column;
}

.time-period-group + .time-period-group {
  margin-top: var(--spacing-xs);
}

.date-divider {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  padding: var(--spacing-md) 0 var(--spacing-xs) 0;
}

.date-divider-line {
  flex: 1;
  height: 1px;
  background: var(--border-color);
}

.date-divider-label {
  font-size: var(--font-xs);
  font-weight: 600;
  color: var(--text-secondary);
  white-space: nowrap;
  padding: 3px 12px;
  background: var(--primary-bg);
  border-radius: var(--radius-full);
  border: 1px solid var(--primary-light);
  color: var(--primary-color);
}

.period-header {
  padding: 0 0 var(--spacing-sm) 0;
  position: sticky;
  top: 0;
  z-index: 5;
  background: var(--card-bg);
}

.period-badge {
  display: inline-flex;
  align-items: center;
  gap: var(--spacing-sm);
  padding: 4px 12px 4px 8px;
  border-radius: var(--radius-sm);
  font-size: var(--font-xs);
  font-weight: 500;
}

.period-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  flex-shrink: 0;
}

.period-label {
  font-weight: 600;
  letter-spacing: 0.04em;
}

.period-count {
  opacity: 0.6;
  margin-left: 2px;
}

.period-badge.badge-morning {
  background: #FFF8E1;
  color: #F57F17;
}
.period-badge.badge-morning .period-dot {
  background: #FFB300;
}

.period-badge.badge-noon {
  background: #FFF3E0;
  color: #E65100;
}
.period-badge.badge-noon .period-dot {
  background: #FF6D00;
}

.period-badge.badge-afternoon {
  background: #E8F5E9;
  color: #2E7D32;
}
.period-badge.badge-afternoon .period-dot {
  background: #43A047;
}

.period-badge.badge-evening {
  background: #EDE7F6;
  color: #5E35B1;
}
.period-badge.badge-evening .period-dot {
  background: #7E57C2;
}

.period-badge.badge-night {
  background: #E3F2FD;
  color: #1565C0;
}
.period-badge.badge-night .period-dot {
  background: #42A5F5;
}

.period-badge.badge-other {
  background: var(--divider-color);
  color: var(--text-secondary);
}
.period-badge.badge-other .period-dot {
  background: var(--text-hint);
}

.period-nodes {
  display: flex;
  flex-direction: column;
}

.period-morning .period-nodes {
  border-left: 2px solid #FFE082;
  margin-left: 3px;
}
.period-noon .period-nodes {
  border-left: 2px solid #FFAB40;
  margin-left: 3px;
}
.period-afternoon .period-nodes {
  border-left: 2px solid #A5D6A7;
  margin-left: 3px;
}
.period-evening .period-nodes {
  border-left: 2px solid #B39DDB;
  margin-left: 3px;
}
.period-night .period-nodes {
  border-left: 2px solid #90CAF9;
  margin-left: 3px;
}
.period-other .period-nodes {
  border-left: 2px solid var(--border-color);
  margin-left: 3px;
}

.timeline-node {
  display: flex;
  gap: var(--spacing-md);
  min-height: 48px;
  animation: node-enter 0.4s cubic-bezier(0.32, 0.72, 0, 1) backwards;
}

@keyframes node-enter {
  from {
    opacity: 0;
    transform: translateX(12px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.node-line {
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 32px;
  flex-shrink: 0;
  padding-top: 2px;
}

.node-dot {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  z-index: 1;
  transition: transform 0.25s cubic-bezier(0.34, 1.56, 0.64, 1), box-shadow 0.25s;
  position: relative;
}

.node-dot.dot-start {
  background: var(--success-color);
  box-shadow: 0 0 0 4px var(--success-light), 0 2px 8px rgba(46, 125, 50, 0.3);
}

.node-dot.dot-end {
  background: var(--danger-color);
  box-shadow: 0 0 0 4px var(--danger-light), 0 2px 8px rgba(198, 40, 40, 0.3);
}

.node-dot.dot-visit {
  background: var(--primary-color);
  box-shadow: 0 0 0 4px var(--primary-bg), 0 2px 8px rgba(74, 124, 247, 0.3);
  animation: dot-pulse 2.5s ease-in-out infinite;
}

.node-dot.dot-transit {
  width: 14px;
  height: 14px;
  background: var(--text-hint);
  box-shadow: 0 0 0 3px var(--divider-color);
}

@keyframes dot-pulse {
  0%, 100% { box-shadow: 0 0 0 4px var(--primary-bg), 0 2px 8px rgba(74, 124, 247, 0.3); }
  50% { box-shadow: 0 0 0 8px var(--primary-bg), 0 2px 12px rgba(74, 124, 247, 0.15); }
}

.timeline-node:hover .node-dot {
  transform: scale(1.15);
}

.node-connector {
  width: 2px;
  flex: 1;
  min-height: 24px;
  position: relative;
  transition: background 0.3s;
}

.node-connector.connector-active {
  background: linear-gradient(180deg, var(--primary-bg), var(--primary-color));
  width: 2.5px;
}

.node-connector.connector-inactive {
  background: linear-gradient(180deg, var(--divider-color), var(--border-color));
}

.node-connector::after {
  content: '';
  position: absolute;
  left: 50%;
  top: 50%;
  transform: translate(-50%, -50%);
  width: 4px;
  height: 4px;
  background: var(--primary-color);
  border-radius: 50%;
  opacity: 0;
  transition: opacity 0.2s;
}

.timeline-node:hover .node-connector::after {
  opacity: 0.6;
}

.node-content {
  flex: 1;
  padding-bottom: var(--spacing-md);
  min-width: 0;
}

.node-inner-card {
  background: var(--card-bg);
  border-radius: var(--radius-sm);
  padding: var(--spacing-sm) var(--spacing-md);
  border: 1px solid var(--divider-color);
  cursor: pointer;
  transition: border-color 0.2s, box-shadow 0.2s, transform 0.2s, background 0.2s;
}

.timeline-node:hover .node-inner-card {
  border-color: var(--primary-bg);
  box-shadow: var(--shadow-sm);
  transform: translateX(4px);
  background: var(--card-hover);
}

.timeline-node.has-visit .node-inner-card {
  border-left: 3px solid var(--primary-color);
}

.timeline-node.has-visit:hover .node-inner-card {
  border-left-color: var(--primary-dark);
  border-color: var(--primary-bg);
  border-left-color: var(--primary-dark);
}

.node-header {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  padding: 2px 0;
  flex-wrap: wrap;
}

.node-time {
  font-size: var(--font-sm);
  font-weight: 600;
  color: var(--text-primary);
  font-variant-numeric: tabular-nums;
  min-width: 48px;
  letter-spacing: 0.02em;
}

.node-label {
  display: flex;
  align-items: center;
  gap: 6px;
  flex-wrap: wrap;
}

.node-tag {
  display: inline-flex;
  align-items: center;
  gap: 3px;
  font-size: var(--font-xs);
  padding: 2px 10px;
  border-radius: var(--radius-full);
  font-weight: 500;
  line-height: 1.6;
  white-space: nowrap;
  border: 1px solid transparent;
}

.tag-start {
  background: var(--success-light);
  color: var(--success-color);
  border-color: var(--success-color);
}

.tag-end {
  background: var(--danger-light);
  color: var(--danger-color);
  border-color: var(--danger-color);
}

.tag-visit {
  background: var(--primary-bg);
  color: var(--primary-color);
  border-color: var(--primary-color);
}

.tag-transit {
  background: var(--divider-color);
  color: var(--text-secondary);
  border-color: var(--border-color);
}

.node-address {
  font-size: var(--font-xs);
  color: var(--text-hint);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 260px;
}

.expand-icon {
  transition: transform 0.3s cubic-bezier(0.34, 1.56, 0.64, 1), color 0.2s;
  color: var(--text-hint);
}

.expand-icon.expanded {
  transform: rotate(90deg);
  color: var(--primary-color);
}

.visit-detail {
  margin-top: var(--spacing-sm);
  overflow: hidden;
}

.visit-card {
  background: var(--card-bg);
  border-radius: var(--radius-md);
  border: 1px solid var(--border-color);
  overflow: hidden;
  box-shadow: var(--shadow-sm);
  transition: box-shadow 0.25s;
}

.visit-card:hover {
  box-shadow: var(--shadow-md);
}

.visit-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--spacing-md) var(--spacing-lg);
  background: linear-gradient(135deg, var(--primary-bg) 0%, var(--card-bg) 100%);
  border-bottom: 1px solid var(--divider-color);
  position: relative;
}

.visit-card-header::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 3px;
  background: var(--primary-color);
  border-radius: 0 2px 2px 0;
}

.customer-name-row {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.customer-name {
  font-size: var(--font-md);
  font-weight: 600;
  color: var(--text-primary);
}

.visit-card-body {
  padding: var(--spacing-md) var(--spacing-lg);
  display: flex;
  flex-direction: column;
  gap: var(--spacing-sm);
}

.visit-info-row {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  font-size: var(--font-sm);
  color: var(--text-secondary);
  padding: 4px 0;
  border-bottom: 1px solid var(--divider-color);
}

.visit-info-row:last-child {
  border-bottom: none;
}

.visit-info-row.highlight-row {
  background: var(--warning-light);
  padding: var(--spacing-sm) var(--spacing-md);
  border-radius: var(--radius-sm);
  border-bottom: none;
  color: var(--warning-color);
  font-weight: 500;
}

.visit-info-row.reminder-row {
  background: var(--danger-light);
  padding: var(--spacing-sm) var(--spacing-md);
  border-radius: var(--radius-sm);
  border-bottom: none;
  color: var(--danger-color);
  font-weight: 500;
}

.visit-content {
  margin-top: var(--spacing-xs);
  padding: var(--spacing-md);
  background: linear-gradient(135deg, var(--primary-bg) 0%, var(--card-bg) 100%);
  border-radius: var(--radius-sm);
  border: 1px solid var(--primary-bg);
}

.visit-content-label {
  font-size: var(--font-xs);
  color: var(--primary-color);
  margin-bottom: var(--spacing-xs);
  font-weight: 500;
}

.visit-content-text {
  font-size: var(--font-sm);
  color: var(--text-primary);
  line-height: 1.6;
}

.timeline-slide-enter-active {
  transition: transform 0.45s cubic-bezier(0.32, 0.72, 0, 1);
}

.timeline-slide-leave-active {
  transition: transform 0.3s cubic-bezier(0.4, 0, 1, 1);
}

.timeline-slide-enter-from,
.timeline-slide-leave-to {
  transform: translateX(100%);
}

.visit-expand-enter-active {
  transition: all 0.35s cubic-bezier(0.32, 0.72, 0, 1);
  max-height: 600px;
}

.visit-expand-leave-active {
  transition: all 0.25s cubic-bezier(0.4, 0, 1, 1);
  max-height: 600px;
}

.visit-expand-enter-from,
.visit-expand-leave-to {
  max-height: 0;
  opacity: 0;
}
</style>
