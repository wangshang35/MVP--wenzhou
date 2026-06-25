<template>
  <div class="marketing-scene-page">
    <header class="header">
      <div class="header-left">
        <h1>客户营销场景</h1>
        <p class="header-desc">金融地理信息可视化 - 区域网格、网点布局、人口热力及全行业绩监控</p>
      </div>
      <div class="header-right">
        <span class="update-time">数据更新时间: {{ updateTime }}</span>
      </div>
    </header>

    <div class="main-content">
      <div class="map-wrapper">
        <div class="map-area">
          <div ref="mapContainer" class="map-container"></div>
          <div v-if="mapError" class="map-fallback">
            <div class="map-icon"><el-icon size="40"><component :is="MapLocation" /></el-icon></div>
            <p class="error-title">{{ mapError }}</p>
            <p class="error-desc">{{ errorDesc }}</p>
            <el-button type="primary" plain size="small" @click="retryLoadMap">
              <el-icon><component :is="RefreshRight" /></el-icon> 重新加载
            </el-button>
          </div>

          <div v-if="!mapError" class="layer-controls">
            <div class="control-group">
              <span class="control-label">图层控制</span>
              <div class="control-items">
                <label class="checkbox-item">
                  <input type="checkbox" v-model="showDistrictLayer" @change="toggleDistrictLayer" />
                  <span>行政区域</span>
                </label>
                <label class="checkbox-item">
                  <input type="checkbox" v-model="showBranchLayer" @change="toggleBranchLayer" />
                  <span>银行网点</span>
                </label>
                <label class="checkbox-item">
                  <input type="checkbox" v-model="showPopulationLayer" @change="togglePopulationLayer" />
                  <span>人口分布</span>
                </label>
              </div>
            </div>
          </div>

          <div v-if="!mapError" class="map-legend">
            <div class="legend-section">
              <span class="legend-title">行政区划围栏</span>
              <div class="legend-items">
                <span class="legend-item"><i class="fence-icon" style="border-color:#409eff;"></i> 鹿城</span>
                <span class="legend-item"><i class="fence-icon" style="border-color:#67C23A;"></i> 瓯海</span>
                <span class="legend-item"><i class="fence-icon" style="border-color:#E6A23C;"></i> 龙湾</span>
              </div>
              <div class="legend-items" style="margin-top:4px;">
                <span class="legend-item"><i class="fence-icon" style="border-color:#F56C6C;"></i> 瑞安</span>
                <span class="legend-item"><i class="fence-icon" style="border-color:#9C88FF;"></i> 乐清</span>
                <span class="legend-item"><i class="fence-icon" style="border-color:#64B5F6;"></i> 永嘉</span>
              </div>
            </div>
            <div class="legend-section">
              <span class="legend-title">网点类型</span>
              <div class="legend-items">
                <span class="legend-item"><i class="marker-icon headquarter"></i> 总行</span>
                <span class="legend-item"><i class="marker-icon branch"></i> 支行</span>
                <span class="legend-item"><i class="marker-icon subbranch"></i> 分理处</span>
              </div>
            </div>
            <div class="legend-section">
              <span class="legend-title">人口密度</span>
              <div class="legend-items">
                <span class="legend-item"><i class="population-dot level-1"></i> 5万以下</span>
                <span class="legend-item"><i class="population-dot level-2"></i> 5-10万</span>
                <span class="legend-item"><i class="population-dot level-3"></i> 10万以上</span>
              </div>
            </div>
          </div>

          <div v-if="!mapError" class="zoom-controls">
            <button class="zoom-btn" @click="zoomIn">
              <el-icon><component :is="Plus" /></el-icon>
            </button>
            <span class="zoom-level">{{ currentZoom }}</span>
            <button class="zoom-btn" @click="zoomOut">
              <el-icon><component :is="Minus" /></el-icon>
            </button>
          </div>
        </div>

        <div class="stats-panel">
          <div class="panel-header">
            <h3>经营数据概览</h3>
            <el-button type="primary" size="small" @click="refreshStats">
              <el-icon><component :is="Refresh" /></el-icon> 刷新
            </el-button>
          </div>
          <div class="stats-grid">
            <div class="stat-card">
              <div class="stat-icon deposit">
                <el-icon><component :is="Wallet" /></el-icon>
              </div>
              <div class="stat-content">
                <span class="stat-label">存款总额</span>
                <span class="stat-value">{{ formatNumber(bankStats.totalDeposit) }}</span>
                <span class="stat-unit">亿元</span>
                <span class="stat-change positive">+{{ bankStats.depositGrowth }}%</span>
              </div>
            </div>
            <div class="stat-card">
              <div class="stat-icon loan">
                <el-icon><component :is="ArrowUp" /></el-icon>
              </div>
              <div class="stat-content">
                <span class="stat-label">贷款总额</span>
                <span class="stat-value">{{ formatNumber(bankStats.totalLoan) }}</span>
                <span class="stat-unit">亿元</span>
                <span class="stat-change positive">+{{ bankStats.loanGrowth }}%</span>
              </div>
            </div>
            <div class="stat-card">
              <div class="stat-icon wealth">
                <el-icon><component :is="Star" /></el-icon>
              </div>
              <div class="stat-content">
                <span class="stat-label">理财保有</span>
                <span class="stat-value">{{ formatNumber(bankStats.wealthManagement) }}</span>
                <span class="stat-unit">亿元</span>
              </div>
            </div>
            <div class="stat-card">
              <div class="stat-icon ratio">
                <el-icon><component :is="PieChart" /></el-icon>
              </div>
              <div class="stat-content">
                <span class="stat-label">存贷比</span>
                <span class="stat-value special">{{ bankStats.loanToDepositRatio }}</span>
                <span class="stat-unit">%</span>
              </div>
            </div>
            <div class="stat-card">
              <div class="stat-icon assets">
                <el-icon><component :is="OfficeBuilding" /></el-icon>
              </div>
              <div class="stat-content">
                <span class="stat-label">总资产</span>
                <span class="stat-value">{{ formatNumber(bankStats.totalAssets) }}</span>
                <span class="stat-unit">亿元</span>
              </div>
            </div>
            <div class="stat-card">
              <div class="stat-icon customers">
                <el-icon><component :is="UserFilled" /></el-icon>
              </div>
              <div class="stat-content">
                <span class="stat-label">客户总数</span>
                <span class="stat-value">{{ formatNumber(bankStats.customerCount) }}</span>
                <span class="stat-unit">户</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="side-panel">
        <div class="panel-section">
          <div class="section-header">
            <h4>区域存款分布</h4>
          </div>
          <div class="district-list">
            <div
              v-for="district in districtStats"
              :key="district.name"
              class="district-item"
              @click="focusDistrict(district.name)"
            >
              <div class="district-info">
                <span class="district-name">{{ district.name }}</span>
                <span class="district-pop">{{ formatNumber(district.population) }}人</span>
              </div>
              <div class="district-bar">
                <div
                  class="bar-fill"
                  :style="{ width: district.depositRatio + '%' }"
                ></div>
              </div>
              <span class="district-amount">{{ district.depositAmount }}亿</span>
            </div>
          </div>
        </div>

        <div class="panel-section">
          <div class="section-header">
            <h4>网点列表</h4>
            <el-select v-model="branchFilter" placeholder="筛选类型" clearable style="width: 100px;">
              <el-option value="" label="全部" />
              <el-option value="headquarter" label="总行" />
              <el-option value="branch" label="支行" />
              <el-option value="subbranch" label="分理处" />
            </el-select>
          </div>
          <div class="branch-list">
            <div
              v-for="branch in filteredBranches"
              :key="branch.id"
              class="branch-item"
              :class="{ selected: selectedBranch?.id === branch.id }"
              @click="selectBranch(branch)"
            >
              <div class="branch-icon" :class="branch.type">
                <el-icon><component :is="OfficeBuilding" /></el-icon>
              </div>
              <div class="branch-info">
                <span class="branch-name">{{ branch.name }}</span>
                <span class="branch-address">{{ branch.address }}</span>
              </div>
              <div class="branch-amount">
                <span>{{ branch.depositAmount }}亿</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div v-if="selectedBranch" class="detail-overlay" @click.self="selectedBranch = null">
      <div class="detail-card">
        <div class="detail-header">
          <div class="detail-title">
            <span class="branch-type-tag" :class="selectedBranch.type">
              {{ getBranchTypeLabel(selectedBranch.type) }}
            </span>
            <h3>{{ selectedBranch.name }}</h3>
          </div>
          <el-button @click="selectedBranch = null" class="close-btn">
            <el-icon><component :is="Close" /></el-icon>
          </el-button>
        </div>
        <div class="detail-body">
          <div class="info-row">
            <span class="label">地址</span>
            <span>{{ selectedBranch.address }}</span>
          </div>
          <div class="info-row">
            <span class="label">联系电话</span>
            <a :href="'tel:' + selectedBranch.phone" class="phone-link">{{ selectedBranch.phone }}</a>
          </div>
          <div class="info-row">
            <span class="label">存款规模</span>
            <span class="highlight">{{ selectedBranch.depositAmount }} 亿元</span>
          </div>
          <div class="info-row">
            <span class="label">贷款规模</span>
            <span class="highlight">{{ selectedBranch.loanAmount }} 亿元</span>
          </div>
          <div class="info-row">
            <span class="label">员工人数</span>
            <span>{{ selectedBranch.employeeCount }} 人</span>
          </div>
        </div>
        <div class="detail-actions">
          <el-button type="primary" @click="navigateToBranch(selectedBranch)">
            <el-icon><component :is="Position" /></el-icon> 导航前往
          </el-button>
          <el-button @click="focusBranch(selectedBranch)">
            <el-icon><component :is="MapLocation" /></el-icon> 地图定位
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import AMapLoader from '@amap/amap-jsapi-loader'
import {
  MapLocation, RefreshRight, Plus, Minus, Refresh,
  Wallet, ArrowUp, Star, PieChart, OfficeBuilding, UserFilled, Close, Position
} from '@element-plus/icons-vue'
import { openNavigation } from '../utils/device.js'
import {
  WENZHOU_CENTER, districtBoundaries, bankBranches,
  populationData, bankStats, districtStats
} from '../utils/mockMarketingScene.js'

