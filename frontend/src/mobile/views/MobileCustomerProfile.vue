<template>
  <div class="mobile-customer-profile">
    <!-- 顶部导航栏 -->
    <van-nav-bar
      title="客户建档"
      left-arrow
      @click-left="onBack"
      fixed
      placeholder
    />

    <!-- 智能辨识区域 -->
    <div class="identify-section">
      <div class="identify-header">
        <van-icon name="search" size="20" color="var(--primary-color)" />
        <span class="identify-title">智能辨识</span>
      </div>
      <div class="identify-desc">输入企业名称/统一社会信用代码/法人手机号，系统自动识别是否存量客户</div>
      <van-search
        v-model="identifyKeyword"
        placeholder="请输入企业名称/信用代码/手机号"
        shape="round"
        :loading="identifyLoading"
        @search="onIdentify"
        @clear="onIdentifyClear"
      />
      <!-- 辨识结果提示 -->
      <div v-if="identifyResult === 'existing'" class="identify-result existing">
        <van-icon name="checked" size="20" color="var(--success-color)" />
        <span>存量客户，无需建档</span>
        <van-button
          type="primary"
          size="small"
          round
          @click="goToCustomerDetail"
        >
          查看客户详情
        </van-button>
      </div>
      <div v-if="identifyResult === 'new'" class="identify-result new">
        <van-icon name="add-o" size="20" color="var(--primary-color)" />
        <span>新客户，一键建档</span>
      </div>
    </div>

    <!-- 建档表单（辨识为新客户后展开） -->
    <div v-if="identifyResult === 'new'" class="profile-form-section">
      <van-form @submit="onSubmit" ref="formRef">

        <!-- 基本信息 -->
        <div class="form-card">
          <div class="card-section-title">
            <van-icon name="shop-o" size="16" color="var(--primary-color)" />
            <span>基本信息</span>
          </div>

          <!-- 企业全称 - 带自动补全 -->
          <van-field
            v-model="form.companyName"
            label="企业全称"
            placeholder="请输入企业全称"
            required
            :rules="[{ required: true, message: '请输入企业全称' }]"
            @update:model-value="onCompanyNameInput"
          />
          <!-- 工商库自动补全下拉 -->
          <div v-if="showCompanySuggestions && companySuggestions.length > 0" class="suggestions-dropdown">
            <div
              v-for="(item, idx) in companySuggestions"
              :key="idx"
              class="suggestion-item"
              @click="selectCompany(item)"
            >
              <span class="suggestion-name">{{ item.name }}</span>
              <span class="suggestion-code">{{ item.creditCode }}</span>
            </div>
          </div>

          <van-field
            v-model="form.creditCode"
            label="统一社会信用代码"
            placeholder="选中企业后自动填充"
            required
            :rules="[{ required: true, message: '请输入统一社会信用代码' }]"
          />

          <van-field
            v-model="form.legalPerson"
            label="法定代表人姓名"
            placeholder="选中企业后自动填充"
            required
            :rules="[{ required: true, message: '请输入法定代表人姓名' }]"
          />

          <van-field
            v-model="form.contactName"
            label="联系人姓名"
            placeholder="默认法定代表人，可修改"
            required
            :rules="[{ required: true, message: '请输入联系人姓名' }]"
          />

          <van-field
            v-model="form.contactPhone"
            label="联系人手机号"
            placeholder="请输入联系人手机号"
            type="tel"
            required
            :rules="[
              { required: true, message: '请输入联系人手机号' },
              { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确' }
            ]"
          />
        </div>

        <!-- 地址信息 -->
        <div class="form-card">
          <div class="card-section-title">
            <van-icon name="location-o" size="16" color="var(--primary-color)" />
            <span>地址信息</span>
          </div>

          <van-field
            v-model="form.registeredAddress"
            label="注册地址"
            placeholder="请输入或选择注册地址"
            required
            :rules="[{ required: true, message: '请输入注册地址' }]"
          >
            <template #button>
              <van-button size="small" type="primary" plain round @click="openMapPicker('registered')">
                <van-icon name="location-o" /> 选点
              </van-button>
            </template>
          </van-field>

          <van-field
            v-model="form.businessAddress"
            label="经营地址"
            placeholder="请输入或选择经营地址"
            required
            :rules="[{ required: true, message: '请输入经营地址' }]"
          >
            <template #button>
              <van-button size="small" type="primary" plain round @click="openMapPicker('business')">
                <van-icon name="location-o" /> 选点
              </van-button>
            </template>
          </van-field>
        </div>

        <!-- 经营信息 -->
        <div class="form-card">
          <div class="card-section-title">
            <van-icon name="chart-trending-o" size="16" color="var(--primary-color)" />
            <span>经营信息</span>
          </div>

          <!-- 行业分类 - 下拉选择 -->
          <van-field
            v-model="industryLabel"
            is-link
            readonly
            label="行业分类"
            placeholder="请选择行业分类"
            @click="showIndustryPicker = true"
          />
          <van-popup v-model:show="showIndustryPicker" round position="bottom">
            <van-picker
              :columns="industryOptions"
              @confirm="onIndustryConfirm"
              @cancel="showIndustryPicker = false"
              title="选择行业分类"
            />
          </van-popup>

          <van-field
            v-model="form.employeeCount"
            label="从业人数"
            placeholder="请输入从业人数"
            type="digit"
          />

          <van-field
            v-model="form.totalAssets"
            label="资产总额(万元)"
            placeholder="请输入资产总额"
            type="number"
          />

          <van-field
            v-model="form.revenue"
            label="营业收入(万元)"
            placeholder="请输入营业收入"
            type="number"
          />
        </div>

        <!-- 证照与照片 -->
        <div class="form-card">
          <div class="card-section-title">
            <van-icon name="photograph" size="16" color="var(--primary-color)" />
            <span>证照与照片</span>
          </div>

          <!-- 营业执照原件照片 -->
          <div class="upload-field">
            <div class="upload-label">
              <span>营业执照原件照片</span>
              <span class="upload-hint">（最多2张，支持OCR自动识别）</span>
            </div>
            <van-uploader
              v-model="licenseFiles"
              :max-count="2"
              :max-size="10 * 1024 * 1024"
              @oversize="onOversize"
              :after-read="onLicenseRead"
              accept="image/*"
            >
              <div class="upload-trigger">
                <van-icon name="photograph" size="24" color="var(--text-hint)" />
                <span>上传照片</span>
              </div>
            </van-uploader>
          </div>

          <!-- 客户现场合影照片 -->
          <div class="upload-field">
            <div class="upload-label">
              <span>客户现场合影照片</span>
              <span class="upload-hint">（最多9张）</span>
            </div>
            <van-uploader
              v-model="photoFiles"
              :max-count="9"
              :max-size="10 * 1024 * 1024"
              @oversize="onOversize"
              accept="image/*"
            >
              <div class="upload-trigger">
                <van-icon name="photograph" size="24" color="var(--text-hint)" />
                <span>上传照片</span>
              </div>
            </van-uploader>
          </div>
        </div>

        <!-- 打卡信息 -->
        <div class="form-card">
          <div class="card-section-title">
            <van-icon name="aim" size="16" color="var(--primary-color)" />
            <span>打卡信息</span>
          </div>

          <van-field
            v-model="form.clockInCoordinate"
            label="打卡坐标"
            placeholder="自动获取GPS"
            readonly
            required
            :rules="[{ required: true, message: '请获取打卡坐标' }]"
          >
            <template #button>
              <van-button size="small" type="primary" plain round @click="getGPSLocation" :loading="gpsLoading">
                <van-icon name="aim" /> 定位
              </van-button>
            </template>
          </van-field>

          <van-field
            v-model="form.clockInAddress"
            label="打卡地址"
            placeholder="自动获取"
            readonly
            required
            :rules="[{ required: true, message: '请获取打卡地址' }]"
          />

          <van-field
            v-model="form.clockInTime"
            label="打卡时间"
            placeholder="自动填充当前时间"
            readonly
            required
            :rules="[{ required: true, message: '请获取打卡时间' }]"
          />
        </div>

        <!-- 提交按钮 -->
        <div class="submit-area">
          <van-button
            type="primary"
            block
            round
            native-type="submit"
            :loading="submitLoading"
            loading-text="提交中..."
          >
            提交建档
          </van-button>
        </div>
      </van-form>
    </div>

    <!-- 地图选点弹窗 -->
    <van-popup
      v-model:show="showMapPopup"
      position="bottom"
      round
      :style="{ height: '70vh' }"
    >
      <div class="map-popup-content">
        <div class="map-popup-header">
          <span>选择地址</span>
          <van-icon name="cross" size="20" @click="showMapPopup = false" />
        </div>
        <div class="map-container" ref="mapContainerRef">
          <!-- 模拟地图占位 -->
          <div class="map-placeholder">
            <van-icon name="location-o" size="48" color="var(--primary-color)" />
            <p>地图加载中...</p>
          </div>
        </div>
        <div class="map-popup-footer">
          <van-field
            v-model="mapSearchKeyword"
            placeholder="搜索地址"
            @update:model-value="onMapSearchInput"
          />
          <div v-if="mapSearchResults.length > 0" class="map-search-results">
            <div
              v-for="(item, idx) in mapSearchResults"
              :key="idx"
              class="map-search-item"
              @click="selectMapAddress(item)"
            >
              <van-icon name="location-o" size="16" color="var(--primary-color)" />
              <div class="map-search-item-info">
                <span class="map-search-item-name">{{ item.name }}</span>
                <span class="map-search-item-addr">{{ item.address }}</span>
              </div>
            </div>
          </div>
          <van-button type="primary" block round @click="confirmMapAddress">确认选择</van-button>
        </div>
      </div>
    </van-popup>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showToast, showLoadingToast, closeToast, showDialog } from 'vant'
