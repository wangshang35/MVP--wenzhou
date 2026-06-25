<template>
  <div class="page-container">
    <main class="main-content" :class="{ mobile: isMobile }">
      <header class="header" :class="{ mobile: isMobile }">
        <h1>拜访记录</h1>
        <div class="header-actions">
          <div class="view-switcher">
            <el-button 
              :class="{ active: viewMode === 'list' }" 
              @click="setViewMode('list')"
              title="列表模式"
            >
              <el-icon><component :is="List" /></el-icon>
            </el-button>
            <el-button 
              :class="{ active: viewMode === 'card' }" 
              @click="setViewMode('card')"
              title="卡片模式"
            >
              <el-icon><component :is="Grid" /></el-icon>
            </el-button>
          </div>
          <el-button type="primary" @click="openAddForm">
            <el-icon><component :is="Plus" /></el-icon>
            新建拜访
          </el-button>
        </div>
      </header>
      <div class="filter-bar" :class="{ mobile: isMobile }">
        <el-select v-model="filterStatus" placeholder="状态筛选">
          <el-option label="全部" value="" />
          <el-option label="待拜访" value="pending" />
          <el-option label="跟进中" value="in_progress" />
          <el-option label="已完成" value="completed" />
          <el-option label="已取消" value="cancelled" />
        </el-select>
        <el-date-picker v-model="filterDate" type="date" placeholder="选择日期" />
        <el-button @click="resetFilter">重置筛选</el-button>
      </div>
      <div class="visits-container" :class="[viewMode, { mobile: isMobile }]">
        <div class="visits-list" :class="{ mobile: isMobile }">
          <div 
            v-for="visit in filteredVisits" 
            :key="visit.id" 
            class="visit-item" 
            :class="{ 
              'visit-card': viewMode === 'card', 
              'visit-row': viewMode === 'list',
              'completed': visit.status === 'completed', 
              mobile: isMobile 
            }"
          >
            <div class="visit-header">
              <div class="customer-info">
                <div class="customer-icon">
                  <el-icon><component :is="OfficeBuilding" /></el-icon>
                </div>
                <div>
                  <span class="customer-name">{{ visit.customerName }}</span>
                  <span class="visit-date">{{ formatDate(visit.visitDate) }}</span>
                </div>
              </div>
              <div class="header-tags">
                <el-tag size="small" type="info">{{ getVisitMethodLabel(visit.visitMethod) }}</el-tag>
                <el-tag size="small">{{ getVisitGoalLabel(visit.visitGoal) }}</el-tag>
                <el-tag :type="getStatusType(visit.status)">{{ getStatusLabel(visit.status) }}</el-tag>
              </div>
            </div>
            <div class="visit-body">
              <div class="info-row">
                <el-icon><component :is="Location" /></el-icon>
                <span>{{ visit.address }}</span>
              </div>
              <div class="info-row">
                <el-icon><component :is="Document" /></el-icon>
                <span>{{ visit.content }}</span>
              </div>
              <div class="info-row">
                <el-icon><component :is="Star" /></el-icon>
                <span>客户意向：{{ getIntentionLabel(visit.customerIntention) }}</span>
              </div>
            </div>
            <div v-if="visit.photos && visit.photos.length > 0" class="visit-photos">
              <el-image 
                v-for="(photo, idx) in visit.photos.slice(0, 3)" 
                :key="idx" 
                :src="photo" 
                :preview-src-list="visit.photos"
                fit="cover" 
                class="photo-thumb"
              />
              <span v-if="visit.photos.length > 3" class="photo-more">+{{ visit.photos.length - 3 }}</span>
            </div>
            <div class="visit-actions" :class="{ mobile: isMobile }">
              <el-button v-if="visit.status !== 'completed'" type="success" @click="completeVisit(visit.id)">
                <el-icon><component :is="Check" /></el-icon>
                完成拜访
              </el-button>
              <el-button type="info" @click="editVisit(visit)">
                <el-icon><component :is="Edit" /></el-icon>
                编辑
              </el-button>
              <el-button type="danger" @click="deleteVisit(visit.id)">
                <el-icon><component :is="Delete" /></el-icon>
                删除
              </el-button>
            </div>
          </div>
        </div>
      </div>
      <div v-if="filteredVisits.length === 0" class="empty-state">
        <div class="empty-icon">
          <el-icon><component :is="Calendar" /></el-icon>
        </div>
        <p>暂无拜访记录</p>
      </div>
      <div v-if="showAddForm" class="modal-overlay" :class="{ mobile: isMobile }" @click.self="closeForm">
        <div class="modal-content visit-form-modal" :class="{ mobile: isMobile }">
          <div class="modal-header">
            <h3>{{ isEditing ? '编辑拜访' : '新建拜访' }}</h3>
            <el-button @click="closeForm" text style="color: white;">
              <el-icon><component :is="Close" /></el-icon>
            </el-button>
          </div>
          <div class="modal-body">
            <el-form :model="form" :rules="formRules" ref="formRef" label-width="110px">
              <el-form-item label="拜访客户" prop="customerId">
                <el-select 
                  v-model="form.customerId" 
                  filterable 
                  remote 
                  :remote-method="searchCustomers"
                  placeholder="请选择拜访客户"
                  @change="onCustomerChange"
                  style="width: 100%"
                >
                  <el-option 
                    v-for="c in customerOptions" 
                    :key="c.id" 
                    :label="c.customerName" 
                    :value="c.id" 
                  />
                </el-select>
              </el-form-item>
              <el-form-item label="拜访方式" prop="visitMethod">
                <el-radio-group v-model="form.visitMethod">
                  <el-radio value="onsite">现场</el-radio>
                  <el-radio value="phone">电话</el-radio>
                  <el-radio value="online">线上沟通</el-radio>
                </el-radio-group>
              </el-form-item>
              <el-form-item label="拜访目标" prop="visitGoal">
                <el-radio-group v-model="form.visitGoal">
                  <el-radio value="marketing">营销触达</el-radio>
                  <el-radio value="daily_follow_up">日常跟进维护</el-radio>
                  <el-radio value="other">其他</el-radio>
                </el-radio-group>
              </el-form-item>
              <el-form-item label="拜访内容" prop="content">
                <el-input v-model="form.content" type="textarea" :rows="3" placeholder="请输入拜访内容" />
              </el-form-item>
              <el-form-item label="客户意向" prop="customerIntention">
                <el-radio-group v-model="form.customerIntention">
                  <el-radio value="strong">意向强烈</el-radio>
                  <el-radio value="cultivating">持续培育</el-radio>
                  <el-radio value="none">暂无意向</el-radio>
                  <el-radio value="lost">已流失</el-radio>
                </el-radio-group>
              </el-form-item>
              <el-form-item label="拜访时间" prop="visitDate">
                <el-date-picker v-model="form.visitDate" type="datetime" placeholder="选择日期时间" style="width: 100%" />
              </el-form-item>
              <el-form-item label="拜访地点" prop="address">
                <el-input v-model="form.address" placeholder="请输入或自动获取地址">
                  <template #append>
                    <el-button @click="getLocation" :loading="locating">
                      <el-icon><component :is="Location" /></el-icon>
                      定位
                    </el-button>
                  </template>
                </el-input>
              </el-form-item>
              <el-form-item label="现场照片" prop="photos" v-if="form.visitMethod === 'onsite'">
                <el-upload
                  v-model:file-list="fileList"
                  action="#"
                  :auto-upload="false"
                  list-type="picture-card"
                  :limit="9"
                  accept="image/*"
                  :on-exceed="() => ElMessage.warning('最多上传9张照片')"
                >
                  <el-icon><component :is="Plus" /></el-icon>
                </el-upload>
                <div class="form-tip">现场拜访至少上传1张照片，最多9张</div>
              </el-form-item>
              <el-form-item label="下次拜访日期">
                <el-date-picker v-model="form.nextVisitDate" type="date" placeholder="选择下次拜访日期" style="width: 100%" />
              </el-form-item>
            </el-form>
          </div>
          <div class="modal-footer">
            <el-button @click="closeForm">取消</el-button>
            <el-button type="primary" @click="saveVisit">保存</el-button>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import {
  Plus,
  OfficeBuilding,
  Calendar,
  Location,
  Phone,
  Document,
  Notebook,
  Check,
  Edit,
  Delete,
  Close,
  List,
  Grid,
  Star
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useDevice } from '../utils/device.js'
import api from '../utils/api.js'

