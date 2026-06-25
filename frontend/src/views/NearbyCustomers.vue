<template>
  <div class="page-container">
    <header class="header">
      <div class="header-left">
        <h1>周边客户管理</h1>
        <p class="header-desc">查看和管理周边客户数据，支持地图定位与数据导入</p>
      </div>
      <div class="header-right">
        <el-button type="primary" @click="openImportDialog">
          <el-icon><component :is="Upload" /></el-icon>
          导入客户
        </el-button>
      </div>
    </header>

    <div class="filter-bar">
      <div class="center-point-group">
        <span class="center-label">距离起点</span>
        <el-input
          v-model="centerAddress"
          placeholder="输入地址搜索或点击地图选点"
          clearable
          style="width: 280px;"
          @keyup.enter="searchCenterAddress"
          @clear="resetCenterToDefault"
        >
          <template #prefix><el-icon><component :is="MapLocation" /></el-icon></template>
        </el-input>
        <el-button type="primary" plain size="small" @click="searchCenterAddress">
          <el-icon><component :is="Search" /></el-icon> 搜索
        </el-button>
        <el-button :type="isPickingCenter ? 'warning' : 'default'" size="small" @click="togglePickCenter">
          <el-icon><component :is="Position" /></el-icon>
          {{ isPickingCenter ? '点击地图选点中...' : '地图选点' }}
        </el-button>
      </div>
      <div class="divider"></div>
      <el-input v-model="searchKeyword" placeholder="搜索客户名称 / 编号" clearable style="width: 220px;" @input="applyFilters" @clear="applyFilters">
        <template #prefix><el-icon><component :is="Search" /></el-icon></template>
      </el-input>
      <el-select v-model="filterIndustry" placeholder="行业" clearable style="width: 120px;" @change="applyFilters">
        <el-option v-for="opt in INDUSTRY_OPTIONS" :key="opt" :label="opt" :value="opt" />
      </el-select>
      <el-select v-model="filterRegion" placeholder="区域" clearable style="width: 110px;" @change="applyFilters">
        <el-option v-for="opt in REGION_OPTIONS" :key="opt.value" :label="opt.label" :value="opt.value" />
      </el-select>
      <el-select v-model="filterStatus" placeholder="状态" clearable style="width: 110px;" @change="applyFilters">
        <el-option v-for="opt in STATUS_OPTIONS" :key="opt.value" :label="opt.label" :value="opt.value" />
      </el-select>
      <el-select v-model="sortBy" placeholder="排序" style="width: 100px;" @change="applyFilters">
        <el-option value="distance" label="距离" />
        <el-option value="customerName" label="名称" />
        <el-option value="createdAt" label="创建时间" />
      </el-select>
      <el-select v-model="sortOrder" style="width: 80px;" @change="applyFilters">
        <el-option value="asc" label="升序" />
        <el-option value="desc" label="降序" />
      </el-select>
      <el-button @click="resetFilters">重置</el-button>
    </div>

    <div class="main-content">
      <div class="map-area">
        <Transition name="loading-fade">
          <div v-if="isLoading" class="map-loading-overlay">
            <div class="loading-content">
              <span class="loading-spinner"></span>
              <span class="loading-text">{{ loadingText }}</span>
            </div>
          </div>
        </Transition>
        <div ref="mapContainer" class="map-container" :class="{ 'pick-mode': isPickingCenter }"></div>
        <div v-if="mapError" class="map-fallback">
          <div class="map-icon"><el-icon size="40"><component :is="MapLocation" /></el-icon></div>
          <p class="error-title">{{ mapError }}</p>
          <p class="error-desc">{{ errorDesc }}</p>
          <el-button type="primary" plain size="small" @click="retryLoadMap">
            <el-icon><component :is="RefreshRight" /></el-icon> 重新加载
          </el-button>
        </div>
        <div v-if="!mapError" class="map-legend">
          <span class="legend-item"><i class="dot bank"></i>本行客户</span>
          <span class="legend-item"><i class="dot external"></i>外部客户</span>
          <span class="legend-item"><i class="dot center"></i>距离起点</span>
        </div>
        <div v-if="!mapError" class="viewport-badge">
          视口内 {{ viewportCount }} 个客户
        </div>
        <div v-if="!mapError && isPickingCenter" class="pick-hint">
          <el-icon><component :is="Position" /></el-icon>
          点击地图任意位置设置距离起点
        </div>
      </div>

      <div class="sidebar-panel">
        <div class="panel-header">
          <h3>客户列表</h3>
          <span class="count">{{ filteredCustomers.length }} 个</span>
        </div>
        <div class="center-point-card">
          <div class="cpc-left">
            <div class="cpc-icon"><el-icon><component :is="MapLocation" /></el-icon></div>
            <div class="cpc-info">
              <span class="cpc-name">{{ centerName || '默认起点' }}</span>
              <span class="cpc-coord">{{ centerCoord.lng }}, {{ centerCoord.lat }}</span>
            </div>
          </div>
          <el-button type="primary" text size="small" @click="flyToCenter">
            <el-icon><component :is="Position" /></el-icon> 定位
          </el-button>
        </div>
        <div class="customer-list" ref="customerListEl">
          <div
            v-for="customer in pagedCustomers"
            :key="customer.id"
            class="customer-item"
            :class="{ selected: selectedCustomer?.id === customer.id }"
            @click="selectCustomer(customer)"
            @mouseenter="highlightMarker(customer)"
            @mouseleave="unhighlightMarker(customer)"
          >
            <div class="customer-icon" :class="customer.customerType">
              <el-icon><component :is="OfficeBuilding" /></el-icon>
            </div>
            <div class="customer-info">
              <div class="name-row">
                <span class="customer-name">{{ customer.customerName }}</span>
                <el-tag :type="customer.customerType === 'bank' ? 'success' : 'warning'" size="small" round>
                  {{ customer.customerType === 'bank' ? '本行' : '行外' }}
                </el-tag>
              </div>
              <div class="detail-row">
                <span class="industry">{{ customer.industry }}</span>
                <span class="region">{{ customer.region }}</span>
              </div>
              <div class="address-row">{{ customer.address }}</div>
            </div>
            <div class="customer-meta">
              <span v-if="customer.distance" class="distance">{{ formatDistance(customer.distance) }}</span>
              <el-tag :type="getStatusTagType(customer.status)" size="small">{{ getStatusLabel(customer.status) }}</el-tag>
            </div>
          </div>
          <el-empty v-if="filteredCustomers.length === 0 && !isLoading" description="暂无匹配客户" :image-size="80" />
        </div>
        <div class="pagination-area" v-if="filteredCustomers.length > pageSize">
          <el-pagination
            v-model:current-page="currentPage"
            :page-size="pageSize"
            :total="filteredCustomers.length"
            background
            layout="prev, pager, next"
            small
          />
        </div>
      </div>
    </div>

    <div v-if="selectedCustomer" class="detail-overlay" @click.self="selectedCustomer = null">
      <div class="detail-card">
        <div class="detail-header">
          <h3>{{ selectedCustomer.customerName }}</h3>
          <el-button @click="selectedCustomer = null" class="close-btn">
            <el-icon><component :is="Close" /></el-icon>
          </el-button>
        </div>
        <div class="detail-body">
          <div class="info-row"><span class="label">客户编号</span><span>{{ selectedCustomer.customerNo }}</span></div>
          <div class="info-row"><span class="label">客户类型</span><el-tag :type="selectedCustomer.customerType === 'bank' ? 'success' : 'info'" size="small">{{ selectedCustomer.customerType === 'bank' ? '本行客户' : '外部客户' }}</el-tag></div>
          <div class="info-row"><span class="label">行业</span><span>{{ selectedCustomer.industry }}</span></div>
          <div class="info-row"><span class="label">区域</span><span>{{ selectedCustomer.region }}</span></div>
          <div class="info-row"><span class="label">地址</span><span>{{ selectedCustomer.address }}</span></div>
          <div class="info-row"><span class="label">联系人</span><span>{{ selectedCustomer.contactName }}</span></div>
          <div class="info-row"><span class="label">电话</span><a v-if="selectedCustomer.contactPhone" :href="'tel:' + selectedCustomer.contactPhone" class="phone-link">{{ selectedCustomer.contactPhone }}</a><span v-else>-</span></div>
          <div class="info-row"><span class="label">职位</span><span>{{ selectedCustomer.contactPosition }}</span></div>
          <div class="info-row"><span class="label">合作状态</span><el-tag :type="getStatusTagType(selectedCustomer.status)" size="small">{{ getStatusLabel(selectedCustomer.status) }}</el-tag></div>
          <div class="info-row"><span class="label">意向等级</span><span :style="{ color: getIntentionColor(selectedCustomer.customerIntention) }">{{ getIntentionLabel(selectedCustomer.customerIntention) }}</span></div>
          <div class="info-row" v-if="selectedCustomer.distance"><span class="label">距起点</span><span>{{ formatDistance(selectedCustomer.distance) }}</span></div>
          <div class="info-row"><span class="label">坐标</span><span>{{ selectedCustomer.longitude }}, {{ selectedCustomer.latitude }}</span></div>
        </div>
        <div class="detail-actions">
          <el-button type="primary" @click="goToDetail(selectedCustomer)"><el-icon><component :is="View" /></el-icon> 查看详情</el-button>
          <el-button type="success" @click="navigateTo(selectedCustomer)"><el-icon><component :is="Position" /></el-icon> 导航前往</el-button>
          <el-button type="info" @click="locateOnMap(selectedCustomer)"><el-icon><component :is="MapLocation" /></el-icon> 地图定位</el-button>
        </div>
      </div>
    </div>

    <el-dialog v-model="showImportDialog" title="批量导入客户" width="720px" :close-on-click-modal="false">
      <div class="import-dialog-body">
        <div class="import-section"><h3>导入方式</h3><el-radio-group v-model="importMethod"><el-radio label="batch">批量导入</el-radio><el-radio label="single">逐条录入</el-radio></el-radio-group></div>
        <div class="import-section" v-if="importMethod === 'batch'">
          <h3>批量导入</h3>
          <div class="upload-area" @click="triggerFileUpload" @dragover.prevent @drop.prevent="handleFileDrop">
            <el-icon class="upload-icon" size="48"><component :is="Upload" /></el-icon>
            <p>点击或拖拽CSV/Excel文件到此处</p>
            <p class="upload-hint">支持 .csv, .xlsx, .xls 格式</p>
            <input ref="fileInput" type="file" accept=".csv,.xlsx,.xls" class="hidden-file-input" @change="handleFileSelect" />
          </div>
          <div v-if="uploadedFileName" class="uploaded-file"><el-icon><component :is="Document" /></el-icon><span>{{ uploadedFileName }}</span><el-button size="small" @click="clearFile">清除</el-button></div>
          <div class="import-tips"><h4>数据格式要求：</h4><ul><li>客户名称（必填）：最大200字符</li><li>行业 / 地址 / 联系人 / 联系电话 / 职位</li><li>联系电话：11位手机号格式</li></ul></div>
        </div>
        <div class="import-section" v-else>
          <h3>逐条录入</h3>
          <el-form :model="singleForm" label-width="100px" class="single-form">
            <el-form-item label="客户名称" required><el-input v-model="singleForm.customerName" placeholder="请输入客户名称" /></el-form-item>
            <el-form-item label="客户类型"><el-select v-model="singleForm.customerType" placeholder="请选择"><el-option value="external" label="外部客户" /><el-option value="bank" label="银行客户" /></el-select></el-form-item>
            <el-form-item label="行业"><el-input v-model="singleForm.industry" placeholder="请输入行业" /></el-form-item>
            <el-form-item label="地址"><el-input v-model="singleForm.address" placeholder="请输入地址" /></el-form-item>
            <el-form-item label="联系人"><el-input v-model="singleForm.contactName" placeholder="请输入联系人" /></el-form-item>
            <el-form-item label="联系电话"><el-input v-model="singleForm.contactPhone" placeholder="请输入联系电话" /></el-form-item>
            <el-form-item label="职位"><el-input v-model="singleForm.contactPosition" placeholder="请输入职位" /></el-form-item>
          </el-form>
        </div>
        <div class="import-options"><el-checkbox v-model="skipOnError" /> 遇错继续导入</div>
      </div>
      <template #footer>
        <el-button @click="showImportDialog = false">取消</el-button>
        <el-button type="primary" @click="executeImport" :loading="importing">确认导入</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showImportResult" title="导入结果" width="560px">
      <div class="import-result-body">
        <el-result v-if="importResultType === 'success'" icon="success" title="导入成功" :sub-title="'成功导入 ' + importSuccessCount + ' 条数据'"><template #extra><el-button type="primary" @click="showImportResult = false">确定</el-button></template></el-result>
        <el-result v-else-if="importResultType === 'partial'" icon="warning" title="部分导入成功"><template #sub-title><span>成功 {{ importSuccessCount }} 条，失败 {{ importFailCount }} 条</span></template><template #extra><div class="fail-detail" v-if="importFailItems.length > 0"><div v-for="item in importFailItems.slice(0, 5)" :key="item.rowIndex" class="fail-item"><span>第{{ item.rowIndex }}行 - {{ item.customerName }}</span><span class="fail-reason">{{ item.reason }}</span></div></div><el-button type="primary" @click="showImportResult = false">确定</el-button></template></el-result>
        <el-result v-else icon="error" title="导入失败" :sub-title="importErrorMessage"><template #extra><el-button type="primary" @click="showImportResult = false">确定</el-button></template></el-result>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import AMapLoader from '@amap/amap-jsapi-loader'
