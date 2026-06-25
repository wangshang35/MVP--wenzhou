<template>
  <div class="mobile-template-manage">
    <div class="stats-row">
      <div class="stat-item" :class="{ active: selectedStat === 'all' }" @click="handleStatClick('all')">
        <span class="stat-value">{{ templates.length }}</span>
        <span class="stat-label">总模板</span>
      </div>
      <div class="stat-item" :class="{ active: selectedStat === 'draft' }" @click="handleStatClick('draft')">
        <span class="stat-value draft">{{ draftCount }}</span>
        <span class="stat-label">草稿</span>
      </div>
      <div class="stat-item" :class="{ active: selectedStat === 'published' }" @click="handleStatClick('published')">
        <span class="stat-value published">{{ publishedCount }}</span>
        <span class="stat-label">已发布</span>
      </div>
      <div class="stat-item" :class="{ active: selectedStat === 'archived' }" @click="handleStatClick('archived')">
        <span class="stat-value archived">{{ archivedCount }}</span>
        <span class="stat-label">已归档</span>
      </div>
    </div>

    <div class="search-bar">
      <van-search
        v-model="keyword"
        placeholder="搜索模板名称"
        shape="round"
        @search="loadTemplates"
      />
    </div>

    <div class="filter-bar">
      <van-dropdown-menu active-color="var(--primary-color)">
        <van-dropdown-item v-model="categoryFilter" :options="categoryOptions" title="分类" />
        <van-dropdown-item v-model="statusFilter" :options="statusOptions" title="状态" />
      </van-dropdown-menu>
    </div>

    <div class="template-list" v-if="filteredTemplates.length > 0">
      <van-swipe-cell v-for="tpl in filteredTemplates" :key="tpl.id">
        <div class="template-card" @click="openDesigner(tpl)">
          <div class="card-header">
            <div class="card-title-row">
              <van-tag :type="getCategoryType(tpl.category)" size="medium" round>
                {{ getCategoryLabel(tpl.category) }}
              </van-tag>
              <span class="card-title">{{ tpl.name }}</span>
            </div>
            <van-tag :type="getStatusType(tpl.status)" size="small" round>
              {{ getStatusLabel(tpl.status) }}
            </van-tag>
          </div>
          <div class="card-body">
            <div class="card-meta">
              <div class="meta-item">
                <van-icon name="label-o" size="14" />
                <span>{{ tpl.code }}</span>
              </div>
              <div class="meta-item">
                <van-icon name="orders-o" size="14" />
                <span>{{ tpl.fields?.length || 0 }} 个字段</span>
              </div>
              <div class="meta-item">
                <van-icon name="clock-o" size="14" />
                <span>v{{ tpl.version }}</span>
              </div>
            </div>
            <p class="card-desc" v-if="tpl.description">{{ tpl.description }}</p>
          </div>
          <div class="card-footer">
            <span class="update-time">{{ formatTime(tpl.updatedAt) }}</span>
            <div class="card-actions">
              <van-button size="mini" type="primary" round @click.stop="openDesigner(tpl)">配置</van-button>
              <van-button size="mini" round @click.stop="openPreview(tpl)">预览</van-button>
              <van-button size="mini" round v-if="tpl.status !== 'published'" @click.stop="openPublishDialog(tpl)">发布</van-button>
              <van-button size="mini" round v-if="tpl.status === 'published'" @click.stop="openFiling(tpl)">建档</van-button>
            </div>
          </div>
        </div>
        <template #right>
          <van-button
            square
            type="danger"
            text="删除"
            class="swipe-delete-btn"
            @click="deleteTemplate(tpl)"
          />
        </template>
      </van-swipe-cell>
    </div>

    <van-empty v-if="filteredTemplates.length === 0" description="暂无模板数据" />

    <div class="fab-btn" @click="openCreateForm">
      <van-icon name="plus" size="24" color="#fff" />
    </div>

    <van-popup
      v-model:show="showCreateForm"
      position="bottom"
      round
      :style="{ maxHeight: '85vh' }"
    >
      <div class="form-content">
        <div class="form-header">
          <h3>{{ editingTemplate ? '编辑模板' : '新建模板' }}</h3>
          <van-icon name="cross" size="20" @click="showCreateForm = false" color="var(--text-secondary)" />
        </div>
        <van-form @submit="saveTemplate" class="template-form">
          <van-cell-group inset>
            <van-field
              v-model="templateForm.name"
              label="模板名称"
              placeholder="请输入模板名称"
              :rules="[{ required: true, message: '请输入模板名称' }]"
              clearable
            />
            <van-field
              v-model="templateForm.code"
              label="模板编码"
              placeholder="英文大写+下划线"
              :rules="[{ required: true, message: '请输入模板编码' }]"
              :disabled="!!editingTemplate"
              clearable
            />
            <van-field
              v-model="templateForm.categoryLabel"
              is-link
              readonly
              label="模板分类"
              placeholder="请选择分类"
              @click="showCategoryPicker = true"
            />
            <van-field
              v-model="templateForm.layoutLabel"
              is-link
              readonly
              label="表单布局"
              placeholder="请选择布局"
              @click="showLayoutPicker = true"
            />
            <van-field
              v-model="templateForm.description"
              label="模板描述"
              type="textarea"
              placeholder="请输入模板描述"
              rows="3"
              autosize
            />
          </van-cell-group>
          <div class="form-actions">
            <van-button block type="primary" native-type="submit" round>保存</van-button>
          </div>
        </van-form>
      </div>
    </van-popup>

    <van-popup v-model:show="showCategoryPicker" position="bottom" round>
      <van-picker
        :columns="categoryPickerOptions"
        @confirm="onCategoryConfirm"
        @cancel="showCategoryPicker = false"
        title="选择分类"
      />
    </van-popup>

    <van-popup v-model:show="showLayoutPicker" position="bottom" round>
      <van-picker
        :columns="layoutPickerOptions"
        @confirm="onLayoutConfirm"
        @cancel="showLayoutPicker = false"
        title="选择布局"
      />
    </van-popup>

    <van-popup
      v-model:show="showPublishDialog"
      position="bottom"
      round
      :style="{ maxHeight: '60vh' }"
    >
      <div class="form-content">
        <div class="form-header">
          <h3>发布模板</h3>
          <van-icon name="cross" size="20" @click="showPublishDialog = false" color="var(--text-secondary)" />
        </div>
        <div class="publish-info">
          <div class="publish-version">
            <span>当前版本</span>
            <van-tag type="primary">v{{ publishingTemplate?.version || 0 }}</van-tag>
          </div>
          <p class="publish-hint">发布后将变为 v{{ (publishingTemplate?.version || 0) + 1 }}</p>
        </div>
        <van-field
          v-model="publishChangeLog"
          label="变更说明"
          type="textarea"
          placeholder="请描述本次发布变更内容"
          rows="3"
          autosize
          class="publish-field"
        />
        <div class="form-actions">
          <van-button block type="primary" round @click="confirmPublish">确认发布</van-button>
        </div>
      </div>
    </van-popup>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { showToast, showConfirmDialog } from 'vant'
