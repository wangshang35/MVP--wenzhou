<template>
  <div class="mobile-template-filing">
    <div class="filing-top-bar">
      <van-icon name="arrow-left" size="20" @click="goBack" color="var(--text-primary)" />
      <span class="top-title">{{ templateData.name || '客户建档' }}</span>
    </div>

    <div class="filing-body">
      <div class="prefill-banner" v-if="hasPrefillData">
        <van-icon name="info-o" size="16" />
        <span>已自动带入客户基础信息，请补充完善其他内容</span>
      </div>

      <div class="customer-card" v-if="customerInfo">
        <div class="card-title">
          <van-icon name="shop-o" size="18" color="var(--primary-color)" />
          <span class="customer-name">{{ customerInfo.name }}</span>
          <van-tag :type="customerInfo.type === 'bank' ? 'success' : 'warning'" size="small" round>
            {{ customerInfo.type === 'bank' ? '本行客户' : '行外客户' }}
          </van-tag>
        </div>
        <div class="card-details">
          <div class="detail-row" v-if="customerInfo.address">
            <van-icon name="location-o" size="14" color="var(--text-hint)" />
            <span>{{ customerInfo.address }}</span>
          </div>
          <div class="detail-row" v-if="customerInfo.contact && customerInfo.contact.name">
            <van-icon name="contact" size="14" color="var(--text-hint)" />
            <span>{{ customerInfo.contact.name }}</span>
          </div>
          <div class="detail-row" v-if="customerInfo.contact && customerInfo.contact.phone">
            <van-icon name="phone-o" size="14" color="var(--text-hint)" />
            <span>{{ customerInfo.contact.phone }}</span>
          </div>
        </div>
      </div>

      <div class="progress-card">
        <div class="progress-header">
          <span class="progress-title">建档进度</span>
          <span class="progress-text">{{ filledFieldCount }} / {{ visibleFields.length }}</span>
        </div>
        <van-progress
          :percentage="fillProgress"
          :stroke-width="8"
          :color="fillProgress === 100 ? 'var(--success-color)' : 'var(--primary-color)'"
          :show-pivot="false"
        />
        <div class="progress-meta">
          <span>必填 {{ requiredFieldCount }} 个</span>
          <span>已填 {{ filledFieldCount }} 个</span>
        </div>
      </div>

      <div class="form-card">
        <div class="form-card-header">
          <h3>{{ templateData.name }}</h3>
          <van-tag v-if="templateData.description" type="default" size="small">{{ templateData.description }}</van-tag>
        </div>

        <div class="form-fields">
          <template v-for="field in visibleFields" :key="field.fieldKey">
            <div class="form-field">
              <div class="field-label-row">
                <span v-if="field.required" class="required-star">*</span>
                <span class="field-label">{{ field.label }}</span>
              </div>

              <template v-if="field.fieldType === 'text'">
                <van-field
                  v-model="formData[field.fieldKey]"
                  :placeholder="field.placeholder"
                  :disabled="field.disabled"
                  clearable
                />
              </template>

              <template v-else-if="field.fieldType === 'textarea'">
                <van-field
                  v-model="formData[field.fieldKey]"
                  type="textarea"
                  :rows="3"
                  :placeholder="field.placeholder"
                  :disabled="field.disabled"
                  autosize
                />
              </template>

              <template v-else-if="field.fieldType === 'select'">
                <van-field
                  v-model="formData[field.fieldKey + '_label']"
                  is-link
                  readonly
                  :placeholder="field.placeholder"
                  :disabled="field.disabled"
                  @click="openSelectPicker(field)"
                />
              </template>

              <template v-else-if="field.fieldType === 'date'">
                <van-field
                  v-model="formData[field.fieldKey]"
                  is-link
                  readonly
                  :placeholder="field.placeholder"
                  :disabled="field.disabled"
                  @click="openDatePicker(field)"
                />
              </template>

              <template v-else-if="field.fieldType === 'radio'">
                <van-radio-group
                  v-model="formData[field.fieldKey]"
                  :disabled="field.disabled"
                  direction="horizontal"
                >
                  <van-radio
                    v-for="opt in field.options"
                    :key="opt.value"
                    :name="opt.value"
                  >{{ opt.label }}</van-radio>
                </van-radio-group>
              </template>

              <template v-else-if="field.fieldType === 'checkbox'">
                <van-checkbox-group
                  v-model="formData[field.fieldKey]"
                  :disabled="field.disabled"
                  direction="horizontal"
                >
                  <van-checkbox
                    v-for="opt in field.options"
                    :key="opt.value"
                    :name="opt.value"
                    shape="square"
                  >{{ opt.label }}</van-checkbox>
                </van-checkbox-group>
              </template>

              <template v-else-if="field.fieldType === 'number'">
                <van-field
                  v-model="formData[field.fieldKey]"
                  type="digit"
                  :placeholder="field.placeholder"
                  :disabled="field.disabled"
                />
              </template>

              <template v-else-if="field.fieldType === 'upload'">
                <div class="upload-placeholder" :class="{ disabled: field.disabled }">
                  <van-icon name="photograph" size="24" />
                  <span>点击上传</span>
                </div>
              </template>

              <template v-else-if="field.fieldType === 'cascader'">
                <van-field
                  v-model="formData[field.fieldKey + '_label']"
                  is-link
                  readonly
                  :placeholder="field.placeholder"
                  :disabled="field.disabled"
                  @click="openCascaderPicker(field)"
                />
              </template>
            </div>
          </template>
        </div>

        <div class="empty-fields" v-if="visibleFields.length === 0">
          <van-icon name="orders-o" size="40" color="var(--text-hint)" />
          <span>暂无表单字段</span>
        </div>
      </div>
    </div>

    <div class="bottom-action-bar">
      <van-button
        plain
        type="primary"
        round
        @click="saveDraft"
        class="action-btn"
      >保存草稿</van-button>
      <van-button
        type="primary"
        round
        @click="submitFiling"
        class="action-btn"
      >提交建档</van-button>
    </div>

    <van-popup v-model:show="showSelectPicker" position="bottom" round>
      <van-picker
        :columns="currentPickerOptions"
        @confirm="onSelectConfirm"
        @cancel="showSelectPicker = false"
        title="选择"
      />
    </van-popup>

    <van-popup v-model:show="showDatePicker" position="bottom" round>
      <van-date-picker
        v-model="datePickerValue"
        title="选择日期"
        @confirm="onDateConfirm"
        @cancel="showDatePicker = false"
      />
    </van-popup>

    <van-popup v-model:show="showCascaderPicker" position="bottom" round>
      <van-picker
        :columns="currentCascaderOptions"
        @confirm="onCascaderConfirm"
        @cancel="showCascaderPicker = false"
        title="级联选择"
      />
    </van-popup>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { showToast, showConfirmDialog } from 'vant'
