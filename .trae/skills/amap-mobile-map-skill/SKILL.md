---
name: "amap-mobile-map-skill"
description: "移动端地图适配技能。当需要实现或修改移动端地图功能、底部抽屉交互、触摸手势、Vant组件地图集成、移动端定位导航、移动端轨迹展示等功能时调用。"
---

# 移动端地图适配技能

本技能覆盖项目中移动端高德地图的适配模式，使用 Vant UI 组件库，针对触摸交互、小屏幕、移动端定位等场景优化。

## 项目上下文

- **移动端周边客户**: `frontend/src/mobile/views/MobileMap.vue` (608行) — Vant
- **移动端团队轨迹**: `frontend/src/mobile/views/MobileTrajectory.vue` (1118行) — Vant
- **UI组件库**: Vant 4.x
- **设备工具**: `frontend/src/utils/device.js`
- **路由前缀**: `/m/` (移动端路由)

## 何时调用此技能

- 实现移动端地图页面
- 底部抽屉(Bottom Sheet)交互
- 触摸手势处理（拖拽、缩放）
- 移动端客户标记与选择
- 移动端导航调起
- 移动端轨迹展示
- Vant 组件与 AMap 集成
- 移动端地图性能优化

---

## 1. 移动端地图初始化

```javascript
// MobileMap.vue — 简化的初始化模式
import AMapLoader from '@amap/amap-jsapi-loader'
import { getGeolocation, openNavigation } from '../../utils/device.js'
import api from '../../utils/api.js'

var mapContainer = ref(null)
var mapError = ref('')
var mapInstance = null
var markers = []

function initMap() {
  if (!mapContainer.value) {
    mapError.value = '地图容器初始化失败'
    return
  }

  mapError.value = ''

  AMapLoader.load({
    key: 'b86f1f1d74c094cf74885dbeca118724',
    version: '2.0',
    plugins: ['AMap.Marker', 'AMap.Scale', 'AMap.ToolBar']
  }).then(function(AMap) {
    mapInstance = new AMap.Map(mapContainer.value, {
      zoom: 14,
      center: [120.6508, 28.0189],
      resizeEnable: true
    })

    // 添加控件
    AMap.plugin(['AMap.Scale', 'AMap.ToolBar'], function() {
      if (mapInstance && typeof mapInstance.addControl === 'function') {
        mapInstance.addControl(new AMap.Scale())
        mapInstance.addControl(new AMap.ToolBar({ position: 'RT' }))
      }
    })

    // 定位到当前位置
    locateMe()
    // 添加客户标记
    addCustomerMarkers()
  }).catch(function(error) {
    mapError.value = '地图加载失败'
    console.error('地图初始化失败:', error)
  })
}
```

## 2. 底部抽屉(Bottom Sheet)

```html
<template>
  <!-- 地图区域 -->
  <div class="map-area">
    <div ref="mapContainer" class="map-container"></div>
    <!-- 搜索栏覆盖层 -->
    <div class="search-overlay">
      <van-search v-model="searchKeyword" placeholder="搜索客户名称" shape="round" />
    </div>
    <!-- 定位按钮 -->
    <div class="locate-btn" @click="locateMe">
      <van-icon name="aim" size="22" color="var(--primary-color)" />
    </div>
  </div>

  <!-- 底部抽屉 -->
  <div class="bottom-sheet" :style="{ height: sheetHeight }">
    <div class="sheet-handle"
      @touchstart="onSheetTouchStart"
      @touchmove="onSheetTouchMove"
      @touchend="onSheetTouchEnd">
      <div class="handle-bar"></div>
    </div>
    <div class="sheet-header">
      <span class="sheet-title">周边客户</span>
      <van-tag type="primary" round>{{ nearbyCustomers.length }} 个</van-tag>
    </div>
    <div class="sheet-list">
      <!-- 客户列表 -->
    </div>
  </div>
</template>
```

### 触摸拖动实现