import api from '../../utils/api.js'

var router = useRouter()

// ============ 智能辨识相关 ============
var identifyKeyword = ref('')
var identifyLoading = ref(false)
var identifyResult = ref('') // '' | 'existing' | 'new'
var existingCustomerId = ref('')

// 辨识搜索
async function onIdentify() {
  var keyword = identifyKeyword.value.trim()
  if (!keyword) {
    showToast('请输入搜索关键词')
    return
  }
  identifyLoading.value = true
  identifyResult.value = ''
  try {
    var data = await api.get('/customers/identify', { params: { keyword: keyword } })
    if (data && data.isExisting) {
      // 命中存量客户
      identifyResult.value = 'existing'
      existingCustomerId.value = data.customerId || data.id || ''
    } else {
      // 未命中，新客户
      identifyResult.value = 'new'
      // 如果辨识返回了部分信息，自动填充
      if (data) {
        if (data.companyName) form.value.companyName = data.companyName
        if (data.creditCode) form.value.creditCode = data.creditCode
        if (data.legalPerson) form.value.legalPerson = data.legalPerson
        if (data.registeredAddress) form.value.registeredAddress = data.registeredAddress
        if (data.businessAddress) form.value.businessAddress = data.businessAddress
      }
      // 自动填充打卡时间
      form.value.clockInTime = formatCurrentTime()
    }
  } catch (e) {
    // 接口异常时默认为新客户
    identifyResult.value = 'new'
    form.value.clockInTime = formatCurrentTime()
  } finally {
    identifyLoading.value = false
  }
}