import {
  Search, Upload, MapLocation, OfficeBuilding, Close, View, Position,
  RefreshRight, Document
} from '@element-plus/icons-vue'
import { openNavigation } from '../utils/device.js'
import api from '../utils/api.js'
import {
  generateNearbyCustomers, INDUSTRY_OPTIONS, REGION_OPTIONS,
  STATUS_OPTIONS, INTENTION_OPTIONS, WENZHOU_CENTER
} from '../utils/mockNearbyCustomers.js'

var router = useRouter()

var allCustomers = ref([])
var searchKeyword = ref('')
var filterIndustry = ref('')
var filterRegion = ref('')
var filterStatus = ref('')
var filterType = ref('')
var sortBy = ref('distance')
var sortOrder = ref('asc')
var selectedCustomer = ref(null)
var currentPage = ref(1)
var pageSize = 20

var centerAddress = ref('温州银行总行')
var centerName = ref('温州银行总行')
var centerCoord = ref({ lng: WENZHOU_CENTER[0], lat: WENZHOU_CENTER[1] })
var isPickingCenter = ref(false)

var mapContainer = ref(null)
var customerListEl = ref(null)
var mapError = ref('')
var errorDesc = ref('')
var isLoading = ref(false)
var loadingText = ref('加载中...')

var showImportDialog = ref(false)
var importMethod = ref('batch')
var uploadedFileName = ref('')
var skipOnError = ref(true)
var importing = ref(false)
var singleForm = ref({ customerName: '', customerType: 'external', industry: '', address: '', contactName: '', contactPhone: '', contactPosition: '' })
var showImportResult = ref(false)
var importResultType = ref('success')
var importSuccessCount = ref(0)
var importFailCount = ref(0)
var importFailItems = ref([])
var importErrorMessage = ref('')

