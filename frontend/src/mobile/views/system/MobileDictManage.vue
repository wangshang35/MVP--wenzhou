<template>
  <div class="mobile-dict-manage">
    <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
      <div class="dict-layout">
        <div class="dict-type-section">
          <div class="section-header">
            <span class="section-title">字典类型</span>
            <van-button size="mini" type="primary" plain @click="handleAddType">
              <van-icon name="plus" /> 新增
            </van-button>
          </div>
          <div class="type-list" v-if="dictTypes.length > 0">
            <div
              v-for="dtype in dictTypes"
              :key="dtype.dictTypeCode"
              class="type-item"
              :class="{ active: selectedType && selectedType.dictTypeCode === dtype.dictTypeCode }"
              @click="selectType(dtype)"
            >
              <div class="type-name">{{ dtype.dictTypeName }}</div>
              <div class="type-code">{{ dtype.dictTypeCode }}</div>
            </div>
          </div>
          <van-empty v-else description="暂无字典类型" image="search" />
        </div>

        <div class="dict-data-section" v-if="selectedType">
          <div class="section-header">
            <span class="section-title">{{ selectedType.dictTypeName }} - 数据项</span>
            <div class="section-actions">
              <van-button size="mini" plain @click="handleExport">
                <van-icon name="down" /> 导出
              </van-button>
              <van-button size="mini" type="primary" plain @click="handleAddData">
                <van-icon name="plus" /> 新增
              </van-button>
            </div>
          </div>
          <div class="data-list" v-if="dictData.length > 0">
            <van-swipe-cell v-for="item in dictData" :key="item.dictDataId">
              <div class="data-item" @click="handleEditData(item)">
                <div class="data-main">
                  <span class="data-label">{{ item.dictLabel }}</span>
                  <span class="data-value">{{ item.dictValue }}</span>
                </div>
                <div class="data-meta" v-if="item.remark">
                  <span class="data-remark">{{ item.remark }}</span>
                </div>
                <div class="data-meta">
                  <span class="data-sort">排序: {{ item.sortOrder || 0 }}</span>
                  <van-tag :type="item.status === 'active' ? 'success' : 'default'" size="small" round>
                    {{ item.status === 'active' ? '正常' : '停用' }}
                  </van-tag>
                </div>
              </div>
              <template #right>
                <van-button
                  square
                  type="danger"
                  text="删除"
                  class="swipe-btn"
                  @click="handleDeleteData(item)"
                />
              </template>
            </van-swipe-cell>
          </div>
          <van-empty v-else description="暂无数据项" image="search" />
        </div>

        <div class="dict-data-section empty-hint" v-else>
          <van-empty description="请选择左侧字典类型" />
        </div>
      </div>
    </van-pull-refresh>

    <van-popup
      v-model:show="showTypeForm"
      position="bottom"
      round
      :style="{ maxHeight: '70vh' }"
    >
      <div class="form-content">
        <div class="form-header">
          <h3>{{ isEditingType ? '编辑字典类型' : '新增字典类型' }}</h3>
          <van-icon name="cross" size="20" @click="showTypeForm = false" color="var(--text-secondary)" />
        </div>
        <van-form @submit="handleSubmitType" class="manage-form">
          <van-cell-group inset>
            <van-field
              v-model="typeForm.dictTypeCode"
              label="类型编码"
              placeholder="请输入类型编码"
              :rules="[{ required: true, message: '请输入类型编码' }]"
              :disabled="isEditingType"
              clearable
            />
            <van-field
              v-model="typeForm.dictTypeName"
              label="类型名称"
              placeholder="请输入类型名称"
              :rules="[{ required: true, message: '请输入类型名称' }]"
              clearable
            />
            <van-field
              v-model="typeForm.description"
              label="描述"
              type="textarea"
              placeholder="请输入描述"
              rows="2"
              autosize
            />
          </van-cell-group>
          <div class="form-actions">
            <van-button block type="primary" native-type="submit" round :loading="submitting">
              保存
            </van-button>
          </div>
        </van-form>
      </div>
    </van-popup>

    <van-popup
      v-model:show="showDataForm"
      position="bottom"
      round
      :style="{ maxHeight: '75vh' }"
    >
      <div class="form-content">
        <div class="form-header">
          <h3>{{ isEditingData ? '编辑数据项' : '新增数据项' }}</h3>
          <van-icon name="cross" size="20" @click="showDataForm = false" color="var(--text-secondary)" />
        </div>
        <van-form @submit="handleSubmitData" class="manage-form">
          <van-cell-group inset>
            <van-field
              v-model="dataForm.dictLabel"
              label="数据标签"
              placeholder="请输入数据标签"
              :rules="[{ required: true, message: '请输入数据标签' }]"
              clearable
            />
            <van-field
              v-model="dataForm.dictValue"
              label="数据值"
              placeholder="请输入数据值"
              :rules="[{ required: true, message: '请输入数据值' }]"
              clearable
            />
            <van-field
              v-model="dataForm.sortOrder"
              label="排序"
              type="digit"
              placeholder="请输入排序号"
            />
            <van-field
              v-model="dataForm.statusLabel"
              is-link
              readonly
              label="状态"
              placeholder="请选择"
              @click="showDataStatusPicker = true"
            />
            <van-field
              v-model="dataForm.remark"
              label="备注"
              type="textarea"
              placeholder="请输入备注"
              rows="2"
              autosize
            />
          </van-cell-group>
          <div class="form-actions">
            <van-button block type="primary" native-type="submit" round :loading="submitting">
              保存
            </van-button>
          </div>
        </van-form>
      </div>
    </van-popup>

    <van-popup v-model:show="showDataStatusPicker" position="bottom" round>
      <van-picker
        :columns="dataStatusOptions"
        @confirm="onDataStatusConfirm"
        @cancel="showDataStatusPicker = false"
        title="选择状态"
      />
    </van-popup>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { showToast, showConfirmDialog } from 'vant'
