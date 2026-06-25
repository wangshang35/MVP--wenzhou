<template>
  <div class="page-container">
    <div class="designer-layout">
      <div class="designer-header">
        <div class="header-left">
          <el-button @click="goBack">
            <el-icon><component :is="ArrowLeft" /></el-icon>
            返回
          </el-button>
          <span class="template-name">{{ template.name || '新建模板' }}</span>
          <el-tag v-if="template.status" :type="getStatusType(template.status)" size="small">{{ getStatusLabel(template.status) }}</el-tag>
        </div>
        <div class="header-right">
          <el-button @click="openPreview">
            <el-icon><component :is="View" /></el-icon>
            预览
          </el-button>
          <el-button type="primary" @click="saveTemplate">
            <el-icon><component :is="Check" /></el-icon>
            保存
          </el-button>
        </div>
      </div>

      <div class="designer-body">
        <div class="designer-sidebar">
          <div class="sidebar-section">
            <h3 class="sidebar-title">基础字段</h3>
            <div class="field-list">
              <div class="field-item" v-for="ft in basicFieldTypes" :key="ft.type" draggable="true" @dragstart="onDragStart($event, ft.type)" @click="addField(ft.type)">
                <el-icon><component :is="ft.icon" /></el-icon>
                <span>{{ ft.label }}</span>
              </div>
            </div>
          </div>
          <div class="sidebar-section">
            <h3 class="sidebar-title">高级字段</h3>
            <div class="field-list">
              <div class="field-item" v-for="ft in advancedFieldTypes" :key="ft.type" draggable="true" @dragstart="onDragStart($event, ft.type)" @click="addField(ft.type)">
                <el-icon><component :is="ft.icon" /></el-icon>
                <span>{{ ft.label }}</span>
              </div>
            </div>
          </div>
          <div class="sidebar-section">
            <h3 class="sidebar-title">模板属性</h3>
            <div class="template-props">
              <div class="prop-row">
                <span class="prop-label">布局</span>
                <el-radio-group v-model="template.layout" size="small">
                  <el-radio-button value="single">单列</el-radio-button>
                  <el-radio-button value="double">双列</el-radio-button>
                </el-radio-group>
              </div>
            </div>
          </div>
        </div>

        <div class="designer-canvas" @dragover.prevent @drop="onDropCanvas">
          <div class="canvas-header">
            <span>{{ template.name || '未命名模板' }}</span>
            <span class="field-count">{{ fields.length }} 个字段</span>
          </div>
          <div class="canvas-body" :class="{ empty: fields.length === 0 }">
            <div
              v-for="(field, index) in fields"
              :key="field.fieldKey"
              class="canvas-field"
              :class="{ selected: selectedFieldIndex === index }"
              :style="{ width: (field.colSpan || 24) / 24 * 100 + '%' }"
              draggable="true"
              @dragstart="onDragStartField($event, index)"
              @dragover.prevent="onDragOverField($event, index)"
              @drop="onDropField($event, index)"
              @click="selectField(index)"
            >
              <div class="field-label">
                <span v-if="field.required" class="required-star">*</span>
                {{ field.label }}
              </div>
              <div class="field-preview">
                <el-input v-if="field.fieldType === 'text'" :placeholder="field.placeholder" disabled size="small" />
                <el-input v-else-if="field.fieldType === 'textarea'" type="textarea" :rows="2" :placeholder="field.placeholder" disabled size="small" />
                <el-select v-else-if="field.fieldType === 'select'" :placeholder="field.placeholder" disabled size="small" style="width: 100%;" />
                <el-date-picker v-else-if="field.fieldType === 'date'" :placeholder="field.placeholder" disabled size="small" style="width: 100%;" />
                <el-radio-group v-else-if="field.fieldType === 'radio'" disabled size="small">
                  <el-radio v-for="opt in (field.options || []).slice(0, 3)" :key="opt.value" :value="opt.value">{{ opt.label }}</el-radio>
                </el-radio-group>
                <el-checkbox-group v-else-if="field.fieldType === 'checkbox'" disabled size="small">
                  <el-checkbox v-for="opt in (field.options || []).slice(0, 3)" :key="opt.value" :label="opt.value">{{ opt.label }}</el-checkbox>
                </el-checkbox-group>
                <el-input-number v-else-if="field.fieldType === 'number'" :placeholder="field.placeholder" disabled size="small" style="width: 100%;" controls-position="right" />
                <div v-else-if="field.fieldType === 'upload'" class="upload-placeholder">
                  <el-icon><component :is="Upload" /></el-icon>
                  <span>点击上传</span>
                </div>
                <el-cascader v-else-if="field.fieldType === 'cascader'" :placeholder="field.placeholder" disabled size="small" style="width: 100%;" />
              </div>
              <div class="field-actions" v-if="selectedFieldIndex === index">
                <el-button size="small" circle @click.stop="moveField(index, -1)" :disabled="index === 0">
                  <el-icon><component :is="Top" /></el-icon>
                </el-button>
                <el-button size="small" circle @click.stop="moveField(index, 1)" :disabled="index === fields.length - 1">
                  <el-icon><component :is="Bottom" /></el-icon>
                </el-button>
                <el-button size="small" type="danger" circle @click.stop="removeField(index)">
                  <el-icon><component :is="Delete" /></el-icon>
                </el-button>
              </div>
            </div>
            <div v-if="fields.length === 0" class="canvas-empty">
              <el-icon><component :is="Plus" /></el-icon>
              <span>从左侧拖拽或点击字段添加到表单</span>
            </div>
          </div>
        </div>

        <div class="designer-props" v-if="selectedFieldIndex >= 0 && selectedField">
          <div class="props-header">
            <h3>字段属性</h3>
            <el-tag size="small" type="info">{{ getFieldTypeLabel(selectedField.fieldType) }}</el-tag>
          </div>
          <div class="props-body">
            <el-form label-width="80px" size="small">
              <el-form-item label="字段标识">
                <el-input v-model="selectedField.fieldKey" placeholder="英文标识" />
              </el-form-item>
              <el-form-item label="字段名称">
                <el-input v-model="selectedField.label" placeholder="显示名称" />
              </el-form-item>
              <el-form-item label="占位提示">
                <el-input v-model="selectedField.placeholder" placeholder="placeholder" />
              </el-form-item>
              <el-form-item label="默认值">
                <el-input v-model="selectedField.defaultValue" placeholder="默认值" />
              </el-form-item>
              <el-form-item label="列宽">
                <el-radio-group v-model="selectedField.colSpan">
                  <el-radio-button :value="24">整行</el-radio-button>
                  <el-radio-button :value="12">半行</el-radio-button>
                  <el-radio-button :value="8">1/3行</el-radio-button>
                </el-radio-group>
              </el-form-item>
              <el-form-item label="必填">
                <el-switch v-model="selectedField.required" />
              </el-form-item>
              <el-form-item label="禁用">
                <el-switch v-model="selectedField.disabled" />
              </el-form-item>
              <el-form-item label="隐藏">
                <el-switch v-model="selectedField.hidden" />
              </el-form-item>

              <template v-if="['select', 'radio', 'checkbox', 'cascader'].includes(selectedField.fieldType)">
                <el-divider content-position="left">选项配置</el-divider>
                <div v-for="(opt, oi) in selectedField.options" :key="oi" class="option-row">
                  <el-input v-model="opt.label" placeholder="显示文本" style="width: 45%;" />
                  <el-input v-model="opt.value" placeholder="选项值" style="width: 45%;" />
                  <el-button type="danger" circle size="small" @click="removeOption(oi)">
                    <el-icon><component :is="Delete" /></el-icon>
                  </el-button>
                </div>
                <el-button size="small" @click="addOption" style="width: 100%; margin-top: 8px;">
                  <el-icon><component :is="Plus" /></el-icon>
                  添加选项
                </el-button>
              </template>

              <template v-if="selectedField.fieldType === 'text' || selectedField.fieldType === 'textarea'">
                <el-divider content-position="left">验证规则</el-divider>
                <el-form-item label="最小长度">
                  <el-input-number v-model="selectedField.validation.minLength" :min="0" controls-position="right" style="width: 100%;" />
                </el-form-item>
                <el-form-item label="最大长度">
                  <el-input-number v-model="selectedField.validation.maxLength" :min="0" controls-position="right" style="width: 100%;" />
                </el-form-item>
                <el-form-item label="正则验证">
                  <el-input v-model="selectedField.validation.pattern" placeholder="正则表达式" />
                </el-form-item>
                <el-form-item label="错误提示">
                  <el-input v-model="selectedField.validation.message" placeholder="验证失败提示" />
                </el-form-item>
              </template>

              <template v-if="selectedField.fieldType === 'number'">
                <el-divider content-position="left">验证规则</el-divider>
                <el-form-item label="最小值">
                  <el-input-number v-model="selectedField.validation.min" controls-position="right" style="width: 100%;" />
                </el-form-item>
                <el-form-item label="最大值">
                  <el-input-number v-model="selectedField.validation.max" controls-position="right" style="width: 100%;" />
                </el-form-item>
                <el-form-item label="错误提示">
                  <el-input v-model="selectedField.validation.message" placeholder="验证失败提示" />
                </el-form-item>
              </template>

              <el-divider content-position="left">数据预填充映射</el-divider>
              <el-form-item label="映射字段">
                <el-input v-model="prefillKey" placeholder="外部数据字段路径，如: name 或 contact.phone" />
              </el-form-item>
            </el-form>
          </div>
        </div>
        <div class="designer-props props-empty" v-else>
          <el-icon><component :is="Setting" /></el-icon>
          <span>点击字段查看属性配置</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  ArrowLeft, View, Check, Plus, Delete, Top, Bottom, Setting, Upload,
  Edit, Document, Calendar, Tickets, Checked, Odometer, FolderOpened
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import api from '../utils/api.js'