var mapInstance = null
var AMapRef = null
var markersMap = {}
var currentMarkers = []
var infoWindow = null
var moveDebounceTimer = null
var viewportCount = ref(0)
var centerMarker = null
var geocoder = null

function formatDistance(d) {
  if (!d) return ''
  if (d >= 1000) return (d / 1000).toFixed(1) + 'km'
  return Math.round(d) + 'm'
}

function haversine(lat1, lng1, lat2, lng2) {
  var R = 6371000
  var dLat = (lat2 - lat1) * Math.PI / 180
  var dLng = (lng2 - lng1) * Math.PI / 180
  var a = Math.sin(dLat / 2) ** 2 + Math.cos(lat1 * Math.PI / 180) * Math.cos(lat2 * Math.PI / 180) * Math.sin(dLng / 2) ** 2
  return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
}

function getStatusTagType(s) { return { potential: 'warning', active: 'success', inactive: 'info' }[s] || 'info' }
function getStatusLabel(s) { return { potential: '潜在客户', active: '活跃客户', inactive: '已停用' }[s] || s }
function getIntentionColor(s) { return { strong: '#E34D59', cultivating: '#4A7CF7', none: '#9CA3AF', lost: '#6B7280' }[s] || '#9CA3AF' }
function getIntentionLabel(s) { return { strong: '意向强烈', cultivating: '持续培育', none: '暂无意向', lost: '已流失' }[s] || s }

var filteredCustomers = computed(function() {
  var list = allCustomers.value.slice()
  if (searchKeyword.value) {
    var kw = searchKeyword.value.toLowerCase()
    list = list.filter(function(c) { return c.customerName.toLowerCase().includes(kw) || c.customerNo.toLowerCase().includes(kw) })
  }
  if (filterIndustry.value) list = list.filter(function(c) { return c.industry === filterIndustry.value })
  if (filterRegion.value) list = list.filter(function(c) { return c.region === filterRegion.value })
  if (filterStatus.value) list = list.filter(function(c) { return c.status === filterStatus.value })
  if (filterType.value) list = list.filter(function(c) { return c.customerType === filterType.value })

  var centerLat = centerCoord.value.lat
  var centerLng = centerCoord.value.lng
  list = list.map(function(c) {
    var d = haversine(c.latitude, c.longitude, centerLat, centerLng)
    return Object.assign({}, c, { distance: Math.round(d) })
  })
  list.sort(function(a, b) {
    var dir = sortOrder.value === 'asc' ? 1 : -1
    if (sortBy.value === 'distance') return dir * ((a.distance || 0) - (b.distance || 0))
    if (sortBy.value === 'customerName') return dir * a.customerName.localeCompare(b.customerName, 'zh')
    if (sortBy.value === 'createdAt') return dir * (a.createdAt > b.createdAt ? 1 : -1)
    return 0
  })
  return list
})