import api from '../../../utils/api.js'

var refreshing = ref(false)
var submitting = ref(false)
var dictTypes = ref([])
var dictData = ref([])
var selectedType = ref(null)
var showTypeForm = ref(false)
var showDataForm = ref(false)
var showDataStatusPicker = ref(false)
var isEditingType = ref(false)
var isEditingData = ref(false)
var currentDataId = ref('')

var typeForm = reactive({
  dictTypeCode: '',
  dictTypeName: '',
  description: ''
})

var dataForm = reactive({
  dictDataId: '',
  dictLabel: '',
  dictValue: '',
  sortOrder: '0',
  status: 'active',
  statusLabel: '正常',
  remark: ''
})

var dataStatusOptions = [
  { text: '正常', value: 'active' },
  { text: '停用', value: 'inactive' }
]

onMounted(function() {
  fetchDictTypes()
})

async function fetchDictTypes() {
  try {
    var res = await api.get('/system/dictionaries/types')
    dictTypes.value = res || []
    if (dictTypes.value.length > 0 && !selectedType.value) {
      selectType(dictTypes.value[0])
    }
  } catch (e) {
    showToast('获取字典类型失败')
  }
}

async function fetchDictData(dictTypeCode) {
  try {
    var res = await api.get('/system/dictionaries/' + dictTypeCode)
    dictData.value = res || []
  } catch (e) {
    dictData.value = []
  }
}

function onRefresh() {
  fetchDictTypes().then(function() {
    refreshing.value = false
    showToast('刷新成功')
  }).catch(function() {
    refreshing.value = false
  })
}

function selectType(dtype) {
  selectedType.value = dtype
  fetchDictData(dtype.dictTypeCode)
}

function handleAddType() {
  isEditingType.value = false
  Object.assign(typeForm, { dictTypeCode: '', dictTypeName: '', description: '' })
  showTypeForm.value = true
}

async function handleSubmitType() {
  submitting.value = true
  try {
    var payload = {
      dictTypeCode: typeForm.dictTypeCode,
      dictTypeName: typeForm.dictTypeName,
      description: typeForm.description
    }
    if (isEditingType.value) {
      await api.put('/system/dictionaries/types/' + typeForm.dictTypeCode, payload)
    } else {
      await api.post('/system/dictionaries/types', payload)
    }
    showToast(isEditingType.value ? '更新成功' : '创建成功')
    showTypeForm.value = false
    fetchDictTypes()
  } catch (e) {
    showToast(e.message || '操作失败')
  } finally {
    submitting.value = false
  }
}

function handleAddData() {
  isEditingData.value = false
  Object.assign(dataForm, {
    dictDataId: '', dictLabel: '', dictValue: '', sortOrder: '0',
    status: 'active', statusLabel: '正常', remark: ''
  })
  showDataForm.value = true
}

function handleEditData(item) {
  isEditingData.value = true
  currentDataId.value = item.dictDataId
  Object.assign(dataForm, {
    dictDataId: item.dictDataId,
    dictLabel: item.dictLabel,
    dictValue: item.dictValue,
    sortOrder: String(item.sortOrder || 0),
    status: item.status || 'active',
    statusLabel: item.status === 'active' ? '正常' : '停用',
    remark: item.remark || ''
  })
  showDataForm.value = true
}

