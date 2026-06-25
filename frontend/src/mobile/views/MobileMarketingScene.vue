<template>
  <div class="mobile-marketing-scene">
    <div class="map-area">
      <div ref="mapContainer" class="map-container"></div>
      <div v-if="mapError" class="map-fallback">
        <van-icon name="warning-o" size="48" color="#F56C6C" />
        <p>{{ mapError }}</p>
        <p class="hint">请检查网络连接或地图API配置</p>
        <van-button size="small" type="primary" plain @click="retryMap" style="margin-top: 12px;">重新加载</van-button>
      </div>

      <div class="layer-toggle">
        <van-button
          size="mini"
          :type="showDistrictLayer ? 'primary' : 'default'"
          plain
          @click="toggleDistrictLayer"
        >
          区域
        </van-button>
        <van-button
          size="mini"
          :type="showBranchLayer ? 'primary' : 'default'"
          plain
          @click="toggleBranchLayer"
        >
          网点
        </van-button>
        <van-button
          size="mini"
          :type="showPopulationLayer ? 'primary' : 'default'"
          plain
          @click="togglePopulationLayer"
        >
          人口
        </van-button>
      </div>

      <div class="locate-btn" @click="locateMe">
        <van-icon name="aim" size="22" color="var(--primary-color)" />
      </div>
    </div>

    <div class="stats-header">
      <div class="stats-tabs">
        <van-tab title="经营数据" v-model:active="activeTab" @click="activeTab = 'stats'" />
        <van-tab title="区域分布" v-model:active="activeTab" @click="activeTab = 'district'" />
        <van-tab title="网点列表" v-model:active="activeTab" @click="activeTab = 'branches'" />
      </div>
    </div>

    <div class="content-panel">
      <div v-show="activeTab === 'stats'" class="stats-content">
        <div class="stats-grid">
          <div class="stat-card">
            <div class="stat-icon deposit">
              <van-icon name="wallet" size="20" />
            </div>
            <div class="stat-info">
              <span class="stat-label">存款总额</span>
              <span class="stat-value">{{ bankStats.totalDeposit }}<span class="unit">亿</span></span>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon loan">
              <van-icon name="trending-up" size="20" />
            </div>
            <div class="stat-info">
              <span class="stat-label">贷款总额</span>
              <span class="stat-value">{{ bankStats.totalLoan }}<span class="unit">亿</span></span>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon wealth">
              <van-icon name="gem" size="20" />
            </div>
            <div class="stat-info">
              <span class="stat-label">理财保有</span>
              <span class="stat-value">{{ bankStats.wealthManagement }}<span class="unit">亿</span></span>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon ratio">
              <van-icon name="pie-chart" size="20" />
            </div>
            <div class="stat-info">
              <span class="stat-label">存贷比</span>
              <span class="stat-value">{{ bankStats.loanToDepositRatio }}<span class="unit">%</span></span>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon assets">
              <van-icon name="building" size="20" />
            </div>
            <div class="stat-info">
              <span class="stat-label">总资产</span>
              <span class="stat-value">{{ bankStats.totalAssets }}<span class="unit">亿</span></span>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon customers">
              <van-icon name="users" size="20" />
            </div>
            <div class="stat-info">
              <span class="stat-label">客户总数</span>
              <span class="stat-value">{{ formatCustomers(bankStats.customerCount) }}<span class="unit">户</span></span>
            </div>
          </div>
        </div>
      </div>

      <div v-show="activeTab === 'district'" class="district-content">
        <van-list
          v-model:loading="loading"
          :finished="finished"
          finished-text="已加载全部"
        >
          <van-cell
            v-for="district in districtStats"
            :key="district.name"
            clickable
            @click="focusDistrict(district.name)"
          >
            <template #title>
              <div class="district-title">
                <span>{{ district.name }}</span>
                <span class="district-pop">{{ formatNumber(district.population) }}人</span>
              </div>
            </template>
            <template #default>
              <div class="district-bar-wrap">
                <div class="district-bar">
                  <div class="bar-fill" :style="{ width: district.depositRatio + '%' }"></div>
                </div>
              </div>
            </template>
            <template #right-icon>
              <span class="district-amount">{{ district.depositAmount }}亿</span>
            </template>
          </van-cell>
        </van-list>
      </div>

      <div v-show="activeTab === 'branches'" class="branches-content">
        <van-search
          v-model="searchKeyword"
          placeholder="搜索网点名称"
          shape="round"
          @search="searchBranches"
          @clear="searchBranches"
        />
        <van-list
          v-model:loading="loading"
          :finished="finished"
          finished-text="已加载全部"
        >
          <van-cell
            v-for="branch in filteredBranches"
            :key="branch.id"
            clickable
            @click="selectBranch(branch)"
          >
            <template #icon>
              <div class="branch-icon" :class="branch.type">
                <van-icon name="building" size="18" />
              </div>
            </template>
            <template #title>
              <div class="branch-title">
                <span>{{ branch.name }}</span>
                <van-tag :type="getBranchTagType(branch.type)" size="mini" round>
                  {{ getBranchTypeLabel(branch.type) }}
                </van-tag>
              </div>
            </template>
            <template #default>
              <span class="branch-address">{{ branch.address }}</span>
            </template>
            <template #right-icon>
              <span class="branch-amount">{{ branch.depositAmount }}亿</span>
            </template>
          </van-cell>
        </van-list>
      </div>
    </div>

    <van-popup
      v-model:show="showBranchDetail"
      position="bottom"
      round
      :style="{ maxHeight: '70vh' }"
      class="branch-popup"
    >
      <div v-if="selectedBranch" class="popup-content">
        <div class="popup-header">
          <h3>{{ selectedBranch.name }}</h3>
          <van-tag :type="getBranchTagType(selectedBranch.type)" round>
            {{ getBranchTypeLabel(selectedBranch.type) }}
          </van-tag>
        </div>
        <van-cell-group :border="false">
          <van-cell title="地址" :value="selectedBranch.address" icon="location-o" />
          <van-cell
            title="电话"
            :value="selectedBranch.phone"
            icon="phone-o"
            is-link
            :url="'tel:' + selectedBranch.phone"
          />
          <van-cell title="存款规模" :value="selectedBranch.depositAmount + ' 亿元'" icon="wallet" />
          <van-cell title="贷款规模" :value="selectedBranch.loanAmount + ' 亿元'" icon="trending-up" />
          <van-cell title="员工人数" :value="selectedBranch.employeeCount + ' 人'" icon="users" />
        </van-cell-group>
        <div class="popup-actions">
          <van-button
            type="primary"
            icon="navigation"
            size="small"
            round
            @click="navigateToBranch(selectedBranch)"
          >
            导航前往
          </van-button>
          <van-button
            type="default"
            icon="map-marker"
            size="small"
            round
            @click="focusBranch(selectedBranch)"
          >
            地图定位
          </van-button>
        </div>
      </div>
    </van-popup>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import AMapLoader from '@amap/amap-jsapi-loader'