import api from '../../utils/api.js'

var router = useRouter()
var route = useRoute()

var templateData = ref({ name: '', description: '', fields: [], layout: 'double', version: 1, prefillMapping: {} })
var formData = ref({})
var customerInfo = ref(null)
var prefillData = ref({})

var showSelectPicker = ref(false)
var showDatePicker = ref(false)
var showCascaderPicker = ref(false)
var currentPickerField = ref(null)
var currentPickerOptions = ref([])
var currentCascaderOptions = ref([])
var datePickerValue = ref(['2026', '01', '01'])

var hasPrefillData = computed(function() {
  return Object.keys(prefillData.value).length > 0
})

var visibleFields = computed(function() {
  return (templateData.value.fields || [])
    .filter(function(f) { return !f.hidden })
    .sort(function(a, b) { return (a.sortOrder || 0) - (b.sortOrder || 0) })
})

var requiredFieldCount = computed(function() {
  return visibleFields.value.filter(function(f) { return f.required }).length
})

var filledFieldCount = computed(function() {
  return visibleFields.value.filter(function(f) {
    var val = formData.value[f.fieldKey]
    return val !== '' && val !== null && val !== undefined && !(Array.isArray(val) && val.length === 0)
  }).length
})

var fillProgress = computed(function() {
  if (visibleFields.value.length === 0) return 0
  return Math.round(filledFieldCount.value / visibleFields.value.length * 100)
})

onMounted(function() {
  loadCustomerFromStorage()
  loadTemplate()
})

function loadCustomerFromStorage() {
  try {
    var stored = localStorage.getItem('filingCustomer')
    if (stored) {
      customerInfo.value = JSON.parse(stored)
      prefillData.value = customerInfo.value
      localStorage.removeItem('filingCustomer')
    }
  } catch (e) {
    // ignore
  }
}