```javascript
var sheetHeight = ref('200px')
var sheetTouchStartY = 0
var sheetStartHeight = 0

function onSheetTouchStart(e) {
  sheetTouchStartY = e.touches[0].clientY
  sheetStartHeight = parseInt(sheetHeight.value)
}

function onSheetTouchMove(e) {
  var deltaY = sheetTouchStartY - e.touches[0].clientY
  var newHeight = sheetStartHeight + deltaY
  // 限制最小/最大高度
  if (newHeight < 120) newHeight = 120
  if (newHeight > window.innerHeight * 0.7) newHeight = window.innerHeight * 0.7
  sheetHeight.value = newHeight + 'px'
}

function onSheetTouchEnd() {
  // 可选：吸附逻辑（snap to predefined heights）
  var currentHeight = parseInt(sheetHeight.value)
  var screenHeight = window.innerHeight
  if (currentHeight > screenHeight * 0.5) {
    sheetHeight.value = Math.floor(screenHeight * 0.7) + 'px'
  } else if (currentHeight < 180) {
    sheetHeight.value = '120px'
  }
}
```

## 3. 客户详情弹出层

```html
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
        <van-cell title="电话" :value="selectedCustomer.contact?.phone || '-'"
          icon="phone-o" is-link
          :url="selectedCustomer.contact?.phone ? 'tel:' + selectedCustomer.contact.phone : ''"
        />
        <van-cell title="距离" :value="selectedCustomer.distance ? formatDistance(selectedCustomer.distance) : '-'" icon="aim" />
      </van-cell-group>
    </div>
    <div class="popup-actions">
      <van-button type="primary" icon="edit" size="small" round @click="viewCustomerDetail">查看详情</van-button>
      <van-button type="success" icon="guide-o" size="small" round @click="navigateToCustomer">导航前往</van-button>
      <van-button type="default" icon="records-o" size="small" round @click="createVisitForCustomer">新建拜访</van-button>
    </div>
  </div>
</van-popup>
```

## 4. 客户标记与选择

```javascript
// 移动端简化标记模式
function addCustomerMarkers() {
  if (!mapInstance) return
  // 清除旧标记
  markers.forEach(m => mapInstance.remove(m))
  markers = []

  nearbyCustomers.value.forEach(customer => {
    if (!customer.lat || !customer.lng) return
    var marker = new AMap.Marker({
      position: [customer.lng, customer.lat],
      content: `<div style="width:12px;height:12px;border-radius:50%;
        background:${customer.type === 'bank' ? '#07c160' : '#ff976a'};
        border:2px solid #fff;box-shadow:0 2px 6px rgba(0,0,0,0.3);"></div>`,
      offset: new AMap.Pixel(-6, -6),
      title: customer.name
    })
    marker.on('click', () => selectCustomer(customer))
    mapInstance.add(marker)
    markers.push(marker)
  })
}

function selectCustomer(customer) {
  selectedCustomer.value = customer
  showDetail.value = true
  // 地图居中到客户位置
  if (mapInstance && customer.lng && customer.lat) {
    mapInstance.setCenter([customer.lng, customer.lat])
    mapInstance.setZoom(16)
  }
}
```

## 5. 移动端导航

```javascript
import { openNavigation } from '../../utils/device.js'

function navigateToCustomer() {
  if (selectedCustomer.value && selectedCustomer.value.lat && selectedCustomer.value.lng) {
    openNavigation(selectedCustomer.value.lat, selectedCustomer.value.lng, selectedCustomer.value.name)
  }
}

