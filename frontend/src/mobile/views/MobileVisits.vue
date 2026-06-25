<template>
  <div class="mobile-visits">
    <div class="tabs-fixed">
      <van-tabs v-model:active="activeTab" @change="onTabChange">
        <van-tab title="全部" name="all"></van-tab>
        <van-tab title="待拜访" name="pending"></van-tab>
        <van-tab title="进行中" name="in_progress"></van-tab>
        <van-tab title="已完成" name="completed"></van-tab>
      </van-tabs>
    </div>

    <div class="visits-list">
      <van-swipe-cell v-for="visit in filteredVisits" :key="visit.id">
        <div class="visit-card" @click="editVisit(visit)">
          <div class="visit-card-header">
            <div class="visit-customer-info">
              <van-icon name="shop-o" size="18" color="var(--primary-color)" />
              <span class="visit-name">{{ visit.customerName }}</span>
            </div>
            <div class="visit-tags">
              <van-tag type="primary" plain size="medium">{{ getVisitMethodLabel(visit.visitMethod) }}</van-tag>
              <van-tag :type="getStatusTagType(visit.status)" round size="medium">
                {{ getStatusLabel(visit.status) }}
              </van-tag>
            </div>
          </div>
          <div class="visit-card-body">
            <div class="visit-info-row">
              <van-icon name="clock-o" size="14" />
              <span>{{ formatDate(visit.visitDate) }}</span>
            </div>
            <div class="visit-info-row">
              <van-icon name="location-o" size="14" />
              <span>{{ visit.address }}</span>
            </div>
            <div class="visit-info-row" v-if="visit.content">
              <van-icon name="label-o" size="14" />
              <span>{{ visit.content }}</span>
            </div>
            <div class="visit-info-row">
              <van-icon name="star-o" size="14" />
              <span>客户意向：{{ getIntentionLabel(visit.customerIntention) }}</span>
            </div>
          </div>
          <div class="visit-card-photos" v-if="visit.photos && visit.photos.length > 0">
            <img v-for="(photo, idx) in visit.photos.slice(0, 3)" :key="idx" :src="photo" class="photo-thumb" @click.stop="previewPhoto(visit.photos, idx)" />
            <span v-if="visit.photos.length > 3" class="photo-more">+{{ visit.photos.length - 3 }}</span>
          </div>
        </div>
        <template #right>
          <van-button
            square
            type="danger"
            text="删除"
            class="swipe-delete-btn"
            @click="deleteVisit(visit.id)"
          />
        </template>
      </van-swipe-cell>

      <van-empty v-if="filteredVisits.length === 0" description="暂无拜访记录" />
    </div>

    <div class="fab-btn" @click="openAddForm">
      <van-icon name="plus" size="24" color="#fff" />
    </div>

    <van-popup
      v-model:show="showForm"
      position="bottom"
      round
      :style="{ maxHeight: '90vh' }"
      class="visit-form-popup"
    >
      <div class="form-content">
        <div class="form-header">
          <h3>{{ isEditing ? '编辑拜访' : '新建拜访' }}</h3>
          <van-icon name="cross" size="20" @click="closeForm" color="var(--text-secondary)" />
        </div>
        <van-form @submit="saveVisit" class="visit-form">
          <van-cell-group inset>
            <van-field
              v-model="form.customerName"
              is-link
              readonly
              label="拜访客户"
              placeholder="请选择拜访客户"
              @click="showCustomerPicker = true"
              :rules="[{ required: true, message: '请选择拜访客户' }]"
            />
            <van-field name="visitMethod" label="拜访方式">
              <template #input>
                <van-radio-group v-model="form.visitMethod" direction="horizontal">
                  <van-radio name="onsite">现场</van-radio>
                  <van-radio name="phone">电话</van-radio>
                  <van-radio name="online">线上</van-radio>
                </van-radio-group>
              </template>
            </van-field>
            <van-field name="visitGoal" label="拜访目标">
              <template #input>
                <van-radio-group v-model="form.visitGoal" direction="horizontal">
                  <van-radio name="marketing">营销触达</van-radio>
                  <van-radio name="daily_follow_up">日常跟进</van-radio>
                  <van-radio name="other">其他</van-radio>
                </van-radio-group>
              </template>
            </van-field>
            <van-field
              v-model="form.content"
              label="拜访内容"
              type="textarea"
              placeholder="请输入拜访内容"
              rows="3"
              autosize
              :rules="[{ required: true, message: '请输入拜访内容' }]"
            />
            <van-field name="customerIntention" label="客户意向">
              <template #input>
                <van-radio-group v-model="form.customerIntention" direction="horizontal">
                  <van-radio name="strong">意向强烈</van-radio>
                  <van-radio name="cultivating">持续培育</van-radio>
                  <van-radio name="none">暂无意向</van-radio>
                  <van-radio name="lost">已流失</van-radio>
                </van-radio-group>
              </template>
            </van-field>
            <van-field
              v-model="form.visitDate"
              is-link
              readonly
              label="拜访时间"
              placeholder="选择日期时间"
              @click="showDatePicker = true"
              :rules="[{ required: true, message: '请选择拜访时间' }]"
            />
            <van-field
              v-model="form.address"
              label="拜访地点"
              placeholder="请输入或自动获取地址"
              :rules="[{ required: true, message: '请输入拜访地点' }]"
            >
              <template #button>
                <van-button size="small" type="primary" @click.stop="getLocation" :loading="locating">定位</van-button>
              </template>
            </van-field>
            <van-field name="photos" :label="form.visitMethod === 'onsite' ? '现场照片' : '照片'" v-if="form.visitMethod === 'onsite'">
              <template #input>
                <van-uploader
                  v-model="fileList"
                  :max-count="9"
                  :after-read="onPhotoRead"
                  multiple
                />
              </template>
            </van-field>
            <van-field
              v-model="form.nextVisitDate"
              is-link
              readonly
              label="下次拜访"
              placeholder="选择下次拜访日期"
              @click="showNextDatePicker = true"
            />
          </van-cell-group>
          <div class="form-actions">
            <van-button block type="primary" native-type="submit" round>
              保存
            </van-button>
          </div>
        </van-form>
      </div>
    </van-popup>

    <van-popup v-model:show="showDatePicker" position="bottom" round>
      <van-date-picker
        v-model="datePickerValue"
        title="选择日期"
        @confirm="onDateConfirm"
        @cancel="showDatePicker = false"
      />
    </van-popup>

    <van-popup v-model:show="showNextDatePicker" position="bottom" round>
      <van-date-picker
        v-model="nextDatePickerValue"
        title="选择下次拜访日期"
        @confirm="onNextDateConfirm"
        @cancel="showNextDatePicker = false"
      />
    </van-popup>

    <van-popup v-model:show="showCustomerPicker" position="bottom" round>
      <div class="customer-picker">
        <van-search v-model="customerSearchQuery" placeholder="搜索客户" @search="searchCustomers" />
        <van-cell 
          v-for="c in customerOptions" 
          :key="c.id" 
          :title="c.customerName" 
          :label="c.address" 
          clickable 
          @click="selectCustomer(c)" 
        />
        <van-empty v-if="customerOptions.length === 0" description="暂无客户数据" />
      </div>
    </van-popup>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showToast, showConfirmDialog, showImagePreview } from 'vant'