var mapContainer = ref(null)
var mapError = ref('')
var errorDesc = ref('')
var currentZoom = ref(11)
var updateTime = ref('2026-06-15 14:30:00')

var showDistrictLayer = ref(true)
var showBranchLayer = ref(true)
var showPopulationLayer = ref(true)
var branchFilter = ref('')
var selectedBranch = ref(null)

var mapInstance = null
var AMapRef = null
var districtPolygons = []
var districtLabels = []
var branchMarkers = []
var populationMarkers = []
var infoWindow = null

// 行政区划配色方案 - 专业GIS风格
var districtColorScheme = [
  { fill: 'rgba(64, 158, 255, 0.15)', stroke: '#409eff', strokeDash: [6, 3] },
  { fill: 'rgba(103, 194, 58, 0.15)', stroke: '#67C23A', strokeDash: [6, 3] },
  { fill: 'rgba(230, 162, 60, 0.15)', stroke: '#E6A23C', strokeDash: [6, 3] },
  { fill: 'rgba(245, 108, 108, 0.15)', stroke: '#F56C6C', strokeDash: [6, 3] },
  { fill: 'rgba(156, 136, 255, 0.15)', stroke: '#9C88FF', strokeDash: [6, 3] },
  { fill: 'rgba(100, 181, 246, 0.15)', stroke: '#64B5F6', strokeDash: [6, 3] },
  { fill: 'rgba(78, 205, 196, 0.15)', stroke: '#4ECDC4', strokeDash: [6, 3] },
  { fill: 'rgba(255, 152, 0, 0.15)', stroke: '#FF9800', strokeDash: [6, 3] },
  { fill: 'rgba(144, 202, 249, 0.15)', stroke: '#90CAF9', strokeDash: [6, 3] },
  { fill: 'rgba(165, 214, 167, 0.15)', stroke: '#A5D6A7', strokeDash: [6, 3] },
  { fill: 'rgba(255, 183, 77, 0.15)', stroke: '#FFB74D', strokeDash: [6, 3] },
  { fill: 'rgba(239, 154, 154, 0.15)', stroke: '#EF9A9A', strokeDash: [6, 3] }
]

