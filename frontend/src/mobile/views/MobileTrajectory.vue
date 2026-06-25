<template>
  <div class="trajectory-page">
    <!-- 固定筛选栏 - 紧跟导航栏下方 -->
    <div class="filter-bar">
      <div 
        class="member-selector" 
        :class="{ loading: isLoading, pressed: isPressed }"
        @click.stop="handleMemberPickerClick"
        @touchstart="onNavTouchStart"
        @touchend="onNavTouchEnd"
        @touchcancel="isPressed = false"
      >
        <van-icon v-if="!isLoading" name="arrow-down" size="12" color="#1989FA" class="dropdown-icon" :class="{ rotated: showMemberPicker }" />
        <van-loading v-else type="spinner" size="12" color="#1989FA" />
        <span class="selector-name">{{ currentMember.name }}</span>
        <van-icon name="expandable-outline" size="14" color="#1989FA" v-if="isTeamLeader && !isLoading" />
      </div>
      <div class="date-selector" @click="openDatePicker">
        <van-icon name="calendar-o" size="12" color="#1989FA" />
        <span>{{ formatDate(selectedDate) }}</span>
      </div>
    </div>

    <!-- 地图区域 -->
    <div class="map-area">
      <div ref="mapContainer" class="map-content"></div>
      <div class="map-loading" v-if="mapLoading && !mapError">
        <van-loading type="spinner" color="#1989FA" />
        <span>加载地图中...</span>
      </div>
      <div class="map-error" v-if="mapError">
        <van-icon name="warning-o" size="32" color="#F56C6C" />
        <span>{{ mapErrorMessage }}</span>
        <van-button size="small" type="primary" plain @click="retryMap">重新加载</van-button>
      </div>
    </div>

    <!-- 底部内容面板 - 从底部滑入 -->
    <div 
      class="bottom-panel"
      :class="{ 'panel-expanded': isExpanded, 'panel-collapsed': !isExpanded }"
    >
      <div class="panel-handle" @click="togglePanel">
        <div class="handle-bar"></div>
        <span class="handle-text">{{ isExpanded ? '收起' : '展开' }}</span>
      </div>
      <div class="panel-body" ref="panelBodyRef" @touchstart="onPanelTouchStart" @touchmove="onPanelTouchMove" @touchend="onPanelTouchEnd">
        <div class="action-buttons">
          <div class="action-btn" @click="onActionClick('checkin')">
            <div class="action-icon-wrap blue">
              <van-icon name="camera" size="20" color="#fff" />
            </div>
            <span class="action-label">打卡</span>
          </div>
          <div class="action-btn" @click="onActionClick('customers')">
            <div class="action-icon-wrap pink">
              <van-icon name="friends-o" size="20" color="#fff" />
            </div>
            <span class="action-label">客户</span>
          </div>
          <div class="action-btn" @click="goToTasks">
            <div class="action-icon-wrap orange">
              <van-icon name="todo-list-o" size="20" color="#fff" />
            </div>
            <span class="action-label">任务</span>
          </div>
        </div>

        <div class="route-summary">
          <div class="summary-header">
            <div class="summary-title">
              <van-icon name="chart-trending-o" size="18" color="#1989FA" />
              <span>路线详情</span>
            </div>
            <div class="summary-tabs">
              <span class="tab-item" :class="{ active: timeRange === 'today' }" @click="switchTimeRange('today')">今日</span>
              <span class="tab-divider">|</span>
              <span class="tab-item" :class="{ active: timeRange === 'week' }" @click="switchTimeRange('week')">本周</span>
            </div>
          </div>
          <div class="summary-stats">
            <div class="summary-stat" :class="{ highlight: highlightIndex === 0 }" @click="highlightStat(0)">
              <div class="stat-icon-wrap blue">
                <van-icon name="friends-o" size="20" color="#fff" />
              </div>
              <div class="stat-content">
                <span class="stat-value">{{ currentStats.customerCount }}</span>
                <span class="stat-label">客户数</span>
              </div>
              <div class="stat-trend up">
                <van-icon name="arrow-up" size="12" />
                <span>12%</span>
              </div>
            </div>
            <div class="summary-stat" :class="{ highlight: highlightIndex === 1 }" @click="highlightStat(1)">
              <div class="stat-icon-wrap green">
                <van-icon name="location-o" size="20" color="#fff" />
              </div>
              <div class="stat-content">
                <span class="stat-value">{{ currentStats.totalKm }}</span>
                <span class="stat-label">总公里</span>
              </div>
              <div class="stat-trend up">
                <van-icon name="arrow-up" size="12" />
                <span>8%</span>
              </div>
            </div>
            <div class="summary-stat" :class="{ highlight: highlightIndex === 2 }" @click="highlightStat(2)">
              <div class="stat-icon-wrap orange">
                <van-icon name="clock-o" size="20" color="#fff" />
              </div>
              <div class="stat-content">
                <span class="stat-value">{{ currentStats.photoStopTime }}</span>
                <span class="stat-label">拍照停留</span>
              </div>
              <div class="stat-trend down">
                <van-icon name="arrow-down" size="12" />
                <span>5%</span>
              </div>
            </div>
          </div>
        </div>

        <div class="checkin-list">
          <div class="list-header">
            <span class="list-title">
              <van-icon name="records-o" size="16" color="#666" />
              打卡记录
            </span>
            <span class="list-count">{{ reversedCheckinList.length }} 条</span>
          </div>
          <div class="timeline-container">
            <div class="timeline-line"></div>
            <div class="checkin-item" v-for="(item, index) in reversedCheckinList" :key="item.id">
              <div class="timeline-dot" :class="{ 'last': index === reversedCheckinList.length - 1 }"></div>
              <div class="checkin-card">
                <div class="checkin-time">
                  <van-icon name="clock-o" size="14" color="#1989FA" />
                  <span>{{ item.time }}</span>
                </div>
                <div class="checkin-content">
                  <div class="checkin-header">
                    <span class="checkin-name">{{ item.name }}</span>
                    <van-tag :type="item.type === '建档' ? 'primary' : 'warning'" size="small" round>{{ item.type }}打卡</van-tag>
                    <van-tag :type="item.customerType === '行内' ? 'success' : 'default'" size="small" round>{{ item.customerType }}客户</van-tag>
                  </div>
                  <p class="checkin-note">{{ item.note }}</p>
                  <div class="checkin-address">
                    <van-icon name="map-marker" size="14" color="#999" />
                    <span>{{ item.address }}</span>
                    <van-tag :type="item.range === '范围内' ? 'success' : 'danger'" size="mini">{{ item.range }}打卡</van-tag>
                  </div>
                  <div class="checkin-images" v-if="item.images.length > 0">
                    <div class="image-item" v-for="(img, idx) in item.images" :key="idx" @click="previewImage(item.images, idx)">
                      <van-icon name="photo" size="28" color="#ccc" />
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
        <div class="panel-spacer"></div>
      </div>
    </div>

    <!-- 弹出组件 -->
    <van-calendar
      v-model:show="showCalendar"
      :default-date="selectedDate"
      @confirm="onDateConfirm"
      :min-date="minDate"
      :max-date="maxDate"
      color="#1989FA"
    />

    <van-popup
      v-model:show="showMemberPicker"
      position="top"
      :style="{ background: 'transparent' }"
      :overlay="true"
      :close-on-click-overlay="true"
      @click-overlay="closeMemberPicker"
      :duration="0.25"
    >
      <div class="member-popup">
        <div class="popup-header">
          <span class="popup-title">选择团队成员</span>
          <span class="popup-subtitle">共 {{ teamMembers.length }} 人</span>
          <div class="popup-close" @click="closeMemberPicker">
            <van-icon name="cross" size="18" color="#999" />
          </div>
        </div>
        <div class="popup-search" v-if="teamMembers.length > 5">
          <van-search v-model="searchKeyword" placeholder="搜索成员姓名" shape="round" :clearable="true" />
        </div>
        <div class="popup-list">
          <div
            v-for="member in filteredMembers"
            :key="member.id"
            class="popup-item"
            :class="{ active: member.id === currentMember.id, switching: switchingMemberId === member.id }"
            @click="selectMember(member)"
          >
            <div class="popup-avatar" :class="{ 'avatar-leader': member.role === '团队主管' }">
              <van-icon name="user-o" size="20" />
            </div>
            <div class="popup-info">
              <span class="popup-name">{{ member.name }}</span>
              <span class="popup-role">{{ member.role }}</span>
            </div>
            <div class="popup-check" v-if="member.id === currentMember.id">
              <van-icon name="success" size="16" color="#fff" />
            </div>
            <van-loading v-if="switchingMemberId === member.id" type="spinner" size="16" color="#1989FA" class="popup-loading" />
          </div>
        </div>
      </div>
    </van-popup>

    <van-image-preview
      v-model:show="showImagePreview"
      :images="previewImages"
      :start-position="previewStartIndex"
    ></van-image-preview>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { getTeamMembers, getTeamTrajectory, getMemberTrajectory, getTrajectoryStats, getAnomalyAlerts } from '../../api/trajectory.js'