async function loadTemplate() {
  var id = route.params.id
  if (!id) return
  try {
    var data = await api.get('/templates/' + id)
    templateData.value = data
    initFormData()
    applyPrefill()
  } catch (e) {
    showToast('加载模板失败')
  }
}

function initFormData() {
  var data = {}
  ;(templateData.value.fields || []).forEach(function(f) {
    if (f.fieldType === 'checkbox') {
      data[f.fieldKey] = f.defaultValue ? [f.defaultValue] : []
    } else {
      data[f.fieldKey] = f.defaultValue !== null && f.defaultValue !== undefined ? f.defaultValue : ''
    }
    if (f.fieldType === 'select' || f.fieldType === 'cascader') {
      data[f.fieldKey + '_label'] = ''
    }
  })
  formData.value = data
}

function applyPrefill() {
  if (!prefillData.value || !templateData.value.prefillMapping) return
  var mapping = templateData.value.prefillMapping
  Object.keys(mapping).forEach(function(fieldKey) {
    var sourcePath = mapping[fieldKey]
    var value = getNestedValue(prefillData.value, sourcePath)
    if (value !== undefined && value !== null) {
      formData.value[fieldKey] = value
    }
  })
}

function getNestedValue(obj, path) {
  if (!obj || !path) return undefined
  var keys = path.split('.')
  var current = obj
  for (var i = 0; i < keys.length; i++) {
    if (current === null || current === undefined) return undefined
    current = current[keys[i]]
  }
  return current
}

function openSelectPicker(field) {
  if (field.disabled) return
  currentPickerField.value = field
  currentPickerOptions.value = (field.options || []).map(function(opt) {
    return { text: opt.label, value: opt.value }
  })
  showSelectPicker.value = true
}

function onSelectConfirm(value) {
  if (currentPickerField.value) {
    var key = currentPickerField.value.fieldKey
    formData.value[key] = value.selectedOptions[0].value
    formData.value[key + '_label'] = value.selectedOptions[0].text
  }
  showSelectPicker.value = false
}

function openDatePicker(field) {
  if (field.disabled) return
  currentPickerField.value = field
  var current = formData.value[field.fieldKey]
  if (current) {
    var parts = current.split('-')
    if (parts.length === 3) {
      datePickerValue.value = parts
    }
  }
  showDatePicker.value = true
}

function onDateConfirm(value) {
  if (currentPickerField.value) {
    formData.value[currentPickerField.value.fieldKey] = value[0] + '-' + value[1] + '-' + value[2]
  }
  showDatePicker.value = false
}

function openCascaderPicker(field) {
  if (field.disabled) return
  currentPickerField.value = field
  currentCascaderOptions.value = (field.options || []).map(function(opt) {
    return { text: opt.label, value: opt.value }
  })
  showCascaderPicker.value = true
}

function onCascaderConfirm(value) {
  if (currentPickerField.value) {
    var key = currentPickerField.value.fieldKey
    formData.value[key] = value.selectedOptions[0].value
    formData.value[key + '_label'] = value.selectedOptions[0].text
  }
  showCascaderPicker.value = false
}

async function saveDraft() {
  var payload = {
    templateId: templateData.value.id,
    templateCode: templateData.value.code,
    templateName: templateData.value.name,
    templateVersion: templateData.value.version,
    customerId: customerInfo.value ? customerInfo.value.id : null,
    customerName: customerInfo.value ? customerInfo.value.name : '',
    customerType: customerInfo.value ? customerInfo.value.type : null,
    formData: formData.value,
    prefillData: prefillData.value
  }
  try {
    await api.post('/templates/records/filings', payload)
    showToast('草稿已保存')
  } catch (e) {
    showToast(e.message || '保存失败')
  }
}

function submitFiling() {
  var missingRequired = visibleFields.value.filter(function(f) {
    if (!f.required) return false
    var val = formData.value[f.fieldKey]
    return val === '' || val === null || val === undefined || (Array.isArray(val) && val.length === 0)
  })
  if (missingRequired.length > 0) {
    showToast('请完善必填字段：' + missingRequired[0].label)
    return
  }
  showConfirmDialog({
    title: '提交确认',
    message: '确认提交建档信息？提交后不可修改。'
  }).then(function() {
    doSubmit()
  }).catch(function() {})
}