const router = useRouter()
const { isMobile } = useDevice()
const visits = ref([])
const filterStatus = ref('')
const filterDate = ref('')
const showAddForm = ref(false)
const isEditing = ref(false)
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)
const viewMode = ref('list')
const formRef = ref(null)
const customerOptions = ref([])
const fileList = ref([])
const locating = ref(false)

const formRules = {
  customerId: [{ required: true, message: '请选择拜访客户', trigger: 'change' }],
  visitMethod: [{ required: true, message: '请选择拜访方式', trigger: 'change' }],
  visitGoal: [{ required: true, message: '请选择拜访目标', trigger: 'change' }],
  content: [{ required: true, message: '请输入拜访内容', trigger: 'blur' }],
  customerIntention: [{ required: true, message: '请选择客户意向', trigger: 'change' }],
  visitDate: [{ required: true, message: '请选择拜访时间', trigger: 'change' }],
  address: [{ required: true, message: '请输入拜访地点', trigger: 'blur' }]
}

const getDefaultForm = () => ({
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
})

const form = ref(getDefaultForm())

const setViewMode = (mode) => {
  viewMode.value = mode
  localStorage.setItem('visitViewMode', mode)
}

const getVisitMethodLabel = (method) => {
  const labels = { onsite: '现场', phone: '电话', online: '线上沟通' }
  return labels[method] || method || '现场'
}