import { showToast } from 'vant'
import { getGeolocation, openNavigation } from '../../utils/device.js'
import {
  WENZHOU_CENTER, districtBoundaries, bankBranches,
  populationData, bankStats, districtStats
} from '../../utils/mockMarketingScene.js'

var mapContainer = ref(null)
var mapError = ref('')
var activeTab = ref('stats')
var searchKeyword = ref('')
var loading = ref(false)
var finished = ref(true)
var showBranchDetail = ref(false)
var selectedBranch = ref(null)

var showDistrictLayer = ref(true)
var showBranchLayer = ref(true)
var showPopulationLayer = ref(true)

var mapInstance = null
var AMapRef = null
var districtPolygons = []
var districtLabels = []
var branchMarkers = []
var populationMarkers = []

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
  if (!searchKeyword.value) return bankBranches
  var kw = searchKeyword.value.toLowerCase()
  return bankBranches.filter(b => b.name.toLowerCase().includes(kw))
})

function formatNumber(num) {
  if (num >= 10000) {
    return (num / 10000).toFixed(1) + '万'
  }
  return num.toLocaleString()
}

function formatCustomers(num) {
  if (num >= 10000) {
    return (num / 10000).toFixed(1) + '万'
  }
  return num.toLocaleString()
}

function getBranchTypeLabel(type) {
  var labels = { headquarter: '总行', branch: '支行', subbranch: '分理处' }
  return labels[type] || type
}

function getBranchTagType(type) {
  var types = { headquarter: 'danger', branch: 'primary', subbranch: 'success' }
  return types[type] || 'default'
}

function toggleDistrictLayer() {
  showDistrictLayer.value = !showDistrictLayer.value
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
  showBranchLayer.value = !showBranchLayer.value
  if (!mapInstance || !AMapRef) return
  branchMarkers.forEach(function(m) {
    m.setMap(showBranchLayer.value ? mapInstance : null)
  })
}