var router = useRouter()
var showMemberPicker = ref(false)
var showCalendar = ref(false)
var timeRange = ref('today')
var highlightIndex = ref(-1)
var mapLoading = ref(true)
var mapInstance = ref(null)
var mapContainer = ref(null)
var panelBodyRef = ref(null)
var mapError = ref(false)
var mapErrorMessage = ref('')
var isExpanded = ref(false)

var panelTouchStartY = 0
var isDragging = ref(false)

var currentDate = new Date()
var minDate = new Date(currentDate.getFullYear(), currentDate.getMonth() - 2, 1)
var maxDate = currentDate
var selectedDate = ref(currentDate)

var isTeamLeader = ref(true)
var currentMember = ref({ id: 1, name: '王小明', role: '团队主管' })

var teamMembers = ref([
  { id: 1, name: '王小明', role: '团队主管' },
  { id: 2, name: '李想', role: '客户经理' },
  { id: 3, name: '张明', role: '客户经理' },
  { id: 4, name: '陈丽', role: '客户经理' },
  { id: 5, name: '王强', role: '客户经理' }
])

var todayStats = ref({ customerCount: 18, totalKm: '7.2', photoStopTime: '2小时23分' })
var weekStats = ref({ customerCount: 86, totalKm: '42.5', photoStopTime: '15小时45分' })

