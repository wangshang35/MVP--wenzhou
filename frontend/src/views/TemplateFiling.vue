<template>
  <div class="page-container">
    <main class="main-content">
      <header class="header">
        <div class="header-left">
          <el-button @click="goBack">
            <el-icon><component :is="ArrowLeft" /></el-icon>
            返回
          </el-button>
          <h1>{{ templateData.name || '客户建档' }}</h1>
        </div>
        <div class="header-right">
          <el-button @click="saveDraft">保存草稿</el-button>
          <el-button type="primary" @click="submitFiling">
            <el-icon><component :is="Check" /></el-icon>
            提交建档
          </el-button>
        </div>
      </header>

      <div class="filing-body">
        <div class="filing-form-area">
          <div class="prefill-banner" v-if="hasPrefillData">
            <el-icon><component :is="InfoFilled" /></el-icon>
            <span>已自动带入客户基础信息，请补充完善其他内容</span>
          </div>

          <div class="form-card">
            <div class="form-card-header">
              <h3>{{ templateData.name }}</h3>
              <el-tag v-if="templateData.description" type="info" size="small">{{ templateData.description }}</el-tag>
            </div>
            <el-form ref="formRef" :model="formData" label-position="top" size="default">
              <div class="form-fields" :class="{ double: templateData.layout === 'double' }">
                <template v-for="field in visibleFields" :key="field.fieldKey">
                  <div class="form-field" :style="{ width: (field.colSpan || 24) / 24 * 100 + '%' }">
                    <el-form-item
                      :label="field.label"
                      :prop="field.fieldKey"
                      :rules="getFieldRules(field)"
                    >
                      <template v-if="field.fieldType === 'text'">
                        <el-input v-model="formData[field.fieldKey]" :placeholder="field.placeholder" :disabled="field.disabled" />
                      </template>
                      <template v-else-if="field.fieldType === 'textarea'">
                        <el-input v-model="formData[field.fieldKey]" type="textarea" :rows="3" :placeholder="field.placeholder" :disabled="field.disabled" />
                      </template>
                      <template v-else-if="field.fieldType === 'select'">
                        <el-select v-model="formData[field.fieldKey]" :placeholder="field.placeholder" :disabled="field.disabled" style="width: 100%;">
                          <el-option v-for="opt in field.options" :key="opt.value" :label="opt.label" :value="opt.value" />
                        </el-select>
                      </template>
                      <template v-else-if="field.fieldType === 'date'">
                        <el-date-picker v-model="formData[field.fieldKey]" type="date" :placeholder="field.placeholder" :disabled="field.disabled" style="width: 100%;" value-format="YYYY-MM-DD" />
                      </template>
                      <template v-else-if="field.fieldType === 'radio'">
                        <el-radio-group v-model="formData[field.fieldKey]" :disabled="field.disabled">
                          <el-radio v-for="opt in field.options" :key="opt.value" :value="opt.value">{{ opt.label }}</el-radio>
                        </el-radio-group>
                      </template>
                      <template v-else-if="field.fieldType === 'checkbox'">
                        <el-checkbox-group v-model="formData[field.fieldKey]" :disabled="field.disabled">
                          <el-checkbox v-for="opt in field.options" :key="opt.value" :label="opt.value">{{ opt.label }}</el-checkbox>
                        </el-checkbox-group>
                      </template>
                      <template v-else-if="field.fieldType === 'number'">
                        <el-input-number v-model="formData[field.fieldKey]" :placeholder="field.placeholder" :disabled="field.disabled" controls-position="right" style="width: 100%;" />
                      </template>
                      <template v-else-if="field.fieldType === 'upload'">
                        <el-upload action="#" :auto-upload="false" :disabled="field.disabled">
                          <el-button :disabled="field.disabled"><el-icon><component :is="Upload" /></el-icon>点击上传</el-button>
                        </el-upload>
                      </template>
                      <template v-else-if="field.fieldType === 'cascader'">
                        <el-cascader v-model="formData[field.fieldKey]" :options="field.options" :placeholder="field.placeholder" :disabled="field.disabled" style="width: 100%;" />
                      </template>
                    </el-form-item>
                  </div>
                </template>
              </div>
            </el-form>
          </div>
        </div>

        <div class="filing-sidebar">
          <div class="sidebar-card" v-if="customerInfo">
            <h3>客户信息</h3>
            <div class="customer-info">
              <div class="info-row">
                <span class="label">客户名称</span>
                <span class="value">{{ customerInfo.name }}</span>
              </div>
              <div class="info-row">
                <span class="label">客户类型</span>
                <el-tag :type="customerInfo.type === 'bank' ? 'success' : 'warning'" size="small">
                  {{ customerInfo.type === 'bank' ? '本行客户' : '行外客户' }}
                </el-tag>
              </div>
              <div class="info-row" v-if="customerInfo.address">
                <span class="label">地址</span>
                <span class="value">{{ customerInfo.address }}</span>
              </div>
              <div class="info-row" v-if="customerInfo.contact?.name">
                <span class="label">联系人</span>
                <span class="value">{{ customerInfo.contact.name }}</span>
              </div>
              <div class="info-row" v-if="customerInfo.contact?.phone">
                <span class="label">电话</span>
                <span class="value">{{ customerInfo.contact.phone }}</span>
              </div>
            </div>
          </div>

          <div class="sidebar-card">
            <h3>建档信息</h3>
            <div class="filing-info">
              <div class="info-row">
                <span class="label">模板名称</span>
                <span class="value">{{ templateData.name }}</span>
              </div>
              <div class="info-row">
                <span class="label">模板版本</span>
                <span class="value">v{{ templateData.version || 1 }}</span>
              </div>
              <div class="info-row">
                <span class="label">字段数量</span>
                <span class="value">{{ visibleFields.length }} 个</span>
              </div>
              <div class="info-row">
                <span class="label">必填字段</span>
                <span class="value">{{ requiredFieldCount }} 个</span>
              </div>
              <div class="info-row">
                <span class="label">已填字段</span>
                <span class="value">{{ filledFieldCount }} / {{ visibleFields.length }}</span>
              </div>
              <el-progress :percentage="fillProgress" :stroke-width="8" :color="fillProgress === 100 ? '#67c23a' : '#409EFF'" style="margin-top: 8px;" />
            </div>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ArrowLeft, Check, InfoFilled, Upload } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '../utils/api.js'