const getVisitGoalLabel = (goal) => {
  const labels = { marketing: '营销触达', daily_follow_up: '日常跟进维护', other: '其他' }
  return labels[goal] || goal || '营销触达'
}

const getIntentionLabel = (intention) => {
  const labels = { strong: '意向强烈', cultivating: '持续培育', none: '暂无意向', lost: '已流失' }
  return labels[intention] || intention || '持续培育'
}

const filteredVisits = computed(() => {
  let result = visits.value
  if (filterStatus.value) {
    result = result.filter(v => v.status === filterStatus.value)
  }
  if (filterDate.value) {
    const dateStr = filterDate.value.toISOString().split('T')[0]
    result = result.filter(v => v.visitDate && v.visitDate.startsWith(dateStr))
  }
  return result.sort((a, b) => new Date(b.visitDate) - new Date(a.visitDate))
})

onMounted(() => {
  loadVisits()
  const savedViewMode = localStorage.getItem('visitViewMode')
  if (savedViewMode) {
    viewMode.value = savedViewMode
  }
  const selectedCustomer = localStorage.getItem('selectedCustomer')
  if (selectedCustomer) {
    const customer = JSON.parse(selectedCustomer)
    form.value.customerId = customer.id || customer.customerId || ''
    form.value.customerName = customer.name || customer.customerName || ''
    form.value.address = customer.address || ''
    if (customer.longitude) form.value.longitude = String(customer.longitude)
    if (customer.latitude) form.value.latitude = String(customer.latitude)
    if (customer.managerId) form.value.managerId = customer.managerId
    localStorage.removeItem('selectedCustomer')
    showAddForm.value = true
  }
})

const searchCustomers = async (query) => {
  if (!query) return
  try {
    const res = await api.get('/customers/page', { params: { keyword: query, page: 1, pageSize: 20 } })
    if (res.data && res.data.items) {
      customerOptions.value = res.data.items
    }
  } catch (e) {
    customerOptions.value = []
  }
}

const onCustomerChange = (val) => {
  const customer = customerOptions.value.find(c => c.id === val)
  if (customer) {
    form.value.customerName = customer.customerName
    form.value.address = customer.address || ''
    if (customer.longitude) form.value.longitude = String(customer.longitude)
    if (customer.latitude) form.value.latitude = String(customer.latitude)
    if (customer.managerId) form.value.managerId = customer.managerId
  }
}