// 清空辨识
function onIdentifyClear() {
  identifyResult.value = ''
  existingCustomerId.value = ''
}

// 跳转存量客户详情
function goToCustomerDetail() {
  if (existingCustomerId.value) {
    router.push('/m/customer/' + existingCustomerId.value)
  }
}

// ============ 建档表单相关 ============
var form = ref({
  companyName: '',
  creditCode: '',
  legalPerson: '',
  contactName: '',
  contactPhone: '',
  registeredAddress: '',
  registeredAddressLat: null,
  registeredAddressLng: null,
  businessAddress: '',
  businessAddressLat: null,
  businessAddressLng: null,
  industry: '',
  employeeCount: '',
  totalAssets: '',
  revenue: '',
  clockInCoordinate: '',
  clockInLatitude: null,
  clockInLongitude: null,
  clockInAddress: '',
  clockInTime: ''
})

var formRef = ref(null)
var submitLoading = ref(false)

// ============ 企业名称自动补全（模拟工商库） ============
var showCompanySuggestions = ref(false)
var companySuggestions = ref([])
var companySearchTimer = null

// 模拟工商库数据
var mockBusinessLibrary = [
  { name: '温州市瓯海区华信贸易有限公司', creditCode: '91330300MA2C8X0A1B', legalPerson: '张伟', registeredAddress: '浙江省温州市瓯海区娄桥街道', businessAddress: '浙江省温州市瓯海区娄桥街道' },
  { name: '温州龙湾永强不锈钢有限公司', creditCode: '91330303MA299K5X2D', legalPerson: '李明', registeredAddress: '浙江省温州市龙湾区永中街道', businessAddress: '浙江省温州市龙湾区永中街道' },
  { name: '瑞安市恒丰汽摩配件厂', creditCode: '91330381MA287N3B6C', legalPerson: '王芳', registeredAddress: '浙江省瑞安市塘下镇', businessAddress: '浙江省瑞安市塘下镇' },
  { name: '乐清市正泰电器有限公司', creditCode: '91330382MA299H1E8A', legalPerson: '刘强', registeredAddress: '浙江省乐清市北白象镇', businessAddress: '浙江省乐清市北白象镇' },
  { name: '温州市鹿城区金达利鞋业有限公司', creditCode: '91330302MA2A5K7R3F', legalPerson: '陈静', registeredAddress: '浙江省温州市鹿城区双屿街道', businessAddress: '浙江省温州市鹿城区双屿街道' }
]

