<template>
  <div class="mobile-map">
    <!-- Map Container -->
    <div class="map-area">
      <div ref="mapContainer" class="map-container"></div>
      <div v-if="mapError" class="map-fallback">
        <van-icon name="warning-o" size="48" color="#F56C6C" />
        <p>{{ mapError }}</p>
        <p class="hint">请检查网络连接或地图API配置</p>
        <van-button size="small" type="primary" plain @click="retryMap" style="margin-top: 12px;">重新加载</van-button>
      </div>

      <!-- Search Bar Overlay -->
      <div class="search-overlay">
        <van-search
          v-model="searchKeyword"
          placeholder="搜索客户名称"
          shape="round"
          @search="searchCustomers"
          @clear="loadNearbyCustomers"
        />
      </div>

      <!-- Locate Me Button -->
      <div class="locate-btn" @click="locateMe">
        <van-icon name="aim" size="22" color="var(--primary-color)" />
      </div>
    </div>

    <!-- Bottom Sheet - Customer List -->
    <div class="bottom-sheet" :style="{ height: sheetHeight }">
      <div class="sheet-handle" @touchstart="onSheetTouchStart" @touchmove="onSheetTouchMove" @touchend="onSheetTouchEnd">
        <div class="handle-bar"></div>
      </div>
      <div class="sheet-header">
        <span class="sheet-title">周边客户</span>
        <van-tag type="primary" round>{{ nearbyCustomers.length }} 个</van-tag>
      </div>
      <div class="sheet-list">
        <div
          v-for="customer in nearbyCustomers"
          :key="customer.id"
          class="customer-item"
          @click="selectCustomer(customer)"
        >
          <div class="customer-icon" :class="{ bank: customer.type === 'bank' }">
            <van-icon :name="customer.type === 'bank' ? 'shop-o' : 'shop-collect-o'" size="20" />
          </div>
          <div class="customer-info">
            <span class="customer-name">{{ customer.name }}</span>
            <van-tag :type="customer.type === 'bank' ? 'success' : 'warning'" size="small" round>
              {{ customer.type === 'bank' ? '本行' : '行外' }}
            </van-tag>
            <span class="customer-address">{{ customer.address }}</span>
          </div>
          <div class="customer-distance" v-if="customer.distance">{{ formatDistance(customer.distance) }}</div>
        </div>
        <van-empty v-if="nearbyCustomers.length === 0" description="附近暂无客户" />
      </div>
    </div>

    <!-- Customer Detail Popup -->
    <van-popup
      v-model:show="showDetail"
      position="bottom"
      round
      :style="{ maxHeight: '70vh' }"
      class="customer-popup"
    >
      <div class="popup-content" v-if="selectedCustomer">
        <div class="popup-header">
          <h3>{{ selectedCustomer.name }}</h3>
          <van-tag :type="selectedCustomer.type === 'bank' ? 'success' : 'warning'" round>
            {{ selectedCustomer.type === 'bank' ? '本行客户' : '外部客户' }}
          </van-tag>
        </div>
        <div class="popup-body">
          <van-cell-group :border="false">
            <van-cell title="地址" :value="selectedCustomer.address" icon="location-o" />
            <van-cell title="联系人" :value="selectedCustomer.contact?.name || '-'" icon="contact" />
            <van-cell
              title="电话"
              :value="selectedCustomer.contact?.phone || '-'"
              icon="phone-o"
              is-link
              :url="selectedCustomer.contact?.phone ? 'tel:' + selectedCustomer.contact.phone : ''"
            />
            <van-cell title="距离" :value="selectedCustomer.distance ? formatDistance(selectedCustomer.distance) : '-'" icon="aim" />
          </van-cell-group>
        </div>
        <div class="popup-actions">
          <van-button
            type="primary"
            icon="edit"
            size="small"
            round
            @click="viewCustomerDetail"
          >
            查看详情
          </van-button>
          <van-button
            type="success"
            icon="guide-o"
            size="small"
            round
            @click="navigateToCustomer"
          >
            导航前往
          </van-button>
          <van-button
            type="default"
            icon="records-o"
            size="small"
            round
            @click="createVisitForCustomer"
          >
            新建拜访
          </van-button>
        </div>
      </div>
    </van-popup>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import AMapLoader from '@amap/amap-jsapi-loader'