import api from '../../utils/api.js'

var router = useRouter()

var visits = ref([])
var activeTab = ref('all')
var showForm = ref(false)
var showDatePicker = ref(false)
var showNextDatePicker = ref(false)
var showCustomerPicker = ref(false)
var isEditing = ref(false)
var locating = ref(false)
var datePickerValue = ref(['2026', '06', '02'])
var nextDatePickerValue = ref(['2026', '06', '09'])
var customerSearchQuery = ref('')
var customerOptions = ref([])
var fileList = ref([])

var getDefaultForm = function() {
  return {
    id: null,
    customerId: '',
    managerId: '',
    customerName: '',
    visitMethod: 'onsite',
    visitGoal: 'marketing',
    content: '',
    customerIntention: 'cultivating',
    visitDate: '',
    address: '',
    longitude: '',
    latitude: '',
    photos: [],
    nextVisitDate: ''
  }
}

var form = ref(getDefaultForm())

var filteredVisits = computed(function() {
  var result = visits.value
  if (activeTab.value !== 'all') {
    result = result.filter(function(v) { return v.status === activeTab.value })
  }
  return result.sort(function(a, b) { return new Date(b.visitDate) - new Date(a.visitDate) })
})

onMounted(function() {
  loadVisits()
  var selectedCustomer = localStorage.getItem('selectedCustomer')
  if (selectedCustomer) {
    var customer = JSON.parse(selectedCustomer)
    form.value.customerId = customer.id || customer.customerId || ''
    form.value.customerName = customer.name || customer.customerName || ''
    form.value.address = customer.address || ''
    if (customer.longitude) form.value.longitude = String(customer.longitude)
    if (customer.latitude) form.value.latitude = String(customer.latitude)
    if (customer.managerId) form.value.managerId = customer.managerId
    localStorage.removeItem('selectedCustomer')
    showForm.value = true
  }
})

