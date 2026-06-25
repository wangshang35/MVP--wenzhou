<template>
  <div class="mobile-template-preview">
    <div class="preview-top-bar">
      <van-icon name="arrow-left" size="20" @click="goBack" color="var(--text-primary)" />
      <span class="top-title">{{ templateData.name || '模板预览' }}</span>
      <div class="top-actions">
        <van-button-group size="mini">
          <van-button
            :type="previewMode === 'pc' ? 'primary' : 'default'"
            @click="previewMode = 'pc'"
          >PC端</van-button>
          <van-button
            :type="previewMode === 'mobile' ? 'primary' : 'default'"
            @click="previewMode = 'mobile'"
          >移动端</van-button>
        </van-button-group>
      </div>
    </div>

    <div class="preview-body">
      <div class="mode-toggle-bar">
        <van-switch v-model="interactiveMode" size="20" />
        <span class="mode-label">{{ interactiveMode ? '交互测试' : '纯预览' }}</span>
        <van-button
          v-if="interactiveMode"
          size="mini"
          type="primary"
          round
          @click="validateForm"
        >验证表单</van-button>
      </div>

      <div class="form-container" :class="{ 'mobile-mode': previewMode === 'mobile' }">
        <div class="form-header">
          <h2>{{ templateData.name }}</h2>
          <p v-if="templateData.description">{{ templateData.description }}</p>
        </div>

        <div class="form-fields">
          <template v-for="field in visibleFields" :key="field.fieldKey">
            <div class="form-field" :style="{ width: previewMode === 'mobile' ? '100%' : (field.colSpan || 24) / 24 * 100 + '%' }">
              <div class="field-label-row">
                <span v-if="field.required && interactiveMode" class="required-star">*</span>
                <span class="field-label">{{ field.label }}</span>
              </div>

              <template v-if="field.fieldType === 'text'">
                <van-field
                  v-model="formData[field.fieldKey]"
                  :placeholder="field.placeholder"
                  :disabled="field.disabled || !interactiveMode"
                  clearable
                />
              </template>

              <template v-else-if="field.fieldType === 'textarea'">
                <van-field
                  v-model="formData[field.fieldKey]"
                  type="textarea"
                  :rows="3"
                  :placeholder="field.placeholder"
                  :disabled="field.disabled || !interactiveMode"
                  autosize
                />
              </template>

              <template v-else-if="field.fieldType === 'select'">
                <van-field
                  v-model="formData[field.fieldKey + '_label']"
                  is-link
                  readonly
                  :placeholder="field.placeholder"
                  :disabled="field.disabled || !interactiveMode"
                  @click="openSelectPicker(field)"
                />
              </template>

              <template v-else-if="field.fieldType === 'date'">
                <van-field
                  v-model="formData[field.fieldKey]"
                  is-link
                  readonly
                  :placeholder="field.placeholder"
                  :disabled="field.disabled || !interactiveMode"
                  @click="openDatePicker(field)"
                />
              </template>

              <template v-else-if="field.fieldType === 'radio'">
                <van-radio-group
                  v-model="formData[field.fieldKey]"
                  :disabled="field.disabled || !interactiveMode"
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
                  :disabled="field.disabled || !interactiveMode"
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
                  :disabled="field.disabled || !interactiveMode"
                />
              </template>

              <template v-else-if="field.fieldType === 'upload'">
                <div class="upload-placeholder" :class="{ disabled: !interactiveMode }">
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
                  :disabled="field.disabled || !interactiveMode"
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

      <div class="data-panel" v-if="interactiveMode">
        <div class="panel-header" @click="showDataPanel = !showDataPanel">
          <span>表单数据</span>
          <van-icon :name="showDataPanel ? 'arrow-up' : 'arrow-down'" size="14" />
        </div>
        <div class="panel-body" v-if="showDataPanel">
          <pre class="data-preview">{{ JSON.stringify(formData, null, 2) }}</pre>
        </div>
        <div class="validation-section" v-if="validationErrors.length > 0">
          <div class="validation-title">
            <van-icon name="warning-o" size="14" color="var(--danger-color)" />
            <span>验证错误 ({{ validationErrors.length }})</span>
          </div>
          <div v-for="(err, i) in validationErrors" :key="i" class="error-item">
            <van-icon name="close" size="12" color="var(--danger-color)" />
            <span>{{ err }}</span>
          </div>
        </div>
        <div class="validation-section" v-else-if="validated">
          <div class="validation-title success">
            <van-icon name="checked" size="14" color="var(--success-color)" />
            <span>所有字段验证通过</span>
          </div>
        </div>
      </div>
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
import { showToast } from 'vant'
import api from '../../utils/api.js'

var router = useRouter()
var route = useRoute()

var previewMode = ref('mobile')
var interactiveMode = ref(false)
var templateData = ref({ name: '', description: '', fields: [], layout: 'double' })
var formData = ref({})
var validationErrors = ref([])
var validated = ref(false)
var showDataPanel = ref(true)