import { showToast } from 'vant'
import { getGeolocation, openNavigation } from '../../utils/device.js'
import api from '../../utils/api.js'

var router = useRouter()

var searchKeyword = ref('')
var selectedCustomer = ref(null)
var showDetail = ref(false)
var mapContainer = ref(null)
var mapError = ref('')
var sheetHeight = ref('200px')
var mapInstance = null
var markers = []

var nearbyCustomers = ref([
  { id: 1, name: '温州科技有限公司', address: '温州市鹿城区科技园区A栋', type: 'bank', distance: 500, lat: 28.0219, lng: 120.6608, contact: { name: '张先生', phone: '13800138001' } },
  { id: 2, name: '浙江贸易集团', address: '温州市龙湾区商务中心', type: 'bank', distance: 800, lat: 28.0259, lng: 120.6708, contact: { name: '李女士', phone: '13900139002' } },
  { id: 3, name: '温州制造有限公司', address: '温州市瓯海区工业园区', type: 'external', distance: 1200, lat: 28.0159, lng: 120.6558, contact: { name: '王总', phone: '13700137003' } },
  { id: 4, name: '华东电子科技', address: '温州市乐清市电子城', type: 'external', distance: 1500, lat: 28.0289, lng: 120.6458, contact: { name: '陈经理', phone: '13600136004' } },
  { id: 5, name: '温州金融服务公司', address: '温州市鹿城区金融街', type: 'bank', distance: 300, lat: 28.0199, lng: 120.6528, contact: { name: '刘先生', phone: '13500135005' } }
])

function formatDistance(distance) {
  if (!distance) return ''
  if (distance >= 1000) {
    return (distance / 1000).toFixed(1) + 'km'
  }
  return distance + 'm'
}

// Bottom sheet drag
var sheetTouchStartY = 0
var sheetStartHeight = 0

function onSheetTouchStart(e) {
  sheetTouchStartY = e.touches[0].clientY
  sheetStartHeight = parseInt(sheetHeight.value)
}

function onSheetTouchMove(e) {
  var deltaY = sheetTouchStartY - e.touches[0].clientY
  var newHeight = sheetStartHeight + deltaY
  if (newHeight < 120) newHeight = 120
  if (newHeight > window.innerHeight * 0.7) newHeight = window.innerHeight * 0.7
  sheetHeight.value = newHeight + 'px'
}

function onSheetTouchEnd() {
  // snap logic
}

onMounted(function() {
  loadNearbyCustomers()
  initMap()
})

onUnmounted(function() {
  if (mapInstance) {
    mapInstance.destroy()
    mapInstance = null
  }
})

function initMap() {
  if (!mapContainer.value) {
    mapError.value = '地图容器初始化失败'
    return
  }

  mapError.value = ''
  
  AMapLoader.load({
    key: 'b86f1f1d74c094cf74885dbeca118724',
    version: '2.0',
    plugins: ['AMap.Marker']
  }).then(function(AMap) {
    window._AMapMap = AMap
    
    var center = [120.6508, 28.0189]
    
    try {
      getGeolocation().then(function(pos) {
        if (pos && mapInstance) {
          mapInstance.setCenter([pos.lng, pos.lat])
        }
      }).catch(function() {})
    } catch(e) {}
    
    mapInstance = new AMap.Map(mapContainer.value, {
      zoom: 14,
      center: center,
      resizeEnable: true
    })
    
    addCustomerMarkers(AMap)
    
    mapInstance.on('complete', function() {
      AMap.plugin(['AMap.Scale'], function() {
        try {
          if (mapInstance && typeof mapInstance.addControl === 'function') {
            mapInstance.addControl(new AMap.Scale())
          }
        } catch (e) {
          console.warn('控件加载失败:', e)
        }
      })
    })
    
    mapInstance.on('error', function(e) {
      console.warn('地图事件:', e)
    })
  }).catch(function(error) {
    console.error('地图加载失败:', error)
    var msg = '地图加载失败，请检查网络连接'
    if (error) {
      var errStr = (typeof error === 'string') ? error : (error.message || error.type || error.info || String(error))
      if (errStr.includes('CONNECTION_RESET') || errStr.includes('ERR_CONNECTION')) {
        msg = '网络连接被重置，请检查网络后重试'
      } else if (errStr.includes('USERKEY_PLAT_NOMATCH')) {
        msg = 'API密钥平台类型不匹配'
      } else if (errStr.includes('INVALID_USER_KEY')) {
        msg = 'API密钥无效'
      } else if (errStr.includes('KEY_EXPIRED')) {
        msg = 'API密钥已过期'
      }
    }
    mapError.value = msg
  })
}