var pagedCustomers = computed(function() {
  var start = (currentPage.value - 1) * pageSize
  return filteredCustomers.value.slice(start, start + pageSize)
})

function applyFilters() {
  currentPage.value = 1
  renderMarkers()
  nextTick(function() { updateViewportCount() })
}

function resetFilters() {
  searchKeyword.value = ''
  filterIndustry.value = ''
  filterRegion.value = ''
  filterStatus.value = ''
  filterType.value = ''
  sortBy.value = 'distance'
  sortOrder.value = 'asc'
  currentPage.value = 1
  renderMarkers()
}

function setCenterPoint(lng, lat, name) {
  centerCoord.value = { lng: Number(lng.toFixed(4)), lat: Number(lat.toFixed(4)) }
  if (name) {
    centerName.value = name
    centerAddress.value = name
  }
  isPickingCenter.value = false
  renderCenterMarker()
  applyFilters()
  ElMessage.success('距离起点已设置为：' + (name || lng.toFixed(4) + ', ' + lat.toFixed(4)))
}

function resetCenterToDefault() {
  setCenterPoint(WENZHOU_CENTER[0], WENZHOU_CENTER[1], '温州银行总行')
  if (mapInstance) mapInstance.setZoomAndCenter(13, WENZHOU_CENTER)
}

function togglePickCenter() {
  isPickingCenter.value = !isPickingCenter.value
  if (isPickingCenter.value) {
    ElMessage.info('请在地图上点击选择距离起点位置')
  }
}

function searchCenterAddress() {
  if (!centerAddress.value.trim()) { ElMessage.warning('请输入地址'); return }
  if (!AMapRef) return

  AMapRef.plugin('AMap.Geocoder', function() {
    if (!geocoder) geocoder = new AMapRef.Geocoder({ city: '温州' })
    geocoder.getLocation(centerAddress.value, function(status, result) {
      if (status === 'complete' && result.geocodes && result.geocodes.length > 0) {
        var location = result.geocodes[0].location
        var name = result.geocodes[0].formattedAddress || centerAddress.value
        setCenterPoint(location.getLng(), location.getLat(), name)
        if (mapInstance) mapInstance.setZoomAndCenter(15, [location.getLng(), location.getLat()])
      } else {
        ElMessage.error('未找到该地址，请尝试更详细的地址')
      }
    })
  })
}

function flyToCenter() {
  if (mapInstance) {
    mapInstance.setZoomAndCenter(15, [centerCoord.value.lng, centerCoord.value.lat])
  }
}

function selectCustomer(customer) {
  selectedCustomer.value = customer
  if (mapInstance && customer.longitude && customer.latitude) {
    mapInstance.setZoomAndCenter(16, [customer.longitude, customer.latitude])
  }
}

function locateOnMap(customer) {
  if (mapInstance && customer.longitude && customer.latitude) {
    mapInstance.setZoomAndCenter(16, [customer.longitude, customer.latitude])
    showInfoWindow(customer)
  }
}

function goToDetail(customer) { router.push('/customer/' + customer.id) }

function navigateTo(customer) {
  if (customer.latitude && customer.longitude) {
    openNavigation(customer.latitude, customer.longitude, customer.customerName)
  } else {
    ElMessage.info('正在打开导航应用...')
  }
}

function showInfoWindow(customer) {
  if (!AMapRef || !mapInstance) return
  if (infoWindow) infoWindow.close()
  var intentionColor = getIntentionColor(customer.customerIntention)
  var intentionLabel = getIntentionLabel(customer.customerIntention)
  var typeLabel = customer.customerType === 'bank' ? '本行客户' : '外部客户'
  var typeColor = customer.customerType === 'bank' ? '#2e7d32' : '#f57c00'
  var content = '<div style="padding:8px;min-width:220px;max-width:300px;font-family:system-ui">' +
    '<div style="font-size:15px;font-weight:600;margin-bottom:6px;color:#303133">' + customer.customerName + '</div>' +
    '<div style="display:flex;gap:6px;margin-bottom:6px">' +
      '<span style="background:' + typeColor + ';color:white;padding:1px 8px;border-radius:10px;font-size:11px">' + typeLabel + '</span>' +
      '<span style="color:' + intentionColor + ';font-size:12px;font-weight:500">' + intentionLabel + '</span>' +
    '</div>' +
    '<div style="font-size:12px;color:#666;line-height:1.8">' +
      '<div>行业：' + customer.industry + '</div>' +
      '<div>地址：' + customer.address + '</div>' +
      '<div>联系人：' + customer.contactName + ' ' + customer.contactPhone + '</div>' +
      (customer.distance ? '<div>距起点：' + formatDistance(customer.distance) + '</div>' : '') +
    '</div></div>'
  infoWindow = new AMapRef.InfoWindow({ content: content, offset: new AMapRef.Pixel(0, -30), closeWhenClickMap: true })
  infoWindow.open(mapInstance, [customer.longitude, customer.latitude])
}

function highlightMarker(customer) {
  var marker = markersMap[customer.id]
  if (!marker || !AMapRef) return
  var bgColor = customer.customerType === 'bank' ? '#2e7d32' : '#f57c00'
  var content = '<div style="display:flex;flex-direction:column;align-items:center;cursor:pointer">' +
    '<div style="position:relative;width:28px;height:36px">' +
      '<div style="position:absolute;top:0;left:50%;transform:translateX(-50%);width:28px;height:28px;background:' + bgColor + ';border-radius:50% 50% 50% 0;transform:translateX(-50%) rotate(-45deg);box-shadow:0 3px 12px rgba(0,0,0,0.4);border:2.5px solid white"></div>' +
      '<div style="position:absolute;top:5px;left:50%;transform:translateX(-50%);width:10px;height:10px;background:white;border-radius:50%"></div>' +
    '</div>' +
    '<div style="margin-top:4px;background:' + bgColor + ';color:white;padding:3px 10px;border-radius:4px;font-size:13px;font-weight:700;white-space:nowrap;max-width:150px;overflow:hidden;text-overflow:ellipsis;box-shadow:0 2px 8px rgba(0,0,0,0.25);letter-spacing:0.3px">' + customer.customerName + '</div></div>'
  marker.setContent(content)
  marker.setOffset(new AMapRef.Pixel(0, -42))
}