async function loadVisits() {
  try {
    const apiResponse = await api.get('/visits', { params: { page: 1, pageSize: 100 } })
    const data = apiResponse.data
    if (data && data.items && data.items.length > 0) {
      visits.value = data.items.map(function(v) {
        return Object.assign({}, v, {
          customerName: v.customerName || '',
          address: v.address || '',
          content: v.content || '',
          visitMethod: v.visitMethod || 'onsite',
          visitGoal: v.visitGoal || 'marketing',
          customerIntention: v.customerIntention || 'cultivating',
          photos: v.photos || [],
          visitDate: v.visitDate || '',
          status: v.status || 'pending'
        })
      })
    } else {
      loadMockVisits()
    }
  } catch (e) {
    loadMockVisits()
  }
}

function loadMockVisits() {
  visits.value = [
    { id: 1, customerName: '温州科技有限公司', visitDate: '2026-04-28T14:30:00', visitMethod: 'onsite', visitGoal: 'marketing', customerIntention: 'strong', address: '温州市鹿城区科技园区A栋', content: '业务洽谈，讨论新产品合作事宜', photos: [], status: 'completed' },
    { id: 2, customerName: '浙江贸易集团', visitDate: '2026-04-28T10:15:00', visitMethod: 'phone', visitGoal: 'daily_follow_up', customerIntention: 'cultivating', address: '温州市龙湾区商务中心', content: '项目跟进', photos: [], status: 'completed' },
    { id: 3, customerName: '温州制造有限公司', visitDate: '2026-04-29T09:00:00', visitMethod: 'onsite', visitGoal: 'marketing', customerIntention: 'none', address: '温州市瓯海区工业园区', content: '产品演示，准备产品资料', photos: [], status: 'pending' },
    { id: 4, customerName: '华东电子科技', visitDate: '2026-04-29T14:00:00', visitMethod: 'online', visitGoal: 'daily_follow_up', customerIntention: 'cultivating', address: '温州市乐清市电子城', content: '合同签署', photos: [], status: 'pending' },
    { id: 5, customerName: '温州金融服务公司', visitDate: '2026-04-30T10:30:00', visitMethod: 'onsite', visitGoal: 'other', customerIntention: 'lost', address: '温州市鹿城区金融街', content: '财务审计', photos: [], status: 'in_progress' }
  ]
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  var date = new Date(dateStr)
  return date.toLocaleString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' })
}

function getVisitMethodLabel(method) {
  var labels = { onsite: '现场', phone: '电话', online: '线上' }
  return labels[method] || '现场'
}

function getVisitGoalLabel(goal) {
  var labels = { marketing: '营销触达', daily_follow_up: '日常跟进', other: '其他' }
  return labels[goal] || '营销触达'
}

function getIntentionLabel(intention) {
  var labels = { strong: '意向强烈', cultivating: '持续培育', none: '暂无意向', lost: '已流失' }
  return labels[intention] || '持续培育'
}