var showSelectPicker = ref(false)
var showDatePicker = ref(false)
var showCascaderPicker = ref(false)
var currentPickerField = ref(null)
var currentPickerOptions = ref([])
var currentCascaderOptions = ref([])
var datePickerValue = ref(['2026', '01', '01'])

var visibleFields = computed(function() {
  return (templateData.value.fields || [])
    .filter(function(f) { return !f.hidden })
    .sort(function(a, b) { return (a.sortOrder || 0) - (b.sortOrder || 0) })
})

onMounted(function() {
  loadTemplate()
})

async function loadTemplate() {
  var id = route.params.id
  if (!id) return

  var cached = localStorage.getItem('previewTemplateData')
  if (!cached) {
    cached = localStorage.getItem('designerTemplateData')
  }
  if (cached) {
    try {
      templateData.value = JSON.parse(cached)
      initFormData()
      localStorage.removeItem('previewTemplateData')
      localStorage.removeItem('designerTemplateData')
      return
    } catch (e) {
      // ignore
    }
  }

  try {
    var data = await api.get('/templates/' + id)
    templateData.value = data
    initFormData()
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

function openSelectPicker(field) {
  if (!interactiveMode.value || field.disabled) return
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
  if (!interactiveMode.value || field.disabled) return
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
  if (!interactiveMode.value || field.disabled) return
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

function validateForm() {
  var errors = []
  ;(templateData.value.fields || []).forEach(function(f) {
    if (f.hidden) return
    var val = formData.value[f.fieldKey]
    if (f.required) {
      if (val === '' || val === null || val === undefined || (Array.isArray(val) && val.length === 0)) {
        errors.push(f.label + ' 为必填项')
        return
      }
    }
    if (f.fieldType === 'text' || f.fieldType === 'textarea') {
      if (val && f.validation && f.validation.maxLength && val.length > f.validation.maxLength) {
        errors.push(f.label + ' 不能超过' + f.validation.maxLength + '个字符')
      }
      if (val && f.validation && f.validation.pattern) {
        try {
          if (!new RegExp(f.validation.pattern).test(val)) {
            errors.push(f.validation.message || f.label + ' 格式不正确')
          }
        } catch (e) {
          // ignore
        }
      }
    }
    if (f.fieldType === 'number') {
      if (val !== '' && val !== null && val !== undefined) {
        var numVal = Number(val)
        if (f.validation && f.validation.min !== null && f.validation.min !== undefined && f.validation.min !== '' && numVal < Number(f.validation.min)) {
          errors.push(f.validation.message || f.label + ' 不能小于' + f.validation.min)
        }
        if (f.validation && f.validation.max !== null && f.validation.max !== undefined && f.validation.max !== '' && numVal > Number(f.validation.max)) {
          errors.push(f.validation.message || f.label + ' 不能大于' + f.validation.max)
        }
      }
    }
  })
  validationErrors.value = errors
  validated.value = true
  if (errors.length === 0) {
    showToast('表单验证通过')
  } else {
    showToast('发现 ' + errors.length + ' 个验证错误')
  }
}

function goBack() {
  router.back()
}
</script>

<style scoped>
.mobile-template-preview {
  min-height: 100%;
  background: var(--bg-color);
  display: flex;
  flex-direction: column;
}

.preview-top-bar {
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

.top-actions {
  flex-shrink: 0;
}

.preview-body {
  flex: 1;
  padding: 12px 16px;
  padding-bottom: 80px;
}

.mode-toggle-bar {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
  padding: 10px 14px;
  background: var(--card-bg);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-sm);
}

.mode-label {
  font-size: var(--font-sm);
  color: var(--text-secondary);
  flex: 1;
}

.form-container {
  background: var(--card-bg);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-sm);
  padding: 20px 16px;
}

.form-container.mobile-mode {
  padding: 16px 12px;
}

.form-header {
  margin-bottom: 20px;
}

.form-header h2 {
  font-size: var(--font-lg);
  color: var(--text-primary);
  margin: 0 0 6px;
}

.form-header p {
  font-size: var(--font-sm);
  color: var(--text-secondary);
  margin: 0;
}

.form-fields {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.form-field {
  box-sizing: border-box;
  padding: 0;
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

.data-panel {
  margin-top: 12px;
  background: var(--card-bg);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-sm);
  overflow: hidden;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 14px;
  font-size: var(--font-sm);
  font-weight: 600;
  color: var(--text-primary);
  cursor: pointer;
}

.panel-body {
  padding: 0 14px 12px;
}

.data-preview {
  font-size: 11px;
  background: var(--bg-color);
  padding: 10px;
  border-radius: var(--radius-sm);
  color: var(--text-primary);
  max-height: 200px;
  overflow-y: auto;
  white-space: pre-wrap;
  word-break: break-all;
  margin: 0;
  font-family: monospace;
}

.validation-section {
  padding: 10px 14px;
  border-top: 1px solid var(--divider-color);
}

.validation-title {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: var(--font-sm);
  color: var(--danger-color);
  font-weight: 500;
  margin-bottom: 6px;
}

.validation-title.success {
  color: var(--success-color);
}

.error-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: var(--font-xs);
  color: var(--danger-color);
  margin-bottom: 4px;
}
</style>