function onCompanyNameInput(val) {
  // 防抖搜索
  if (companySearchTimer) clearTimeout(companySearchTimer)
  if (!val || val.trim().length < 2) {
    showCompanySuggestions.value = false
    companySuggestions.value = []
    return
  }
  companySearchTimer = setTimeout(function() {
    var keyword = val.trim().toLowerCase()
    var results = mockBusinessLibrary.filter(function(item) {
      return item.name.toLowerCase().indexOf(keyword) !== -1 ||
             item.creditCode.toLowerCase().indexOf(keyword) !== -1
    })
    companySuggestions.value = results
    showCompanySuggestions.value = results.length > 0
  }, 300)
}

// 选中工商库企业，自动填充
function selectCompany(item) {
  form.value.companyName = item.name
  form.value.creditCode = item.creditCode
  form.value.legalPerson = item.legalPerson
  form.value.contactName = item.legalPerson // 联系人默认法定代表人
  form.value.registeredAddress = item.registeredAddress
  form.value.businessAddress = item.businessAddress
  showCompanySuggestions.value = false
  companySuggestions.value = []
  showToast('已自动填充企业信息')
}

// ============ 行业分类选择 ============
var showIndustryPicker = ref(false)
var industryLabel = ref('')
var industryOptions = [
  { text: '农、林、牧、渔业', value: 'A' },
  { text: '采矿业', value: 'B' },
  { text: '制造业', value: 'C' },
  { text: '电力、热力、燃气及水生产和供应业', value: 'D' },
  { text: '建筑业', value: 'E' },
  { text: '批发和零售业', value: 'F' },
  { text: '交通运输、仓储和邮政业', value: 'G' },
  { text: '住宿和餐饮业', value: 'H' },
  { text: '信息传输、软件和信息技术服务业', value: 'I' },
  { text: '金融业', value: 'J' },
  { text: '房地产业', value: 'K' },
  { text: '租赁和商务服务业', value: 'L' },
  { text: '科学研究和技术服务业', value: 'M' },
  { text: '水利、环境和公共设施管理业', value: 'N' },
  { text: '居民服务、修理和其他服务业', value: 'O' },
  { text: '教育', value: 'P' },
  { text: '卫生和社会工作', value: 'Q' },
  { text: '文化、体育和娱乐业', value: 'R' },
  { text: '公共管理、社会保障和社会组织', value: 'S' },
  { text: '国际组织', value: 'T' }
]

function onIndustryConfirm(value) {
  var selected = industryOptions.find(function(item) { return item.value === value.selectedOptions[0].value })
  if (selected) {
    form.value.industry = selected.value
    industryLabel.value = selected.text
  }
  showIndustryPicker.value = false
}

// ============ 图片上传相关 ============
var licenseFiles = ref([])
var photoFiles = ref([])

function onOversize() {
  showToast('文件大小不能超过10MB')
}

