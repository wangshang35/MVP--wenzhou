<template>
  <div class="page-container">
    <header class="header">
      <h1>周边客户</h1>
      <div class="search-bar">
        <el-input v-model="searchKeyword" placeholder="搜索客户名称" @keyup.enter="searchCustomers" clearable @clear="searchCustomers">
          <template #append>
            <el-button @click="searchCustomers">
              <el-icon><component :is="Search" /></el-icon>
            </el-button>
          </template>
        </el-input>
      </div>
    </header>
    <div class="map-wrapper">
      <div class="map-area">
        <Transition name="loading-fade">
          <div v-if="isLoading" class="map-loading-overlay">
            <div class="loading-content">
              <span class="loading-spinner"></span>
              <span class="loading-text">{{ loadingText }}</span>
            </div>
          </div>
        </Transition>
        <div ref="mapContainer" class="map-container"></div>
        <div v-if="mapError" class="map-fallback">
          <div class="map-icon">
            <el-icon><component :is="MapLocation" /></el-icon>
          </div>
          <p class="error-title">{{ mapError }}</p>
          <p class="error-desc">{{ errorDescription }}</p>
          <el-button type="primary" plain size="small" @click="retryLoadMap" class="retry-btn">
            <el-icon><component :is="RefreshRight" /></el-icon>
            重新加载
          </el-button>
        </div>
        <div v-if="!mapError && currentZoom < ZOOM_THRESHOLD" class="cluster-legend">
          <span class="legend-item legend-bank">行内</span>
          <span class="legend-item legend-external">行外</span>
        </div>
        <div v-if="!mapError" class="viewport-badge">
          <span>视口内 {{ displayCustomers.length }} 个客户</span>
        </div>
      </div>
      <div class="sidebar-panel">
        <div class="panel-header">
          <h3>周边客户列表</h3>
          <span class="count" :class="{ updating: isUpdating }">{{ displayCustomers.length }} 个客户</span>
        </div>
        <div class="customer-list">
          <TransitionGroup name="list-sort" tag="div">
            <div
              v-for="customer in displayCustomers"
              :key="customer.id"
              class="customer-item"
              :class="{ selected: selectedCustomer?.id === customer.id }"
              @click="selectCustomer(customer)"
            >
              <div class="customer-icon" :class="{ bank: customer.type === 'bank' }">
                <el-icon><component :is="OfficeBuilding" /></el-icon>
              </div>
              <div class="customer-info">
                <span class="customer-name">{{ customer.name }}</span>
                <el-tag :type="customer.type === 'bank' ? 'success' : 'warning'" size="small" round>
                  {{ customer.type === 'bank' ? '本行' : '行外' }}
                </el-tag>
                <span class="customer-address">{{ customer.address }}</span>
              </div>
              <div class="customer-distance" v-if="customer.distance">{{ formatDistance(customer.distance) }}</div>
            </div>
          </TransitionGroup>
          <el-empty v-if="displayCustomers.length === 0 && !isLoading" description="当前视口内暂无客户" :image-size="80" />
        </div>
      </div>
    </div>
    <div v-if="selectedCustomer" class="customer-card-overlay" @click.self="selectedCustomer = null">
      <div class="card-content">
        <div class="card-header">
          <h3>{{ selectedCustomer.name }}</h3>
          <el-button @click="selectedCustomer = null" class="close-btn">
            <el-icon><component :is="Close" /></el-icon>
          </el-button>
        </div>
        <div class="card-body">
          <div class="info-row">
            <span class="label">类型：</span>
            <el-tag :type="selectedCustomer.type === 'bank' ? 'success' : 'info'">
              {{ selectedCustomer.type === 'bank' ? '本行客户' : '外部客户' }}
            </el-tag>
          </div>
          <div class="info-row">
            <span class="label">行业：</span>
            <span>{{ selectedCustomer.industry || '-' }}</span>
          </div>
          <div class="info-row">
            <span class="label">地址：</span>
            <span>{{ selectedCustomer.address }}</span>
          </div>
          <div class="info-row">
            <span class="label">联系人：</span>
            <span>{{ selectedCustomer.contactName || '-' }}</span>
          </div>
          <div class="info-row">
            <span class="label">电话：</span>
            <a v-if="selectedCustomer.contactPhone" :href="'tel:' + selectedCustomer.contactPhone" class="phone-link">{{ selectedCustomer.contactPhone }}</a>
            <span v-else>-</span>
          </div>
          <div class="info-row" v-if="selectedCustomer.distance">
            <span class="label">距离：</span>
            <span>{{ formatDistance(selectedCustomer.distance) }}</span>
          </div>
        </div>
        <div class="card-actions">
          <el-button type="primary" @click="viewCustomerDetail(selectedCustomer.id)">
            <el-icon><component :is="View" /></el-icon>
            查看详情
          </el-button>
          <el-button type="success" @click="navigateToCustomer(selectedCustomer)">
            <el-icon><component :is="Position" /></el-icon>
            导航前往
          </el-button>
          <el-button type="info" @click="createVisitForCustomer">
            <el-icon><component :is="Calendar" /></el-icon>
            新建拜访
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import AMapLoader from '@amap/amap-jsapi-loader'
import {
  MapLocation, Search, OfficeBuilding, Close, View, Position,
  Calendar, RefreshRight
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { openNavigation } from '../utils/device.js'
import api from '../utils/api.js'

const router = useRouter()
const ZOOM_THRESHOLD = 14
const MOVE_DEBOUNCE_DELAY = 250
const ZOOM_DEBOUNCE_DELAY = 150

const searchKeyword = ref('')
const selectedCustomer = ref(null)
const mapContainer = ref(null)
const mapError = ref('')
const errorDescription = ref('')
const isLoading = ref(false)
const isUpdating = ref(false)
const loadingText = ref('加载中...')
const currentZoom = ref(14)
const displayCustomers = ref([])

let mapInstance = null
let markerCluster = null
let AMapInstance = null
let moveDebounceTimer = null
let zoomDebounceTimer = null
let allMasterData = []

function formatDistance(distance) {
  if (!distance) return ''
  if (distance >= 1000) return (distance / 1000).toFixed(1) + 'km'
  return distance + 'm'
}

function haversineDistance(lat1, lng1, lat2, lng2) {
  const R = 6371000
  const dLat = (lat2 - lat1) * Math.PI / 180
  const dLng = (lng2 - lng1) * Math.PI / 180
  const a = Math.sin(dLat / 2) ** 2 + Math.cos(lat1 * Math.PI / 180) * Math.cos(lat2 * Math.PI / 180) * Math.sin(dLng / 2) ** 2
  return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
}

function isInBounds(lat, lng, bounds) {
  if (!bounds) return true
  return lng >= bounds.west && lng <= bounds.east && lat >= bounds.south && lat <= bounds.north
}

function getMapBounds() {
  if (!mapInstance) return null
  const bounds = mapInstance.getBounds()
  if (!bounds) return null
  return {
    north: bounds.getNorth(), south: bounds.getSouth(),
    east: bounds.getEast(), west: bounds.getWest()
  }
}

async function loadAllCustomers() {
  try {
    const data = await api.get('/customers', { params: { page: 1, pageSize: 500 } })
    if (data && data.items && data.items.length > 0) {
      allMasterData = data.items
        .filter(c => c.latitude && c.longitude)
        .map(c => ({
          id: c.id,
          name: c.customerName || c.name,
          type: c.customerType === 'bank' ? 'bank' : 'external',
          lat: parseFloat(c.latitude),
          lng: parseFloat(c.longitude),
          address: c.address || '',
          industry: c.industry || '',
          contactName: c.contactName || '',
          contactPhone: c.contactPhone || '',
          customerNo: c.customerNo || ''
        }))
      return
    }
  } catch (error) {
    console.warn('加载客户数据失败:', error.message)
  }
  allMasterData = []
}

function filterCustomersByViewport() {
  if (!mapInstance || !allMasterData.length) {
    displayCustomers.value = [...allMasterData]
    return
  }
  const bounds = getMapBounds()
  if (!bounds) {
    displayCustomers.value = [...allMasterData]
    return
  }
  const center = mapInstance.getCenter()
  displayCustomers.value = allMasterData
    .filter(c => c.lat != null && c.lng != null && isInBounds(c.lat, c.lng, bounds))
    .map(c => {
      const d = haversineDistance(c.lat, c.lng, center.getLat(), center.getLng())
      return { ...c, distance: Math.round(d) }
    })
    .sort((a, b) => (a.distance || 0) - (b.distance || 0))
}

function createCustomerMarkers() {
  if (!AMapInstance) return []
  return displayCustomers.value
    .filter(c => c.lat != null && c.lng != null)
    .map(customer => {
      const color = customer.type === 'bank' ? '#2e7d32' : '#f57c00'
      const content = '<div style="display:flex;flex-direction:column;align-items:center;cursor:pointer">' +
        '<div style="width:12px;height:12px;background:' + color + ';border-radius:50%;border:2px solid white;box-shadow:0 1px 4px rgba(0,0,0,0.35)"></div>' +
        '<div style="margin-top:3px;background:white;color:#333;padding:2px 6px;border-radius:4px;font-size:12px;white-space:nowrap;max-width:130px;overflow:hidden;text-overflow:ellipsis;box-shadow:0 1px 3px rgba(0,0,0,0.12);line-height:1.3">' + customer.name + '</div>' +
        '</div>'
      const marker = new AMapInstance.Marker({
        position: [customer.lng, customer.lat],
        content: content,
        offset: new AMapInstance.Pixel(0, -22),
        extData: { ...customer }
      })
      marker.on('click', () => {
        const data = marker.getExtData()
        if (data) selectCustomer(data)
      })
      return marker
    })
}

function buildClusterContent(context) {
  let bankCount = 0, externalCount = 0
  const total = context.count || 0
  try {
    (context.markers || []).forEach(m => {
      const extData = m.getExtData ? m.getExtData() : null
      if (extData) {
        if (extData.type === 'bank') bankCount++
        else externalCount++
      }
    })
  } catch (e) { bankCount = total; externalCount = 0 }
  if (bankCount === 0 && externalCount === 0) return null
  const size = Math.min(total * 6 + 20, 120)
  const fontSize = Math.min(total * 0.8 + 10, 18)
  if (bankCount === 0) {
    return '<div class="cluster-badge cluster-external" style="width:' + size + 'px;height:' + size + 'px;font-size:' + fontSize + 'px"><span>' + externalCount + '</span></div>'
  }
  if (externalCount === 0) {
    return '<div class="cluster-badge cluster-bank" style="width:' + size + 'px;height:' + size + 'px;font-size:' + fontSize + 'px"><span>' + bankCount + '</span></div>'
  }
  const totalSize = Math.min((bankCount + externalCount) * 6 + 20, 140)
  const totalFontSize = Math.min((bankCount + externalCount) * 0.8 + 10, 20)
  return '<div style="position:relative;width:' + totalSize + 'px;height:' + totalSize + 'px">' +
    '<svg width="' + totalSize + '" height="' + totalSize + '" viewBox="0 0 36 36">' +
    '<circle cx="18" cy="18" r="16" fill="#f57c00" stroke="white" stroke-width="2"></circle>' +
    '<circle cx="18" cy="18" r="16" fill="transparent" stroke="#2e7d32" stroke-width="5"' +
    ' stroke-dasharray="' + (bankCount / total * 100.5) + ' ' + (100.5 - bankCount / total * 100.5) + '"' +
    ' stroke-dashoffset="0" transform="rotate(-90 18 18)"></circle></svg>' +
    '<div style="position:absolute;top:50%;left:50%;transform:translate(-50%,-50%);color:#333;font-size:' + totalFontSize + 'px;font-weight:bold;text-shadow:0 0 2px white">' + total + '</div></div>'
}

function destroyMarkerCluster() {
  if (markerCluster) {
    try {
      if (markerCluster._markers) {
        markerCluster._markers.forEach(m => { mapInstance && mapInstance.remove(m) })
      } else {
        markerCluster.clearMarkers()
        if (markerCluster.setMap) markerCluster.setMap(null)
      }
    } catch (e) { console.warn('清理标记失败:', e.message) }
    markerCluster = null
  }
}

function initMarkerCluster() {
  if (!mapInstance || !AMapInstance) return
  destroyMarkerCluster()
  const markers = createCustomerMarkers()
  if (markers.length === 0) return
  if (currentZoom.value < ZOOM_THRESHOLD && typeof AMapInstance.MarkerCluster === 'function') {
    try {
      markerCluster = new AMapInstance.MarkerCluster(mapInstance, markers, {
        gridSize: 80, maxZoom: ZOOM_THRESHOLD, zoomOnClick: true, averageCenter: true,
        clusterByZoomChange: true,
        renderClusterMarker: function (context) {
          const content = buildClusterContent(context)
          if (!content) return null
          return new AMapInstance.Marker({ content: content, offset: new AMapInstance.Pixel(0, 0), zIndex: 100 + (context.count || 0) })
        }
      })
    } catch (e) {
      console.warn('聚合标记加载失败，使用普通标记:', e.message)
      markers.forEach(m => mapInstance.add(m))
      markerCluster = { _markers: markers }
    }
  } else {
    markers.forEach(m => mapInstance.add(m))
    markerCluster = { _markers: markers }
  }
}

async function refreshViewportData() {
  if (!allMasterData.length) await loadAllCustomers()
  filterCustomersByViewport()
  initMarkerCluster()
}

function onZoomEndHandler() {
  if (zoomDebounceTimer) clearTimeout(zoomDebounceTimer)
  zoomDebounceTimer = setTimeout(() => {
    if (!mapInstance) return
    currentZoom.value = mapInstance.getZoom()
    isLoading.value = true; isUpdating.value = true; loadingText.value = '加载中...'
    refreshViewportData().then(() => { setTimeout(() => { isLoading.value = false; isUpdating.value = false }, 150) })
      .catch(() => { isLoading.value = false; isUpdating.value = false })
  }, ZOOM_DEBOUNCE_DELAY)
}

function onMapMoveStartHandler() {
  if (currentZoom.value >= ZOOM_THRESHOLD) { isLoading.value = true; isUpdating.value = true; loadingText.value = '加载中...' }
}

function onMapMoveEndHandler() {
  if (currentZoom.value >= ZOOM_THRESHOLD) {
    if (moveDebounceTimer) clearTimeout(moveDebounceTimer)
    moveDebounceTimer = setTimeout(() => {
      loadingText.value = '更新客户数据...'
      refreshViewportData().then(() => { setTimeout(() => { isLoading.value = false; isUpdating.value = false }, 150) })
        .catch(() => { isLoading.value = false; isUpdating.value = false })
    }, MOVE_DEBOUNCE_DELAY)
  }
}

const initMap = () => {
  if (!mapContainer.value) { mapError.value = '地图容器初始化失败'; errorDescription.value = '页面加载异常，请刷新重试'; return }
  mapError.value = ''; isLoading.value = true; loadingText.value = '初始化地图...'
  AMapLoader.load({ key: 'b86f1f1d74c094cf74885dbeca118724', version: '2.0', plugins: ['AMap.Marker'] })
    .then((AMap) => {
      AMapInstance = AMap
      mapInstance = new AMap.Map(mapContainer.value, { zoom: 14, center: [120.6508, 28.0189], resizeEnable: true })
      currentZoom.value = mapInstance.getZoom()
      loadingText.value = '加载客户数据...'
      refreshViewportData().catch(() => {})
      mapInstance.on('complete', () => {
        AMap.plugin(['AMap.Scale', 'AMap.ToolBar'], () => {
          try {
            if (mapInstance && typeof mapInstance.addControl === 'function') {
              mapInstance.addControl(new AMap.Scale())
              mapInstance.addControl(new AMap.ToolBar({ position: 'RT' }))
            }
          } catch (e) { console.warn('控件加载失败:', e.message) }
        })
        isLoading.value = false; isUpdating.value = false
      })
      mapInstance.on('zoomend', onZoomEndHandler)
      mapInstance.on('movestart', onMapMoveStartHandler)
      mapInstance.on('moveend', onMapMoveEndHandler)
    }).catch((error) => {
      isLoading.value = false; isUpdating.value = false
      var errStr = error ? ((typeof error === 'string') ? error : (error.message || error.type || String(error))) : ''
      if (errStr.includes('无效的Key') || errStr.includes('Invalid key') || errStr.includes('INVALID_USER_KEY')) {
        mapError.value = '地图服务配置异常'; errorDescription.value = '高德地图 API Key 无效或已过期'
      } else if (errStr.includes('network') || errStr.includes('Network') || errStr.includes('CONNECTION')) {
        mapError.value = '网络连接失败'; errorDescription.value = '无法连接高德地图服务器，请检查网络'
      } else {
        mapError.value = '地图加载失败'; errorDescription.value = '高德地图服务暂时不可用，请稍后重试'
      }
    })
}

const retryLoadMap = () => {
  mapError.value = ''; errorDescription.value = ''
  if (mapInstance) { mapInstance.destroy(); mapInstance = null }
  initMap()
}

const searchCustomers = () => {
  if (!searchKeyword.value) { refreshViewportData(); return }
  const keyword = searchKeyword.value.toLowerCase()
  displayCustomers.value = allMasterData.filter(c => c.name.toLowerCase().includes(keyword))
  destroyMarkerCluster(); initMarkerCluster()
  if (displayCustomers.value.length > 0 && mapInstance) {
    const first = displayCustomers.value[0]
    if (first.lat && first.lng) mapInstance.setCenter([first.lng, first.lat])
  }
}

const selectCustomer = (customer) => {
  selectedCustomer.value = customer
  if (mapInstance && customer.lat && customer.lng) mapInstance.setZoomAndCenter(ZOOM_THRESHOLD + 2, [customer.lng, customer.lat])
}

const viewCustomerDetail = (id) => { router.push(`/customer/${id}`) }

const navigateToCustomer = (customer) => {
  if (customer.lat && customer.lng) openNavigation(customer.lat, customer.lng, customer.name)
  else ElMessage.info('正在打开导航应用...')
}

const createVisitForCustomer = () => {
  localStorage.setItem('selectedCustomer', JSON.stringify(selectedCustomer.value))
  router.push('/visits')
}

onMounted(() => { loadAllCustomers(); initMap() })

onUnmounted(() => {
  if (moveDebounceTimer) clearTimeout(moveDebounceTimer)
  if (zoomDebounceTimer) clearTimeout(zoomDebounceTimer)
  destroyMarkerCluster()
  if (mapInstance) { mapInstance.destroy(); mapInstance = null }
})
</script>

<style scoped>
:deep(.amap-copyright), :deep(.amap-logo) { display: none !important; }

.page-container {
  height: 100%;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.header {
  background: white;
  padding: 12px 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid #eef0f5;
  flex-shrink: 0;
}

.header h1 {
  font-size: 18px;
  color: #303133;
  margin: 0;
}

.search-bar { width: 280px; }

.map-wrapper {
  flex: 1;
  display: flex;
  padding: 12px;
  gap: 12px;
  overflow: hidden;
  min-height: 0;
}

.map-area {
  flex: 1;
  background: white;
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
  position: relative;
  overflow: hidden;
  min-width: 0;
}

.map-container {
  width: 100%;
  height: 100%;
  position: absolute;
  top: 0; left: 0;
}

.map-loading-overlay {
  position: absolute;
  top: 10px; left: 50%;
  transform: translateX(-50%);
  z-index: 100;
  pointer-events: none;
}

.loading-content {
  display: flex;
  align-items: center;
  gap: 10px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 8px 20px;
  border-radius: 24px;
  box-shadow: 0 4px 16px rgba(102,126,234,0.4);
}

.loading-spinner {
  width: 18px; height: 18px;
  border: 2.5px solid rgba(255,255,255,0.3);
  border-top-color: white;
  border-radius: 50%;
  animation: spin 0.7s linear infinite;
}

.loading-text { font-size: 13px; font-weight: 500; }
@keyframes spin { to { transform: rotate(360deg); } }

.loading-fade-enter-active, .loading-fade-leave-active { transition: opacity 0.3s ease, transform 0.3s ease; }
.loading-fade-enter-from { opacity: 0; transform: translateX(-50%) translateY(-8px); }
.loading-fade-leave-to { opacity: 0; transform: translateX(-50%) translateY(-8px); }

.map-fallback {
  position: absolute; top: 0; left: 0; right: 0; bottom: 0;
  display: flex; flex-direction: column; align-items: center; justify-content: center;
  background: linear-gradient(180deg, #f8fafc 0%, #eef2f7 100%);
  z-index: 5;
}

.map-icon {
  width: 80px; height: 80px; margin-bottom: 20px;
  background: linear-gradient(135deg, #fff 0%, #f0f4f8 100%);
  border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  font-size: 40px; color: #90a4ae;
  box-shadow: 0 4px 12px rgba(0,0,0,0.08);
}

.error-title { font-size: 18px; font-weight: 600; color: #374151; margin: 0 0 8px; }
.error-desc { font-size: 14px; color: #6b7280; margin: 0 0 20px; max-width: 320px; line-height: 1.5; }
.retry-btn { display: flex; align-items: center; gap: 6px; }

.cluster-legend {
  position: absolute; bottom: 12px; left: 12px;
  display: flex; gap: 8px; z-index: 10;
  background: rgba(255,255,255,0.92); padding: 6px 12px;
  border-radius: 8px; box-shadow: 0 2px 8px rgba(0,0,0,0.1);
  font-size: 12px;
}

.legend-item { display: flex; align-items: center; gap: 5px; font-weight: 500; }
.legend-item::before { content: ''; width: 12px; height: 12px; border-radius: 50%; }
.legend-bank::before { background: #2e7d32; }
.legend-external::before { background: #f57c00; }

.viewport-badge {
  position: absolute; top: 12px; left: 80px; z-index: 10;
  background: rgba(255,255,255,0.92); padding: 4px 12px;
  border-radius: 8px; box-shadow: 0 2px 8px rgba(0,0,0,0.1);
  font-size: 12px; color: #555;
}

:deep(.cluster-badge) {
  border-radius: 50%; display: flex; align-items: center; justify-content: center;
  box-shadow: 0 2px 10px rgba(0,0,0,0.25); font-weight: bold;
  transition: transform 0.2s ease; cursor: pointer; user-select: none;
}
:deep(.cluster-badge.cluster-bank) { background: linear-gradient(135deg, #43a047 0%, #2e7d32 100%); color: white; border: 3px solid #c8e6c9; }
:deep(.cluster-badge.cluster-external) { background: linear-gradient(135deg, #ff9800 0%, #f57c00 100%); color: white; border: 3px solid #ffe0b2; }
:deep(.cluster-badge:hover) { transform: scale(1.1); box-shadow: 0 4px 16px rgba(0,0,0,0.35); }

.sidebar-panel {
  width: 360px; background: white; border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
  display: flex; flex-direction: column; overflow: hidden; flex-shrink: 0;
}

.panel-header {
  padding: 14px 16px; border-bottom: 1px solid #eee;
  display: flex; justify-content: space-between; align-items: center; flex-shrink: 0;
}

.panel-header h3 { margin: 0; color: #303133; font-size: 15px; }
.count { color: #409eff; font-weight: bold; font-size: 13px; transition: all 0.3s ease; }
.count.updating { color: #f57c00; animation: pulse 0.8s ease-in-out; }
@keyframes pulse { 0%, 100% { transform: scale(1); } 50% { transform: scale(1.15); } }

.customer-list { flex: 1; overflow-y: auto; padding: 8px; }

.customer-item {
  display: flex; align-items: center; padding: 12px;
  border-radius: 8px; cursor: pointer; margin-bottom: 6px;
  transition: background 0.2s ease;
}
.customer-item:hover, .customer-item.selected { background: #f5f7fa; }
.customer-item.selected { box-shadow: inset 3px 0 0 #409eff; }

.customer-icon {
  width: 36px; height: 36px; background: #fff3e0; border-radius: 8px;
  display: flex; align-items: center; justify-content: center;
  margin-right: 12px; color: #f57c00; flex-shrink: 0;
}
.customer-icon.bank { background: #e8f5e9; color: #2e7d32; }

.customer-info { flex: 1; min-width: 0; }
.customer-name { display: inline; font-weight: 600; color: #303133; font-size: 14px; vertical-align: middle; }
.customer-address { display: block; font-size: 12px; color: #909399; margin-top: 4px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.customer-distance { color: #409eff; font-weight: bold; font-size: 13px; flex-shrink: 0; }

.list-sort-enter-active { transition: all 0.3s ease; }
.list-sort-leave-active { transition: all 0.2s ease; position: absolute; }
.list-sort-enter-from { opacity: 0; transform: translateX(20px); }
.list-sort-leave-to { opacity: 0; transform: translateX(-20px); }
.list-sort-move { transition: transform 0.3s ease; }

.customer-card-overlay {
  position: fixed; top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.5); display: flex; align-items: center; justify-content: center; z-index: 1000;
}

.card-content {
  background: white; width: 440px; border-radius: 12px; overflow: hidden;
  box-shadow: 0 10px 40px rgba(0,0,0,0.2);
}

.card-header {
  padding: 16px 20px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white; display: flex; justify-content: space-between; align-items: center;
}
.card-header h3 { margin: 0; font-size: 16px; }
.close-btn { background: rgba(255,255,255,0.2); border: none; color: white; }

.card-body { padding: 16px 20px; }
.info-row { margin-bottom: 12px; display: flex; align-items: center; font-size: 14px; }
.label { font-weight: 500; color: #606266; width: 70px; flex-shrink: 0; }
.phone-link { color: #409eff; text-decoration: none; }

.card-actions {
  padding: 16px 20px; border-top: 1px solid #eee;
  display: flex; gap: 10px;
}

@media (max-width: 768px) {
  .header { padding: 10px 12px; flex-direction: column; gap: 8px; }
  .header h1 { font-size: 16px; }
  .search-bar { width: 100%; }
  .map-wrapper { flex-direction: column; padding: 8px; gap: 8px; }
  .map-area { min-height: 300px; height: 50vh; }
  .sidebar-panel { width: 100%; max-height: 40vh; }
  .card-content { width: 100%; border-radius: 16px 16px 0 0; position: fixed; bottom: 0; left: 0; right: 0; max-height: 70vh; overflow-y: auto; }
  .card-actions { flex-wrap: wrap; }
  .card-actions .el-button { flex: 1; min-width: 0; }
}
</style>