var filteredBranches = computed(function() {
  if (!branchFilter.value) return bankBranches
  return bankBranches.filter(b => b.type === branchFilter.value)
})

function formatNumber(num) {
  if (num >= 10000) {
    return (num / 10000).toFixed(1) + '万'
  }
  return num.toLocaleString()
}

function getBranchTypeLabel(type) {
  var labels = { headquarter: '总行', branch: '支行', subbranch: '分理处' }
  return labels[type] || type
}

function toggleDistrictLayer() {
  if (!mapInstance || !AMapRef) return
  var targetMap = showDistrictLayer.value ? mapInstance : null
  districtPolygons.forEach(function(p) {
    p.setMap(targetMap)
  })
  districtLabels.forEach(function(l) {
    l.setMap(targetMap)
  })
}

function toggleBranchLayer() {
  if (!mapInstance || !AMapRef) return
  branchMarkers.forEach(function(m) {
    m.setMap(showBranchLayer.value ? mapInstance : null)
  })
}

function togglePopulationLayer() {
  if (!mapInstance || !AMapRef) return
  populationMarkers.forEach(function(m) {
    m.setMap(showPopulationLayer.value ? mapInstance : null)
  })
}

function zoomIn() {
  if (mapInstance) mapInstance.zoomIn()
}

function zoomOut() {
  if (mapInstance) mapInstance.zoomOut()
}

function focusDistrict(name) {
  var district = districtBoundaries.find(d => d.name === name)
  if (district && mapInstance) {
    mapInstance.setZoomAndCenter(12, district.center)
  }
}

function selectBranch(branch) {
  selectedBranch.value = branch
  if (mapInstance && branch.lng && branch.lat) {
    mapInstance.setZoomAndCenter(15, [branch.lng, branch.lat])
  }
}

