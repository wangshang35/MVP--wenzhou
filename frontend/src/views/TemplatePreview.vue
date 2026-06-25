<template>
  <div class="page-container">
    <div class="preview-layout">
      <div class="preview-header">
        <div class="header-left">
          <el-button @click="goBack">
            <el-icon><component :is="ArrowLeft" /></el-icon>
            返回
          </el-button>
          <span class="preview-title">{{ templateData.name || '模板预览' }}</span>
        </div>
        <div class="header-center">
          <el-radio-group v-model="previewMode" size="default">
            <el-radio-button value="pc">
              <el-icon><component :is="Monitor" /></el-icon>
              PC端
            </el-radio-button>
            <el-radio-button value="mobile">
              <el-icon><component :is="Iphone" /></el-icon>
              移动端
            </el-radio-button>
          </el-radio-group>
        </div>
        <div class="header-right">
          <el-switch v-model="interactiveMode" active-text="交互测试" inactive-text="纯预览" style="margin-right: 16px;" />
          <el-button type="primary" v-if="interactiveMode" @click="validateForm">
            <el-icon><component :is="Check" /></el-icon>
            验证表单
          </el-button>
        </div>
      </div>

      <div class="preview-body">
        <div class="preview-device" :class="{ mobile: previewMode === 'mobile' }">
          <div class="device-frame" v-if="previewMode === 'mobile'">
            <div class="device-notch"></div>
            <div class="device-screen">
              <div class="form-container mobile">
                <div class="form-header mobile">
                  <h2>{{ templateData.name }}</h2>
                  <p v-if="templateData.description">{{ templateData.description }}</p>
                </div>
                <el-form :model="formData" label-position="top" size="default">
                  <div class="form-fields mobile">
                    <template v-for="field in visibleFields" :key="field.fieldKey">
                      <div class="form-field" :style="{ width: '100%' }">
                        <el-form-item :label="field.label" :required="field.required && interactiveMode">
                          <template v-if="field.fieldType === 'text'">
                            <el-input v-model="formData[field.fieldKey]" :placeholder="field.placeholder" :disabled="field.disabled || !interactiveMode" />
                          </template>
                          <template v-else-if="field.fieldType === 'textarea'">
                            <el-input v-model="formData[field.fieldKey]" type="textarea" :rows="3" :placeholder="field.placeholder" :disabled="field.disabled || !interactiveMode" />
                          </template>
                          <template v-else-if="field.fieldType === 'select'">
                            <el-select v-model="formData[field.fieldKey]" :placeholder="field.placeholder" :disabled="field.disabled || !interactiveMode" style="width: 100%;">
                              <el-option v-for="opt in field.options" :key="opt.value" :label="opt.label" :value="opt.value" />
                            </el-select>
                          </template>
                          <template v-else-if="field.fieldType === 'date'">
                            <el-date-picker v-model="formData[field.fieldKey]" type="date" :placeholder="field.placeholder" :disabled="field.disabled || !interactiveMode" style="width: 100%;" value-format="YYYY-MM-DD" />
                          </template>
                          <template v-else-if="field.fieldType === 'radio'">
                            <el-radio-group v-model="formData[field.fieldKey]" :disabled="field.disabled || !interactiveMode">
                              <el-radio v-for="opt in field.options" :key="opt.value" :value="opt.value">{{ opt.label }}</el-radio>
                            </el-radio-group>
                          </template>
                          <template v-else-if="field.fieldType === 'checkbox'">
                            <el-checkbox-group v-model="formData[field.fieldKey]" :disabled="field.disabled || !interactiveMode">
                              <el-checkbox v-for="opt in field.options" :key="opt.value" :label="opt.value">{{ opt.label }}</el-checkbox>
                            </el-checkbox-group>
                          </template>
                          <template v-else-if="field.fieldType === 'number'">
                            <el-input-number v-model="formData[field.fieldKey]" :placeholder="field.placeholder" :disabled="field.disabled || !interactiveMode" controls-position="right" style="width: 100%;" />
                          </template>
                          <template v-else-if="field.fieldType === 'upload'">
                            <el-upload action="#" :auto-upload="false" :disabled="!interactiveMode">
                              <el-button :disabled="!interactiveMode"><el-icon><component :is="Upload" /></el-icon>点击上传</el-button>
                            </el-upload>
                          </template>
                          <template v-else-if="field.fieldType === 'cascader'">
                            <el-cascader v-model="formData[field.fieldKey]" :options="field.options" :placeholder="field.placeholder" :disabled="field.disabled || !interactiveMode" style="width: 100%;" />
                          </template>
                        </el-form-item>
                      </div>
                    </template>
                  </div>
                </el-form>
              </div>
            </div>
          </div>

          <div class="form-container pc" v-else>
            <div class="form-header">
              <h2>{{ templateData.name }}</h2>
              <p v-if="templateData.description">{{ templateData.description }}</p>
            </div>
            <el-form :model="formData" label-position="top" size="default">
              <div class="form-fields" :class="{ double: templateData.layout === 'double' }">
                <template v-for="field in visibleFields" :key="field.fieldKey">
                  <div class="form-field" :style="{ width: (field.colSpan || 24) / 24 * 100 + '%' }">
                    <el-form-item :label="field.label" :required="field.required && interactiveMode">
                      <template v-if="field.fieldType === 'text'">
                        <el-input v-model="formData[field.fieldKey]" :placeholder="field.placeholder" :disabled="field.disabled || !interactiveMode" />
                      </template>
                      <template v-else-if="field.fieldType === 'textarea'">
                        <el-input v-model="formData[field.fieldKey]" type="textarea" :rows="3" :placeholder="field.placeholder" :disabled="field.disabled || !interactiveMode" />
                      </template>
                      <template v-else-if="field.fieldType === 'select'">
                        <el-select v-model="formData[field.fieldKey]" :placeholder="field.placeholder" :disabled="field.disabled || !interactiveMode" style="width: 100%;">
                          <el-option v-for="opt in field.options" :key="opt.value" :label="opt.label" :value="opt.value" />
                        </el-select>
                      </template>
                      <template v-else-if="field.fieldType === 'date'">
                        <el-date-picker v-model="formData[field.fieldKey]" type="date" :placeholder="field.placeholder" :disabled="field.disabled || !interactiveMode" style="width: 100%;" value-format="YYYY-MM-DD" />
                      </template>
                      <template v-else-if="field.fieldType === 'radio'">
                        <el-radio-group v-model="formData[field.fieldKey]" :disabled="field.disabled || !interactiveMode">
                          <el-radio v-for="opt in field.options" :key="opt.value" :value="opt.value">{{ opt.label }}</el-radio>
                        </el-radio-group>
                      </template>
                      <template v-else-if="field.fieldType === 'checkbox'">
                        <el-checkbox-group v-model="formData[field.fieldKey]" :disabled="field.disabled || !interactiveMode">
                          <el-checkbox v-for="opt in field.options" :key="opt.value" :label="opt.value">{{ opt.label }}</el-checkbox>
                        </el-checkbox-group>
                      </template>
                      <template v-else-if="field.fieldType === 'number'">
                        <el-input-number v-model="formData[field.fieldKey]" :placeholder="field.placeholder" :disabled="field.disabled || !interactiveMode" controls-position="right" style="width: 100%;" />
                      </template>
                      <template v-else-if="field.fieldType === 'upload'">
                        <el-upload action="#" :auto-upload="false" :disabled="!interactiveMode">
                          <el-button :disabled="!interactiveMode"><el-icon><component :is="Upload" /></el-icon>点击上传</el-button>
                        </el-upload>
                      </template>
                      <template v-else-if="field.fieldType === 'cascader'">
                        <el-cascader v-model="formData[field.fieldKey]" :options="field.options" :placeholder="field.placeholder" :disabled="field.disabled || !interactiveMode" style="width: 100%;" />
                      </template>
                    </el-form-item>
                  </div>
                </template>
              </div>
            </el-form>
          </div>
        </div>

        <div class="preview-sidebar" v-if="interactiveMode">
          <div class="sidebar-section">
            <h3>表单数据</h3>
            <pre class="data-preview">{{ JSON.stringify(formData, null, 2) }}</pre>
          </div>
          <div class="sidebar-section">
            <h3>验证结果</h3>
            <div v-if="validationErrors.length === 0" class="validation-ok">
              <el-icon><component :is="CircleCheck" /></el-icon>
              <span>所有字段验证通过</span>
            </div>
            <div v-else class="validation-errors">
              <div v-for="(err, i) in validationErrors" :key="i" class="error-item">
                <el-icon><component :is="WarningFilled" /></el-icon>
                <span>{{ err }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  ArrowLeft, Monitor, Iphone, Check, Upload, CircleCheck, WarningFilled
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import api from '../utils/api.js'

const router = useRouter()
const route = useRoute()

var previewMode = ref('pc')
var interactiveMode = ref(false)
var templateData = ref({ name: '', description: '', fields: [], layout: 'double' })
var formData = ref({})
var validationErrors = ref([])

var visibleFields = computed(() => {
  return (templateData.value.fields || []).filter(f => !f.hidden).sort((a, b) => (a.sortOrder || 0) - (b.sortOrder || 0))
})

onMounted(() => { loadTemplate() })

function loadTemplate() {
  var id = route.params.id
  if (!id) return

  var cached = localStorage.getItem('previewTemplateData')
  if (cached) {
    try {
      templateData.value = JSON.parse(cached)
      initFormData()
      localStorage.removeItem('previewTemplateData')
      return
    } catch (e) {}
  }

  api.get('/templates/' + id)
    .then(data => { templateData.value = data; initFormData() })
    .catch(() => {
      fetch('/api/templates/' + id)
        .then(r => r.json())
        .then(res => { var data = res.data || res; templateData.value = data; initFormData() })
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

function validateForm() {
  var errors = []
  ;(templateData.value.fields || []).forEach(f => {
    if (f.hidden) return
    var val = formData.value[f.fieldKey]
    if (f.required) {
      if (val === '' || val === null || val === undefined || (Array.isArray(val) && val.length === 0)) {
        errors.push(f.label + ' 为必填项')
        return
      }
    }
    if (f.fieldType === 'text' || f.fieldType === 'textarea') {
      if (val && f.validation?.maxLength && val.length > f.validation.maxLength) {
        errors.push(f.label + ' 不能超过' + f.validation.maxLength + '个字符')
      }
      if (val && f.validation?.pattern) {
        try {
          if (!new RegExp(f.validation.pattern).test(val)) {
            errors.push(f.validation.message || f.label + ' 格式不正确')
          }
        } catch (e) {}
      }
    }
    if (f.fieldType === 'number') {
      if (val !== '' && val !== null && val !== undefined) {
        if (f.validation?.min !== null && f.validation?.min !== undefined && val < f.validation.min) {
          errors.push(f.validation.message || f.label + ' 不能小于' + f.validation.min)
        }
        if (f.validation?.max !== null && f.validation?.max !== undefined && val > f.validation.max) {
          errors.push(f.validation.message || f.label + ' 不能大于' + f.validation.max)
        }
      }
    }
  })
  validationErrors.value = errors
  if (errors.length === 0) {
    ElMessage.success('表单验证通过')
  } else {
    ElMessage.warning('发现 ' + errors.length + ' 个验证错误')
  }
}

function goBack() {
  router.back()
}
</script>

<style scoped>
.preview-layout { display: flex; flex-direction: column; height: 100vh; background: #f0f2f5; }
.preview-header { background: white; padding: 12px 20px; display: flex; justify-content: space-between; align-items: center; box-shadow: 0 2px 8px rgba(0,0,0,0.08); z-index: 10; }
.header-left { display: flex; align-items: center; gap: 12px; }
.preview-title { font-size: 18px; font-weight: bold; color: #333; }
.header-right { display: flex; align-items: center; }

.preview-body { flex: 1; display: flex; overflow: hidden; padding: 20px; gap: 20px; }

.preview-device { flex: 1; display: flex; justify-content: center; align-items: flex-start; overflow-y: auto; }
.preview-device.mobile { align-items: center; padding-top: 20px; }

.device-frame { width: 375px; min-height: 700px; background: white; border-radius: 36px; box-shadow: 0 10px 40px rgba(0,0,0,0.15); overflow: hidden; border: 8px solid #1a1a1a; position: relative; }
.device-notch { width: 150px; height: 28px; background: #1a1a1a; border-radius: 0 0 16px 16px; margin: 0 auto; }
.device-screen { padding: 16px; overflow-y: auto; max-height: 620px; }

.form-container { background: white; border-radius: 12px; box-shadow: 0 2px 8px rgba(0,0,0,0.05); padding: 32px; max-width: 800px; width: 100%; }
.form-container.mobile { padding: 16px; border-radius: 0; box-shadow: none; max-width: 100%; }
.form-container.pc { margin: 0 auto; }

.form-header { margin-bottom: 24px; }
.form-header h2 { font-size: 22px; color: #333; margin: 0 0 8px; }
.form-header p { font-size: 14px; color: #888; margin: 0; }
.form-header.mobile h2 { font-size: 18px; }

.form-fields { display: flex; flex-wrap: wrap; gap: 0 20px; }
.form-fields.double { }
.form-fields.mobile { }

.form-field { box-sizing: border-box; padding: 0 0 4px; }

.preview-sidebar { width: 320px; background: white; border-radius: 12px; box-shadow: 0 2px 8px rgba(0,0,0,0.05); overflow-y: auto; flex-shrink: 0; }
.sidebar-section { padding: 16px; border-bottom: 1px solid #f0f0f0; }
.sidebar-section h3 { font-size: 14px; color: #333; margin: 0 0 12px; }
.data-preview { font-size: 12px; background: #f5f7fa; padding: 12px; border-radius: 8px; color: #333; max-height: 300px; overflow-y: auto; white-space: pre-wrap; word-break: break-all; margin: 0; }

.validation-ok { display: flex; align-items: center; gap: 8px; color: #67c23a; font-size: 14px; }
.validation-errors { }
.error-item { display: flex; align-items: center; gap: 6px; color: #f56c6c; font-size: 13px; margin-bottom: 6px; }
</style>