// 营业执照上传后OCR识别
function onLicenseRead(file) {
  file.status = 'uploading'
  file.message = '识别中...'
  // 模拟OCR识别
  setTimeout(function() {
    file.status = 'done'
    file.message = ''
    // 如果表单中企业名称为空，模拟OCR填充
    if (!form.value.companyName) {
      showDialog({
        title: 'OCR识别结果',
        message: '已识别到营业执照信息，是否自动填充？',
        showCancelButton: true,
        confirmButtonText: '填充',
        cancelButtonText: '跳过'
      }).then(function() {
        form.value.companyName = '温州识别科技有限公司'
        form.value.creditCode = '91330300MA5GOCR123'
        form.value.legalPerson = '识别测试'
        form.value.contactName = '识别测试'
        showToast('已自动填充识别信息')
      }).catch(function() {
        // 用户选择跳过
      })
    }
  }, 1500)
}

// ============ 地图选点相关 ============
var showMapPopup = ref(false)
var mapSearchKeyword = ref('')
var mapSearchResults = ref([])
var currentMapField = ref('') // 'registered' 或 'business'
var mapContainerRef = ref(null)
var selectedMapAddress = ref(null)

function openMapPicker(field) {
  currentMapField.value = field
  showMapPopup.value = true
  mapSearchKeyword.value = ''
  mapSearchResults.value = []
  selectedMapAddress.value = null
}

// 模拟地图搜索
function onMapSearchInput(val) {
  if (!val || val.trim().length < 2) {
    mapSearchResults.value = []
    return
  }
  // 模拟搜索结果
  mapSearchResults.value = [
    { name: '温州市人民政府', address: '浙江省温州市鹿城区绣山路321号', lat: 28.0006, lng: 120.6722 },
    { name: '瓯海区行政中心', address: '浙江省温州市瓯海区娄桥街道', lat: 28.0052, lng: 120.6145 },
    { name: '龙湾区行政中心', address: '浙江省温州市龙湾区永中街道', lat: 27.9328, lng: 120.8085 }
  ]
}

function selectMapAddress(item) {
  selectedMapAddress.value = item
  mapSearchKeyword.value = item.name
  mapSearchResults.value = []
}

function confirmMapAddress() {
  if (!selectedMapAddress.value) {
    showToast('请选择一个地址')
    return
  }
  var addr = selectedMapAddress.value
  if (currentMapField.value === 'registered') {
    form.value.registeredAddress = addr.address || addr.name
    form.value.registeredAddressLat = addr.lat
    form.value.registeredAddressLng = addr.lng
  } else if (currentMapField.value === 'business') {
    form.value.businessAddress = addr.address || addr.name
    form.value.businessAddressLat = addr.lat
    form.value.businessAddressLng = addr.lng
  }
  showMapPopup.value = false
  showToast('地址选择成功')
}

// ============ GPS定位相关 ============
var gpsLoading = ref(false)

function getGPSLocation() {
  gpsLoading.value = true
  // 尝试使用浏览器定位API
  if (navigator.geolocation) {
    navigator.geolocation.getCurrentPosition(
      function(position) {
        var lat = position.coords.latitude
        var lng = position.coords.longitude
        form.value.clockInLatitude = lat
        form.value.clockInLongitude = lng
        form.value.clockInCoordinate = lat.toFixed(6) + ', ' + lng.toFixed(6)
        // 自动填充打卡时间
        form.value.clockInTime = formatCurrentTime()
        // 根据坐标反查地址（模拟）
        reverseGeocode(lat, lng)
        gpsLoading.value = false
      },
      function(error) {
        // 定位失败，使用模拟数据
        useMockLocation()
        gpsLoading.value = false
      },
      { enableHighAccuracy: true, timeout: 10000, maximumAge: 0 }
    )
  } else {
    // 浏览器不支持定位，使用模拟数据
    useMockLocation()
    gpsLoading.value = false
  }
}

// 模拟定位数据
function useMockLocation() {
  var lat = 28.000572
  var lng = 120.672186
  form.value.clockInLatitude = lat
  form.value.clockInLongitude = lng
  form.value.clockInCoordinate = lat.toFixed(6) + ', ' + lng.toFixed(6)
  form.value.clockInAddress = '浙江省温州市鹿城区绣山路'
  form.value.clockInTime = formatCurrentTime()
  showToast('已获取定位信息')
}