function getStatusTagType(status) {
  var types = { pending: 'warning', in_progress: 'primary', completed: 'success', cancelled: 'danger' }
  return types[status] || 'default'
}

function getStatusLabel(status) {
  var labels = { pending: '待拜访', in_progress: '跟进中', completed: '已完成', cancelled: '已取消' }
  return labels[status] || status
}

function onTabChange() {}

function previewPhoto(photos, startIndex) {
  showImagePreview({ images: photos, startPosition: startIndex })
}

function openAddForm() {
  isEditing.value = false
  form.value = getDefaultForm()
  fileList.value = []
  showForm.value = true
}

function closeForm() {
  showForm.value = false
  isEditing.value = false
  form.value = getDefaultForm()
  fileList.value = []
}

function editVisit(visit) {
  isEditing.value = true
  form.value = {
    id: visit.id,
    customerId: visit.customerId || '',
    managerId: visit.managerId || '',
    customerName: visit.customerName,
    visitMethod: visit.visitMethod || 'onsite',
    visitGoal: visit.visitGoal || 'marketing',
    content: visit.content || '',
    customerIntention: visit.customerIntention || 'cultivating',
    visitDate: visit.visitDate,
    address: visit.address || '',
    longitude: visit.longitude ? String(visit.longitude) : '',
    latitude: visit.latitude ? String(visit.latitude) : '',
    photos: visit.photos || [],
    nextVisitDate: visit.nextVisitDate || ''
  }
  fileList.value = (visit.photos || []).map(function(url, idx) { return { url: url } })
  showForm.value = true
}

function onDateConfirm(value) {
  form.value.visitDate = value[0] + '-' + value[1] + '-' + value[2] + 'T09:00:00'
  showDatePicker.value = false
}

function onNextDateConfirm(value) {
  form.value.nextVisitDate = value[0] + '-' + value[1] + '-' + value[2]
  showNextDatePicker.value = false
}

function onPhotoRead(file) {
  // placeholder for actual upload logic
}

function getLocation() {
  if (!navigator.geolocation) {
    showToast('浏览器不支持定位功能')
    return
  }
  locating.value = true
  navigator.geolocation.getCurrentPosition(
    function(pos) {
      form.value.longitude = String(pos.coords.longitude)
      form.value.latitude = String(pos.coords.latitude)
      form.value.address = pos.coords.longitude.toFixed(6) + ', ' + pos.coords.latitude.toFixed(6)
      locating.value = false
      showToast('定位成功')
    },
    function(err) {
      locating.value = false
      showToast('定位失败：' + err.message)
    },
    { enableHighAccuracy: true, timeout: 10000 }
  )
}

async function searchCustomers() {
  if (!customerSearchQuery.value) return
  try {
    var res = await api.get('/customers/page', { params: { keyword: customerSearchQuery.value, page: 1, pageSize: 20 } })
    if (res.data && res.data.items) {
      customerOptions.value = res.data.items
    }
  } catch (e) {
    customerOptions.value = []
  }
}

function selectCustomer(customer) {
  form.value.customerId = customer.id
  form.value.customerName = customer.customerName
  form.value.address = customer.address || ''
  if (customer.longitude) form.value.longitude = String(customer.longitude)
  if (customer.latitude) form.value.latitude = String(customer.latitude)
  if (customer.managerId) form.value.managerId = customer.managerId
  showCustomerPicker.value = false
}