import api from '../../utils/api.js'

var router = useRouter()

var templates = ref([])
var categoryFilter = ref('')
var statusFilter = ref('')
var keyword = ref('')
var selectedStat = ref('all')

var showCreateForm = ref(false)
var editingTemplate = ref(null)
var templateForm = ref({
  name: '',
  code: '',
  category: 'customer',
  categoryLabel: '客户管理',
  layout: 'double',
  layoutLabel: '双列布局',
  description: ''
})

var showCategoryPicker = ref(false)
var showLayoutPicker = ref(false)

var showPublishDialog = ref(false)
var publishingTemplate = ref(null)
var publishChangeLog = ref('')

var categoryOptions = [
  { text: '全部分类', value: '' },
  { text: '客户管理', value: 'customer' },
  { text: '金融服务', value: 'finance' },
  { text: '默认', value: 'default' }
]

var statusOptions = [
  { text: '全部状态', value: '' },
  { text: '草稿', value: 'draft' },
  { text: '已发布', value: 'published' },
  { text: '已归档', value: 'archived' }
]

var categoryPickerOptions = [
  { text: '客户管理', value: 'customer' },
  { text: '金融服务', value: 'finance' },
  { text: '默认', value: 'default' }
]

var layoutPickerOptions = [
  { text: '单列布局', value: 'single' },
  { text: '双列布局', value: 'double' }
]