var currentStats = computed(function() {
  return timeRange.value === 'today' ? todayStats.value : weekStats.value
})

var reversedCheckinList = computed(function() {
  return [...checkinList.value].reverse()
})

var showImagePreview = ref(false)
var previewImages = ref([])
var previewStartIndex = ref(0)

var isLoading = ref(false)
var isPressed = ref(false)
var switchingMemberId = ref(null)
var searchKeyword = ref('')

var filteredMembers = computed(function() {
  if (!searchKeyword.value) return teamMembers.value
  var keyword = searchKeyword.value.toLowerCase()
  return teamMembers.value.filter(function(m) {
    return m.name.toLowerCase().includes(keyword) || m.role.toLowerCase().includes(keyword)
  })
})

var checkinList = ref([
  {
    id: 1, time: '14:30', name: '何雯雨', type: '建档', customerType: '行内',
    note: '备注：这是一条打卡备注这是一条打卡备注这是一...',
    address: '浙江省杭州市稠州商业银行', range: '范围内', images: [1, 2, 3]
  },
  {
    id: 2, time: '14:30', name: '潘丽媛', type: '走访', customerType: '行外',
    note: '备注：走访客户了解需求...',
    address: '浙江省杭州市稠州商业银行', range: '范围外', images: [1, 2]
  }
])

function formatDate(date) {
  return date.getFullYear() + '年' + (date.getMonth() + 1) + '月' + date.getDate() + '日'
}

function handleMemberPickerClick() {
  if (!isTeamLeader.value) return
  isLoading.value = true
  setTimeout(function() {
    isLoading.value = false
    showMemberPicker.value = true
    searchKeyword.value = ''
  }, 150)
}

function onNavTouchStart() { isPressed.value = true }
function onNavTouchEnd() { isPressed.value = false }

function closeMemberPicker() {
  showMemberPicker.value = false
  searchKeyword.value = ''
}

function selectMember(member) {
  if (member.id === currentMember.value.id) { closeMemberPicker(); return }
  var memberId = member.id
  switchingMemberId.value = memberId
  setTimeout(function() {
    currentMember.value = member
    closeMemberPicker()
    switchingMemberId.value = null
    loadMemberData(memberId)
  }, 300)
}

function openDatePicker() { showCalendar.value = true }

function onDateConfirm(date) {
  selectedDate.value = date
  showCalendar.value = false
  loadDateData(date)
}

function switchTimeRange(range) { timeRange.value = range }
function highlightStat(index) { highlightIndex.value = highlightIndex.value === index ? -1 : index }

function togglePanel() {
  isExpanded.value = !isExpanded.value
  nextTick(function() {
    if (mapInstance.value) mapInstance.value.resize()
  })
}

function onPanelTouchStart(e) {
  panelTouchStartY = e.touches[0].clientY
  isDragging.value = true
}