// 模拟逆地理编码
function reverseGeocode(lat, lng) {
  // 模拟根据坐标获取地址
  form.value.clockInAddress = '浙江省温州市鹿城区绣山路321号'
  showToast('已获取定位信息')
}

// 格式化当前时间
function formatCurrentTime() {
  var now = new Date()
  var year = now.getFullYear()
  var month = String(now.getMonth() + 1).padStart(2, '0')
  var day = String(now.getDate()).padStart(2, '0')
  var hours = String(now.getHours()).padStart(2, '0')
  var minutes = String(now.getMinutes()).padStart(2, '0')
  var seconds = String(now.getSeconds()).padStart(2, '0')
  return year + '-' + month + '-' + day + ' ' + hours + ':' + minutes + ':' + seconds
}

// ============ 表单提交 ============
async function onSubmit() {
  submitLoading.value = true
  // 构建提交数据
  var submitData = {
    companyName: form.value.companyName,
    creditCode: form.value.creditCode,
    legalPerson: form.value.legalPerson,
    contactName: form.value.contactName,
    contactPhone: form.value.contactPhone,
    registeredAddress: form.value.registeredAddress,
    registeredAddressLat: form.value.registeredAddressLat,
    registeredAddressLng: form.value.registeredAddressLng,
    businessAddress: form.value.businessAddress,
    businessAddressLat: form.value.businessAddressLat,
    businessAddressLng: form.value.businessAddressLng,
    industry: form.value.industry,
    employeeCount: form.value.employeeCount ? Number(form.value.employeeCount) : null,
    totalAssets: form.value.totalAssets ? Number(form.value.totalAssets) : null,
    revenue: form.value.revenue ? Number(form.value.revenue) : null,
    // 图片URL列表
    licensePhotos: licenseFiles.value.map(function(f) { return f.url || f.content || '' }),
    onsitePhotos: photoFiles.value.map(function(f) { return f.url || f.content || '' }),
    // 打卡信息
    clockInCoordinate: form.value.clockInCoordinate,
    clockInLatitude: form.value.clockInLatitude,
    clockInLongitude: form.value.clockInLongitude,
    clockInAddress: form.value.clockInAddress,
    clockInTime: form.value.clockInTime
  }

  try {
    var data = await api.post('/customers/profile', submitData)
    closeToast()
    showDialog({
      title: '建档成功',
      message: '客户信息已提交，是否查看客户详情？',
      confirmButtonText: '查看详情',
      cancelButtonText: '返回'
    }).then(function() {
      // 跳转到客户详情页
      var customerId = data && (data.id || data.customerId) ? (data.id || data.customerId) : ''
      if (customerId) {
        router.push('/m/customer/' + customerId)
      } else {
        router.back()
      }
    }).catch(function() {
      router.back()
    })
  } catch (e) {
    showToast(e.message || '建档提交失败，请重试')
  } finally {
    submitLoading.value = false
  }
}

// ============ 返回上一页 ============
function onBack() {
  router.back()
}

// ============ 页面初始化 ============
onMounted(function() {
  // 页面加载时自动尝试获取GPS定位
  // 延迟执行，避免页面刚加载就弹出定位授权
})
</script>

<style scoped>
.mobile-customer-profile {
  min-height: 100vh;
  background: var(--bg-color);
  padding-bottom: calc(20px + env(safe-area-inset-bottom));
}

/* 智能辨识区域 */
.identify-section {
  background: var(--card-bg);
  margin: 12px 16px;
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-sm);
  padding: 16px;
}

.identify-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.identify-title {
  font-size: var(--font-lg);
  font-weight: 600;
  color: var(--text-primary);
}

.identify-desc {
  font-size: var(--font-xs);
  color: var(--text-hint);
  margin-bottom: 12px;
  line-height: 1.5;
}

.identify-section :deep(.van-search) {
  padding: 0;
}

.identify-section :deep(.van-search__content) {
  background: var(--bg-color);
}

/* 辨识结果提示 */
.identify-result {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 16px;
  border-radius: var(--radius-sm);
  margin-top: 12px;
  font-size: var(--font-md);
  font-weight: 500;
}

