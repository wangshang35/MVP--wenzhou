---
name: "amap-map-utils-skill"
description: "地图工具集技能。当需要实现地理坐标计算、距离测量、坐标转换、地理编码工具函数、导航URI构建、地图事件防抖、Marker/Overlay管理等通用地图工具能力时调用。"
---

# 地图工具集技能

本技能覆盖项目中与高德地图相关的通用工具函数和设计模式，可跨组件复用。

## 项目上下文

- **设备工具**: `frontend/src/utils/device.js` — 定位/导航/设备检测
- **Mock工具**: `frontend/src/utils/mockNearbyCustomers.js` — 温州企业数据生成
- **API工具**: `frontend/src/utils/api.js` — HTTP 请求封装

## 何时调用此技能

- 实现地理坐标计算（距离、方向、边界判断）
- 坐标系转换（WGS-84 ↔ GCJ-02）
- 浏览器定位封装
- 导航URI构建
- 地图事件防抖/节流
- Marker/Overlay 批量管理
- 地图错误处理统一模式
- 自定义标记样式生成

---

## 1. 浏览器定位封装

```javascript
// device.js — 项目标准定位函数
export function getGeolocation() {
  return new Promise((resolve, reject) => {
    if (!navigator.geolocation) {
      reject(new Error('浏览器不支持定位功能'))
      return
    }
    navigator.geolocation.getCurrentPosition(
      (position) => {
        resolve({
          lat: position.coords.latitude,
          lng: position.coords.longitude,
          accuracy: position.coords.accuracy
        })
      },
      (error) => {
        switch (error.code) {
          case error.PERMISSION_DENIED:
            reject(new Error('用户拒绝了定位请求'))
            break
          case error.POSITION_UNAVAILABLE:
            reject(new Error('无法获取位置信息'))
            break
          case error.TIMEOUT:
            reject(new Error('定位请求超时'))
            break
          default:
            reject(new Error('未知定位错误'))
        }
      },
      {
        enableHighAccuracy: false,  // 降低精度要求，加快响应
        timeout: 3000,              // 3秒超时
        maximumAge: 300000          // 允许使用5分钟内的缓存位置
      }
    )
  })
}
```

## 2. 导航URI构建

```javascript
// device.js — 使用高德地图URI API
export function openNavigation(lat, lng, name) {
  const url = `https://uri.amap.com/navigation?to=${lng},${lat},${encodeURIComponent(name)}&mode=bus&src=wenzhou_bank&coordinate=gaode&callnative=1`
  window.open(url, '_blank')
}

// URI API 参数说明:
// to=lng,lat,name — 目的地坐标和名称
// mode=bus/car/ride/walk — 出行方式
// src=应用名 — 来源标识
// coordinate=gaode — 坐标系(GCJ-02)
// callnative=1 — 尝试调起高德地图APP
```

## 3. 设备检测

```javascript
// device.js — 响应式设备检测
const MOBILE_BREAKPOINT = 768
const isMobile = ref(window.innerWidth < MOBILE_BREAKPOINT)

export function useDevice() {
  onMounted(() => {
    listeners++
    if (listeners === 1) window.addEventListener('resize', updateIsMobile)
  })
  onUnmounted(() => {
    listeners--
    if (listeners === 0) window.removeEventListener('resize', updateIsMobile)
  })
  return { isMobile }
}
```

## 4. Haversine 距离计算

```javascript
// Map.vue — 前端侧距离计算
function haversineDistance(lat1, lng1, lat2, lng2) {
  const R = 6371000  // 地球半径(米)
  const dLat = (lat2 - lat1) * Math.PI / 180
  const dLng = (lng2 - lng1) * Math.PI / 180
  const a = Math.sin(dLat / 2) ** 2 +
    Math.cos(lat1 * Math.PI / 180) * Math.cos(lat2 * Math.PI / 180) *
    Math.sin(dLng / 2) ** 2
  return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
}
```

## 5. 距离格式化

```javascript
// 项目统一的距离格式化函数
function formatDistance(distance) {
  if (!distance) return ''
  if (distance >= 1000) return (distance / 1000).toFixed(1) + 'km'
  return distance + 'm'  // 或 Math.round(distance) + 'm'（移动端）
}
```

## 6. 坐标系转换 (WGS-84 → GCJ-02)

```javascript
// GPS坐标需要转换为高德坐标系(GCJ-02/火星坐标)
// 项目默认中心: 温州 [120.6508, 28.0189]

const PI = Math.PI
const A = 6378245.0       // 长半轴
const EE = 0.00669342162296594323  // 扁率

function outOfChina(lng, lat) {
  return !(lng > 73.66 && lng < 135.05 && lat > 3.86 && lat < 53.55)
}

function transformLat(lng, lat) {
  let ret = -100.0 + 2.0 * lng + 3.0 * lat + 0.2 * lat * lat +
    0.1 * lng * lat + 0.2 * Math.sqrt(Math.abs(lng))
  ret += (20.0 * Math.sin(6.0 * lng * PI) + 20.0 * Math.sin(2.0 * lng * PI)) * 2.0 / 3.0
  ret += (20.0 * Math.sin(lat * PI) + 40.0 * Math.sin(lat / 3.0 * PI)) * 2.0 / 3.0
  ret += (160.0 * Math.sin(lat / 12.0 * PI) + 320 * Math.sin(lat * PI / 30.0)) * 2.0 / 3.0
  return ret
}