function togglePopulationLayer() {
  showPopulationLayer.value = !showPopulationLayer.value
  if (!mapInstance || !AMapRef) return
  populationMarkers.forEach(function(m) {
    m.setMap(showPopulationLayer.value ? mapInstance : null)
  })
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

function focusDistrict(name) {
  var district = districtBoundaries.find(d => d.name === name)
  if (district && mapInstance) {
    mapInstance.setZoomAndCenter(12, district.center)
  }
}

function selectBranch(branch) {
  selectedBranch.value = branch
  showBranchDetail.value = true
  if (mapInstance && branch.lng && branch.lat) {
    mapInstance.setZoomAndCenter(15, [branch.lng, branch.lat])
  }
}

function showDistrictInfo(district) {
  if (!AMapRef || !mapInstance) return
  var content = '<div style="padding:10px;min-width:160px;font-family:system-ui">' +
    '<div style="font-size:14px;font-weight:600;color:#303133;margin-bottom:6px">' + district.name + '</div>' +
    '<div style="font-size:12px;color:#666;line-height:1.8">' +
    '<div>常住人口：<span style="color:#409eff;font-weight:600">' + formatNumber(district.population) + '</span></div>' +
    '<div>存款规模：<span style="color:#67C23A;font-weight:600">' + district.depositAmount + ' 亿元</span></div>' +
    '<div>贷款规模：<span style="color:#E6A23C;font-weight:600">' + district.loanAmount + ' 亿元</span></div>' +
    '</div></div>'
  var infoWindow = new AMapRef.InfoWindow({
    content: content,
    offset: new AMapRef.Pixel(0, -10),
    closeWhenClickMap: true
  })
  infoWindow.open(mapInstance, district.center)
}

function focusBranch(branch) {
  showBranchDetail.value = false
  if (mapInstance && branch.lng && branch.lat) {
    mapInstance.setZoomAndCenter(16, [branch.lng, branch.lat])
  }
}

function navigateToBranch(branch) {
  if (branch.lat && branch.lng) {
    openNavigation(branch.lat, branch.lng, branch.name)
  }
}

function searchBranches() {
  finished.value = true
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
              strokeWeight: 2,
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
            mapInstance.add(polygon)
            districtPolygons.push(polygon)
          }
        }
      } else {
        console.warn('区域边界查询失败:', district.name, status)
        var circle = new AMapRef.Circle({
          center: district.center,
          radius: 8000,
          fillColor: colorScheme.fill,
          fillOpacity: 1,
          strokeColor: colorScheme.stroke,
          strokeWeight: 2,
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
          'padding:3px 8px;' +
          'border-radius:3px;' +
          'font-size:11px;' +
          'font-weight:600;' +
          'color:' + colorScheme.stroke + ';' +
          'border:1.5px solid ' + colorScheme.stroke + ';' +
          'white-space:nowrap;' +
          'box-shadow:0 1px 6px rgba(0,0,0,0.12);' +
          'letter-spacing:1px;' +
          '">' + district.name + '</div>',
        offset: new AMapRef.Pixel(-25, -10),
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

function renderBranchMarkers() {
  if (!mapInstance || !AMapRef) return
  bankBranches.forEach(function(branch) {
    var colors = {
      headquarter: '#E34D59',
      branch: '#4A7CF7',
      subbranch: '#67C23A'
    }
    var color = colors[branch.type]
    var content = '<div style="display:flex;flex-direction:column;align-items:center">' +
      '<div style="width:20px;height:26px;background:' + color + ';border-radius:50% 50% 50% 0;transform:rotate(-45deg);border:2px solid white;box-shadow:0 2px 8px rgba(0,0,0,0.3)"></div>' +
      '<div style="margin-top:2px;font-size:10px;color:#333;background:white;padding:1px 6px;border-radius:3px;white-space:nowrap;max-width:100px;overflow:hidden;text-overflow:ellipsis;">' + branch.name + '</div>' +
      '</div>'
    var marker = new AMapRef.Marker({
      position: [branch.lng, branch.lat],
      content: content,
      offset: new AMapRef.Pixel(0, -30)
    })
    marker.on('click', function() {
      selectBranch(branch)
    })
    mapInstance.add(marker)
    branchMarkers.push(marker)
  })
}

function renderPopulationMarkers() {
  if (!mapInstance || !AMapRef) return
  populationData.forEach(function(pop) {
    var level = pop.count < 50000 ? 1 : (pop.count < 100000 ? 2 : 3)
    var colors = { 1: '#90EE90', 2: '#4A7CF7', 3: '#E34D59' }
    var sizes = { 1: 20, 2: 28, 3: 36 }
    var size = sizes[level]
    var content = '<div style="position:relative;width:' + size + 'px;height:' + size + 'px;">' +
      '<div style="position:absolute;width:' + size + 'px;height:' + size + 'px;border-radius:50%;background:' + colors[level] + ';opacity:0.4;"></div>' +
      '<div style="position:absolute;top:50%;left:50%;transform:translate(-50%,-50%);width:' + (size * 0.5) + 'px;height:' + (size * 0.5) + 'px;border-radius:50%;background:' + colors[level] + ';border:2px solid white;"></div>' +
      '</div>'
    var marker = new AMapRef.Marker({
      position: [pop.lng, pop.lat],
      content: content,
      offset: new AMapRef.Pixel(-size / 2, -size / 2)
    })
    mapInstance.add(marker)
    populationMarkers.push(marker)
  })
}

function initMap() {
  if (!mapContainer.value) {
    mapError.value = '地图容器初始化失败'
    return
  }
  mapError.value = ''

  AMapLoader.load({
    key: 'b86f1f1d74c094cf74885dbeca118724',
    version: '2.0',
    plugins: ['AMap.Marker', 'AMap.Polygon', 'AMap.Scale', 'AMap.InfoWindow', 'AMap.DistrictSearch']
  }).then(function(AMap) {
    AMapRef = AMap
    mapInstance = new AMap.Map(mapContainer.value, {
      zoom: 11,
      center: WENZHOU_CENTER,
      resizeEnable: true
    })

    renderDistrictPolygons()
    renderBranchMarkers()
    renderPopulationMarkers()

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
  }).catch(function(error) {
    console.error('地图加载失败:', error)
    mapError.value = '地图加载失败，请检查网络连接'
  })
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
  if (mapInstance) {
    mapInstance.destroy()
    mapInstance = null
  }
})
</script>

<style scoped>
:deep(.amap-copyright), :deep(.amap-logo) {
  display: none !important;
}

.mobile-marketing-scene {
  position: relative;
  height: calc(100vh - 46px - 50px);
  display: flex;
  flex-direction: column;
  background: #f5f7fa;
}

.map-area {
  position: relative;
  flex: 1;
  min-height: 300px;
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
  color: #909399;
}

.map-fallback p {
  margin: 8px 0 0;
  font-size: 14px;
}

.map-fallback .hint {
  font-size: 12px;
  color: #c0c4cc;
}

.layer-toggle {
  position: absolute;
  top: 8px;
  left: 8px;
  z-index: 10;
  display: flex;
  gap: 4px;
}

.layer-toggle :deep(.van-button) {
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(4px);
}

.locate-btn {
  position: absolute;
  right: 16px;
  bottom: 16px;
  width: 44px;
  height: 44px;
  background: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  z-index: 10;
}

.stats-header {
  background: white;
  flex-shrink: 0;
}

.content-panel {
  background: white;
  flex: 1;
  overflow-y: auto;
  border-radius: 16px 16px 0 0;
  box-shadow: 0 -2px 12px rgba(0, 0, 0, 0.08);
}

.stats-content {
  padding: 12px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
}

.stat-card {
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border-radius: 10px;
  padding: 12px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
}

.stat-icon {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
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

.stat-info {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-label {
  font-size: 11px;
  color: #909399;
}

.stat-value {
  font-size: 16px;
  font-weight: 700;
  color: #303133;
}

.stat-value .unit {
  font-size: 11px;
  font-weight: 400;
  color: #909399;
  margin-left: 2px;
}

.district-content {
  padding: 0;
}

.district-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.district-title span:first-child {
  font-weight: 600;
  color: #303133;
}

.district-pop {
  font-size: 12px;
  color: #909399;
}

.district-bar-wrap {
  padding: 4px 0;
}

.district-bar {
  height: 6px;
  background: #eef0f5;
  border-radius: 3px;
  overflow: hidden;
}

.bar-fill {
  height: 100%;
  background: linear-gradient(90deg, #4A7CF7 0%, #6366F1 100%);
  border-radius: 3px;
}

.district-amount {
  font-size: 13px;
  font-weight: 600;
  color: #4A7CF7;
}

.branches-content {
  padding: 8px;
}

.branch-title {
  display: flex;
  align-items: center;
  gap: 6px;
}

.branch-title span:first-child {
  font-weight: 600;
  color: #303133;
}

.branch-address {
  font-size: 12px;
  color: #909399;
}

.branch-icon {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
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

.branch-amount {
  font-size: 12px;
  color: #67C23A;
  font-weight: 600;
}

.branch-popup :deep(.van-popup) {
  background: white;
}

.popup-content {
  padding: 0;
}

.popup-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 16px 12px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.popup-header h3 {
  margin: 0;
  font-size: 18px;
}

.popup-actions {
  display: flex;
  gap: 10px;
  padding: 16px;
  border-top: 1px solid #eee;
}

.popup-actions :deep(.van-button) {
  flex: 1;
}
</style>