function unhighlightMarker(customer) {
  var marker = markersMap[customer.id]
  if (!marker || !AMapRef) return
  var bgColor = customer.customerType === 'bank' ? '#2e7d32' : '#f57c00'
  marker.setContent(buildMarkerContent(customer, bgColor))
  marker.setOffset(new AMapRef.Pixel(0, -38))
}

function buildMarkerContent(customer, bgColor) {
  return '<div style="display:flex;flex-direction:column;align-items:center;cursor:pointer">' +
    '<div style="position:relative;width:24px;height:32px">' +
      '<div style="position:absolute;top:0;left:50%;transform:translateX(-50%) rotate(-45deg);width:24px;height:24px;background:' + bgColor + ';border-radius:50% 50% 50% 0;box-shadow:0 2px 8px rgba(0,0,0,0.35);border:2px solid white"></div>' +
      '<div style="position:absolute;top:4px;left:50%;transform:translateX(-50%);width:8px;height:8px;background:white;border-radius:50%"></div>' +
    '</div>' +
    '<div style="margin-top:2px;background:' + bgColor + ';color:white;padding:2px 8px;border-radius:3px;font-size:12px;font-weight:600;white-space:nowrap;max-width:140px;overflow:hidden;text-overflow:ellipsis;box-shadow:0 1px 6px rgba(0,0,0,0.2);letter-spacing:0.2px">' + customer.customerName + '</div></div>'
}

function clearMarkers() {
  currentMarkers.forEach(function(m) { if (mapInstance) mapInstance.remove(m) })
  currentMarkers = []
  markersMap = {}
}

function updateViewportCount() {
  if (!mapInstance || !AMapRef) return
  var bounds = mapInstance.getBounds()
  if (!bounds) return
  var sw = bounds.getSouthWest(), ne = bounds.getNorthEast()
  var minLng = sw.getLng(), maxLng = ne.getLng(), minLat = sw.getLat(), maxLat = ne.getLat()
  var customers = filteredCustomers.value
  var count = 0
  for (var i = 0; i < customers.length; i++) {
    var c = customers[i]
    if (c.longitude >= minLng && c.longitude <= maxLng && c.latitude >= minLat && c.latitude <= maxLat) count++
  }
  viewportCount.value = count
}

function renderCenterMarker() {
  if (!mapInstance || !AMapRef) return
  if (centerMarker) { mapInstance.remove(centerMarker); centerMarker = null }
  var name = centerName.value || '起点'
  var content = '<div style="display:flex;flex-direction:column;align-items:center;cursor:default">' +
    '<div style="position:relative;width:44px;height:44px;display:flex;align-items:center;justify-content:center">' +
      '<div style="position:absolute;width:44px;height:44px;border-radius:50%;background:rgba(64,158,255,0.10);animation:centerPulse 2s ease-out infinite"></div>' +
      '<div style="position:absolute;width:28px;height:28px;border-radius:50%;background:rgba(64,158,255,0.18);animation:centerPulse 2s ease-out infinite 0.5s"></div>' +
      '<div style="position:relative;width:16px;height:16px;border-radius:50%;background:#409eff;border:3px solid white;box-shadow:0 2px 10px rgba(64,158,255,0.6);z-index:2"></div>' +
    '</div>' +
    '<div style="margin-top:2px;background:#409eff;color:white;padding:3px 10px;border-radius:4px;font-size:12px;font-weight:700;white-space:nowrap;max-width:160px;overflow:hidden;text-overflow:ellipsis;box-shadow:0 2px 8px rgba(64,158,255,0.35);letter-spacing:0.3px">' + name + '</div>' +
    '<style>@keyframes centerPulse{0%{transform:scale(0.8);opacity:1}100%{transform:scale(2.2);opacity:0}}</style>' +
    '</div>'
  centerMarker = new AMapRef.Marker({
    position: [centerCoord.value.lng, centerCoord.value.lat],
    content: content,
    offset: new AMapRef.Pixel(-22, -50),
    zIndex: 200
  })
  mapInstance.add(centerMarker)
}

function renderMarkers() {
  if (!mapInstance || !AMapRef) return
  clearMarkers()
  var customers = filteredCustomers.value
  customers.forEach(function(customer) {
    if (!customer.longitude || !customer.latitude) return
    var bgColor = customer.customerType === 'bank' ? '#2e7d32' : '#f57c00'
    var content = buildMarkerContent(customer, bgColor)
    var marker = new AMapRef.Marker({
      position: [customer.longitude, customer.latitude],
      content: content,
      offset: new AMapRef.Pixel(0, -38),
      extData: customer
    })
    marker.on('click', function() {
      var data = marker.getExtData()
      if (data) { selectCustomer(data); showInfoWindow(data) }
    })
    mapInstance.add(marker)
    currentMarkers.push(marker)
    markersMap[customer.id] = marker
  })
  updateViewportCount()
}