function focusBranch(branch) {
  if (mapInstance && branch.lng && branch.lat) {
    mapInstance.setZoomAndCenter(16, [branch.lng, branch.lat])
  }
}

function navigateToBranch(branch) {
  if (branch.lat && branch.lng) {
    openNavigation(branch.lat, branch.lng, branch.name)
  }
}

function renderDistrictPolygons() {
  if (!mapInstance || !AMapRef) return

  var districtSearch = new AMapRef.DistrictSearch({
    subdistrict: 0,
    extensions: 'all',
    level: 'district'
  })

  districtBoundaries.forEach(function(district, index) {
    var colorScheme = districtColorScheme[index % districtColorScheme.length]

    districtSearch.search(district.adcode, function(status, result) {
      if (status === 'complete' && result.districtList && result.districtList.length > 0) {
        var districtData = result.districtList[0]
        var bounds = districtData.boundaries

        if (bounds && bounds.length > 0) {
          for (var i = 0; i < bounds.length; i++) {
            var polygon = new AMapRef.Polygon({
              path: bounds[i],
              fillColor: colorScheme.fill,
              fillOpacity: 1,
              strokeColor: colorScheme.stroke,
              strokeWeight: 2.5,
              strokeOpacity: 0.9,
              strokeStyle: 'dashed',
              strokeDasharray: colorScheme.strokeDash,
              extData: district,
              zIndex: 10
            })
            polygon.on('click', function(e) {
              var data = e.target.getExtData()
              showDistrictInfo(data)
            })
            polygon.on('mouseover', function(e) {
              e.target.setOptions({
                fillOpacity: 1,
                fillColor: colorScheme.fill.replace('0.15', '0.3'),
                strokeWeight: 3.5,
                strokeStyle: 'solid'
              })
            })
            polygon.on('mouseout', function(e) {
              e.target.setOptions({
                fillOpacity: 1,
                fillColor: colorScheme.fill,
                strokeWeight: 2.5,
                strokeStyle: 'dashed',
                strokeDasharray: colorScheme.strokeDash
              })
            })
            mapInstance.add(polygon)
            districtPolygons.push(polygon)
          }
        }
      } else {
        // DistrictSearch查询失败时使用中心点绘制圆形围栏作为降级方案
        console.warn('区域边界查询失败:', district.name, status)
        var circle = new AMapRef.Circle({
          center: district.center,
          radius: 8000,
          fillColor: colorScheme.fill,
          fillOpacity: 1,
          strokeColor: colorScheme.stroke,
          strokeWeight: 2.5,
          strokeOpacity: 0.9,
          strokeStyle: 'dashed',
          strokeDasharray: colorScheme.strokeDash,
          extData: district,
          zIndex: 10
        })
        circle.on('click', function(e) {
          var data = e.target.getExtData()
          showDistrictInfo(data)
        })
        mapInstance.add(circle)
        districtPolygons.push(circle)
      }

      // 添加区域名称标注
      var labelMarker = new AMapRef.Marker({
        position: district.center,
        content: '<div style="' +
          'background:rgba(255,255,255,0.92);' +
          'padding:4px 10px;' +
          'border-radius:4px;' +
          'font-size:12px;' +
          'font-weight:600;' +
          'color:' + colorScheme.stroke + ';' +
          'border:1.5px solid ' + colorScheme.stroke + ';' +
          'white-space:nowrap;' +
          'box-shadow:0 2px 8px rgba(0,0,0,0.12);' +
          'letter-spacing:1px;' +
          'cursor:pointer;' +
          '">' + district.name + '</div>',
        offset: new AMapRef.Pixel(-30, -12),
        zIndex: 20,
        extData: district
      })
      labelMarker.on('click', function() {
        var data = labelMarker.getExtData()
        showDistrictInfo(data)
      })
      mapInstance.add(labelMarker)
      districtLabels.push(labelMarker)
    })
  })
}

function showDistrictInfo(district) {
  if (!AMapRef || !mapInstance) return
  if (infoWindow) infoWindow.close()
  var content = '<div style="padding:12px;min-width:200px;font-family:system-ui">' +
    '<div style="font-size:15px;font-weight:600;color:#303133;margin-bottom:8px">' + district.name + '</div>' +
    '<div style="font-size:12px;color:#666;line-height:1.8">' +
    '<div>常住人口：<span style="color:#409eff;font-weight:600">' + formatNumber(district.population) + '</span></div>' +
    '<div>存款规模：<span style="color:#67C23A;font-weight:600">' + district.depositAmount + ' 亿元</span></div>' +
    '<div>贷款规模：<span style="color:#E6A23C;font-weight:600">' + district.loanAmount + ' 亿元</span></div>' +
    '</div></div>'
  infoWindow = new AMapRef.InfoWindow({
    content: content,
    offset: new AMapRef.Pixel(0, -10),
    closeWhenClickMap: true
  })
  infoWindow.open(mapInstance, district.center)
}