var draftCount = computed(function() {
  return templates.value.filter(function(t) { return t.status === 'draft' }).length
})

var publishedCount = computed(function() {
  return templates.value.filter(function(t) { return t.status === 'published' }).length
})

var archivedCount = computed(function() {
  return templates.value.filter(function(t) { return t.status === 'archived' }).length
})

var filteredTemplates = computed(function() {
  var result = templates.value
  if (statusFilter.value) {
    result = result.filter(function(t) { return t.status === statusFilter.value })
  }
  if (categoryFilter.value) {
    result = result.filter(function(t) { return t.category === categoryFilter.value })
  }
  if (keyword.value) {
    var kw = keyword.value.toLowerCase()
    result = result.filter(function(t) {
      return t.name.toLowerCase().indexOf(kw) !== -1 || t.code.toLowerCase().indexOf(kw) !== -1
    })
  }
  return result
})

watch(categoryFilter, function() { loadTemplates() })
watch(statusFilter, function() { loadTemplates() })

onMounted(function() {
  loadTemplates()
})

async function loadTemplates() {
  try {
    var data = await api.get('/templates', {
      params: {
        category: categoryFilter.value,
        status: statusFilter.value,
        keyword: keyword.value
      }
    })
    var list = Array.isArray(data) ? data : (data.data || data.items || [])
    templates.value = list
  } catch (e) {
    templates.value = []
  }
}

function handleStatClick(status) {
  selectedStat.value = status
  statusFilter.value = status === 'all' ? '' : status
}

function getCategoryType(cat) {
  var types = { customer: 'primary', finance: 'warning', default: 'default' }
  return types[cat] || 'default'
}

function getCategoryLabel(cat) {
  var labels = { customer: '客户管理', finance: '金融服务', default: '默认' }
  return labels[cat] || cat
}

function getStatusType(status) {
  var types = { draft: 'warning', published: 'success', archived: 'default' }
  return types[status] || 'default'
}

function getStatusLabel(status) {
  var labels = { draft: '草稿', published: '已发布', archived: '已归档' }
  return labels[status] || status
}

function formatTime(time) {
  if (!time) return '-'
  var d = new Date(time)
  return d.getFullYear() + '-' + String(d.getMonth() + 1).padStart(2, '0') + '-' + String(d.getDate()).padStart(2, '0') + ' ' + String(d.getHours()).padStart(2, '0') + ':' + String(d.getMinutes()).padStart(2, '0')
}

function openCreateForm() {
  editingTemplate.value = null
  templateForm.value = {
    name: '',
    code: '',
    category: 'customer',
    categoryLabel: '客户管理',
    layout: 'double',
    layoutLabel: '双列布局',
    description: ''
  }
  showCreateForm.value = true
}

function onCategoryConfirm(value) {
  templateForm.value.category = value.selectedOptions[0].value
  templateForm.value.categoryLabel = value.selectedOptions[0].text
  showCategoryPicker.value = false
}

function onLayoutConfirm(value) {
  templateForm.value.layout = value.selectedOptions[0].value
  templateForm.value.layoutLabel = value.selectedOptions[0].text
  showLayoutPicker.value = false
}

async function saveTemplate() {
  if (!templateForm.value.name) {
    showToast('请输入模板名称')
    return
  }
  if (!templateForm.value.code) {
    showToast('请输入模板编码')
    return
  }
  var payload = {
    name: templateForm.value.name,
    code: templateForm.value.code,
    category: templateForm.value.category,
    layout: templateForm.value.layout,
    description: templateForm.value.description
  }
  try {
    if (editingTemplate.value) {
      await api.put('/templates/' + editingTemplate.value.id, payload)
      showToast('更新成功')
    } else {
      await api.post('/templates', payload)
      showToast('创建成功')
    }
    showCreateForm.value = false
    loadTemplates()
  } catch (e) {
    showToast(e.message || '保存失败')
  }
}

function openDesigner(tpl) {
  router.push('/m/templates/designer/' + tpl.id)
}