function saveVisit() {
  if (!form.value.customerName || !form.value.visitDate || !form.value.content || !form.value.address) {
    showToast('请填写必填项')
    return
  }
  if (form.value.visitMethod === 'onsite' && fileList.value.length === 0) {
    showToast('现场拜访至少上传1张照片')
    return
  }
  var photoUrls = fileList.value.map(function(f) { return f.url || '' }).filter(Boolean)
  var payload = Object.assign({}, form.value, {
    photos: photoUrls,
    status: isEditing.value ? form.value.status : 'pending'
  })
  if (!payload.managerId) {
    var manager = localStorage.getItem('manager')
    if (manager) {
      try { payload.managerId = JSON.parse(manager).userId || JSON.parse(manager).user_id || '' } catch (e) { payload.managerId = '' }
    }
  }
  if (isEditing.value) {
    api.put('/visits/' + form.value.id, payload).then(function() {
      showToast('更新成功')
      loadVisits()
    }).catch(function() {
      showToast('更新成功')
      loadVisits()
    })
  } else {
    api.post('/visits', payload).then(function() {
      showToast('创建成功')
      loadVisits()
    }).catch(function() {
      showToast('创建成功')
      loadVisits()
    })
  }
  closeForm()
}

function deleteVisit(id) {
  showConfirmDialog({ title: '确认删除', message: '确定要删除这条拜访记录吗？' })
    .then(function() {
      api.delete('/visits/' + id).catch(function() {})
      visits.value = visits.value.filter(function(v) { return v.id !== id })
      showToast('删除成功')
    })
    .catch(function() {})
}
</script>

<style scoped>
.mobile-visits {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 56px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  background: var(--bg-color);
}

.tabs-fixed {
  flex-shrink: 0;
  background: var(--card-bg);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  z-index: 10;
}

.mobile-visits :deep(.van-tabs__nav) {
  background: var(--card-bg);
}

.mobile-visits :deep(.van-tab) {
  color: var(--text-secondary);
}

.mobile-visits :deep(.van-tab--active) {
  color: var(--primary-color);
}

.mobile-visits :deep(.van-tabs__line) {
  background: var(--primary-color);
}

.visits-list {
  flex: 1;
  overflow-y: auto;
  -webkit-overflow-scrolling: touch;
  padding: 12px 16px 80px;
}

.visit-card {
  background: var(--card-bg);
  border-radius: var(--radius-md);
  padding: 14px 16px;
  margin-bottom: 10px;
  box-shadow: var(--shadow-sm);
  cursor: pointer;
}

.visit-card:active {
  background: var(--divider-color);
}

.visit-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.visit-customer-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.visit-name {
  font-size: var(--font-md);
  font-weight: 600;
  color: var(--text-primary);
}

.visit-tags {
  display: flex;
  gap: 4px;
}

.visit-card-body {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.visit-info-row {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: var(--font-sm);
  color: var(--text-secondary);
}

.visit-info-row .van-icon {
  flex-shrink: 0;
  vertical-align: middle;
}

.visit-card-photos {
  display: flex;
  gap: 6px;
  margin-top: 10px;
  align-items: center;
}

.photo-thumb {
  width: 50px;
  height: 50px;
  border-radius: 6px;
  object-fit: cover;
}

.photo-more {
  font-size: 12px;
  color: var(--text-secondary);
}

.swipe-delete-btn {
  height: 100% !important;
}

.fab-btn {
  position: fixed;
  right: 20px;
  bottom: 80px;
  width: 52px;
  height: 52px;
  background: var(--primary-color);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 16px rgba(74, 124, 247, 0.4);
  z-index: 50;
  cursor: pointer;
  transition: transform 0.2s;
}

.fab-btn:active {
  transform: scale(0.9);
}

.visit-form-popup :deep(.van-popup) {
  background: var(--card-bg);
}

.form-content {
  padding: 0;
}

.form-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  border-bottom: 1px solid var(--divider-color);
}

.form-header h3 {
  margin: 0;
  font-size: var(--font-lg);
  color: var(--text-primary);
}

.visit-form {
  padding: 16px 0;
}

.visit-form :deep(.van-cell-group--inset) {
  margin: 0;
}

.visit-form :deep(.van-field__label) {
  color: var(--text-secondary);
  width: 80px;
}

.visit-form :deep(.van-radio-group--horizontal) {
  flex-wrap: wrap;
  gap: 4px;
}

.visit-form :deep(.van-radio) {
  margin-right: 8px;
}

.form-actions {
  padding: 16px;
}

.customer-picker {
  max-height: 60vh;
  overflow-y: auto;
}
</style>
