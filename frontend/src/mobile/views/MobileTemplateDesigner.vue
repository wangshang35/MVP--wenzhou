<template>
  <div class="mobile-template-designer">
    <div class="designer-top-bar">
      <van-icon name="arrow-left" size="20" @click="goBack" color="var(--text-primary)" />
      <span class="top-title">{{ template.name || '新建模板' }}</span>
      <van-tag v-if="template.status" :type="getStatusType(template.status)" size="small" round>
        {{ getStatusLabel(template.status) }}
      </van-tag>
      <div class="top-actions">
        <van-button size="mini" round @click="openPreview">预览</van-button>
        <van-button size="mini" type="primary" round @click="saveTemplate">保存</van-button>
      </div>
    </div>

    <div class="field-type-bar">
      <div class="type-section">
        <span class="section-label">基础</span>
        <div class="type-chips">
          <span
            v-for="ft in basicFieldTypes"
            :key="ft.type"
            class="type-chip"
            @click="addField(ft.type)"
          >{{ ft.label }}</span>
        </div>
      </div>
      <div class="type-section">
        <span class="section-label">高级</span>
        <div class="type-chips">
          <span
            v-for="ft in advancedFieldTypes"
            :key="ft.type"
            class="type-chip advanced"
            @click="addField(ft.type)"
          >{{ ft.label }}</span>
        </div>
      </div>
    </div>

    <div class="layout-toggle">
      <span class="toggle-label">布局</span>
      <van-button-group>
        <van-button
          size="mini"
          :type="template.layout === 'single' ? 'primary' : 'default'"
          @click="template.layout = 'single'"
        >单列</van-button>
        <van-button
          size="mini"
          :type="template.layout === 'double' ? 'primary' : 'default'"
          @click="template.layout = 'double'"
        >双列</van-button>
      </van-button-group>
      <span class="field-count">{{ fields.length }} 个字段</span>
    </div>

    <div class="field-list" v-if="fields.length > 0">
      <van-swipe-cell v-for="(field, index) in fields" :key="field.fieldKey">
        <div
          class="field-card"
          :class="{ selected: selectedFieldIndex === index }"
          @click="openFieldEditor(index)"
        >
          <div class="field-card-left">
            <van-icon name="bars" size="16" color="var(--text-hint)" class="drag-handle" />
            <div class="field-info">
              <div class="field-label-row">
                <span v-if="field.required" class="required-star">*</span>
                <span class="field-label">{{ field.label }}</span>
              </div>
              <span class="field-type-tag">{{ getFieldTypeLabel(field.fieldType) }}</span>
            </div>
          </div>
          <div class="field-card-right">
            <van-icon name="arrow" size="14" color="var(--text-hint)" />
          </div>
        </div>
        <template #right>
          <van-button
            square
            type="danger"
            text="删除"
            class="swipe-delete-btn"
            @click="removeField(index)"
          />
        </template>
      </van-swipe-cell>
    </div>

    <div class="empty-fields" v-else>
      <van-icon name="add-o" size="40" color="var(--text-hint)" />
      <span>点击上方字段类型添加到表单</span>
    </div>

    <div class="add-field-bar">
      <van-button block type="primary" round icon="plus" @click="showFieldTypeSheet = true">
        添加字段
      </van-button>
    </div>

    <van-action-sheet
      v-model:show="showFieldTypeSheet"
      title="选择字段类型"
    >
      <div class="sheet-type-list">
        <div class="sheet-section">
          <span class="sheet-section-title">基础字段</span>
          <div class="sheet-type-grid">
            <div
              v-for="ft in basicFieldTypes"
              :key="ft.type"
              class="sheet-type-item"
              @click="addFieldFromSheet(ft.type)"
            >
              <van-icon :name="ft.icon" size="22" color="var(--primary-color)" />
              <span>{{ ft.label }}</span>
            </div>
          </div>
        </div>
        <div class="sheet-section">
          <span class="sheet-section-title">高级字段</span>
          <div class="sheet-type-grid">
            <div
              v-for="ft in advancedFieldTypes"
              :key="ft.type"
              class="sheet-type-item"
              @click="addFieldFromSheet(ft.type)"
            >
              <van-icon :name="ft.icon" size="22" color="var(--warning-color)" />
              <span>{{ ft.label }}</span>
            </div>
          </div>
        </div>
      </div>
    </van-action-sheet>

    <van-popup
      v-model:show="showFieldEditor"
      position="bottom"
      round
      :style="{ maxHeight: '85vh' }"
    >
      <div class="form-content" v-if="selectedField">
        <div class="form-header">
          <h3>字段属性</h3>
          <van-tag size="small" type="primary">{{ getFieldTypeLabel(selectedField.fieldType) }}</van-tag>
          <van-icon name="cross" size="20" @click="showFieldEditor = false" color="var(--text-secondary)" />
        </div>
        <div class="editor-body">
          <van-cell-group inset>
            <van-field v-model="selectedField.fieldKey" label="字段标识" placeholder="英文标识" />
            <van-field v-model="selectedField.label" label="字段名称" placeholder="显示名称" />
            <van-field v-model="selectedField.placeholder" label="占位提示" placeholder="placeholder" />
            <van-field v-model="selectedField.defaultValue" label="默认值" placeholder="默认值" />
            <van-field
              v-model="selectedField.colSpanLabel"
              is-link
              readonly
              label="列宽"
              placeholder="选择列宽"
              @click="showColSpanPicker = true"
            />
            <van-cell title="必填" center>
              <template #right-icon>
                <van-switch v-model="selectedField.required" size="20" />
              </template>
            </van-cell>
            <van-cell title="禁用" center>
              <template #right-icon>
                <van-switch v-model="selectedField.disabled" size="20" />
              </template>
            </van-cell>
            <van-cell title="隐藏" center>
              <template #right-icon>
                <van-switch v-model="selectedField.hidden" size="20" />
              </template>
            </van-cell>
          </van-cell-group>

          <div class="editor-section" v-if="hasOptions">
            <div class="section-title">选项配置</div>
            <div v-for="(opt, oi) in selectedField.options" :key="oi" class="option-row">
              <van-field v-model="opt.label" placeholder="显示文本" class="option-input" />
              <van-field v-model="opt.value" placeholder="选项值" class="option-input" />
              <van-icon name="delete-o" size="20" color="var(--danger-color)" @click="removeOption(oi)" />
            </div>
            <van-button size="small" plain type="primary" round block @click="addOption" icon="plus">
              添加选项
            </van-button>
          </div>

          <div class="editor-section" v-if="selectedField.fieldType === 'text' || selectedField.fieldType === 'textarea'">
            <div class="section-title">验证规则</div>
            <van-cell-group inset>
              <van-field v-model="selectedField.validation.minLength" label="最小长度" type="digit" placeholder="0" />
              <van-field v-model="selectedField.validation.maxLength" label="最大长度" type="digit" placeholder="0" />
              <van-field v-model="selectedField.validation.pattern" label="正则验证" placeholder="正则表达式" />
              <van-field v-model="selectedField.validation.message" label="错误提示" placeholder="验证失败提示" />
            </van-cell-group>
          </div>

          <div class="editor-section" v-if="selectedField.fieldType === 'number'">
            <div class="section-title">验证规则</div>
            <van-cell-group inset>
              <van-field v-model="selectedField.validation.min" label="最小值" type="digit" placeholder="" />
              <van-field v-model="selectedField.validation.max" label="最大值" type="digit" placeholder="" />
              <van-field v-model="selectedField.validation.message" label="错误提示" placeholder="验证失败提示" />
            </van-cell-group>
          </div>
        </div>
      </div>
    </van-popup>

    <van-popup v-model:show="showColSpanPicker" position="bottom" round>
      <van-picker
        :columns="colSpanOptions"
        @confirm="onColSpanConfirm"
        @cancel="showColSpanPicker = false"
        title="选择列宽"
      />
    </van-popup>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { showToast } from 'vant'