const router = useRouter()
const route = useRoute()

var template = ref({ id: '', name: '', code: '', category: 'customer', layout: 'double', description: '', status: '', fields: [], prefillMapping: {} })
var fields = ref([])
var selectedFieldIndex = ref(-1)
var prefillKey = ref('')

var selectedField = computed(() => selectedFieldIndex.value >= 0 ? fields.value[selectedFieldIndex.value] : null)

watch(prefillKey, (val) => {
  if (selectedField.value) {
    if (!template.value.prefillMapping) template.value.prefillMapping = {}
    if (val) {
      template.value.prefillMapping[selectedField.value.fieldKey] = val
    } else {
      delete template.value.prefillMapping[selectedField.value.fieldKey]
    }
  }
})

watch(selectedFieldIndex, (idx) => {
  if (idx >= 0 && fields.value[idx]) {
    var key = fields.value[idx].fieldKey
    prefillKey.value = template.value.prefillMapping?.[key] || ''
  } else {
    prefillKey.value = ''
  }
})

var basicFieldTypes = [
  { type: 'text', label: '文本框', icon: Edit },
  { type: 'textarea', label: '多行文本', icon: Document },
  { type: 'select', label: '下拉选择', icon: Tickets },
  { type: 'date', label: '日期选择', icon: Calendar },
  { type: 'radio', label: '单选框', icon: Checked },
  { type: 'checkbox', label: '复选框', icon: Checked },
  { type: 'number', label: '数字输入', icon: Odometer }
]