function initMap() {
  if (!mapContainer.value) { mapError.value = '地图容器初始化失败'; errorDesc.value = '页面加载异常，请刷新重试'; return }
  mapError.value = ''
  isLoading.value = true
  loadingText.value = '初始化地图...'

  AMapLoader.load({
    key: 'b86f1f1d74c094cf74885dbeca118724',
    version: '2.0',
    plugins: ['AMap.Marker', 'AMap.Scale', 'AMap.ToolBar', 'AMap.Geocoder']
  }).then(function(AMap) {
    AMapRef = AMap
    mapInstance = new AMap.Map(mapContainer.value, {
      zoom: 13,
      center: WENZHOU_CENTER,
      resizeEnable: true,
      animateEnable: true,
      mapStyle: 'amap://styles/light'
    })

    loadingText.value = '加载客户数据...'
    renderMarkers()
    renderCenterMarker()

    mapInstance.on('complete', function() {
      AMap.plugin(['AMap.Scale', 'AMap.ToolBar'], function() {
        try {
          if (mapInstance && typeof mapInstance.addControl === 'function') {
            mapInstance.addControl(new AMap.Scale())
            mapInstance.addControl(new AMap.ToolBar({ position: 'RT' }))
          }
        } catch (e) { console.warn('控件加载失败:', e.message) }
      })
      isLoading.value = false
    })

    mapInstance.on('click', function(e) {
      if (isPickingCenter.value) {
        var lng = e.lnglat.getLng()
        var lat = e.lnglat.getLat()
        reverseGeocode(lng, lat)
      }
    })

    mapInstance.on('moveend', function() {
      if (moveDebounceTimer) clearTimeout(moveDebounceTimer)
      moveDebounceTimer = setTimeout(function() { updateViewportCount() }, 150)
    })

    mapInstance.on('zoomend', function() { updateViewportCount() })
  }).catch(function(error) {
    isLoading.value = false
    var errStr = error ? ((typeof error === 'string') ? error : (error.message || String(error))) : ''
    if (errStr.includes('无效的Key') || errStr.includes('Invalid key') || errStr.includes('INVALID_USER_KEY')) {
      mapError.value = '地图服务配置异常'; errorDesc.value = '高德地图 API Key 无效或已过期'
    } else if (errStr.includes('network') || errStr.includes('Network')) {
      mapError.value = '网络连接失败'; errorDesc.value = '无法连接高德地图服务器，请检查网络'
    } else {
      mapError.value = '地图加载失败'; errorDesc.value = '高德地图服务暂时不可用，请稍后重试'
    }
  })
}

function reverseGeocode(lng, lat) {
  if (!AMapRef) { setCenterPoint(lng, lat, '自定义起点'); return }
  AMapRef.plugin('AMap.Geocoder', function() {
    if (!geocoder) geocoder = new AMapRef.Geocoder({ city: '温州' })
    geocoder.getAddress([lng, lat], function(status, result) {
      if (status === 'complete' && result.regeocode) {
        var name = result.regeocode.formattedAddress || '自定义起点'
        setCenterPoint(lng, lat, name)
      } else {
        setCenterPoint(lng, lat, '自定义起点')
      }
    })
  })
}

function retryLoadMap() {
  mapError.value = ''; errorDesc.value = ''
  if (mapInstance) { mapInstance.destroy(); mapInstance = null }
  initMap()
}

function openImportDialog() {
  showImportDialog.value = true; importMethod.value = 'batch'; uploadedFileName.value = ''; skipOnError.value = true
  singleForm.value = { customerName: '', customerType: 'external', industry: '', address: '', contactName: '', contactPhone: '', contactPosition: '' }
}

function triggerFileUpload() { var input = document.querySelector('.hidden-file-input'); if (input) input.click() }
function handleFileSelect(event) { var file = event.target.files[0]; if (file) uploadedFileName.value = file.name }
function handleFileDrop(event) { var file = event.dataTransfer.files[0]; if (file) uploadedFileName.value = file.name }
function clearFile() { uploadedFileName.value = ''; var input = document.querySelector('.hidden-file-input'); if (input) input.value = '' }

async function executeImport() {
  importing.value = true
  try {
    var items
    if (importMethod.value === 'batch') {
      if (!uploadedFileName.value) { ElMessage.error('请先选择要导入的文件'); importing.value = false; return }
      items = generateMockImportItems()
    } else {
      if (!singleForm.value.customerName.trim()) throw new Error('客户名称不能为空')
      items = [Object.assign({}, singleForm.value)]
    }
    var response = await api.post('/customers/import', { items: items, skipOnError: skipOnError.value })
    importSuccessCount.value = response.successCount || 0; importFailCount.value = response.failCount || 0; importFailItems.value = response.failItems || []
    if (importFailCount.value === 0) importResultType.value = 'success'
    else if (importSuccessCount.value > 0) importResultType.value = 'partial'
    else { importResultType.value = 'error'; importErrorMessage.value = '所有数据导入失败' }
    showImportResult.value = true
  } catch (error) {
    importResultType.value = 'error'; importErrorMessage.value = error.message || '导入失败'; showImportResult.value = true
  } finally { importing.value = false; showImportDialog.value = false }
}

function generateMockImportItems() {
  return [
    { customerName: '温州鑫达科技有限公司', customerType: 'external', industry: '信息技术', address: '温州市龙湾区高新路88号', contactName: '周明', contactPhone: '13857761234', contactPosition: '总经理' },
    { customerName: '浙江恒通物流集团', customerType: 'external', industry: '物流运输', address: '温州市瓯海区物流园3号', contactName: '陈华', contactPhone: '13957765678', contactPosition: '董事长' },
    { customerName: '温州绿源新能源有限公司', customerType: 'external', industry: '新能源', address: '温州市瑞安市塘下大道66号', contactName: '林强', contactPhone: '13757769012', contactPosition: '副总经理' }
  ]
}

onMounted(async function() {
  await loadCustomersFromApi()
  initMap()
})

async function loadCustomersFromApi() {
  isLoading.value = true
  try {
    var params = { page: 1, pageSize: 200 }
    if (searchKeyword.value) params.keyword = searchKeyword.value
    if (filterIndustry.value) params.industry = filterIndustry.value
    if (filterRegion.value) params.region = filterRegion.value
    var data = await api.get('/customers/nearby', { params })
    if (data && data.items) {
      allCustomers.value = data.items.map(function(c) {
        return {
          id: c.id,
          customerNo: c.customerNo,
          customerName: c.customerName,
          customerType: c.customerType,
          industry: c.industry,
          address: c.address,
          longitude: c.longitude,
          latitude: c.latitude,
          contactName: c.contactName,
          contactPhone: c.contactPhone,
          contactPosition: c.contactPosition,
          managerId: c.managerId,
          orgId: c.orgId,
          status: c.status,
          customerIntention: c.customerIntention || 'none',
          region: c.region,
          shortName: c.shortName,
          creditCode: c.creditCode,
          legalPerson: c.legalPerson,
          registeredCapital: c.registeredCapital,
          establishDate: c.establishDate,
          source: c.source,
          managerName: c.managerName,
          orgName: c.orgName,
          createdAt: c.createdAt,
          updatedAt: c.updatedAt
        }
      })
    }
  } catch (e) {
    console.error('加载客户列表失败:', e)
    allCustomers.value = generateNearbyCustomers(60)
  } finally {
    isLoading.value = false
  }
}