const router = useRouter()
const route = useRoute()

var templateData = ref({ name: '', description: '', fields: [], layout: 'double', version: 1, prefillMapping: {} })
var formData = ref({})
var customerInfo = ref(null)
var prefillData = ref({})
var formRef = ref(null)

var hasPrefillData = computed(() => Object.keys(prefillData.value).length > 0)

var visibleFields = computed(() => {
  return (templateData.value.fields || []).filter(f => !f.hidden).sort((a, b) => (a.sortOrder || 0) - (b.sortOrder || 0))
})

var requiredFieldCount = computed(() => visibleFields.value.filter(f => f.required).length)

var filledFieldCount = computed(() => {
  return visibleFields.value.filter(f => {
    var val = formData.value[f.fieldKey]
    return val !== '' && val !== null && val !== undefined && !(Array.isArray(val) && val.length === 0)
  }).length
})

var fillProgress = computed(() => {
  if (visibleFields.value.length === 0) return 0
  return Math.round(filledFieldCount.value / visibleFields.value.length * 100)
})

onMounted(() => {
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
  } catch (e) {}
}

function loadTemplate() {
  var id = route.params.id
  if (!id) return
  api.get('/templates/' + id)
    .then(data => { templateData.value = data; initFormData(); applyPrefill() })
    .catch(() => {
      fetch('/api/templates/' + id)
        .then(r => r.json())
        .then(res => { var data = res.data || res; templateData.value = data; initFormData(); applyPrefill() })
        .catch(() => { ElMessage.error('加载模板失败') })
    })
}

function initFormData() {
  var data = {}
  ;(templateData.value.fields || []).forEach(f => {
    if (f.fieldType === 'checkbox') {
      data[f.fieldKey] = f.defaultValue ? [f.defaultValue] : []
    } else {
      data[f.fieldKey] = f.defaultValue !== null && f.defaultValue !== undefined ? f.defaultValue : ''
    }
  })
  formData.value = data
}