var advancedFieldTypes = [
  { type: 'upload', label: '文件上传', icon: Upload },
  { type: 'cascader', label: '级联选择', icon: Tickets }
]

onMounted(() => { loadTemplate() })

function loadTemplate() {
  var id = route.params.id
  if (!id) return
  api.get('/templates/' + id)
    .then(data => {
      template.value = data
      fields.value = data.fields || []
    })
    .catch(() => {
      fetch('/api/templates/' + id)
        .then(r => r.json())
        .then(res => {
          var data = res.data || res
          template.value = data
          fields.value = data.fields || []
        })
        .catch(() => { ElMessage.error('加载模板失败') })
    })
}

function generateFieldKey(type) {
  return type + '_' + Date.now().toString(36)
}

function addField(type) {
  var newField = {
    fieldKey: generateFieldKey(type),
    fieldType: type,
    label: getFieldTypeLabel(type),
    placeholder: '请输入' + getFieldTypeLabel(type),
    defaultValue: null,
    required: false,
    disabled: false,
    hidden: false,
    options: ['select', 'radio', 'checkbox', 'cascader'].includes(type)
      ? [{ label: '选项1', value: 'option1' }, { label: '选项2', value: 'option2' }]
      : [],
    validation: {},
    colSpan: ['textarea', 'upload'].includes(type) ? 24 : 12,
    sortOrder: fields.value.length
  }
  fields.value.push(newField)
  selectedFieldIndex.value = fields.value.length - 1
}

function selectField(index) {
  selectedFieldIndex.value = index
}

function removeField(index) {
  fields.value.splice(index, 1)
  if (selectedFieldIndex.value >= fields.value.length) {
    selectedFieldIndex.value = fields.value.length - 1
  }
  if (selectedFieldIndex.value === index) {
    selectedFieldIndex.value = -1
  }
}

