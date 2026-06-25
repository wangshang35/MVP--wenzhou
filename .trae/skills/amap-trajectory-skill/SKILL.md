---
name: "amap-trajectory-skill"
description: "团队轨迹地图功能技能。当需要实现或修改团队成员行动轨迹展示、轨迹折线绘制、轨迹节点标记、时间轴面板联动、路网图层切换、异常预警等功能时调用。"
---

# 团队轨迹地图功能技能

本技能覆盖项目中基于高德地图的团队轨迹管理功能，包括 PC 端和移动端两种实现，核心为轨迹可视化与时间轴面板联动。

## 项目上下文

- **PC端组件**: `frontend/src/views/Trajectory.vue` (2091行) — Element Plus
- **移动端组件**: `frontend/src/mobile/views/MobileTrajectory.vue` (1118行) — Vant
- **API模块**: `frontend/src/api/trajectory.js` (49行)
- **后端SQL**: `backend-java/src/main/resources/schema/seed_trajectory_data.sql`
- **默认团队ID**: `TEAM001`

## 何时调用此技能

- 实现/修改团队轨迹地图展示功能
- 绘制成员行动轨迹折线(Polyline)
- 轨迹节点标记与时间标签
- 时间轴面板与地图联动
- 多成员轨迹颜色区分
- 路网图层/卫星图切换
- 实时位置上报与展示
- 异常预警检测与显示
- 轨迹统计(客户数/里程/时长)

---

## API 接口

```javascript
import api from '@/utils/api'

// 获取团队成员
getTeamMembers(teamId = 'TEAM001')
// GET /trajectory/team-members/{teamId}

// 获取团队轨迹
getTeamTrajectory(teamId, startDate, endDate)
// GET /trajectory/team/{teamId}?startDate=&endDate=

// 获取成员轨迹
getMemberTrajectory(managerId, startDate, endDate)
// GET /trajectory/member/{managerId}?startDate=&endDate=

// 获取轨迹统计
getTrajectoryStats(teamId, managerId, startDate, endDate)
// GET /trajectory/stats?teamId=&managerId=&startDate=&endDate=

// 获取异常预警
getAnomalyAlerts(teamId = 'TEAM001')
// GET /trajectory/alerts/{teamId}

// 获取实时位置
getRealtimePositions(teamId = 'TEAM001')
// GET /trajectory/realtime?teamId=

// 上报位置
reportLocation(data)
// POST /trajectory/report

// 获取客户经理拜访记录
getManagerVisits(managerId, startDate, endDate)
// GET /visits?managerId=&page=1&pageSize=50&startDate=&endDate=
```

---

## 核心功能实现

### 1. 地图初始化（async/await 模式）

```javascript
let mapInstance = null
let AMapInstance = null
let currentPolylines = []
let currentMarkers = []
let roadNetLayer = null
let baseMapLayer = null
let infoWindow = null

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

    if (!mapContainer.value) { mapLoading.value = false; return }

    baseMapLayer = new AMap.TileLayer()

    mapInstance = new AMap.Map(mapContainer.value, {
      zoom: 13,
      center: [120.6508, 28.0189],  // 温州中心
      resizeEnable: true,
      dragEnable: true,
      zoomEnable: true,
      scrollWheel: true,
      doubleClickZoom: true,
      touchZoom: true,
      zooms: [3, 18],
      layers: [baseMapLayer],
      animateEnable: false  // 初始禁用动画，complete后启用
    })

    mapInstance.on('complete', () => {
      mapInstance.set('animateEnable', true)  // 加载完成后启用动画
      AMap.plugin(['AMap.Scale', 'AMap.ToolBar'], () => {
        try {
          if (mapInstance && typeof mapInstance.addControl === 'function') {
            mapInstance.addControl(new AMap.Scale())
            mapInstance.addControl(new AMap.ToolBar({ position: 'RT' }))
          }
        } catch (e) { console.warn('控件加载失败:', e.message) }
      })
      mapLoading.value = false
      loadTrajectoryData()
      loadStats()
    })

    mapInstance.on('error', (e) => {
      if (e && e.type === 'TileLoadError') console.warn('瓦片加载失败:', e)
    })
  } catch (error) {
    console.error('地图加载失败:', error)
    mapLoading.value = false
    // 处理 AbortError（组件卸载时）
    if (error.name === 'AbortError' || error.message?.includes('ERR_ABORTED')) return
    // 分类错误处理...
  }
}
```

### 2. 轨迹渲染（核心算法）