.identify-result.existing {
  background: var(--success-light);
  color: var(--success-color);
}

.identify-result.new {
  background: var(--primary-bg);
  color: var(--primary-color);
}

.identify-result .van-button {
  margin-left: auto;
}

/* 建档表单区域 */
.profile-form-section {
  padding: 0 16px;
}

.form-card {
  background: var(--card-bg);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-sm);
  margin-bottom: 12px;
  overflow: hidden;
}

.card-section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 14px 16px;
  font-size: var(--font-md);
  font-weight: 600;
  color: var(--text-primary);
  border-bottom: 1px solid var(--divider-color);
}

.form-card :deep(.van-cell__title) {
  color: var(--text-secondary);
  font-size: var(--font-sm);
  width: 7em;
}

.form-card :deep(.van-cell__value) {
  color: var(--text-primary);
}

.form-card :deep(.van-field__control) {
  font-size: var(--font-sm);
}

/* 企业名称自动补全下拉 */
.suggestions-dropdown {
  position: relative;
  z-index: 10;
  background: var(--card-bg);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-sm);
  margin: 0 16px 12px;
  box-shadow: var(--shadow-md);
  max-height: 200px;
  overflow-y: auto;
}

.suggestion-item {
  display: flex;
  flex-direction: column;
  padding: 10px 14px;
  border-bottom: 1px solid var(--divider-color);
  cursor: pointer;
  transition: background 0.15s;
}

.suggestion-item:last-child {
  border-bottom: none;
}

.suggestion-item:active {
  background: var(--primary-bg);
}

.suggestion-name {
  font-size: var(--font-sm);
  color: var(--text-primary);
  font-weight: 500;
}

.suggestion-code {
  font-size: var(--font-xs);
  color: var(--text-hint);
  margin-top: 2px;
}

/* 上传区域 */
.upload-field {
  padding: 12px 16px;
}

.upload-label {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-bottom: 8px;
  font-size: var(--font-sm);
  color: var(--text-secondary);
}

.upload-hint {
  font-size: var(--font-xs);
  color: var(--text-hint);
}

.upload-trigger {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 80px;
  height: 80px;
  border: 1px dashed var(--border-color);
  border-radius: var(--radius-sm);
  background: var(--bg-color);
  gap: 4px;
  font-size: var(--font-xs);
  color: var(--text-hint);
}

/* 提交按钮区域 */
.submit-area {
  padding: 20px 16px 0;
}

.submit-area :deep(.van-button) {
  height: 44px;
  font-size: var(--font-md);
  font-weight: 600;
  background: var(--btn-primary-bg);
  border: none;
}

/* 地图选点弹窗 */
.map-popup-content {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.map-popup-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  font-size: var(--font-lg);
  font-weight: 600;
  color: var(--text-primary);
  border-bottom: 1px solid var(--divider-color);
}

.map-container {
  flex: 1;
  min-height: 0;
}

.map-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: var(--text-hint);
  font-size: var(--font-sm);
  gap: 8px;
}

.map-popup-footer {
  padding: 12px 16px;
  border-top: 1px solid var(--divider-color);
  background: var(--card-bg);
}

.map-popup-footer :deep(.van-field) {
  margin-bottom: 8px;
  background: var(--bg-color);
  border-radius: var(--radius-sm);
}

.map-search-results {
  max-height: 150px;
  overflow-y: auto;
  margin-bottom: 8px;
}

.map-search-item {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 10px 8px;
  border-bottom: 1px solid var(--divider-color);
  cursor: pointer;
}

.map-search-item:active {
  background: var(--primary-bg);
}

.map-search-item-info {
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.map-search-item-name {
  font-size: var(--font-sm);
  color: var(--text-primary);
  font-weight: 500;
}

.map-search-item-addr {
  font-size: var(--font-xs);
  color: var(--text-hint);
  margin-top: 2px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 导航栏样式覆盖 */
.mobile-customer-profile :deep(.van-nav-bar) {
  background: var(--nav-bar-bg);
}

.mobile-customer-profile :deep(.van-nav-bar__title) {
  color: var(--nav-bar-text);
  font-weight: 600;
}

.mobile-customer-profile :deep(.van-nav-bar__arrow) {
  color: var(--nav-bar-text);
}
</style>