function renderBranchMarkers() {
  if (!mapInstance || !AMapRef) return
  bankBranches.forEach(function(branch) {
    var iconClass = branch.type === 'headquarter' ? 'headquarter' : (branch.type === 'branch' ? 'branch' : 'subbranch')
    var colors = {
      headquarter: { bg: '#E34D59', border: '#991B1B', text: 'white' },
      branch: { bg: '#4A7CF7', border: '#1E40AF', text: 'white' },
      subbranch: { bg: '#67C23A', border: '#166534', text: 'white' }
    }
    var color = colors[branch.type]
    var content = '<div style="display:flex;flex-direction:column;align-items:center;cursor:pointer">' +
      '<div style="position:relative;width:28px;height:36px">' +
      '<div style="position:absolute;top:0;left:50%;transform:translateX(-50%) rotate(-45deg);width:28px;height:28px;background:' + color.bg + ';border-radius:50% 50% 50% 0;box-shadow:0 3px 12px rgba(0,0,0,0.35);border:3px solid white"></div>' +
      '<div style="position:absolute;top:5px;left:50%;transform:translateX(-50%);width:10px;height:10px;background:white;border-radius:50%"></div>' +
      '</div>' +
      '<div style="margin-top:4px;background:' + color.bg + ';color:' + color.text + ';padding:2px 8px;border-radius:4px;font-size:12px;font-weight:600;white-space:nowrap;max-width:120px;overflow:hidden;text-overflow:ellipsis;box-shadow:0 1px 6px rgba(0,0,0,0.2)">' + branch.name + '</div>' +
      '</div>'
    var marker = new AMapRef.Marker({
      position: [branch.lng, branch.lat],
      content: content,
      offset: new AMapRef.Pixel(0, -40),
      extData: branch
    })
    marker.on('click', function() {
      var data = marker.getExtData()
      selectBranch(data)
    })
    mapInstance.add(marker)
    branchMarkers.push(marker)
  })
}

function renderPopulationMarkers() {
  if (!mapInstance || !AMapRef) return
  populationData.forEach(function(pop) {
    var level = pop.count < 50000 ? 1 : (pop.count < 100000 ? 2 : 3)
    var colors = {
      1: '#90EE90',
      2: '#4A7CF7',
      3: '#E34D59'
    }
    var sizes = { 1: 24, 2: 32, 3: 44 }
    var size = sizes[level]
    var content = '<div style="display:flex;flex-direction:column;align-items:center;cursor:pointer">' +
      '<div style="position:relative;width:' + size + 'px;height:' + size + 'px;display:flex;align-items:center;justify-content:center">' +
      '<div style="position:absolute;width:' + size + 'px;height:' + size + 'px;border-radius:50%;background:' + colors[level] + ';opacity:0.3;animation:popPulse 2s ease-out infinite"></div>' +
      '<div style="position:absolute;width:' + (size * 0.6) + 'px;height:' + (size * 0.6) + 'px;border-radius:50%;background:' + colors[level] + ';opacity:0.5;animation:popPulse 2s ease-out infinite 0.5s"></div>' +
      '<div style="position:relative;width:' + (size * 0.4) + 'px;height:' + (size * 0.4) + 'px;border-radius:50%;background:' + colors[level] + ';border:3px solid white;box-shadow:0 2px 8px rgba(0,0,0,0.3)"></div>' +
      '</div>' +
      '<div style="margin-top:4px;background:rgba(255,255,255,0.9);color:#333;padding:2px 6px;border-radius:4px;font-size:11px;font-weight:600;white-space:nowrap;box-shadow:0 1px 4px rgba(0,0,0,0.15)">' + pop.area + '</div>' +
      '<style>@keyframes popPulse{0%{transform:scale(1);opacity:0.3}100%{transform:scale(1.8);opacity:0}}</style>' +
      '</div>'
    var marker = new AMapRef.Marker({
      position: [pop.lng, pop.lat],
      content: content,
      offset: new AMapRef.Pixel(0, -(size / 2 + 20)),
      extData: pop
    })
    marker.on('click', function() {
      var data = marker.getExtData()
      showPopulationInfo(data)
    })
    mapInstance.add(marker)
    populationMarkers.push(marker)
  })
}