import api from '../../utils/api.js'

var router = useRouter()
var route = useRoute()

var template = ref({
  id: '',
  name: '',
  code: '',
  category: 'customer',
  layout: 'double',
  description: '',
  status: '',
  fields: [],
  prefillMapping: {}
})

var fields = ref([])
var selectedFieldIndex = ref(-1)
var showFieldTypeSheet = ref(false)
var showFieldEditor = ref(false)
var showColSpanPicker = ref(false)

var basicFieldTypes = [
  { type: 'text', label: '文本框', icon: 'edit' },
  { type: 'textarea', label: '多行文本', icon: 'notes-o' },
  { type: 'select', label: '下拉选择', icon: 'arrow-down' },
  { type: 'date', label: '日期选择', icon: 'calendar-o' },
  { type: 'radio', label: '单选框', icon: 'circle' },
  { type: 'checkbox', label: '复选框', icon: 'checked' },
  { type: 'number', label: '数字输入', icon: 'balance-list-o' }
]

var advancedFieldTypes = [
  { type: 'upload', label: '文件上传', icon: 'photograph' },
  { type: 'cascader', label: '级联选择', icon: 'cluster-o' }
]

var colSpanOptions = [
  { text: '整行', value: '24' },
  { text: '半行', value: '12' },
  { text: '1/3行', value: '8' }
]