async function doSubmit() {
  var payload = {
    templateId: templateData.value.id,
    templateCode: templateData.value.code,
    templateName: templateData.value.name,
    templateVersion: templateData.value.version,
    customerId: customerInfo.value ? customerInfo.value.id : null,
    customerName: customerInfo.value ? customerInfo.value.name : '',
    customerType: customerInfo.value ? customerInfo.value.type : null,
    formData: formData.value,
    prefillData: prefillData.value
  }
  try {
    var record = await api.post('/templates/records/filings', payload)
    await api.put('/templates/records/filings/' + record.id + '/submit')
    showToast('建档提交成功')
    router.push('/m/templates')
  } catch (e) {
    showToast(e.message || '提交失败')
  }
}

function goBack() {
  router.back()
}
</script>

<style scoped>
.mobile-template-filing {
  min-height: 100%;
  background: var(--bg-color);
  display: flex;
  flex-direction: column;
}

.filing-top-bar {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 16px;
  background: var(--card-bg);
  box-shadow: var(--shadow-sm);
  z-index: 10;
}

.top-title {
  font-size: var(--font-md);
  font-weight: 600;
  color: var(--text-primary);
  flex: 1;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.filing-body {
  flex: 1;
  padding: 12px 16px 100px;
}

.prefill-banner {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 14px;
  background: var(--primary-bg);
  border-radius: var(--radius-md);
  margin-bottom: 12px;
  color: var(--primary-color);
  font-size: var(--font-sm);
}

.customer-card {
  background: var(--card-bg);
  border-radius: var(--radius-md);
  padding: 14px 16px;
  margin-bottom: 12px;
  box-shadow: var(--shadow-sm);
}

.card-title {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 10px;
}

.customer-name {
  font-size: var(--font-md);
  font-weight: 600;
  color: var(--text-primary);
  flex: 1;
}

.card-details {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.detail-row {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: var(--font-sm);
  color: var(--text-secondary);
}

.progress-card {
  background: var(--card-bg);
  border-radius: var(--radius-md);
  padding: 14px 16px;
  margin-bottom: 12px;
  box-shadow: var(--shadow-sm);
}

.progress-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.progress-title {
  font-size: var(--font-sm);
  font-weight: 600;
  color: var(--text-primary);
}

.progress-text {
  font-size: var(--font-sm);
  color: var(--primary-color);
  font-weight: 600;
}

.progress-meta {
  display: flex;
  justify-content: space-between;
  margin-top: 8px;
  font-size: var(--font-xs);
  color: var(--text-hint);
}

.form-card {
  background: var(--card-bg);
  border-radius: var(--radius-md);
  padding: 16px;
  box-shadow: var(--shadow-sm);
}

.form-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--divider-color);
}

.form-card-header h3 {
  margin: 0;
  font-size: var(--font-md);
  color: var(--text-primary);
}

.form-fields {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.form-field {
  box-sizing: border-box;
}

.field-label-row {
  display: flex;
  align-items: center;
  gap: 2px;
  margin-bottom: 6px;
}

.required-star {
  color: var(--danger-color);
  font-size: var(--font-md);
  font-weight: 700;
}

.field-label {
  font-size: var(--font-sm);
  font-weight: 500;
  color: var(--text-primary);
}

.form-field :deep(.van-field) {
  padding: 8px 12px;
  background: var(--bg-color);
  border-radius: var(--radius-sm);
}

.form-field :deep(.van-radio-group),
.form-field :deep(.van-checkbox-group) {
  padding: 8px 0;
}

.form-field :deep(.van-radio),
.form-field :deep(.van-checkbox) {
  margin-bottom: 6px;
}

.upload-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 80px;
  border: 1px dashed var(--border-color);
  border-radius: var(--radius-sm);
  color: var(--text-hint);
  gap: 4px;
  font-size: var(--font-xs);
  cursor: pointer;
  background: var(--bg-color);
}

.upload-placeholder.disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.empty-fields {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 0;
  color: var(--text-hint);
  font-size: var(--font-sm);
  gap: 8px;
}

.bottom-action-bar {
  position: fixed;
  bottom: 50px;
  left: 0;
  right: 0;
  display: flex;
  gap: 10px;
  padding: 12px 16px;
  background: var(--card-bg);
  box-shadow: 0 -2px 8px rgba(0, 0, 0, 0.08);
  z-index: 50;
  padding-bottom: calc(12px + env(safe-area-inset-bottom));
}

.action-btn {
  flex: 1;
  min-width: 0;
  height: 40px;
}
</style>