function transformLng(lng, lat) {
  let ret = 300.0 + lng + 2.0 * lat + 0.1 * lng * lng +
    0.1 * lng * lat + 0.1 * Math.sqrt(Math.abs(lng))
  ret += (20.0 * Math.sin(6.0 * lng * PI) + 20.0 * Math.sin(2.0 * lng * PI)) * 2.0 / 3.0
  ret += (20.0 * Math.sin(lng * PI) + 40.0 * Math.sin(lng / 3.0 * PI)) * 2.0 / 3.0
  ret += (150.0 * Math.sin(lng / 12.0 * PI) + 300.0 * Math.sin(lng / 30.0 * PI)) * 2.0 / 3.0
  return ret
}

function wgs84ToGcj02(lng, lat) {
  if (outOfChina(lng, lat)) return { lng, lat }
  let dLat = transformLat(lng - 105.0, lat - 35.0)
  let dLng = transformLng(lng - 105.0, lat - 35.0)
  const radLat = lat / 180.0 * PI
  let magic = Math.sin(radLat)
  magic = 1 - EE * magic * magic
  const sqrtMagic = Math.sqrt(magic)
  dLat = (dLat * 180.0) / ((A * (1 - EE)) / (magic * sqrtMagic) * PI)
  dLng = (dLng * 180.0) / (A / sqrtMagic * Math.cos(radLat) * PI)
  return { lng: lng + dLng, lat: lat + dLat }
}
```

## 7. 地图事件防抖

```javascript
// Map.vue 中的标准防抖模式
const MOVE_DEBOUNCE_DELAY = 250   // 地图移动防抖
const ZOOM_DEBOUNCE_DELAY = 150   // 缩放防抖

let moveDebounceTimer = null
let zoomDebounceTimer = null

function onMapMoveEndHandler() {
  if (currentZoom.value >= ZOOM_THRESHOLD) {
    if (moveDebounceTimer) clearTimeout(moveDebounceTimer)
    moveDebounceTimer = setTimeout(() => {
      refreshViewportData()
        .then(() => { setTimeout(() => { isLoading.value = false; isUpdating.value = false }, 150) })
        .catch(() => { isLoading.value = false; isUpdating.value = false })
    }, MOVE_DEBOUNCE_DELAY)
  }
}

// 清理（在 onUnmounted 中）
onUnmounted(() => {
  if (moveDebounceTimer) clearTimeout(moveDebounceTimer)
  if (zoomDebounceTimer) clearTimeout(zoomDebounceTimer)
  if (mapInstance) { mapInstance.destroy(); mapInstance = null }
})
```

## 8. 视口范围判断

```javascript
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
```

## 9. 自定义标记样式

```javascript
// 项目中常用的自定义 Marker HTML 模板

// 客户标记（带类型颜色）
function createCustomerMarkerContent(customer) {
  const color = customer.type === 'bank' ? '#409EFF' : '#E6A23C'
  return `<div style="width:12px;height:12px;border-radius:50%;
    background:${color};border:2px solid #fff;
    box-shadow:0 2px 6px rgba(0,0,0,0.3);"></div>`
}

// 轨迹节点标记（带时间标签）
function createTrajectoryNodeContent(markerColor, time) {
  return `<div style="position: relative;">
    <div style="width:14px;height:14px;background:${markerColor};
      border-radius:50%;border:2px solid #fff;
      box-shadow:0 2px 8px rgba(0,0,0,0.35);"></div>
    <div style="position:absolute;top:18px;left:50%;
      transform:translateX(-50%);background:rgba(0,0,0,0.72);
      color:#fff;padding:2px 6px;border-radius:5px;
      font-size:11px;font-weight:500;white-space:nowrap;">${time}</div>
  </div>`
}

// 成员标签标记
function createMemberLabelContent(name, color) {
  return `<div style="background:${color};color:#fff;padding:4px 10px;
    border-radius:12px;font-size:12px;font-weight:500;
    box-shadow:0 2px 8px rgba(0,0,0,0.25);white-space:nowrap;">${name}</div>`
}
```

## 10. 地图错误处理统一模式

```javascript
// 三类典型错误的统一处理
function handleMapError(error) {
  const errStr = error ? ((typeof error === 'string') ? error :
    (error.message || error.type || String(error))) : ''

  if (errStr.includes('无效的Key') || errStr.includes('Invalid key') || errStr.includes('INVALID_USER_KEY')) {
    return { title: '地图服务配置异常', desc: '高德地图 API Key 无效或已过期，请联系管理员检查配置' }
  }
  if (errStr.includes('network') || errStr.includes('Network') || errStr.includes('CONNECTION')) {
    return { title: '网络连接失败', desc: '无法连接高德地图服务器，请检查网络后重试' }
  }
  return { title: '地图加载失败', desc: '高德地图服务暂时不可用，请稍后重试或检查网络连接' }
}

// 重试模式
function retryLoadMap() {
  mapError.value = ''; errorDescription.value = ''
  if (mapInstance) { mapInstance.destroy(); mapInstance = null }
  initMap()
}
```

## 11. CSS 隐藏高德地图版权

```css
:deep(.amap-copyright),
:deep(.amap-logo) {
  display: none !important;
}
```

## 常用常量

```javascript
// 温州中心坐标
const WENZHOU_CENTER = [120.6508, 28.0189]

// 缩放阈值
const ZOOM_THRESHOLD = 14

// 防抖延迟
const MOVE_DEBOUNCE_DELAY = 250
const ZOOM_DEBOUNCE_DELAY = 150

// 默认地图配置
const DEFAULT_MAP_CONFIG = {
  zoom: 14,
  center: [120.6508, 28.0189],
  resizeEnable: true,
  zooms: [3, 18]
}

// AMap API Key
const AMAP_KEY = 'b86f1f1d74c094cf74885dbeca118724'

// 默认团队ID
const DEFAULT_TEAM_ID = 'TEAM001'
```