function onPanelTouchMove(e) {
  if (!isDragging.value) return
  var deltaY = e.touches[0].clientY - panelTouchStartY

  if (panelBodyRef.value && panelBodyRef.value.scrollTop > 0 && deltaY < 0) return

  if (deltaY < -50 && isExpanded.value) {
    isExpanded.value = false
    nextTick(function() { if (mapInstance.value) mapInstance.value.resize() })
  } else if (deltaY > 50 && !isExpanded.value) {
    isExpanded.value = true
    nextTick(function() { if (mapInstance.value) mapInstance.value.resize() })
  }
}

function onPanelTouchEnd() { isDragging.value = false }

function loadMemberData(memberId) {
  var teamId = 'TEAM001'
  var today = new Date()
  var startDate = today.getFullYear() + '-' + String(today.getMonth() + 1).padStart(2, '0') + '-' + String(today.getDate()).padStart(2, '0')

  getTrajectoryStats(teamId, memberId, startDate, startDate).then(function(data) {
    if (data) {
      todayStats.value = {
        customerCount: data.customerCount || Math.floor(Math.random() * 20) + 10,
        totalKm: data.totalKm ? String(data.totalKm) : (Math.random() * 10 + 5).toFixed(1),
        photoStopTime: data.stayDuration || Math.floor(Math.random() * 3) + '小时' + Math.floor(Math.random() * 60) + '分'
      }
    }
  }).catch(function() {
    todayStats.value = {
      customerCount: Math.floor(Math.random() * 20) + 10,
      totalKm: (Math.random() * 10 + 5).toFixed(1),
      photoStopTime: Math.floor(Math.random() * 3) + '小时' + Math.floor(Math.random() * 60) + '分'
    }
  })

  if (memberId) {
    getMemberTrajectory(memberId, startDate, startDate).then(function(data) {
      if (data && data.points && data.points.length > 0 && mapInstance.value) {
        drawTrajectoryOnMap(data.points)
      }
    }).catch(function() {
      // ignore
    })
  }
}

function loadDateData(date) {
  var teamId = 'TEAM001'
  var dateStr = date.getFullYear() + '-' + String(date.getMonth() + 1).padStart(2, '0') + '-' + String(date.getDate()).padStart(2, '0')
  var memberId = currentMember.value.id !== 1 ? currentMember.value.id : null

  getTrajectoryStats(teamId, memberId, dateStr, dateStr).then(function(data) {
    if (data) {
      todayStats.value = {
        customerCount: data.customerCount || 10,
        totalKm: data.totalKm ? String(data.totalKm) : '5.0',
        photoStopTime: data.stayDuration || '1小时30分'
      }
    }
  }).catch(function() {
    var base = date.getDate() % 5
    todayStats.value = {
      customerCount: 10 + base * 3,
      totalKm: (5 + base).toFixed(1),
      photoStopTime: (1 + base * 0.5).toFixed(0) + '小时' + (base * 10 + 5) + '分'
    }
  })
}

async function loadTeamMembers() {
  try {
    var teamId = 'TEAM001'
    var data = await getTeamMembers(teamId)
    if (data && data.length > 0) {
      teamMembers.value = data.map(function(m) {
        return {
          id: m.managerId || m.userId || m.id,
          name: m.managerName || m.userName || m.name || '',
          role: m.isLeader ? '团队主管' : '客户经理'
        }
      })
      if (teamMembers.value.length > 0 && teamMembers.value[0].role === '团队主管') {
        currentMember.value = teamMembers.value[0]
        isTeamLeader.value = true
      }
    }
  } catch (e) {
    // keep default mock data
  }
}