```javascript
function renderTrajectory() {
  if (!mapInstance || !AMapInstance) return
  clearTrajectory()

  const data = trajectoryData.value

  // 支持全部成员或单个成员
  if (selectedMember.value === 'all') {
    Object.keys(data).forEach(memberId => {
      renderMemberTrajectory(memberId)
    })
  } else {
    renderMemberTrajectory(selectedMember.value)
  }

  // 自适应视图，留出边距
  const allPoints = Object.values(data).flat()
  if (allPoints.length > 0) {
    mapInstance.setFitView(null, false, [80, 80, 100, 80])
  }
}
```

### 3. 单成员轨迹渲染

```javascript
function renderMemberTrajectory(memberId) {
  const data = trajectoryData.value
  const points = data[memberId] || []
  if (points.length === 0) return

  const color = memberColorMap.value[memberId] || '#409EFF'
  const name = memberNameMap.value[memberId] || ''
  const path = points.map(p => [p.lng, p.lat])

  // 1. 绘制轨迹折线
  const polyline = new AMapInstance.Polyline({
    path: path,
    strokeColor: color,       // 成员专属颜色
    strokeWeight: 5,
    strokeOpacity: 0.9,
    lineJoin: 'round',
    lineCap: 'round',
    showDir: true,             // 显示方向箭头
    dirColor: '#fff'           // 白色箭头
  })
  mapInstance.add(polyline)
  currentPolylines.push(polyline)

  // 2. 绘制轨迹节点标记
  points.forEach((point, index) => {
    const isFirst = index === 0
    const isLast = index === points.length - 1
    let markerColor = color
    if (isFirst) markerColor = '#67C23A'   // 起点-绿色
    if (isLast) markerColor = '#F56C6C'     // 终点-红色

    const marker = new AMapInstance.Marker({
      position: [point.lng, point.lat],
      content: `
        <div style="position: relative;">
          <div style="width:14px;height:14px;background:${markerColor};
            border-radius:50%;border:2px solid #fff;
            box-shadow:0 2px 8px rgba(0,0,0,0.35);"></div>
          <div style="position:absolute;top:18px;left:50%;
            transform:translateX(-50%);background:rgba(0,0,0,0.72);
            color:#fff;padding:2px 6px;border-radius:5px;
            font-size:11px;font-weight:500;white-space:nowrap;">${point.time}</div>
        </div>
      `,
      offset: new AMapInstance.Pixel(-7, -7)
    })
    mapInstance.add(marker)
    currentMarkers.push(marker)
  })

  // 3. 多成员模式下，在轨迹中点添加姓名标签
  if (selectedMember.value === 'all' && name) {
    const midIndex = Math.floor(points.length / 2)
    const midPoint = points[midIndex]
    const labelMarker = new AMapInstance.Marker({
      position: [midPoint.lng + 0.015, midPoint.lat],  // 偏移避免遮挡
      content: `
        <div style="background:${color};color:#fff;padding:4px 10px;
          border-radius:12px;font-size:12px;font-weight:500;
          box-shadow:0 2px 8px rgba(0,0,0,0.25);white-space:nowrap;">${name}</div>
      `,
      offset: new AMapInstance.Pixel(-20, -10)
    })
    mapInstance.add(labelMarker)
    currentMarkers.push(labelMarker)
  }
}
```

### 4. 清除轨迹

```javascript
function clearTrajectory() {
  currentPolylines.forEach(p => { if (mapInstance) mapInstance.remove(p) })
  currentMarkers.forEach(m => { if (mapInstance) mapInstance.remove(m) })
  currentPolylines = []
  currentMarkers = []
}
```

### 5. 路网图层切换

```javascript
const roadNetVisible = ref(false)
const mapType = ref('standard')

function onRoadNetToggle(visible) {
  if (!mapInstance || !AMapInstance) return
  if (visible) {
    roadNetLayer = new AMapInstance.TileLayer.RoadNet()
    mapInstance.add(roadNetLayer)
  } else {
    if (roadNetLayer) { mapInstance.remove(roadNetLayer); roadNetLayer = null }
  }
}

function onMapTypeChange(type) {
  if (!mapInstance || !AMapInstance) return
  if (type === 'satellite') {
    baseMapLayer = new AMapInstance.TileLayer.Satellite()
  } else {
    baseMapLayer = new AMapInstance.TileLayer()
  }
  mapInstance.setLayers([baseMapLayer])
  if (roadNetVisible.value) {
    roadNetLayer = new AMapInstance.TileLayer.RoadNet()
    mapInstance.add(roadNetLayer)
  }
}
```

### 6. 时间轴面板与地图联动