var selectedField = computed(function() {
  if (selectedFieldIndex.value >= 0 && selectedFieldIndex.value < fields.value.length) {
    return fields.value[selectedFieldIndex.value]
  }
  return null
})

var hasOptions = computed(function() {
  if (!selectedField.value) return false
  return ['select', 'radio', 'checkbox', 'cascader'].indexOf(selectedField.value.fieldType) !== -1
})

watch(selectedFieldIndex, function(idx) {
  if (idx >= 0 && fields.value[idx]) {
    var span = fields.value[idx].colSpan || 12
    var label = span === 24 ? '整行' : (span === 12 ? '半行' : '1/3行')
    fields.value[idx].colSpanLabel = label
  }
})

onMounted(function() {
  loadTemplate()
})

async function loadTemplate() {
  var id = route.params.id
  if (!id) return
  try {
    var data = await api.get('/templates/' + id)
    template.value = data
    fields.value = (data.fields || []).map(function(f) {
      var span = f.colSpan || 12
      var label = span === 24 ? '整行' : (span === 12 ? '半行' : '1/3行')
      return Object.assign({}, f, { colSpanLabel: label, validation: f.validation || {} })
    })
  } catch (e) {
    showToast('加载模板失败')
  }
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
    options: ['select', 'radio', 'checkbox', 'cascader'].indexOf(type) !== -1
      ? [{ label: '选项1', value: 'option1' }, { label: '选项2', value: 'option2' }]
      : [],
    validation: {},
    colSpan: ['textarea', 'upload'].indexOf(type) !== -1 ? 24 : 12,
    colSpanLabel: ['textarea', 'upload'].indexOf(type) !== -1 ? '整行' : '半行',
    sortOrder: fields.value.length
  }
  fields.value.push(newField)
  selectedFieldIndex.value = fields.value.length - 1
}

function addFieldFromSheet(type) {
  addField(type)
  showFieldTypeSheet.value = false
}

function openFieldEditor(index) {
  selectedFieldIndex.value = index
  showFieldEditor.value = true
}

function removeField(index) {
  fields.value.splice(index, 1)
  if (selectedFieldIndex.value >= fields.value.length) {
    selectedFieldIndex.value = fields.value.length - 1
  }
  if (selectedFieldIndex.value === index) {
    selectedFieldIndex.value = -1
  }
  showFieldEditor.value = false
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

function onColSpanConfirm(value) {
  if (selectedField.value) {
    selectedField.value.colSpan = parseInt(value.selectedOptions[0].value)
    selectedField.value.colSpanLabel = value.selectedOptions[0].text
  }
  showColSpanPicker.value = false
}

function getFieldTypeLabel(type) {
  var labels = {
    text: '文本框',
    textarea: '多行文本',
    select: '下拉选择',
    date: '日期选择',
    radio: '单选框',
    checkbox: '复选框',
    number: '数字输入',
    upload: '文件上传',
    cascader: '级联选择'
  }
  return labels[type] || type
}

function getStatusType(status) {
  var types = { draft: 'warning', published: 'success', archived: 'default' }
  return types[status] || 'default'
}

function getStatusLabel(status) {
  var labels = { draft: '草稿', published: '已发布', archived: '已归档' }
  return labels[status] || status
}

async function saveTemplate() {
  if (!template.value.id) {
    showToast('模板ID不存在')
    return
  }
  var payload = {
    fields: fields.value.map(function(f, i) {
      return Object.assign({}, f, { sortOrder: i })
    }),
    layout: template.value.layout,
    prefillMapping: template.value.prefillMapping || {}
  }
  try {
    await api.put('/templates/' + template.value.id, payload)
    showToast('保存成功')
  } catch (e) {
    showToast(e.message || '保存失败')
  }
}

function openPreview() {
  localStorage.setItem('designerTemplateData', JSON.stringify(Object.assign({}, template.value, { fields: fields.value })))
  router.push('/m/templates/preview/' + template.value.id)
}

function goBack() {
  router.push('/m/templates')
}
</script>

<style scoped>
.mobile-template-designer {
  min-height: 100%;
  background: var(--bg-color);
  display: flex;
  flex-direction: column;
}

.designer-top-bar {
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
  display: flex;
  gap: 6px;
  flex-shrink: 0;
}

.field-type-bar {
  background: var(--card-bg);
  padding: 10px 16px;
  border-bottom: 1px solid var(--divider-color);
}

.type-section {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 6px;
}

.type-section:last-child {
  margin-bottom: 0;
}

.section-label {
  font-size: var(--font-xs);
  color: var(--text-hint);
  flex-shrink: 0;
  width: 28px;
}

.type-chips {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
}

.type-chip {
  font-size: var(--font-xs);
  padding: 4px 10px;
  border-radius: var(--radius-xs);
  background: var(--primary-bg);
  color: var(--primary-color);
  cursor: pointer;
  transition: all 0.2s;
  white-space: nowrap;
}

.type-chip:active {
  opacity: 0.7;
}

.type-chip.advanced {
  background: #fff3e0;
  color: #f57c00;
}

.layout-toggle {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 16px;
  background: var(--card-bg);
  border-bottom: 1px solid var(--divider-color);
}

.toggle-label {
  font-size: var(--font-sm);
  color: var(--text-secondary);
  flex-shrink: 0;
}

.field-count {
  font-size: var(--font-xs);
  color: var(--text-hint);
  margin-left: auto;
}

.field-list {
  flex: 1;
  padding: 12px 16px 80px;
}

.field-card {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: var(--card-bg);
  border-radius: var(--radius-md);
  padding: 12px 14px;
  margin-bottom: 8px;
  box-shadow: var(--shadow-sm);
  border: 2px solid transparent;
  transition: all 0.2s;
}

.field-card.selected {
  border-color: var(--primary-color);
  background: var(--primary-bg);
}

.field-card:active {
  background: var(--divider-color);
}

.field-card.selected:active {
  background: var(--primary-bg);
}

.field-card-left {
  display: flex;
  align-items: center;
  gap: 10px;
  flex: 1;
  min-width: 0;
}

.drag-handle {
  cursor: grab;
  flex-shrink: 0;
}

.field-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}