function drawTrajectoryOnMap(points) {
  if (!mapInstance.value || !window._AMap) return
  var AMap = window._AMap
  var path = points.map(function(p) { return [p.lng || p.longitude, p.lat || p.latitude] })
  if (path.length < 2) return

  mapInstance.value.clearMap()
  mapInstance.value.add(new AMap.Polyline({
    path: path, strokeColor: '#1989FA', strokeWeight: 4,
    strokeOpacity: 0.8, lineJoin: 'round'
  }))

  var startMarker = new AMap.Marker({
    position: path[0],
    icon: new AMap.Icon({
      size: new AMap.Size(30, 30),
      image: 'data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="%234CAF50" stroke-width="2"%3E%3Cpath d="M20 10c0 6-8 12-8 12s-8-6-8-12a8 8 0 0 1 16 0Z"/%3E%3Ccircle cx="12" cy="10" r="3"/%3E%3C/svg%3E',
      imageSize: new AMap.Size(30, 30)
    }),
    offset: new AMap.Pixel(-15, -15)
  })
  startMarker.setLabel({ content: '<span style="color:#4CAF50;font-size:12px;font-weight:bold;">起点</span>', offset: new AMap.Pixel(0, 20) })
  mapInstance.value.add(startMarker)

  var endMarker = new AMap.Marker({
    position: path[path.length - 1],
    icon: new AMap.Icon({
      size: new AMap.Size(30, 30),
      image: 'data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="%23F56C6C" stroke-width="2"%3E%3Cpath d="M20 10c0 6-8 12-8 12s-8-6-8-12a8 8 0 0 1 16 0Z"/%3E%3Ccircle cx="12" cy="10" r="3"/%3E%3C/svg%3E',
      imageSize: new AMap.Size(30, 30)
    }),
    offset: new AMap.Pixel(-15, -15)
  })
  endMarker.setLabel({ content: '<span style="color:#F56C6C;font-size:12px;font-weight:bold;">终点</span>', offset: new AMap.Pixel(0, 20) })
  mapInstance.value.add(endMarker)

  mapInstance.value.setFitView()
}

function onActionClick(type) {
  var msg = type === 'checkin' ? '拍照打卡' : '附近客户'
  import('vant').then(function(v) { v.showToast(msg) })
}

function goToTasks() { router.push('/m/tasks') }

function previewImage(images, index) {
  previewImages.value = images.map(function(img, idx) {
    return 'https://via.placeholder.com/400x400?text=Image+' + (idx + 1)
  })
  previewStartIndex.value = index
  showImagePreview.value = true
}

function initMap() {
  mapError.value = false
  mapErrorMessage.value = ''
  if (!mapContainer.value) {
    mapLoading.value = false
    mapError.value = true
    mapErrorMessage.value = '地图容器初始化失败'
    return
  }

  import('@amap/amap-jsapi-loader').then(function(loader) {
    loader.default.load({
      key: 'b86f1f1d74c094cf74885dbeca118724',
      version: '2.0',
      plugins: ['AMap.Scale', 'AMap.ToolBar'],
      securityJsCode: 'your-security-code'
    }).then(function(AMap) {
      window._AMap = AMap
      var map = new AMap.Map(mapContainer.value, {
        center: [120.155174, 30.274158],
        zoom: 14,
        resizeEnable: true,
        viewMode: '2D',
        mapStyle: 'amap://styles/normal'
      })
      mapInstance.value = map

      map.on('tileerror', function(e) { console.warn('瓦片加载失败:', e.tileInfo) })

      setTimeout(hideMapLogo, 500)

      var routePath = [
        [120.1450, 30.2680], [120.1520, 30.2650], [120.1600, 30.2680],
        [120.1680, 30.2620], [120.1750, 30.2650], [120.1820, 30.2580]
      ]

      map.add(new AMap.Polyline({
        path: routePath, strokeColor: '#1989FA', strokeWeight: 4,
        strokeOpacity: 0.8, lineJoin: 'round'
      }))

      var startMarker = new AMap.Marker({
        position: routePath[0],
        icon: new AMap.Icon({
          size: new AMap.Size(30, 30),
          image: 'data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="%234CAF50" stroke-width="2"%3E%3Cpath d="M20 10c0 6-8 12-8 12s-8-6-8-12a8 8 0 0 1 16 0Z"/%3E%3Ccircle cx="12" cy="10" r="3"/%3E%3C/svg%3E',
          imageSize: new AMap.Size(30, 30)
        }),
        offset: new AMap.Pixel(-15, -15)
      })
      startMarker.setLabel({ content: '<span style="color:#4CAF50;font-size:12px;font-weight:bold;">起点</span>', offset: new AMap.Pixel(0, 20) })
      map.add(startMarker)

      var endMarker = new AMap.Marker({
        position: routePath[routePath.length - 1],
        icon: new AMap.Icon({
          size: new AMap.Size(30, 30),
          image: 'data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="%23F56C6C" stroke-width="2"%3E%3Cpath d="M20 10c0 6-8 12-8 12s-8-6-8-12a8 8 0 0 1 16 0Z"/%3E%3Ccircle cx="12" cy="10" r="3"/%3E%3C/svg%3E',
          imageSize: new AMap.Size(30, 30)
        }),
        offset: new AMap.Pixel(-15, -15)
      })
      endMarker.setLabel({ content: '<span style="color:#F56C6C;font-size:12px;font-weight:bold;">终点</span>', offset: new AMap.Pixel(0, 20) })
      map.add(endMarker)

      for (var i = 1; i < routePath.length - 1; i++) {
        map.add(new AMap.Marker({
          position: routePath[i],
          icon: new AMap.Icon({
            size: new AMap.Size(20, 20),
            image: 'data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="%23F5A623" stroke="white" stroke-width="2"%3E%3Ccircle cx="12" cy="12" r="10"/%3E%3C/svg%3E',
            imageSize: new AMap.Size(20, 20)
          }),
          offset: new AMap.Pixel(-10, -10)
        }))
      }

      map.addControl(new AMap.Scale())
      map.addControl(new AMap.ToolBar({ position: 'topRight', liteStyle: true }))
      mapLoading.value = false
    }).catch(function(e) {
      console.error('地图加载失败:', e)
      mapLoading.value = false
      mapError.value = true
      if (e && e.message) {
        if (e.message.includes('USERKEY_PLAT_NOMATCH')) mapErrorMessage.value = 'API密钥平台类型不匹配'
        else if (e.message.includes('INVALID_USER_KEY')) mapErrorMessage.value = 'API密钥无效'
        else mapErrorMessage.value = '地图加载失败，请检查网络'
      } else {
        mapErrorMessage.value = '地图加载失败，请检查网络'
      }
    })
  })
}