async function handleSubmitData() {
  submitting.value = true
  try {
    var payload = {
      dictLabel: dataForm.dictLabel,
      dictValue: dataForm.dictValue,
      sortOrder: Number(dataForm.sortOrder) || 0,
      status: dataForm.status,
      remark: dataForm.remark
    }
    if (isEditingData.value) {
      await api.put('/system/dictionaries/' + selectedType.value.dictTypeCode + '/data/' + currentDataId.value, payload)
    } else {
      await api.post('/system/dictionaries/' + selectedType.value.dictTypeCode + '/data', payload)
    }
    showToast(isEditingData.value ? '更新成功' : '创建成功')
    showDataForm.value = false
    fetchDictData(selectedType.value.dictTypeCode)
  } catch (e) {
    showToast(e.message || '操作失败')
  } finally {
    submitting.value = false
  }
}

function onDataStatusConfirm(value) {
  dataForm.status = value.selectedOptions[0].value
  dataForm.statusLabel = value.selectedOptions[0].text
  showDataStatusPicker.value = false
}

async function handleDeleteData(item) {
  try {
    await showConfirmDialog({ title: '确认删除', message: '确定删除数据项"' + item.dictLabel + '"吗？' })
    await api.delete('/system/dictionaries/' + selectedType.value.dictTypeCode + '/data/' + item.dictDataId)
    showToast('删除成功')
    fetchDictData(selectedType.value.dictTypeCode)
  } catch (e) {
    if (e !== 'cancel') showToast(e.message || '删除失败')
  }
}

async function handleExport() {
  if (!selectedType.value) return
  try {
    var res = await api.get('/system/dictionaries/' + selectedType.value.dictTypeCode + '/export', {
      responseType: 'blob'
    })
    var blob = new Blob([res], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    var url = window.URL.createObjectURL(blob)
    var link = document.createElement('a')
    link.href = url
    link.download = selectedType.value.dictTypeCode + '.xlsx'
    link.click()
    window.URL.revokeObjectURL(url)
    showToast('导出成功')
  } catch (e) {
    showToast('导出失败')
  }
}
</script>

<style scoped>
.mobile-dict-manage {
  min-height: 100%;
  background: var(--bg-color);
}

.dict-layout {
  display: flex;
  flex-direction: column;
  padding-bottom: 16px;
}

.dict-type-section {
  background: var(--card-bg);
  padding: 12px 16px;
  margin-bottom: 8px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.section-title {
  font-size: var(--font-md);
  font-weight: 600;
  color: var(--text-primary);
}

.section-actions {
  display: flex;
  gap: 6px;
}

.type-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.type-item {
  padding: 8px 14px;
  background: var(--bg-color);
  border-radius: var(--radius-sm);
  cursor: pointer;
  transition: all 0.2s;
  min-width: 80px;
}

.type-item.active {
  background: var(--primary-bg);
  border: 1px solid var(--primary-color);
}

.type-item:active {
  transform: scale(0.97);
}

.type-name {
  font-size: var(--font-sm);
  font-weight: 600;
  color: var(--text-primary);
}

.type-code {
  font-size: var(--font-xs);
  color: var(--text-hint);
  margin-top: 2px;
}

.dict-data-section {
  background: var(--card-bg);
  padding: 12px 16px;
  min-height: 200px;
}

.empty-hint {
  display: flex;
  align-items: center;
  justify-content: center;
}

.data-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.data-item {
  padding: 10px 12px;
  background: var(--bg-color);
  border-radius: var(--radius-sm);
}

.data-item:active {
  background: var(--divider-color);
}

.data-main {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.data-label {
  font-size: var(--font-sm);
  font-weight: 600;
  color: var(--text-primary);
}

.data-value {
  font-size: var(--font-sm);
  color: var(--primary-color);
  font-weight: 500;
}

.data-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 4px;
}

.data-remark {
  font-size: var(--font-xs);
  color: var(--text-hint);
}

.data-sort {
  font-size: var(--font-xs);
  color: var(--text-hint);
}

.swipe-btn {
  height: 100% !important;
}

.form-content {
  padding: 0;
  background: var(--card-bg);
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

.manage-form {
  padding: 16px 0;
}

.manage-form :deep(.van-cell-group--inset) {
  margin: 0;
}

.manage-form :deep(.van-field__label) {
  color: var(--text-secondary);
  width: 80px;
}

.form-actions {
  padding: 16px;
}
</style>