// 电话拨打
function callCustomer() {
  if (selectedCustomer.value?.contact?.phone) {
    window.location.href = 'tel:' + selectedCustomer.value.contact.phone
  }
}
```

## 6. 移动端轨迹展示 (MobileTrajectory.vue)

### 轨迹绘制

```javascript
function drawTrajectoryOnMap(points) {
  if (!mapInstance.value || !window._AMap) return
  var AMap = window._AMap
  var path = points.map(function(p) {
    return [p.lng || p.longitude, p.lat || p.latitude]
  })
  if (path.length < 2) return

  mapInstance.value.clearMap()

  // 绘制折线
  mapInstance.value.add(new AMap.Polyline({
    path: path,
    strokeColor: '#1989FA',
    strokeWeight: 4,
    strokeOpacity: 0.8,
    lineJoin: 'round'
  }))

  // 起点标记（SVG图标）
  var startMarker = new AMap.Marker({
    position: path[0],
    icon: new AMap.Icon({
      size: new AMap.Size(30, 30),
      image: 'data:image/svg+xml,...',  // 绿色定位SVG
      imageSize: new AMap.Size(30, 30)
    }),
    offset: new AMap.Pixel(-15, -15)
  })
  startMarker.setLabel({
    content: '<span style="color:#4CAF50;font-size:12px;font-weight:bold;">起点</span>',
    offset: new AMap.Pixel(0, 20)
  })
  mapInstance.value.add(startMarker)

  // 终点标记（SVG图标）
  var endMarker = new AMap.Marker({
    position: path[path.length - 1],
    icon: new AMap.Icon({
      size: new AMap.Size(30, 30),
      image: 'data:image/svg+xml,...',  // 红色定位SVG
      imageSize: new AMap.Size(30, 30)
    }),
    offset: new AMap.Pixel(-15, -15)
  })
  endMarker.setLabel({
    content: '<span style="color:#F56C6C;font-size:12px;font-weight:bold;">终点</span>',
    offset: new AMap.Pixel(0, 20)
  })
  mapInstance.value.add(endMarker)

  // 自适应视图
  mapInstance.value.setFitView()
}
```

### 移动端时间轴

```html
<!-- 简化的移动端时间轴 -->
<div class="timeline-list">
  <div v-for="(node, index) in timelineNodes" :key="index"
    class="timeline-item" @click="onNodeClick(node)">
    <div class="timeline-dot" :class="{
      'is-start': index === 0,
      'is-end': index === timelineNodes.length - 1,
      'has-visit': node.visit
    }"></div>
    <div class="timeline-content">
      <div class="timeline-time">{{ node.time }}</div>
      <div class="timeline-address">{{ node.address }}</div>
    </div>
  </div>
</div>
```

## 7. 移动端特有 CSS 模式

```css
/* 地图全屏布局 */
.mobile-map {
  height: 100vh;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.map-area {
  flex: 1;
  position: relative;
}

.map-container {
  width: 100%;
  height: 100%;
  position: absolute;
  top: 0; left: 0;
}

/* 搜索覆盖层 */
.search-overlay {
  position: absolute;
  top: 12px;
  left: 12px;
  right: 12px;
  z-index: 10;
}

/* 定位按钮 */
.locate-btn {
  position: absolute;
  right: 16px;
  bottom: 16px;
  width: 44px;
  height: 44px;
  background: #fff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 8px rgba(0,0,0,0.15);
  z-index: 10;
}

/* 底部抽屉 */
.bottom-sheet {
  background: #fff;
  border-radius: 16px 16px 0 0;
  transition: height 0.2s ease;
  display: flex;
  flex-direction: column;
  min-height: 120px;
  max-height: 70vh;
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
  background: #ddd;
  border-radius: 2px;
}

/* 隐藏高德版权 */
:deep(.amap-copyright),
:deep(.amap-logo) {
  display: none !important;
}
```

## 8. 移动端与 PC 端对比

| 特性 | PC端 (Element Plus) | 移动端 (Vant) |
|------|---------------------|--------------|
| 地图容器 | flex布局, 有侧边栏 | 全屏 + 底部抽屉 |
| 客户列表 | 右侧固定面板 | 底部可拖拽抽屉 |
| 客户详情 | InfoWindow | van-popup 底部弹出 |
| 搜索栏 | header中el-input | 地图上方van-search |
| 定位按钮 | 无 | 右下角浮动按钮 |
| 导航 | openNavigation新窗口 | openNavigation调起APP |
| 电话 | 无 | tel:协议直接拨打 |
| 标记聚合 | MarkerCluster | 简化独立标记 |
| 轨迹面板 | 右侧滑入面板 | 底部列表 |
| 错误提示 | el-button重试 | van-button重试 |

## 性能优化要点

1. **标记简化**: 移动端使用简单圆形标记，避免复杂DOM
2. **延迟加载**: 先定位再加标记，减少首屏等待
3. **地图销毁**: `onUnmounted` 中必须 `mapInstance.destroy()`
4. **触摸优化**: 底部抽屉触摸事件需 `preventDefault` 防止地图联动
5. **视口适配**: 使用 `100vh` + `flex` 布局，避免 `window.innerHeight` 延迟