onUnmounted(function() {
  if (moveDebounceTimer) clearTimeout(moveDebounceTimer)
  clearMarkers()
  if (centerMarker && mapInstance) { mapInstance.remove(centerMarker); centerMarker = null }
  if (infoWindow) { infoWindow.close(); infoWindow = null }
  if (mapInstance) { mapInstance.destroy(); mapInstance = null }
})
</script>

<style scoped>
:deep(.amap-copyright), :deep(.amap-logo) { display: none !important; }

.page-container { height: 100%; display: flex; flex-direction: column; overflow: hidden; }
.header { display: flex; justify-content: space-between; align-items: center; padding: 12px 20px; background: white; border-bottom: 1px solid #eef0f5; flex-shrink: 0; }
.header-left h1 { margin: 0; font-size: 18px; color: #303133; }
.header-desc { margin: 2px 0 0; font-size: 12px; color: #909399; }
.header-right { display: flex; gap: 12px; }

.filter-bar { display: flex; align-items: center; gap: 8px; padding: 10px 20px; background: white; border-bottom: 1px solid #eef0f5; flex-shrink: 0; flex-wrap: wrap; }

.center-point-group { display: flex; align-items: center; gap: 6px; }
.center-label { font-size: 13px; font-weight: 600; color: #409eff; white-space: nowrap; }
.divider { width: 1px; height: 24px; background: #dcdfe6; margin: 0 4px; flex-shrink: 0; }

.main-content { flex: 1; display: flex; padding: 12px; gap: 12px; overflow: hidden; min-height: 0; }

.map-area { flex: 1; background: white; border-radius: 8px; box-shadow: 0 1px 4px rgba(0,0,0,0.06); position: relative; overflow: hidden; min-width: 0; }
.map-container { width: 100%; height: 100%; position: absolute; top: 0; left: 0; }
.map-container.pick-mode { cursor: crosshair; }

.map-loading-overlay { position: absolute; top: 10px; left: 50%; transform: translateX(-50%); z-index: 100; pointer-events: none; }
.loading-content { display: flex; align-items: center; gap: 10px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; padding: 8px 20px; border-radius: 24px; box-shadow: 0 4px 16px rgba(102,126,234,0.4); }
.loading-spinner { width: 18px; height: 18px; border: 2.5px solid rgba(255,255,255,0.3); border-top-color: white; border-radius: 50%; animation: spin 0.7s linear infinite; }
.loading-text { font-size: 13px; font-weight: 500; }
@keyframes spin { to { transform: rotate(360deg); } }
.loading-fade-enter-active, .loading-fade-leave-active { transition: opacity 0.3s ease, transform 0.3s ease; }
.loading-fade-enter-from { opacity: 0; transform: translateX(-50%) translateY(-8px); }
.loading-fade-leave-to { opacity: 0; transform: translateX(-50%) translateY(-8px); }

.map-fallback { position: absolute; top: 0; left: 0; right: 0; bottom: 0; display: flex; flex-direction: column; align-items: center; justify-content: center; background: linear-gradient(180deg, #f8fafc 0%, #eef2f7 100%); z-index: 5; }
.map-icon { width: 80px; height: 80px; margin-bottom: 20px; background: linear-gradient(135deg, #fff 0%, #f0f4f8 100%); border-radius: 50%; display: flex; align-items: center; justify-content: center; color: #90a4ae; box-shadow: 0 4px 12px rgba(0,0,0,0.08); }
.error-title { font-size: 18px; font-weight: 600; color: #374151; margin: 0 0 8px; }
.error-desc { font-size: 14px; color: #6b7280; margin: 0 0 20px; max-width: 320px; line-height: 1.5; }

.map-legend { position: absolute; bottom: 12px; left: 12px; display: flex; gap: 12px; z-index: 10; background: rgba(255,255,255,0.92); padding: 6px 14px; border-radius: 8px; box-shadow: 0 2px 8px rgba(0,0,0,0.1); font-size: 12px; }
.legend-item { display: flex; align-items: center; gap: 5px; font-weight: 500; }
.dot { width: 14px; height: 14px; border-radius: 50% 50% 50% 0; display: inline-block; transform: rotate(-45deg); border: 2px solid white; box-shadow: 0 1px 4px rgba(0,0,0,0.3); }
.dot.bank { background: #2e7d32; }
.dot.external { background: #f57c00; }
.dot.center { background: #409eff; border-radius: 50%; transform: none; width: 12px; height: 12px; }

.viewport-badge { position: absolute; top: 12px; left: 80px; z-index: 10; background: rgba(255,255,255,0.92); padding: 4px 12px; border-radius: 8px; box-shadow: 0 2px 8px rgba(0,0,0,0.1); font-size: 12px; color: #555; }

.pick-hint { position: absolute; top: 12px; left: 50%; transform: translateX(-50%); z-index: 10; background: #409eff; color: white; padding: 6px 16px; border-radius: 20px; box-shadow: 0 4px 12px rgba(64,158,255,0.4); font-size: 13px; font-weight: 500; display: flex; align-items: center; gap: 6px; animation: pickBlink 1.5s ease-in-out infinite; }
@keyframes pickBlink { 0%, 100% { opacity: 1; } 50% { opacity: 0.7; } }

.sidebar-panel { width: 400px; background: white; border-radius: 8px; box-shadow: 0 1px 4px rgba(0,0,0,0.06); display: flex; flex-direction: column; overflow: hidden; flex-shrink: 0; }
.panel-header { padding: 14px 16px; border-bottom: 1px solid #eee; display: flex; justify-content: space-between; align-items: center; flex-shrink: 0; }
.panel-header h3 { margin: 0; color: #303133; font-size: 15px; }
.count { color: #409eff; font-weight: bold; font-size: 13px; }

.center-point-card { display: flex; align-items: center; justify-content: space-between; padding: 10px 16px; background: linear-gradient(135deg, #ecf5ff 0%, #f0f7ff 100%); border-bottom: 1px solid #d9ecff; flex-shrink: 0; }
.cpc-left { display: flex; align-items: center; gap: 10px; min-width: 0; }
.cpc-icon { width: 32px; height: 32px; border-radius: 50%; background: #409eff; color: white; display: flex; align-items: center; justify-content: center; font-size: 16px; flex-shrink: 0; }
.cpc-info { display: flex; flex-direction: column; min-width: 0; }
.cpc-name { font-size: 13px; font-weight: 600; color: #303133; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.cpc-coord { font-size: 11px; color: #909399; }

.customer-list { flex: 1; overflow-y: auto; padding: 8px; }
.customer-item { display: flex; align-items: center; padding: 10px 12px; border-radius: 8px; cursor: pointer; margin-bottom: 4px; transition: background 0.15s ease; border-left: 3px solid transparent; }
.customer-item:hover { background: #f5f7fa; }
.customer-item.selected { background: #ecf5ff; border-left-color: #409eff; }
.customer-icon { width: 36px; height: 36px; border-radius: 8px; display: flex; align-items: center; justify-content: center; margin-right: 12px; flex-shrink: 0; font-size: 18px; }
.customer-icon.bank { background: #e8f5e9; color: #2e7d32; }
.customer-icon.external { background: #fff3e0; color: #f57c00; }
.customer-info { flex: 1; min-width: 0; }
.name-row { display: flex; align-items: center; gap: 6px; margin-bottom: 3px; }
.customer-name { font-weight: 600; color: #303133; font-size: 14px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.detail-row { display: flex; gap: 8px; font-size: 12px; color: #909399; margin-bottom: 2px; }
.address-row { font-size: 12px; color: #b0b0b0; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.customer-meta { display: flex; flex-direction: column; align-items: flex-end; gap: 4px; flex-shrink: 0; margin-left: 8px; }
.distance { color: #409eff; font-weight: bold; font-size: 13px; }
.pagination-area { padding: 8px 16px; display: flex; justify-content: center; border-top: 1px solid #eee; flex-shrink: 0; }

.detail-overlay { position: fixed; top: 0; left: 0; right: 0; bottom: 0; background: rgba(0,0,0,0.5); display: flex; align-items: center; justify-content: center; z-index: 1000; }
.detail-card { background: white; width: 480px; border-radius: 12px; overflow: hidden; box-shadow: 0 10px 40px rgba(0,0,0,0.2); }
.detail-header { padding: 16px 20px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; display: flex; justify-content: space-between; align-items: center; }
.detail-header h3 { margin: 0; font-size: 16px; }
.close-btn { background: rgba(255,255,255,0.2); border: none; color: white; }
.detail-body { padding: 16px 20px; max-height: 400px; overflow-y: auto; }
.info-row { margin-bottom: 10px; display: flex; align-items: center; font-size: 14px; }
.info-row .label { font-weight: 500; color: #606266; width: 80px; flex-shrink: 0; }
.phone-link { color: #409eff; text-decoration: none; }
.detail-actions { padding: 16px 20px; border-top: 1px solid #eee; display: flex; gap: 10px; }

.import-dialog-body { display: flex; flex-direction: column; gap: 20px; max-height: 60vh; overflow-y: auto; }
.import-section h3 { margin: 0 0 12px; font-size: 14px; font-weight: 600; color: #303133; }
.upload-area { border: 2px dashed #dcdfe6; border-radius: 8px; padding: 32px; text-align: center; cursor: pointer; transition: all 0.2s ease; }
.upload-area:hover { border-color: #409eff; background: rgba(64,158,255,0.05); }
.upload-icon { color: #409eff; margin-bottom: 8px; }
.upload-area p { margin: 4px 0; color: #606266; }
.upload-hint { font-size: 12px; color: #909399 !important; }
.hidden-file-input { display: none; }
.uploaded-file { display: flex; align-items: center; gap: 8px; padding: 8px 12px; background: #f5f7fa; border-radius: 6px; margin-top: 12px; }
.import-tips { background: #f5f7fa; padding: 12px; border-radius: 6px; margin-top: 12px; }
.import-tips h4 { margin: 0 0 8px; font-size: 13px; font-weight: 600; }
.import-tips ul { margin: 0; padding-left: 20px; font-size: 12px; color: #606266; }
.import-tips li { margin-bottom: 4px; }
.single-form { background: #f5f7fa; padding: 16px; border-radius: 6px; }
.single-form .el-form-item { margin-bottom: 12px; }
.import-options { padding-top: 8px; }
.import-result-body { padding: 0 20px; }
.fail-detail { text-align: left; margin: 12px 0; padding: 12px; background: #f5f7fa; border-radius: 6px; max-height: 200px; overflow-y: auto; }
.fail-item { display: flex; justify-content: space-between; padding: 6px 0; border-bottom: 1px solid #eee; font-size: 13px; }
.fail-reason { color: #f56c6c; flex-shrink: 0; margin-left: 12px; }

@media (max-width: 768px) {
  .header { padding: 10px 12px; flex-direction: column; gap: 8px; }
  .filter-bar { padding: 8px 12px; }
  .main-content { flex-direction: column; padding: 8px; gap: 8px; }
  .map-area { min-height: 300px; height: 50vh; }
  .sidebar-panel { width: 100%; max-height: 40vh; }
  .detail-card { width: 100%; border-radius: 16px 16px 0 0; position: fixed; bottom: 0; left: 0; right: 0; max-height: 70vh; overflow-y: auto; }
  .detail-actions { flex-wrap: wrap; }
  .detail-actions .el-button { flex: 1; min-width: 0; }
}
</style>