function showPopulationInfo(pop) {
  if (!AMapRef || !mapInstance) return
  if (infoWindow) infoWindow.close()
  var content = '<div style="padding:10px;min-width:160px;font-family:system-ui">' +
    '<div style="font-size:14px;font-weight:600;color:#303133;margin-bottom:6px">' + pop.area + '</div>' +
    '<div style="font-size:13px;color:#666">' +
    '估算人口：<span style="color:#E34D59;font-weight:600">' + formatNumber(pop.count) + '</span>' +
    '</div></div>'
  infoWindow = new AMapRef.InfoWindow({
    content: content,
    offset: new AMapRef.Pixel(0, -10),
    closeWhenClickMap: true
  })
  infoWindow.open(mapInstance, [pop.lng, pop.lat])
}

function refreshStats() {
  updateTime.value = new Date().toLocaleString('zh-CN')
}

function initMap() {
  if (!mapContainer.value) {
    mapError.value = '地图容器初始化失败'
    errorDesc.value = '页面加载异常，请刷新重试'
    return
  }
  mapError.value = ''

  AMapLoader.load({
    key: 'b86f1f1d74c094cf74885dbeca118724',
    version: '2.0',
    plugins: ['AMap.Marker', 'AMap.Polygon', 'AMap.Scale', 'AMap.ToolBar', 'AMap.InfoWindow', 'AMap.DistrictSearch']
  }).then(function(AMap) {
    AMapRef = AMap
    mapInstance = new AMap.Map(mapContainer.value, {
      zoom: 11,
      center: WENZHOU_CENTER,
      resizeEnable: true,
      animateEnable: true,
      mapStyle: 'amap://styles/light'
    })

    currentZoom.value = mapInstance.getZoom()

    renderDistrictPolygons()
    renderBranchMarkers()
    renderPopulationMarkers()

    mapInstance.on('complete', function() {
      AMap.plugin(['AMap.Scale', 'AMap.ToolBar'], function() {
        try {
          if (mapInstance && typeof mapInstance.addControl === 'function') {
            mapInstance.addControl(new AMap.Scale())
            mapInstance.addControl(new AMap.ToolBar({ position: 'RT' }))
          }
        } catch (e) {
          console.warn('控件加载失败:', e.message)
        }
      })
    })

    mapInstance.on('zoomend', function() {
      currentZoom.value = mapInstance.getZoom()
    })

    mapInstance.on('click', function() {
      if (infoWindow) infoWindow.close()
    })

  }).catch(function(error) {
    var errStr = error ? ((typeof error === 'string') ? error : (error.message || String(error))) : ''
    if (errStr.includes('无效的Key') || errStr.includes('Invalid key') || errStr.includes('INVALID_USER_KEY')) {
      mapError.value = '地图服务配置异常'
      errorDesc.value = '高德地图 API Key 无效或已过期'
    } else if (errStr.includes('network') || errStr.includes('Network')) {
      mapError.value = '网络连接失败'
      errorDesc.value = '无法连接高德地图服务器，请检查网络'
    } else {
      mapError.value = '地图加载失败'
      errorDesc.value = '高德地图服务暂时不可用，请稍后重试'
    }
  })
}

function retryLoadMap() {
  mapError.value = ''
  errorDesc.value = ''
  if (mapInstance) {
    mapInstance.destroy()
    mapInstance = null
  }
  districtPolygons = []
  districtLabels = []
  branchMarkers = []
  populationMarkers = []
  initMap()
}

onMounted(function() {
  initMap()
})

onUnmounted(function() {
  if (infoWindow) {
    infoWindow.close()
    infoWindow = null
  }
  if (mapInstance) {
    mapInstance.destroy()
    mapInstance = null
  }
})
</script>

<style scoped>
:deep(.amap-copyright), :deep(.amap-logo) { display: none !important; }

.marketing-scene-page {
  height: 100%;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  background: #f5f7fa;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 20px;
  background: white;
  border-bottom: 1px solid #eef0f5;
  flex-shrink: 0;
}

.header-left h1 {
  margin: 0;
  font-size: 18px;
  color: #303133;
}

.header-desc {
  margin: 2px 0 0;
  font-size: 12px;
  color: #909399;
}

.update-time {
  font-size: 12px;
  color: #909399;
}

.main-content {
  flex: 1;
  display: flex;
  padding: 12px;
  gap: 12px;
  overflow: hidden;
  min-height: 0;
}

.map-wrapper {
  flex: 1;
  display: flex;
  gap: 12px;
  min-width: 0;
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
  top: 0;
  left: 0;
}