function moveField(index, direction) {
  var newIndex = index + direction
  if (newIndex < 0 || newIndex >= fields.value.length) return
  var temp = fields.value[index]
  fields.value[index] = fields.value[newIndex]
  fields.value[newIndex] = temp
  fields.value[index].sortOrder = index
  fields.value[newIndex].sortOrder = newIndex
  if (selectedFieldIndex.value === index) selectedFieldIndex.value = newIndex
  else if (selectedFieldIndex.value === newIndex) selectedFieldIndex.value = index
}

function addOption() {
  if (!selectedField.value) return
  if (!selectedField.value.options) selectedField.value.options = []
  var idx = selectedField.value.options.length + 1
  selectedField.value.options.push({ label: '选项' + idx, value: 'option' + idx })
}

function removeOption(oi) {
  if (!selectedField.value) return
  selectedField.value.options.splice(oi, 1)
}

function onDragStart(event, type) {
  event.dataTransfer.setData('fieldType', type)
  event.dataTransfer.effectAllowed = 'copy'
}

function onDragStartField(event, index) {
  event.dataTransfer.setData('fieldIndex', String(index))
  event.dataTransfer.effectAllowed = 'move'
}

function onDragOverField(event, index) {
  event.dataTransfer.dropEffect = 'move'
}

function onDropCanvas(event) {
  var type = event.dataTransfer.getData('fieldType')
  if (type) addField(type)
}

function onDropField(event, index) {
  var fromIndex = event.dataTransfer.getData('fieldIndex')
  if (fromIndex === '' || fromIndex === undefined) {
    var type = event.dataTransfer.getData('fieldType')
    if (type) {
      addField(type)
      var lastIdx = fields.value.length - 1
      var item = fields.value.splice(lastIdx, 1)[0]
      fields.value.splice(index, 0, item)
    }
    return
  }
  fromIndex = Number(fromIndex)
  if (fromIndex === index) return
  var item = fields.value.splice(fromIndex, 1)[0]
  fields.value.splice(index, 0, item)
  fields.value.forEach((f, i) => { f.sortOrder = i })
  if (selectedFieldIndex.value === fromIndex) selectedFieldIndex.value = index
}

function getFieldTypeLabel(type) {
  var labels = { text: '文本框', textarea: '多行文本', select: '下拉选择', date: '日期选择', radio: '单选框', checkbox: '复选框', number: '数字输入', upload: '文件上传', cascader: '级联选择' }
  return labels[type] || type
}

function getStatusType(status) {
  var types = { draft: 'warning', published: 'success', archived: 'info' }
  return types[status] || 'info'
}

function getStatusLabel(status) {
  var labels = { draft: '草稿', published: '已发布', archived: '已归档' }
  return labels[status] || status
}

function saveTemplate() {
  if (!template.value.id) { ElMessage.error('模板ID不存在'); return }
  var payload = {
    fields: fields.value.map((f, i) => ({ ...f, sortOrder: i })),
    layout: template.value.layout,
    prefillMapping: template.value.prefillMapping || {}
  }
  api.put('/templates/' + template.value.id, payload)
    .then(() => { ElMessage.success('保存成功') })
    .catch(err => { ElMessage.error(err.message || '保存失败') })
}

function openPreview() {
  localStorage.setItem('previewTemplateData', JSON.stringify({ ...template.value, fields: fields.value }))
  router.push('/templates/preview/' + template.value.id)
}

function goBack() {
  router.push('/templates')
}
</script>