const getLocation = () => {
  if (!navigator.geolocation) {
    ElMessage.warning('浏览器不支持定位功能')
    return
  }
  locating.value = true
  navigator.geolocation.getCurrentPosition(
    (pos) => {
      form.value.longitude = String(pos.coords.longitude)
      form.value.latitude = String(pos.coords.latitude)
      form.value.address = `${pos.coords.longitude.toFixed(6)}, ${pos.coords.latitude.toFixed(6)}`
      locating.value = false
      ElMessage.success('定位成功')
    },
    (err) => {
      locating.value = false
      ElMessage.error('定位失败：' + err.message)
    },
    { enableHighAccuracy: true, timeout: 10000 }
  )
}

const loadVisits = async () => {
  try {
    const apiResponse = await api.get('/visits', { params: { page: currentPage.value, pageSize: pageSize.value } })
    const data = apiResponse.data
    if (data && data.items && data.items.length > 0) {
      visits.value = data.items.map(v => ({
        ...v,
        customerName: v.customerName || '',
        address: v.address || '',
        content: v.content || '',
        visitMethod: v.visitMethod || 'onsite',
        visitGoal: v.visitGoal || 'marketing',
        customerIntention: v.customerIntention || 'cultivating',
        photos: v.photos || [],
        visitDate: v.visitDate || '',
        status: v.status || 'pending'
      }))
      total.value = data.total
    } else {
      loadMockVisits()
    }
  } catch (error) {
    loadMockVisits()
  }
}

const loadMockVisits = () => {
  visits.value = [
    { id: 1, customerName: '温州科技有限公司', visitDate: '2026-04-28T14:30:00', visitMethod: 'onsite', visitGoal: 'marketing', customerIntention: 'strong', address: '温州市鹿城区科技园区A栋', content: '业务洽谈，讨论新产品合作事宜', photos: [], status: 'completed' },
    { id: 2, customerName: '浙江贸易集团', visitDate: '2026-04-28T10:15:00', visitMethod: 'phone', visitGoal: 'daily_follow_up', customerIntention: 'cultivating', address: '温州市龙湾区商务中心', content: '项目跟进', photos: [], status: 'completed' },
    { id: 3, customerName: '温州制造有限公司', visitDate: '2026-04-29T09:00:00', visitMethod: 'onsite', visitGoal: 'marketing', customerIntention: 'none', address: '温州市瓯海区工业园区', content: '产品演示，准备产品资料', photos: [], status: 'pending' },
    { id: 4, customerName: '华东电子科技', visitDate: '2026-04-29T14:00:00', visitMethod: 'online', visitGoal: 'daily_follow_up', customerIntention: 'cultivating', address: '温州市乐清市电子城', content: '合同签署', photos: [], status: 'pending' },
    { id: 5, customerName: '温州金融服务公司', visitDate: '2026-04-30T10:30:00', visitMethod: 'onsite', visitGoal: 'other', customerIntention: 'lost', address: '温州市鹿城区金融街', content: '财务审计', photos: [], status: 'pending' }
  ]
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' })
}

const getStatusType = (status) => {
  const types = { pending: 'warning', in_progress: 'info', completed: 'success', cancelled: 'danger' }
  return types[status] || 'info'
}

const getStatusLabel = (status) => {
  const labels = { pending: '待拜访', in_progress: '跟进中', completed: '已完成', cancelled: '已取消' }
  return labels[status] || status
}

const openAddForm = () => {
  isEditing.value = false
  form.value = getDefaultForm()
  fileList.value = []
  showAddForm.value = true
}

const closeForm = () => {
  showAddForm.value = false
  isEditing.value = false
  form.value = getDefaultForm()
  fileList.value = []
}