function applyPrefill() {
  if (!prefillData.value || !templateData.value.prefillMapping) return
  var mapping = templateData.value.prefillMapping
  Object.keys(mapping).forEach(fieldKey => {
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

function getFieldRules(field) {
  var rules = []
  if (field.required) {
    rules.push({ required: true, message: field.label + '为必填项', trigger: 'blur' })
  }
  if (field.fieldType === 'text' || field.fieldType === 'textarea') {
    if (field.validation?.maxLength) {
      rules.push({ max: field.validation.maxLength, message: field.validation.message || '不能超过' + field.validation.maxLength + '个字符', trigger: 'blur' })
    }
    if (field.validation?.pattern) {
      rules.push({
        pattern: new RegExp(field.validation.pattern),
        message: field.validation.message || '格式不正确',
        trigger: 'blur'
      })
    }
  }
  return rules
}

function saveDraft() {
  var payload = {
    templateId: templateData.value.id,
    templateCode: templateData.value.code,
    templateName: templateData.value.name,
    templateVersion: templateData.value.version,
    customerId: customerInfo.value?.id || null,
    customerName: customerInfo.value?.name || '',
    customerType: customerInfo.value?.type || null,
    formData: formData.value,
    prefillData: prefillData.value
  }
  api.post('/templates/records/filings', payload)
    .then(() => { ElMessage.success('草稿已保存') })
    .catch(() => { ElMessage.error('保存失败') })
}

function submitFiling() {
  if (!formRef.value) return
  formRef.value.validate((valid) => {
    if (!valid) {
      ElMessage.warning('请完善必填字段')
      return
    }
    ElMessageBox.confirm('确认提交建档信息？提交后不可修改。', '提交确认', { type: 'warning' })
      .then(() => {
        var payload = {
          templateId: templateData.value.id,
          templateCode: templateData.value.code,
          templateName: templateData.value.name,
          templateVersion: templateData.value.version,
          customerId: customerInfo.value?.id || null,
          customerName: customerInfo.value?.name || '',
          customerType: customerInfo.value?.type || null,
          formData: formData.value,
          prefillData: prefillData.value
        }
        api.post('/templates/records/filings', payload)
          .then(record => {
            return api.put('/templates/records/filings/' + record.id + '/submit')
          })
          .then(() => {
            ElMessage.success('建档提交成功')
            router.push('/templates')
          })
          .catch(() => { ElMessage.error('提交失败') })
      }).catch(() => {})
  })
}

function goBack() {
  router.back()
}
</script>

<style scoped>
.main-content { flex: 1; display: flex; flex-direction: column; }
.header { background: white; padding: 16px 24px; display: flex; justify-content: space-between; align-items: center; box-shadow: 0 2px 8px rgba(0,0,0,0.05); }
.header-left { display: flex; align-items: center; gap: 12px; }
.header-left h1 { font-size: 20px; color: #333; margin: 0; }
.header-right { display: flex; gap: 10px; }

.filing-body { flex: 1; display: flex; padding: 20px; gap: 20px; overflow-y: auto; }
.filing-form-area { flex: 1; }

.prefill-banner { display: flex; align-items: center; gap: 8px; padding: 12px 16px; background: #ecf5ff; border-radius: 8px; margin-bottom: 16px; color: #409EFF; font-size: 14px; }

.form-card { background: white; border-radius: 12px; box-shadow: 0 2px 8px rgba(0,0,0,0.05); padding: 24px; }
.form-card-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px; padding-bottom: 16px; border-bottom: 1px solid #f0f0f0; }
.form-card-header h3 { margin: 0; font-size: 18px; color: #333; }

.form-fields { display: flex; flex-wrap: wrap; gap: 0 20px; }
.form-field { box-sizing: border-box; padding: 0 0 4px; }

.filing-sidebar { width: 300px; flex-shrink: 0; }
.sidebar-card { background: white; border-radius: 12px; box-shadow: 0 2px 8px rgba(0,0,0,0.05); padding: 20px; margin-bottom: 16px; }
.sidebar-card h3 { font-size: 15px; color: #333; margin: 0 0 16px; }

.info-row { display: flex; justify-content: space-between; align-items: center; padding: 8px 0; border-bottom: 1px solid #f8f8f8; }
.info-row:last-child { border-bottom: none; }
.info-row .label { font-size: 13px; color: #888; }
.info-row .value { font-size: 13px; color: #333; font-weight: 500; text-align: right; max-width: 160px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
</style>