.map-fallback {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: linear-gradient(180deg, #f8fafc 0%, #eef2f7 100%);
  z-index: 5;
}

.map-icon {
  width: 80px;
  height: 80px;
  margin-bottom: 20px;
  background: linear-gradient(135deg, #fff 0%, #f0f4f8 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #90a4ae;
  box-shadow: 0 4px 12px rgba(0,0,0,0.08);
}

.error-title {
  font-size: 18px;
  font-weight: 600;
  color: #374151;
  margin: 0 0 8px;
}

.error-desc {
  font-size: 14px;
  color: #6b7280;
  margin: 0 0 20px;
  max-width: 320px;
  line-height: 1.5;
}

.layer-controls {
  position: absolute;
  top: 12px;
  left: 12px;
  z-index: 10;
  background: rgba(255,255,255,0.95);
  padding: 10px 14px;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.1);
}

.control-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.control-label {
  font-size: 12px;
  font-weight: 600;
  color: #303133;
}

.control-items {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.checkbox-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #606266;
  cursor: pointer;
}

.checkbox-item input {
  width: 14px;
  height: 14px;
}

.map-legend {
  position: absolute;
  bottom: 12px;
  left: 12px;
  z-index: 10;
  background: rgba(255,255,255,0.95);
  padding: 10px 14px;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.1);
  display: flex;
  gap: 24px;
}

