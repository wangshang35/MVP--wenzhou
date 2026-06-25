---
name: "amap-nearby-customers-skill"
description: "周边客户地图功能技能。当需要实现或修改基于地图的周边客户展示、客户标记聚合、视口筛选、客户搜索定位、导航跳转等功能时调用。"
---

# 周边客户地图功能技能

本技能覆盖项目中基于高德地图的周边客户展示功能，包括 PC 端和移动端两种实现模式。

## 项目上下文

- **PC端组件**: `frontend/src/views/Map.vue` (672行) — Element Plus
- **移动端组件**: `frontend/src/mobile/views/MobileMap.vue` (608行) — Vant
- **高级搜索组件**: `frontend/src/views/NearbyCustomers.vue` (816行) — 带筛选/导入功能
- **Mock数据**: `frontend/src/utils/mockNearbyCustomers.js` (253行) — 温州企业真实数据
- **设备工具**: `frontend/src/utils/device.js` — 地理定位与导航
- **API**: `frontend/src/api/trajectory.js` — 后端接口

## 何时调用此技能

- 实现/修改周边客户地图展示功能
- 客户标记(Marker)聚合(Cluster)与分散显示逻辑
- 地图视口范围客户筛选与动态刷新
- 客户搜索定位与地图联动
- 一键导航到客户位置
- 客户详情弹窗(InfoWindow/Popup)
- 周边客户数据导入(单个/批量)

---

## 核心功能架构

### 1. 地图初始化模式

```javascript
// Map.vue 使用的 Promise 链式模式
AMapLoader.load({ key: 'b86f1f1d74c094cf74885dbeca118724', version: '2.0', plugins: ['AMap.Marker'] })
  .then((AMap) => {
    AMapInstance = AMap
    mapInstance = new AMap.Map(mapContainer.value, { zoom: 14, center: [120.6508, 28.0189], resizeEnable: true })
    // 绑定事件
    mapInstance.on('zoomend', onZoomEndHandler)
    mapInstance.on('movestart', onMapMoveStartHandler)
    mapInstance.on('moveend', onMapMoveEndHandler)
  })
  .catch((error) => { /* 错误处理 */ })
```

### 2. 缩放阈值聚合/分散策略

```javascript
const ZOOM_THRESHOLD = 14  // 关键阈值

// 缩放结束事件
function onZoomEndHandler() {
  currentZoom.value = mapInstance.getZoom()
  if (currentZoom.value < ZOOM_THRESHOLD) {
    // 低缩放级别 → 使用 MarkerCluster 聚合显示
    destroyMarkerCluster()
    initMarkerCluster()
  } else {
    // 高缩放级别 → 显示独立 Marker
    destroyMarkerCluster()
    addIndividualMarkers()
  }
}

// 地图移动结束 → 刷新视口内客户数据
function onMapMoveEndHandler() {
  if (currentZoom.value >= ZOOM_THRESHOLD) {
    // 使用防抖避免频繁请求
    if (moveDebounceTimer) clearTimeout(moveDebounceTimer)
    moveDebounceTimer = setTimeout(() => {
      refreshViewportData()
    }, MOVE_DEBOUNCE_DELAY)  // 250ms
  }
}
```

### 3. 视口范围客户筛选

```javascript
const MOVE_DEBOUNCE_DELAY = 250
const ZOOM_DEBOUNCE_DELAY = 150

function getMapBounds() {
  if (!mapInstance) return null
  const bounds = mapInstance.getBounds()
  if (!bounds) return null
  return {
    north: bounds.getNorth(), south: bounds.getSouth(),
    east: bounds.getEast(), west: bounds.getWest()
  }
}

function isInBounds(lat, lng, bounds) {
  if (!bounds) return true
  return lng >= bounds.west && lng <= bounds.east && lat >= bounds.south && lat <= bounds.north
}

// Haversine 距离计算（前端侧）
function haversineDistance(lat1, lng1, lat2, lng2) {
  const R = 6371000
  const dLat = (lat2 - lat1) * Math.PI / 180
  const dLng = (lng2 - lng1) * Math.PI / 180
  const a = Math.sin(dLat / 2) ** 2 + Math.cos(lat1 * Math.PI / 180) * Math.cos(lat2 * Math.PI / 180) * Math.sin(dLng / 2) ** 2
  return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
}
```

### 4. 客户标记与聚合

```javascript
// 独立标记模式 - 区分行内/行外客户
function addIndividualMarkers() {
  displayCustomers.value.forEach(customer => {
    if (!customer.lat || !customer.lng) return
    const marker = new AMapInstance.Marker({
      position: [customer.lng, customer.lat],
      content: `<div style="width:12px;height:12px;border-radius:50%;
        background:${customer.type === 'bank' ? '#409EFF' : '#E6A23C'};
        border:2px solid #fff;box-shadow:0 2px 6px rgba(0,0,0,0.3);"></div>`,
      offset: new AMapInstance.Pixel(-6, -6),
      title: customer.name
    })
    marker.on('click', () => selectCustomer(customer))
    mapInstance.add(marker)
  })
}
```

### 5. 客户搜索与定位

```javascript
function searchCustomers() {
  if (!searchKeyword.value) { refreshViewportData(); return }
  const keyword = searchKeyword.value.toLowerCase()
  displayCustomers.value = allMasterData.filter(c => c.name.toLowerCase().includes(keyword))
  destroyMarkerCluster(); initMarkerCluster()
  if (displayCustomers.value.length > 0 && mapInstance) {
    const first = displayCustomers.value[0]
    if (first.lat && first.lng) mapInstance.setCenter([first.lng, first.lat])
  }
}
```

### 6. 一键导航

```javascript
import { openNavigation } from '../utils/device.js'