function addCustomerMarkers(AMap) {
  if (!mapInstance) return
  markers.forEach(function(m) { mapInstance.remove(m) })
  markers = []

  nearbyCustomers.value.forEach(function(customer) {
    if (!customer.lat || !customer.lng) return
    var marker = new AMap.Marker({
      position: [customer.lng, customer.lat],
      title: customer.name,
      label: {
        content: '<div style="padding:4px 8px;background:' + (customer.type === 'bank' ? '#e8f5e9' : '#fff3e0') + ';border:1px solid ' + (customer.type === 'bank' ? '#2e7d32' : '#f57c00') + ';border-radius:4px;font-size:12px;white-space:nowrap;">' + customer.name + '</div>',
        direction: 'top'
      }
    })
    marker.on('click', function() { selectCustomer(customer) })
    markers.push(marker)
    mapInstance.add(marker)
  })
}

async function loadNearbyCustomers() {
  try {
    const data = await api.get('/customers', { params: { page: 1, pageSize: 500 } })
    if (data && data.items && data.items.length > 0) {
      nearbyCustomers.value = data.items.map(function(c) {
        return {
          ...c,
          name: c.customerName || c.name,
          type: c.customerType || c.type,
          lat: c.latitude || c.lat,
          lng: c.longitude || c.lng
        }
      })
    }
  } catch (e) {
    console.log('使用模拟数据')
  }
}

function searchCustomers() {
  if (!searchKeyword.value) {
    loadNearbyCustomers()
    return
  }
  nearbyCustomers.value = nearbyCustomers.value.filter(function(c) {
    return c.name.indexOf(searchKeyword.value) !== -1
  })
}

function selectCustomer(customer) {
  selectedCustomer.value = customer
  showDetail.value = true
  if (mapInstance && customer.lat && customer.lng) {
    mapInstance.setCenter([customer.lng, customer.lat])
  }
}

function locateMe() {
  getGeolocation().then(function(pos) {
    if (mapInstance) {
      mapInstance.setCenter([pos.lng, pos.lat])
    }
    showToast('已定位到当前位置')
  }).catch(function(e) {
    showToast(e.message || '定位失败')
  })
}

function viewCustomerDetail() {
  if (selectedCustomer.value) {
    showDetail.value = false
    router.push('/m/customer/' + selectedCustomer.value.id)
  }
}

function navigateToCustomer() {
  var c = selectedCustomer.value
  if (c && c.lat && c.lng) {
    openNavigation(c.lat, c.lng, c.name)
  } else {
    showToast('正在打开导航应用...')
  }
}

function createVisitForCustomer() {
  if (selectedCustomer.value) {
    localStorage.setItem('selectedCustomer', JSON.stringify(selectedCustomer.value))
    showDetail.value = false
    router.push('/m/visits')
  }
}

function retryMap() {
  if (!navigator.onLine) {
    mapError.value = '网络已断开，请检查网络连接后重试'
    return
  }
  mapError.value = ''
  if (mapInstance) {
    mapInstance.destroy()
    mapInstance = null
  }
  initMap()
}
</script>