.field-label-row {
  display: flex;
  align-items: center;
  gap: 2px;
}

.required-star {
  color: var(--danger-color);
  font-size: var(--font-md);
  font-weight: 700;
}

.field-label {
  font-size: var(--font-md);
  font-weight: 600;
  color: var(--text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.field-type-tag {
  font-size: var(--font-xs);
  color: var(--text-hint);
}

.field-card-right {
  flex-shrink: 0;
}

.swipe-delete-btn {
  height: 100% !important;
}

.empty-fields {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 60px 0;
  color: var(--text-hint);
  font-size: var(--font-sm);
}

.add-field-bar {
  position: fixed;
  bottom: 50px;
  left: 16px;
  right: 16px;
  z-index: 50;
  padding-bottom: env(safe-area-inset-bottom);
}

.sheet-type-list {
  padding: 16px;
  padding-bottom: calc(16px + env(safe-area-inset-bottom));
}

.sheet-section {
  margin-bottom: 16px;
}

.sheet-section:last-child {
  margin-bottom: 0;
}

.sheet-section-title {
  font-size: var(--font-sm);
  color: var(--text-hint);
  margin-bottom: 10px;
  display: block;
}

.sheet-type-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 10px;
}

.sheet-type-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  padding: 12px 4px;
  border: 1px dashed var(--border-color);
  border-radius: var(--radius-sm);
  cursor: pointer;
  transition: all 0.2s;
  font-size: var(--font-xs);
  color: var(--text-secondary);
}

.sheet-type-item:active {
  background: var(--primary-bg);
  border-color: var(--primary-color);
}

.form-content {
  padding: 0;
}

.form-header {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 16px;
  border-bottom: 1px solid var(--divider-color);
}

.form-header h3 {
  margin: 0;
  font-size: var(--font-lg);
  color: var(--text-primary);
  flex: 1;
}

.form-header .van-icon {
  flex-shrink: 0;
}

.editor-body {
  padding: 12px 0 24px;
}

.editor-body :deep(.van-cell-group--inset) {
  margin: 0;
}

.editor-body :deep(.van-field__label) {
  color: var(--text-secondary);
  width: 80px;
}

.editor-section {
  padding: 12px 16px;
}

.section-title {
  font-size: var(--font-sm);
  color: var(--text-secondary);
  font-weight: 600;
  margin-bottom: 10px;
  padding-left: 4px;
}

.option-row {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 8px;
}

.option-input {
  flex: 1;
}

.option-input :deep(.van-field__body) {
  padding: 4px 0;
}
</style>