```javascript
const timelineVisible = ref(false)
const timelineNodes = ref([])
const timelineMemberName = ref('')

// 点击成员 → 显示时间轴面板
function selectMember(memberId) {
  selectedMember.value = memberId
  renderTrajectory()

  if (memberId !== 'all') {
    timelineVisible.value = true
    timelineMemberName.value = memberNameMap.value[memberId] || ''
    timelineNodes.value = buildTimelineNodes(memberId)
  } else {
    timelineVisible.value = false
  }
}

// 点击时间轴节点 → 地图定位
function onNodeClick(node, index) {
  if (node.visit && !node.expanded) {
    node.expanded = true
    return
  }
  if (mapInstance && node.lng && node.lat) {
    mapInstance.setZoomAndCenter(16, [node.lng, node.lat])
  }
}

// 关闭时间轴面板
function closeTimeline() {
  timelineVisible.value = false
}
```

### 7. 时间轴时段分组

```javascript
// 按早/中/晚分组节点
const groupedTimelineNodes = computed(() => {
  const groups = [
    { period: 'morning', label: '上午', nodes: [] },
    { period: 'afternoon', label: '下午', nodes: [] },
    { period: 'evening', label: '晚间', nodes: [] }
  ]

  timelineNodes.value.forEach((node, idx) => {
    const hour = parseInt(node.time.split(':')[0])
    let period
    if (hour < 12) period = 0         // 上午
    else if (hour < 18) period = 1     // 下午
    else period = 2                    // 晚间

    groups[period].nodes.push({
      ...node,
      originalIdx: idx,
      period: groups[period].period
    })
  })

  return groups.filter(g => g.nodes.length > 0)
})
```

---

## 移动端轨迹特有模式 (MobileTrajectory.vue)

### SVG 图标标记

```javascript
// 使用内联 SVG 作为 Marker 图标（移动端推荐）
var startMarker = new AMap.Marker({
  position: path[0],
  icon: new AMap.Icon({
    size: new AMap.Size(30, 30),
    image: 'data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="%234CAF50" stroke-width="2"%3E%3Cpath d="M20 10c0 6-8 12-8 12s-8-6-8-12a8 8 0 0 1 16 0Z"/%3E%3Ccircle cx="12" cy="10" r="3"/%3E%3C/svg%3E',
    imageSize: new AMap.Size(30, 30)
  }),
  offset: new AMap.Pixel(-15, -15)
})

// 标签显示
startMarker.setLabel({
  content: '<span style="color:#4CAF50;font-size:12px;font-weight:bold;">起点</span>',
  offset: new AMap.Pixel(0, 20)
})
```

### 轨迹绘制简化版

```javascript
function drawTrajectoryOnMap(points) {
  if (!mapInstance.value || !window._AMap) return
  var AMap = window._AMap
  var path = points.map(function(p) { return [p.lng || p.longitude, p.lat || p.latitude] })
  if (path.length < 2) return

  mapInstance.value.clearMap()

  // 绘制折线
  mapInstance.value.add(new AMap.Polyline({
    path: path, strokeColor: '#1989FA', strokeWeight: 4,
    strokeOpacity: 0.8, lineJoin: 'round'
  }))

  // 起终点标记
  // ...

  mapInstance.value.setFitView()
}
```

---

## 轨迹统计

```javascript
const currentStats = ref({
  customerCount: 0,
  distance: '0 km',
  stayTime: '0h 0m'
})

async function loadStats() {
  try {
    const data = await getTrajectoryStats(
      DEFAULT_TEAM_ID,
      selectedMember.value !== 'all' ? selectedMember.value : undefined,
      selectedDateRange.value?.[0],
      selectedDateRange.value?.[1]
    )
    if (data) {
      currentStats.value = {
        customerCount: data.customerCount || 0,
        distance: data.distance || '0 km',
        stayTime: data.stayTime || '0h 0m'
      }
    }
  } catch (e) {
    console.warn('统计数据加载失败:', e)
  }
}
```

## 日期快捷选项

```javascript
const dateShortcuts = [
  { text: '今天', value: () => { const d = new Date(); return [d, d] } },
  { text: '昨天', value: () => { const d = new Date(); d.setDate(d.getDate() - 1); return [d, d] } },
  { text: '近7天', value: () => { const end = new Date(); const start = new Date(); start.setTime(start.getTime() - 3600 * 1000 * 24 * 7); return [start, end] } },
  { text: '近30天', value: () => { const end = new Date(); const start = new Date(); start.setTime(start.getTime() - 3600 * 1000 * 24 * 30); return [start, end] } }
]
```

## 性能优化要点

1. **动画延迟启用**: `animateEnable: false` → `complete` 后 `true`，避免首帧闪烁
2. **批量清除**: 使用 `currentPolylines/currentMarkers` 数组统一管理覆盖物
3. **自适应边距**: `setFitView(null, false, [80, 80, 100, 80])` 避免内容被面板遮挡
4. **AbortError处理**: 组件卸载时忽略 AMap 加载错误
5. **瓦片错误容错**: `TileLoadError` 仅 warn 不阻断