<style scoped>
.designer-layout { display: flex; flex-direction: column; height: 100vh; background: #f0f2f5; }
.designer-header { background: white; padding: 12px 20px; display: flex; justify-content: space-between; align-items: center; box-shadow: 0 2px 8px rgba(0,0,0,0.08); z-index: 10; }
.header-left { display: flex; align-items: center; gap: 12px; }
.template-name { font-size: 18px; font-weight: bold; color: #333; }
.header-right { display: flex; gap: 10px; }

.designer-body { flex: 1; display: flex; overflow: hidden; }

.designer-sidebar { width: 240px; background: white; border-right: 1px solid #e8e8e8; overflow-y: auto; flex-shrink: 0; }
.sidebar-section { padding: 16px; border-bottom: 1px solid #f0f0f0; }
.sidebar-title { font-size: 13px; color: #888; margin: 0 0 12px; font-weight: 500; }
.field-list { display: grid; grid-template-columns: 1fr 1fr; gap: 8px; }
.field-item { display: flex; flex-direction: column; align-items: center; gap: 4px; padding: 10px 6px; border: 1px dashed #d9d9d9; border-radius: 8px; cursor: grab; transition: all 0.2s; font-size: 12px; color: #666; user-select: none; }
.field-item:hover { border-color: #409EFF; color: #409EFF; background: #f0f7ff; }
.field-item:active { cursor: grabbing; }
.field-item .el-icon { font-size: 20px; }

.template-props { padding: 4px 0; }
.prop-row { display: flex; align-items: center; justify-content: space-between; }
.prop-label { font-size: 13px; color: #666; }

.designer-canvas { flex: 1; display: flex; flex-direction: column; padding: 16px; overflow-y: auto; background: white; border-left: 1px solid #e8e8e8; border-right: 1px solid #e8e8e8; }
.canvas-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; padding: 0 8px; font-size: 15px; font-weight: 600; color: #333; }
.field-count { font-size: 13px; color: #888; font-weight: normal; }
.canvas-body { background: #fafafa; border-radius: 8px; padding: 20px; min-height: 400px; display: flex; flex-wrap: wrap; gap: 16px; align-content: flex-start; position: relative; border: 1px solid #e8e8e8; }
.canvas-body.empty { display: flex; align-items: center; justify-content: center; }

.canvas-field { position: relative; padding: 14px 16px; border: 2px solid transparent; border-radius: 8px; cursor: pointer; transition: all 0.2s; box-sizing: border-box; background: white; }
.canvas-field:hover { border-color: #d9ecff; background: #fafafa; }
.canvas-field.selected { border-color: #409EFF; background: #ecf5ff; box-shadow: 0 0 0 2px rgba(64,158,255,0.1); }
.field-label { font-size: 14px; color: #333; margin-bottom: 8px; font-weight: 500; }
.required-star { color: #f56c6c; margin-right: 2px; }
.field-preview { pointer-events: none; }
.upload-placeholder { display: flex; flex-direction: column; align-items: center; justify-content: center; height: 60px; border: 1px dashed #d9d9d9; border-radius: 8px; color: #999; gap: 4px; font-size: 12px; }

.canvas-field :deep(.el-input-number) { width: 100% !important; min-height: 32px; display: flex; align-items: stretch; }
.canvas-field :deep(.el-input-number.is-controls-right .el-input__wrapper) { border-radius: var(--el-border-radius-base) 0 0 var(--el-border-radius-base); }
.canvas-field :deep(.el-input-number__increase):hover,
.canvas-field :deep(.el-input-number__decrease):hover { background: #e6e9ef; color: #409EFF; }
.canvas-field :deep(.el-input-number__increase) { border-radius: 0 var(--el-border-radius-base) 0 0; }
.canvas-field :deep(.el-input-number__decrease) { border-radius: 0 0 var(--el-border-radius-base) 0; }
.canvas-field :deep(.el-input-number.is-disabled .el-input-number__increase),
.canvas-field :deep(.el-input-number.is-disabled .el-input-number__decrease) { background: #f5f7fa; border-color: var(--el-disabled-border-color); color: var(--el-disabled-text-color); cursor: not-allowed; opacity: 0.7; }
.canvas-field :deep(.el-input-number.is-disabled .el-input-number__increase):hover,
.canvas-field :deep(.el-input-number.is-disabled .el-input-number__decrease):hover { background: #f5f7fa; color: var(--el-disabled-text-color); }
.canvas-field :deep(.el-input-number.is-disabled .el-input-number__increase .el-icon svg path),
.canvas-field :deep(.el-input-number.is-disabled .el-input-number__decrease .el-icon svg path) { fill: #c0c4cc; }

.field-actions { position: absolute; top: -12px; right: -8px; display: flex; gap: 2px; z-index: 5; }

.canvas-empty { display: flex; flex-direction: column; align-items: center; justify-content: center; color: #bbb; gap: 8px; width: 100%; }
.canvas-empty .el-icon { font-size: 36px; }

.designer-props { width: 320px; background: white; border-left: 1px solid #e8e8e8; overflow-y: auto; flex-shrink: 0; }
.props-header { padding: 16px; border-bottom: 1px solid #f0f0f0; display: flex; justify-content: space-between; align-items: center; }
.props-header h3 { margin: 0; font-size: 15px; color: #333; }
.props-body { padding: 16px; }
.props-empty { display: flex; flex-direction: column; align-items: center; justify-content: center; color: #ccc; gap: 8px; }
.props-empty .el-icon { font-size: 36px; }

.option-row { display: flex; gap: 6px; align-items: center; margin-bottom: 8px; }
</style>