// 使用高德地图URI API打开导航
function navigateToCustomer(customer) {
  if (customer.lat && customer.lng) {
    openNavigation(customer.lat, customer.lng, customer.name)
  }
}

// device.js 中的实现
export function openNavigation(lat, lng, name) {
  const url = `https://uri.amap.com/navigation?to=${lng},${lat},${encodeURIComponent(name)}&mode=bus&src=wenzhou_bank&coordinate=gaode&callnative=1`
  window.open(url, '_blank')
}
```

### 7. 浏览器定位

```javascript
import { getGeolocation } from '../utils/device.js'

// 获取当前位置
async function locateMe() {
  try {
    const pos = await getGeolocation()
    if (mapInstance) {
      mapInstance.setCenter([pos.lng, pos.lat])
      mapInstance.setZoom(15)
    }
  } catch (error) {
    ElMessage.warning(error.message)
  }
}

// device.js 实现 - 使用 navigator.geolocation
// enableHighAccuracy: false（降低精度，加快响应）
// timeout: 3000（3秒超时）
// maximumAge: 300000（允许5分钟缓存）
```

---

## NearbyCustomers.vue 高级功能

### 地理编码(Geocoder)

```javascript
AMapRef.plugin('AMap.Geocoder', function() {
  if (!geocoder) geocoder = new AMapRef.Geocoder({ city: '温州' })
})

// 地址转坐标
geocoder.getLocation(address, function(status, result) {
  if (status === 'complete' && result.geocodes.length > 0) {
    const location = result.geocodes[0].location
    // location.lng, location.lat
  }
})
```

### 客户中心点选取

```javascript
var isPickingCenter = ref(false)
var centerCoord = ref({ lng: WENZHOU_CENTER[0], lat: WENZHOU_CENTER[1] })

// 点击地图选取新中心点
mapInstance.on('click', (e) => {
  if (isPickingCenter.value) {
    centerCoord.value = { lng: e.lnglat.getLng(), lat: e.lnglat.getLat() }
    // 反向地理编码获取地址
    geocoder.getAddress([e.lnglat.getLng(), e.lnglat.getLat()], function(status, result) {
      if (status === 'complete') {
        centerAddress.value = result.regeocode.formattedAddress
      }
    })
    isPickingCenter.value = false
    refreshNearbyCustomers()
  }
})
```

### 客户导入

```javascript
// 单个导入
var singleForm = ref({
  customerName: '', customerType: 'external',
  industry: '', address: '',
  contactName: '', contactPhone: '', contactPosition: ''
})

// 批量导入
var importMethod = ref('batch')
var uploadedFileName = ref('')
```

---

## 移动端特有模式 (MobileMap.vue)

### 底部抽屉(Bottom Sheet)

```html
<div class="bottom-sheet" :style="{ height: sheetHeight }">
  <div class="sheet-handle" @touchstart="onSheetTouchStart" @touchmove="onSheetTouchMove" @touchend="onSheetTouchEnd">
    <div class="handle-bar"></div>
  </div>
  <!-- 客户列表 -->
</div>
```

### 触摸拖动抽屉

```javascript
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
```

### 客户详情弹出层

```html
<van-popup v-model:show="showDetail" position="bottom" round :style="{ maxHeight: '70vh' }">
  <!-- 操作按钮: 查看详情 / 导航前往 / 新建拜访 -->
</van-popup>
```

---

## 错误处理模式

```javascript
// 三类典型错误的统一处理
if (errStr.includes('无效的Key') || errStr.includes('Invalid key') || errStr.includes('INVALID_USER_KEY')) {
  mapError.value = '地图服务配置异常'
  errorDescription.value = '高德地图 API Key 无效或已过期'
} else if (errStr.includes('network') || errStr.includes('Network') || errStr.includes('CONNECTION')) {
  mapError.value = '网络连接失败'
  errorDescription.value = '无法连接高德地图服务器，请检查网络'
} else {
  mapError.value = '地图加载失败'
  errorDescription.value = '高德地图服务暂时不可用，请稍后重试'
}

// 重试机制
function retryLoadMap() {
  mapError.value = ''; errorDescription.value = ''
  if (mapInstance) { mapInstance.destroy(); mapInstance = null }
  initMap()
}
```

## 数据常量

```javascript
// 温州中心坐标
const WENZHOU_CENTER = [120.6508, 28.0189]

// 行业选项
const INDUSTRY_OPTIONS = ['新材料', '电气设备', '商务服务', '机械制造', '制造业', '信息技术', '汽车制造', '眼镜制造', '塑料制品']

// 区域选项
const REGION_OPTIONS = ['鹿城区', '龙湾区', '瓯海区', '乐清市', '瑞安市', '永嘉县']
```

## 性能优化要点

1. **防抖控制**: 地图移动事件使用 250ms 防抖，缩放事件使用 150ms 防抖
2. **延迟动画**: 初始化时 `animateEnable: false`，`complete` 后设为 `true`
3. **视口筛选**: 仅渲染当前视口内的客户标记，避免大量 Marker 性能问题
4. **聚合阈值**: 缩放级别 < 14 使用 MarkerCluster，≥ 14 使用独立 Marker
5. **销毁清理**: `onUnmounted` 中销毁地图实例、清除定时器