function openPreview(tpl) {
  router.push('/m/templates/preview/' + tpl.id)
}

function openFiling(tpl) {
  router.push('/m/templates/filing/' + tpl.id)
}

function openPublishDialog(tpl) {
  publishingTemplate.value = tpl
  publishChangeLog.value = ''
  showPublishDialog.value = true
}

async function confirmPublish() {
  if (!publishingTemplate.value) return
  try {
    await api.put('/templates/' + publishingTemplate.value.id + '/publish', {
      changeLog: publishChangeLog.value
    })
    showToast('发布成功')
    showPublishDialog.value = false
    loadTemplates()
  } catch (e) {
    showToast(e.message || '发布失败')
  }
}

function deleteTemplate(tpl) {
  showConfirmDialog({
    title: '删除确认',
    message: '确定要删除该模板吗？删除后不可恢复。'
  }).then(function() {
    api.delete('/templates/' + tpl.id).then(function() {
      showToast('删除成功')
      loadTemplates()
    }).catch(function() {
      showToast('删除失败')
    })
  }).catch(function() {})
}
</script>

<style scoped>
.mobile-template-manage {
  min-height: 100%;
  background: var(--bg-color);
}

.stats-row {
  display: flex;
  background: var(--card-bg);
  padding: 12px 8px;
  gap: 6px;
  box-shadow: var(--shadow-sm);
}

.stat-item {
  flex: 1;
  text-align: center;
  padding: 10px 4px;
  border-radius: var(--radius-sm);
  background: var(--bg-color);
  transition: all 0.2s;
}

.stat-item.active {
  background: var(--primary-bg);
  border: 1.5px solid var(--primary-color);
}

.stat-value {
  display: block;
  font-size: 22px;
  font-weight: 700;
  color: var(--text-primary);
  line-height: 1.2;
}

.stat-value.draft {
  color: #f57c00;
}

.stat-value.published {
  color: #2e7d32;
}

.stat-value.archived {
  color: #7b1fa2;
}

.stat-label {
  display: block;
  font-size: var(--font-xs);
  color: var(--text-hint);
  margin-top: 2px;
}

.search-bar {
  background: var(--card-bg);
  padding: 0 8px;
}

.filter-bar {
  margin-bottom: 4px;
}

.template-list {
  padding: 0 16px 90px;
}

.template-card {
  background: var(--card-bg);
  border-radius: var(--radius-md);
  padding: 14px 16px;
  margin-bottom: 10px;
  box-shadow: var(--shadow-sm);
  border-left: 4px solid var(--primary-color);
}

.template-card:active {
  background: var(--divider-color);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 10px;
}

.card-title-row {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
  min-width: 0;
}

.card-title {
  font-size: var(--font-md);
  font-weight: 600;
  color: var(--text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.card-body {
  margin-bottom: 10px;
}

.card-meta {
  display: flex;
  gap: 14px;
  margin-bottom: 6px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: var(--font-xs);
  color: var(--text-hint);
}

.card-desc {
  font-size: var(--font-sm);
  color: var(--text-secondary);
  margin: 0;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 10px;
  border-top: 1px solid var(--divider-color);
}

.update-time {
  font-size: var(--font-xs);
  color: var(--text-hint);
}

.card-actions {
  display: flex;
  gap: 6px;
}

.swipe-delete-btn {
  height: 100% !important;
}

.fab-btn {
  position: fixed;
  right: 20px;
  bottom: 95px;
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

.template-form {
  padding: 16px 0;
}

.template-form :deep(.van-cell-group--inset) {
  margin: 0;
}

.template-form :deep(.van-field__label) {
  color: var(--text-secondary);
  width: 80px;
}

.form-actions {
  padding: 16px;
}

.publish-info {
  padding: 16px;
}

.publish-version {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: var(--font-md);
  color: var(--text-primary);
}

.publish-hint {
  font-size: var(--font-sm);
  color: var(--text-hint);
  margin: 8px 0 0;
}

.publish-field {
  padding: 0 16px;
}

.publish-field :deep(.van-field__label) {
  color: var(--text-secondary);
  width: 80px;
}
</style>