function hideMapLogo() {
  document.querySelectorAll('.amap-logo, .amap-copyright').forEach(function(el) {
    el.style.display = 'none'
    el.style.width = '0'
    el.style.height = '0'
    el.style.overflow = 'hidden'
  })
}

function retryMap() {
  mapLoading.value = true
  mapError.value = false
  setTimeout(function() {
    if (mapInstance.value) { mapInstance.value.destroy(); mapInstance.value = null }
    initMap()
  }, 500)
}

onMounted(function() { setTimeout(initMap, 100); loadTeamMembers() })
onUnmounted(function() { if (mapInstance.value) { mapInstance.value.destroy(); mapInstance.value = null } })
</script>

<style scoped>
.trajectory-page {
  position: relative;
  height: calc(100vh - 46px - 56px);
  overflow: hidden;
  background: var(--bg-color);
}

.filter-bar {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  z-index: var(--z-sticky);
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  padding: var(--spacing-sm) var(--spacing-md);
  background: var(--card-bg);
  box-shadow: var(--shadow-sm);
}

.member-selector {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 5px 10px;
  border-radius: 16px;
  background: linear-gradient(135deg, #E3F2FD 0%, #BBDEFB 100%);
  cursor: pointer;
  user-select: none;
  -webkit-user-select: none;
  -webkit-tap-highlight-color: transparent;
  transition: all 0.2s;
}

.member-selector:active,
.member-selector.pressed {
  background: linear-gradient(135deg, var(--primary-light) 0%, var(--primary-color) 100%);
  transform: scale(0.96);
}

.member-selector.loading {
  background: var(--bg-color);
}

.member-selector.loading .selector-name { color: var(--text-hint); }

.dropdown-icon {
  transition: transform 0.25s;
}

.dropdown-icon.rotated {
  transform: rotate(180deg);
}

.selector-name {
  font-size: var(--font-sm);
  font-weight: 600;
  color: var(--primary-color);
}

.date-selector {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 5px 10px;
  border-radius: var(--radius-full);
  background: var(--bg-color);
  font-size: var(--font-sm);
  color: var(--text-secondary);
  cursor: pointer;
  -webkit-tap-highlight-color: transparent;
  transition: all 0.2s;
}

.date-selector:active {
  background: var(--divider-color);
  transform: scale(0.96);
}

/* 地图区域 */
.map-area {
  position: absolute;
  top: 44px;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 1;
}

.map-content {
  width: 100%;
  height: 100%;
}

.map-loading {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  background: rgba(255, 255, 255, 0.9);
  padding: 20px 30px;
  border-radius: 12px;
  z-index: 10;
}

.map-loading span { font-size: 13px; color: #666; }

.map-error {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  background: rgba(255, 255, 255, 0.95);
  padding: 24px 32px;
  border-radius: 12px;
  z-index: 10;
  text-align: center;
}

.map-error span { font-size: 13px; color: #666; }

/* 底部内容面板 */
.bottom-panel {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: var(--z-modal);
  background: var(--bg-color);
  border-top-left-radius: var(--radius-lg);
  border-top-right-radius: var(--radius-lg);
  box-shadow: var(--shadow-lg);
  transition: height 0.35s cubic-bezier(0.4, 0, 0.2, 1);
  overflow: hidden;
}

.bottom-panel.panel-collapsed {
  height: 200px;
}

.bottom-panel.panel-expanded {
  height: calc(100% - 44px);
}

.panel-handle {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 8px 0 6px;
  cursor: pointer;
  background: #fff;
  -webkit-tap-highlight-color: transparent;
}

.handle-bar {
  width: 36px;
  height: 4px;
  background: #DDD;
  border-radius: 2px;
  margin-bottom: 4px;
}

.handle-text {
  font-size: 11px;
  color: #999;
}

.panel-body {
  height: calc(100% - 36px);
  overflow-y: auto;
  -webkit-overflow-scrolling: touch;
  overscroll-behavior: contain;
}

/* 操作按钮 */
.action-buttons {
  display: flex;
  gap: var(--spacing-sm);
  padding: var(--spacing-md);
  background: var(--card-bg);
}

.action-btn {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 5px;
  padding: 12px 0;
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-sm);
  transition: transform 0.2s;
}

.action-btn:active { transform: scale(0.96); }

.action-icon-wrap {
  width: 38px;
  height: 38px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
}

.action-icon-wrap.blue { background: var(--btn-primary-bg); box-shadow: 0 3px 8px rgba(74, 124, 247, 0.25); }
.action-icon-wrap.pink { background: linear-gradient(135deg, var(--danger-color), #F56C6C); box-shadow: 0 3px 8px rgba(245, 108, 108, 0.25); }
.action-icon-wrap.orange { background: linear-gradient(135deg, var(--accent-color), var(--warning-color)); box-shadow: 0 3px 8px rgba(245, 124, 0, 0.25); }

.action-label { font-size: var(--font-sm); color: var(--text-primary); font-weight: 500; }

.route-summary {
  margin: var(--spacing-md);
  background: var(--card-bg);
  border-radius: var(--radius-md);
  padding: var(--spacing-md);
  box-shadow: var(--shadow-sm);
}

.summary-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.summary-title {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  font-size: var(--font-lg);
  font-weight: 600;
  color: var(--text-primary);
}

.summary-tabs {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  font-size: var(--font-sm);
}

.tab-item {
  color: var(--text-hint);
  cursor: pointer;
  padding: 4px var(--spacing-sm);
  border-radius: var(--radius-sm);
  transition: all 0.2s;
}

.tab-item.active { color: var(--primary-color); background: var(--primary-bg); font-weight: 600; }
.tab-divider { color: var(--divider-color); }

.summary-stats { display: flex; gap: 6px; }

.summary-stat {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  padding: var(--spacing-sm) 4px;
  background: var(--bg-color);
  border-radius: var(--radius-md);
  transition: all 0.3s;
}

.summary-stat.highlight {
  background: linear-gradient(135deg, var(--primary-bg), var(--primary-light));
  transform: scale(1.05);
  box-shadow: var(--shadow-md);
}

.stat-icon-wrap {
  width: 32px;
  height: 32px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
}

.stat-icon-wrap.blue { background: var(--btn-primary-bg); }
.stat-icon-wrap.green { background: linear-gradient(135deg, var(--success-color), #66BB6A); }
.stat-icon-wrap.orange { background: linear-gradient(135deg, var(--accent-color), var(--warning-color)); }

.stat-content { text-align: center; }
.stat-value { display: block; font-size: var(--font-lg); font-weight: 700; color: var(--text-primary); line-height: 1.1; }
.stat-label { display: block; font-size: var(--font-xs); color: var(--text-hint); margin-top: 1px; }

.stat-trend { display: flex; align-items: center; gap: 2px; font-size: var(--font-xs); padding: 2px 4px; border-radius: var(--radius-xs); }
.stat-trend.up { color: var(--success-color); background: var(--success-light); }
.stat-trend.down { color: var(--danger-color); background: var(--danger-light); }

/* 打卡记录 */
.checkin-list { padding: 0 var(--spacing-md) var(--spacing-md); }

.list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--spacing-md) 0;
  margin-bottom: var(--spacing-md);
}

.list-title { display: flex; align-items: center; gap: 6px; font-size: var(--font-md); font-weight: 600; color: var(--text-secondary); }
.list-count { font-size: var(--font-xs); color: var(--text-hint); }

.timeline-container { position: relative; padding-left: 24px; }

.timeline-line {
  position: absolute;
  left: 7px;
  top: 12px;
  bottom: 12px;
  width: 2px;
  background: linear-gradient(180deg, var(--primary-color), var(--divider-color));
  border-radius: 1px;
}

.checkin-item { position: relative; margin-bottom: var(--spacing-md); }

.timeline-dot {
  position: absolute;
  left: -20px;
  top: 16px;
  width: 14px;
  height: 14px;
  background: var(--card-bg);
  border: 3px solid var(--primary-color);
  border-radius: 50%;
  z-index: var(--z-base);
}

.timeline-dot.last { border-color: var(--divider-color); }

.checkin-card {
  background: var(--card-bg);
  border-radius: var(--radius-md);
  padding: var(--spacing-md);
  box-shadow: var(--shadow-sm);
}

.checkin-time { display: flex; align-items: center; gap: 6px; font-size: var(--font-sm); color: var(--primary-color); margin-bottom: 10px; }
.checkin-header { display: flex; align-items: center; gap: var(--spacing-sm); margin-bottom: var(--spacing-sm); flex-wrap: wrap; }
.checkin-name { font-size: var(--font-lg); font-weight: 600; color: var(--text-primary); }

.checkin-note {
  font-size: var(--font-sm);
  color: var(--text-secondary);
  margin-bottom: var(--spacing-sm);
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.checkin-address { display: flex; align-items: center; gap: 6px; font-size: var(--font-sm); color: var(--text-hint); flex-wrap: wrap; }
.checkin-images { display: flex; gap: var(--spacing-sm); margin-top: 10px; }

.image-item {
  width: 64px;
  height: 64px;
  background: var(--bg-color);
  border-radius: var(--radius-sm);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
}

.image-item:active { transform: scale(0.95); }

.panel-spacer { height: 40px; }

.member-popup {
  background: var(--card-bg);
  border-radius: 0 0 var(--radius-lg) var(--radius-lg);
  box-shadow: var(--shadow-lg);
  overflow: hidden;
  margin-top: 92px;
}

.popup-header {
  display: flex;
  align-items: center;
  padding: var(--spacing-md);
  border-bottom: 1px solid var(--divider-color);
}

.popup-title { font-size: var(--font-lg); font-weight: 600; color: var(--text-primary); }
.popup-subtitle { font-size: var(--font-xs); color: var(--text-hint); margin-left: var(--spacing-sm); background: var(--bg-color); padding: 2px var(--spacing-sm); border-radius: 10px; }

.popup-close {
  margin-left: auto;
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: var(--bg-color);
  cursor: pointer;
}

.popup-close:active { background: var(--divider-color); }

.popup-search { padding: var(--spacing-sm) var(--spacing-md) 0; }
.popup-search :deep(.van-search) { padding: 0; }
.popup-search :deep(.van-search__content) { background: var(--bg-color); border-radius: 20px; }

.popup-list {
  max-height: 50vh;
  overflow-y: auto;
  padding: 4px 0;
}

.popup-item {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  padding: var(--spacing-md);
  cursor: pointer;
  transition: all 0.2s;
  -webkit-tap-highlight-color: transparent;
}

.popup-item:active { background: var(--bg-color); }
.popup-item.active { background: var(--primary-bg); }
.popup-item.switching { opacity: 0.7; }

.popup-avatar {
  width: 40px;
  height: 40px;
  background: linear-gradient(135deg, var(--primary-bg), var(--primary-light));
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--primary-color);
  flex-shrink: 0;
}

.popup-avatar.avatar-leader { background: linear-gradient(135deg, var(--warning-light), var(--accent-light)); color: var(--warning-color); }
.popup-item.active .popup-avatar { background: var(--btn-primary-bg); color: #fff; }

.popup-info { flex: 1; display: flex; flex-direction: column; gap: 3px; }
.popup-name { font-size: var(--font-md); font-weight: 500; color: var(--text-primary); }
.popup-item.active .popup-name { color: var(--primary-color); font-weight: 600; }
.popup-role { font-size: var(--font-xs); color: var(--text-hint); }

.popup-check {
  width: 22px;
  height: 22px;
  background: var(--btn-primary-bg);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  animation: checkPop 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

@keyframes checkPop {
  0% { transform: scale(0); opacity: 0; }
  50% { transform: scale(1.2); }
  100% { transform: scale(1); opacity: 1; }
}

.popup-loading { flex-shrink: 0; }

:deep(.amap-logo),
:deep(.amap-copyright) {
  display: none !important;
  width: 0 !important;
  height: 0 !important;
  overflow: hidden !important;
}
</style>