const saveVisit = async () => {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch {
    ElMessage.error('请填写必填项')
    return
  }

  if (form.value.visitMethod === 'onsite' && fileList.value.length === 0) {
    ElMessage.error('现场拜访至少上传1张照片')
    return
  }

  try {
    const photoUrls = fileList.value.map(f => f.url || f.response?.url || '').filter(Boolean)
    const payload = {
      ...form.value,
      photos: photoUrls,
      status: isEditing.value ? form.value.status : 'pending'
    }
    if (!payload.managerId) {
      const manager = localStorage.getItem('manager')
      if (manager) {
        try { payload.managerId = JSON.parse(manager).userId || JSON.parse(manager).user_id || '' } catch (e) { payload.managerId = '' }
      }
    }
    if (isEditing.value) {
      await api.put(`/visits/${form.value.id}`, payload)
      ElMessage.success('更新成功')
    } else {
      await api.post('/visits', payload)
      ElMessage.success('创建成功')
    }
    closeForm()
    loadVisits()
  } catch (error) {
    ElMessage.error(error.message || '操作失败')
  }
}

const editVisit = (visit) => {
  isEditing.value = true
  form.value = {
    id: visit.id,
    customerId: visit.customerId || '',
    managerId: visit.managerId || '',
    customerName: visit.customerName || '',
    visitMethod: visit.visitMethod || 'onsite',
    visitGoal: visit.visitGoal || 'marketing',
    content: visit.content || '',
    customerIntention: visit.customerIntention || 'cultivating',
    visitDate: visit.visitDate || '',
    address: visit.address || '',
    longitude: visit.longitude ? String(visit.longitude) : '',
    latitude: visit.latitude ? String(visit.latitude) : '',
    photos: visit.photos || [],
    nextVisitDate: visit.nextVisitDate || ''
  }
  fileList.value = (visit.photos || []).map((url, idx) => ({ name: `photo-${idx}`, url }))
  showAddForm.value = true
}

const deleteVisit = async (id) => {
  try {
    await api.delete(`/visits/${id}`)
    visits.value = visits.value.filter(v => v.id !== id)
    ElMessage.success('删除成功')
  } catch (error) {
    ElMessage.error(error.message || '删除失败')
  }
}

const completeVisit = async (id) => {
  const visit = visits.value.find(v => v.id === id)
  if (visit) {
    visit.status = 'completed'
    try {
      await api.put(`/visits/${id}`, visit)
      ElMessage.success('拜访已完成')
    } catch (error) {
      ElMessage.error(error.message || '操作失败')
    }
  }
}

const resetFilter = () => {
  filterStatus.value = ''
  filterDate.value = ''
}
</script>