.legend-section {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.legend-title {
  font-size: 11px;
  font-weight: 600;
  color: #909399;
}

.legend-items {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #606266;
}

.marker-icon {
  width: 18px;
  height: 24px;
  border-radius: 50% 50% 50% 0;
  transform: rotate(-45deg);
  border: 2px solid white;
  box-shadow: 0 1px 4px rgba(0,0,0,0.3);
}

.marker-icon.headquarter {
  background: #E34D59;
}

.marker-icon.branch {
  background: #4A7CF7;
}

.marker-icon.subbranch {
  background: #67C23A;
}

.fence-icon {
  display: inline-block;
  width: 20px;
  height: 12px;
  border: 2px dashed #999;
  border-radius: 2px;
  vertical-align: middle;
  margin-right: 2px;
  background: rgba(100, 149, 237, 0.1);
}

.population-dot {
  width: 14px;
  height: 14px;
  border-radius: 50%;
  border: 2px solid white;
  box-shadow: 0 1px 4px rgba(0,0,0,0.3);
}

.population-dot.level-1 {
  background: #90EE90;
}

.population-dot.level-2 {
  background: #4A7CF7;
}

.population-dot.level-3 {
  background: #E34D59;
}

.zoom-controls {
  position: absolute;
  top: 12px;
  right: 80px;
  z-index: 10;
  background: rgba(255,255,255,0.95);
  padding: 6px;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.1);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.zoom-btn {
  width: 32px;
  height: 32px;
  border: none;
  background: transparent;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  border-radius: 6px;
  transition: background 0.2s;
}

.zoom-btn:hover {
  background: #f0f0f0;
}

.zoom-level {
  font-size: 11px;
  color: #606266;
  font-weight: 600;
}

.stats-panel {
  width: 280px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  flex-shrink: 0;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 14px;
  border-bottom: 1px solid #eee;
  flex-shrink: 0;
}

.panel-header h3 {
  margin: 0;
  font-size: 14px;
  color: #303133;
}

.stats-grid {
  flex: 1;
  padding: 10px;
  display: flex;
  flex-direction: column;
  gap: 8px;
  overflow-y: auto;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border-radius: 8px;
}

.stat-icon {
  width: 42px;
  height: 42px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  color: white;
}

.stat-icon.deposit {
  background: linear-gradient(135deg, #4A7CF7 0%, #6366F1 100%);
}

.stat-icon.loan {
  background: linear-gradient(135deg, #67C23A 0%, #84CC16 100%);
}

.stat-icon.wealth {
  background: linear-gradient(135deg, #E6A23C 0%, #F59E0B 100%);
}

.stat-icon.ratio {
  background: linear-gradient(135deg, #9C88FF 0%, #8B5CF6 100%);
}

.stat-icon.assets {
  background: linear-gradient(135deg, #4ECDC4 0%, #22D3EE 100%);
}

.stat-icon.customers {
  background: linear-gradient(135deg, #F56C6C 0%, #EF4444 100%);
}

.stat-content {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.stat-label {
  font-size: 11px;
  color: #909399;
}

.stat-value {
  font-size: 18px;
  font-weight: 700;
  color: #303133;
}

.stat-value.special {
  font-size: 22px;
}

.stat-unit {
  font-size: 11px;
  color: #909399;
}

.stat-change {
  font-size: 11px;
  margin-top: 2px;
}

.stat-change.positive {
  color: #67C23A;
}

.stat-change.negative {
  color: #F56C6C;
}

.side-panel {
  width: 320px;
  display: flex;
  flex-direction: column;
  gap: 12px;
  flex-shrink: 0;
}

.panel-section {
  background: white;
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
  overflow: hidden;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 14px;
  border-bottom: 1px solid #eee;
}

.section-header h4 {
  margin: 0;
  font-size: 14px;
  color: #303133;
}

.district-list {
  padding: 8px;
}

.district-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px;
  border-radius: 6px;
  cursor: pointer;
  transition: background 0.2s;
}

.district-item:hover {
  background: #f5f7fa;
}

.district-info {
  width: 80px;
  flex-shrink: 0;
}

.district-name {
  display: block;
  font-size: 13px;
  font-weight: 600;
  color: #303133;
}

.district-pop {
  display: block;
  font-size: 11px;
  color: #909399;
}

.district-bar {
  flex: 1;
  height: 6px;
  background: #eef0f5;
  border-radius: 3px;
  overflow: hidden;
}

.bar-fill {
  height: 100%;
  background: linear-gradient(90deg, #4A7CF7 0%, #6366F1 100%);
  border-radius: 3px;
  transition: width 0.3s;
}

.district-amount {
  font-size: 13px;
  font-weight: 600;
  color: #4A7CF7;
  width: 60px;
  text-align: right;
}

.branch-list {
  padding: 8px;
  max-height: 300px;
  overflow-y: auto;
}

.branch-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px;
  border-radius: 6px;
  cursor: pointer;
  transition: background 0.2s;
  border-left: 3px solid transparent;
}

.branch-item:hover {
  background: #f5f7fa;
}

.branch-item.selected {
  background: #ecf5ff;
  border-left-color: #409eff;
}

.branch-icon {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  color: white;
  flex-shrink: 0;
}

.branch-icon.headquarter {
  background: #E34D59;
}

.branch-icon.branch {
  background: #4A7CF7;
}

.branch-icon.subbranch {
  background: #67C23A;
}

.branch-info {
  flex: 1;
  min-width: 0;
}

.branch-name {
  display: block;
  font-size: 13px;
  font-weight: 600;
  color: #303133;
}

.branch-address {
  display: block;
  font-size: 11px;
  color: #909399;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.branch-amount {
  font-size: 12px;
  color: #67C23A;
  font-weight: 600;
}

.detail-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0,0,0,0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.detail-card {
  background: white;
  width: 420px;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 10px 40px rgba(0,0,0,0.2);
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 16px 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.detail-title {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.branch-type-tag {
  display: inline-block;
  padding: 2px 10px;
  border-radius: 12px;
  font-size: 11px;
  font-weight: 600;
  color: white;
  width: fit-content;
}

.branch-type-tag.headquarter {
  background: #E34D59;
}

.branch-type-tag.branch {
  background: #4A7CF7;
}

.branch-type-tag.subbranch {
  background: #67C23A;
}

.detail-header h3 {
  margin: 0;
  font-size: 18px;
  color: white;
}

.close-btn {
  background: rgba(255,255,255,0.2);
  border: none;
  color: white;
}

.detail-body {
  padding: 16px 20px;
}

.info-row {
  display: flex;
  margin-bottom: 12px;
  font-size: 14px;
}

.info-row:last-child {
  margin-bottom: 0;
}

.info-row .label {
  font-weight: 500;
  color: #606266;
  width: 70px;
  flex-shrink: 0;
}

.info-row .highlight {
  color: #4A7CF7;
  font-weight: 600;
}

.phone-link {
  color: #409eff;
  text-decoration: none;
}

.detail-actions {
  padding: 16px 20px;
  border-top: 1px solid #eee;
  display: flex;
  gap: 10px;
}

@media (max-width: 1200px) {
  .main-content {
    flex-direction: column;
  }
  .map-wrapper {
    flex-direction: column;
  }
  .stats-panel {
    width: 100%;
  }
  .stats-grid {
    flex-direction: row;
    flex-wrap: wrap;
  }
  .stat-card {
    width: calc(50% - 4px);
  }
  .side-panel {
    width: 100%;
    flex-direction: row;
  }
  .panel-section {
    flex: 1;
  }
}

@media (max-width: 768px) {
  .header {
    padding: 10px 12px;
  }
  .header-left h1 {
    font-size: 16px;
  }
  .header-desc {
    display: none;
  }
  .map-wrapper {
    padding: 0;
  }
  .map-area {
    height: 400px;
    border-radius: 0;
    box-shadow: none;
  }
  .stats-panel {
    width: 100%;
    border-radius: 0;
    box-shadow: none;
    border-top: 1px solid #eee;
  }
  .stats-grid {
    padding: 8px;
  }
  .stat-card {
    width: calc(33.33% - 5px);
    padding: 10px;
  }
  .stat-icon {
    width: 36px;
    height: 36px;
    font-size: 18px;
  }
  .stat-value {
    font-size: 16px;
  }
  .side-panel {
    width: 100%;
    flex-direction: column;
  }
  .detail-card {
    width: 100%;
    border-radius: 16px 16px 0 0;
    position: fixed;
    bottom: 0;
    left: 0;
    right: 0;
    max-height: 70vh;
    overflow-y: auto;
  }
}
</style>