<style scoped>
/* 隐藏高德地图版权信息 */
:deep(.amap-copyright),
:deep(.amap-logo) {
  display: none !important;
}

.mobile-map {
  position: relative;
  height: calc(100vh - 46px - 50px);
  overflow: hidden;
}

.map-area {
  position: relative;
  width: 100%;
  height: 100%;
}

.map-container {
  width: 100%;
  height: 100%;
}

.map-fallback {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  text-align: center;
  color: var(--text-hint);
}

.map-fallback p {
  margin: 8px 0 0;
  font-size: var(--font-sm);
}

.map-fallback .hint {
  font-size: var(--font-xs);
  color: var(--text-hint);
}

.search-overlay {
  position: absolute;
  top: 8px;
  left: 8px;
  right: 8px;
  z-index: 10;
}

.search-overlay :deep(.van-search) {
  padding: 0;
  background: transparent;
}

.search-overlay :deep(.van-search__content) {
  background: var(--card-bg);
  box-shadow: var(--shadow-md);
}

.locate-btn {
  position: absolute;
  right: 16px;
  bottom: 220px;
  width: 44px;
  height: 44px;
  background: var(--card-bg);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: var(--shadow-md);
  z-index: 10;
  cursor: pointer;
}

.locate-btn:active {
  transform: scale(0.9);
}

.bottom-sheet {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: var(--card-bg);
  border-radius: var(--radius-lg) var(--radius-lg) 0 0;
  box-shadow: 0 -2px 12px rgba(0, 0, 0, 0.1);
  z-index: 20;
  display: flex;
  flex-direction: column;
  transition: height 0.3s ease;
  min-height: 120px;
}

.sheet-handle {
  padding: 8px 0;
  display: flex;
  justify-content: center;
  cursor: grab;
}

.handle-bar {
  width: 36px;
  height: 4px;
  background: var(--border-color);
  border-radius: 2px;
}

.sheet-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 4px 16px 12px;
  border-bottom: 1px solid var(--divider-color);
}

.sheet-title {
  font-size: var(--font-md);
  font-weight: 600;
  color: var(--text-primary);
}

.sheet-list {
  flex: 1;
  overflow-y: auto;
  -webkit-overflow-scrolling: touch;
  padding: 8px 0;
}

.customer-item {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  min-height: 44px;
  cursor: pointer;
  transition: background 0.2s;
}

.customer-item:active {
  background: var(--divider-color);
}

.customer-icon {
  width: 40px;
  height: 40px;
  background: #FFF3E0;
  border-radius: var(--radius-sm);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 12px;
  color: #F57C00;
  flex-shrink: 0;
}

.customer-icon.bank {
  background: #E8F5E9;
  color: #2E7D32;
}

.customer-info {
  flex: 1;
  min-width: 0;
}

.customer-name {
  display: inline;
  font-size: var(--font-md);
  font-weight: 600;
  color: var(--text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  vertical-align: middle;
}

.customer-address {
  display: block;
  font-size: var(--font-xs);
  color: var(--text-secondary);
  margin-top: 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.customer-distance {
  font-size: var(--font-sm);
  color: var(--primary-color);
  font-weight: 600;
  flex-shrink: 0;
  margin-left: 8px;
}

.customer-popup :deep(.van-popup) {
  background: var(--card-bg);
}

.popup-content {
  padding: 0;
}

.popup-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 16px 12px;
}

.popup-header h3 {
  margin: 0;
  font-size: var(--font-lg);
  color: var(--text-primary);
}

.popup-body {
  padding: 0 0 8px;
}

.popup-body :deep(.van-cell__title) {
  color: var(--text-secondary);
}

.popup-body :deep(.van-cell__value) {
  color: var(--text-primary);
}

.popup-actions {
  display: flex;
  gap: 10px;
  padding: 16px;
  border-top: 1px solid var(--divider-color);
}

.popup-actions :deep(.van-button) {
  flex: 1;
  min-width: 0;
}
</style>