<style scoped>
.main-content { flex: 1; display: flex; flex-direction: column; overflow-y: auto; }
.header { background: white; padding: 20px 30px; display: flex; justify-content: space-between; align-items: center; box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05); position: sticky; top: 0; z-index: 20; }
.header h1 { font-size: 24px; color: #333; }
.header-actions { display: flex; align-items: center; gap: 15px; }
.view-switcher { display: flex; background: #f5f7fa; border-radius: 8px; padding: 4px; }
.view-switcher .el-button { border: none; background: transparent; margin: 0; padding: 8px 16px; border-radius: 6px; transition: all 0.2s ease; }
.view-switcher .el-button:hover { background: #e8eaed; }
.view-switcher .el-button.active { background: white; color: #667eea; box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1); }
.filter-bar { background: white; padding: 15px 30px; display: flex; gap: 15px; align-items: center; border-bottom: 1px solid #eee; position: sticky; top: 72px; z-index: 19; box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06); }
.filter-bar .el-select { width: 200px; }
.visits-container { flex: 1; transition: all 0.25s ease; }
.visits-container.list .visits-list { display: block; }
.visits-container.card .visits-list { display: grid; }
.visits-list { flex: 1; padding: 20px 30px; gap: 20px; align-content: start; }
.visit-item { transition: all 0.25s ease; }
.visit-card { background: white; border-radius: 12px; padding: 20px; box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05); border-left: 4px solid #f57c00; }
.visit-card.completed { border-left-color: #2e7d32; opacity: 0.8; }
.visit-row { background: white; border-radius: 8px; padding: 16px 20px; box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04); border-bottom: 1px solid #eee; display: flex; align-items: center; gap: 20px; }
.visit-row.completed { opacity: 0.7; }
.visit-row .visit-header { flex: 1; margin-bottom: 0; }
.visit-row .visit-body { flex: 2; margin-bottom: 0; display: flex; gap: 24px; }
.visit-row .visit-body .info-row { margin-bottom: 0; }
.visit-row .visit-photos { display: none; }
.visit-row .visit-actions { margin-bottom: 0; }
.visit-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 15px; }
.header-tags { display: flex; gap: 6px; }
.customer-info { display: flex; align-items: center; gap: 12px; }
.customer-icon { width: 45px; height: 45px; background: #e3f2fd; border-radius: 8px; display: flex; align-items: center; justify-content: center; color: #1976d2; }
.customer-name { display: block; font-weight: bold; color: #333; }
.visit-date { display: block; font-size: 12px; color: #888; margin-top: 4px; }
.visit-body { margin-bottom: 15px; }
.info-row { display: flex; align-items: center; gap: 8px; color: #666; margin-bottom: 8px; font-size: 14px; }
.visit-photos { display: flex; gap: 8px; align-items: center; margin-bottom: 15px; }
.photo-thumb { width: 60px; height: 60px; border-radius: 6px; cursor: pointer; }
.photo-more { font-size: 12px; color: #999; }
.visit-actions { display: flex; gap: 10px; }
.empty-state { flex: 1; display: flex; flex-direction: column; align-items: center; justify-content: center; color: #999; }
.empty-icon { width: 80px; height: 80px; background: #f5f7fa; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 40px; margin-bottom: 20px; }
.modal-overlay { position: fixed; top: 0; left: 0; right: 0; bottom: 0; background: rgba(0, 0, 0, 0.5); display: flex; align-items: center; justify-content: center; z-index: 1000; }
.visit-form-modal { width: 620px; max-height: 85vh; }
.visit-form-modal.mobile { width: 95%; }
.modal-content { background: white; border-radius: 12px; overflow: hidden; box-shadow: 0 10px 40px rgba(0, 0, 0, 0.2); display: flex; flex-direction: column; max-height: 85vh; }
.modal-header { padding: 20px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; display: flex; justify-content: space-between; align-items: center; flex-shrink: 0; }
.modal-header h3 { margin: 0; }
.modal-body { padding: 20px; overflow-y: auto; flex: 1; }
.modal-footer { padding: 15px 20px; border-top: 1px solid #eee; display: flex; justify-content: flex-end; gap: 10px; flex-shrink: 0; }
.form-tip { font-size: 12px; color: #999; margin-top: 4px; }

@media (min-width: 1366px) {
  .visits-container.card .visits-list { grid-template-columns: repeat(2, 1fr); }
}
@media (min-width: 1600px) {
  .visits-container.card .visits-list { grid-template-columns: repeat(3, 1fr); }
}
@media (min-width: 1920px) {
  .visits-container.card .visits-list { grid-template-columns: repeat(4, 1fr); }
}
@media (max-width: 768px) {
  .header.mobile { padding: 12px 16px; }
  .header.mobile h1 { font-size: 18px; }
  .header-actions { gap: 10px; }
  .view-switcher .el-button { padding: 6px 12px; }
  .filter-bar.mobile { flex-wrap: wrap; padding: 12px 16px; gap: 10px; }
  .filter-bar.mobile .el-select { width: 100%; }
  .visits-container.card .visits-list,
  .visits-container.list .visits-list { grid-template-columns: 1fr; display: grid; padding: 12px 16px; gap: 12px; }
  .visit-card.mobile,
  .visit-row.mobile { padding: 14px; }
  .visit-row.mobile { flex-direction: column; align-items: flex-start; }
  .visit-row.mobile .visit-header { margin-bottom: 12px; }
  .visit-row.mobile .visit-body { flex-direction: column; gap: 8px; margin-bottom: 12px; }
  .visit-row.mobile .visit-photos { display: flex; }
  .visit-actions.mobile { flex-wrap: wrap; }
  .header-tags { flex-wrap: wrap; }
}
</style>
