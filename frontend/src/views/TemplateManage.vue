<template>
  <div class="page-container">
    <main class="main-content">
      <header class="header">
        <h1>建档模板配置</h1>
        <div class="header-actions">
          <el-select v-model="categoryFilter" placeholder="模板分类" style="width: 140px; margin-right: 12px;" @change="loadTemplates">
            <el-option label="全部分类" value="" />
            <el-option label="客户管理" value="customer" />
            <el-option label="金融服务" value="finance" />
            <el-option label="默认" value="default" />
          </el-select>
          <el-select v-model="statusFilter" placeholder="状态筛选" style="width: 130px; margin-right: 12px;" @change="loadTemplates">
            <el-option label="全部状态" value="" />
            <el-option label="草稿" value="draft" />
            <el-option label="已发布" value="published" />
            <el-option label="已归档" value="archived" />
          </el-select>
          <el-input v-model="keyword" placeholder="搜索模板名称" style="width: 200px; margin-right: 12px;" @keyup.enter="loadTemplates" clearable>
            <template #append>
              <el-button @click="loadTemplates">
                <el-icon><component :is="Search" /></el-icon>
              </el-button>
            </template>
          </el-input>
          <el-button type="primary" @click="openCreateDialog">
            <el-icon><component :is="Plus" /></el-icon>
            新建模板
          </el-button>
        </div>
      </header>

      <div class="template-stats">
        <div class="stat-card" :class="{ active: selectedStat === 'all' }" @click="handleStatClick('all')">
          <div class="stat-icon" style="background: #e3f2fd; color: #1976d2;">
            <el-icon><component :is="Notebook" /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ templates.length }}</span>
            <span class="stat-label">总模板</span>
          </div>
        </div>
        <div class="stat-card" :class="{ active: selectedStat === 'draft' }" @click="handleStatClick('draft')">
          <div class="stat-icon" style="background: #fff3e0; color: #f57c00;">
            <el-icon><component :is="Edit" /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ draftCount }}</span>
            <span class="stat-label">草稿</span>
          </div>
        </div>
        <div class="stat-card" :class="{ active: selectedStat === 'published' }" @click="handleStatClick('published')">
          <div class="stat-icon" style="background: #e8f5e9; color: #2e7d32;">
            <el-icon><component :is="CircleCheck" /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ publishedCount }}</span>
            <span class="stat-label">已发布</span>
          </div>
        </div>
        <div class="stat-card" :class="{ active: selectedStat === 'archived' }" @click="handleStatClick('archived')">
          <div class="stat-icon" style="background: #f3e5f5; color: #7b1fa2;">
            <el-icon><component :is="FolderOpened" /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ archivedCount }}</span>
            <span class="stat-label">已归档</span>
          </div>
        </div>
      </div>

      <div class="template-list">
        <div v-for="tpl in filteredTemplates" :key="tpl.id" class="template-card">
          <div class="card-header">
            <div class="card-title-row">
              <el-tag :type="getCategoryType(tpl.category)" size="small" effect="dark">
                {{ getCategoryLabel(tpl.category) }}
              </el-tag>
              <span class="card-title">{{ tpl.name }}</span>
            </div>
            <el-tag :type="getStatusType(tpl.status)" size="small">
              {{ getStatusLabel(tpl.status) }}
            </el-tag>
          </div>
          <div class="card-body">
            <div class="card-meta">
              <span class="meta-item">
                <el-icon><component :is="Key" /></el-icon>
                {{ tpl.code }}
              </span>
              <span class="meta-item">
                <el-icon><component :is="Document" /></el-icon>
                {{ tpl.fields?.length || 0 }} 个字段
              </span>
              <span class="meta-item">
                <el-icon><component :is="Clock" /></el-icon>
                v{{ tpl.version }}
              </span>
            </div>
            <p class="card-desc" v-if="tpl.description">{{ tpl.description }}</p>
          </div>
          <div class="card-footer">
            <span class="update-time">{{ formatTime(tpl.updatedAt) }}</span>
            <div class="card-actions">
              <el-button type="primary" size="small" @click="openDesigner(tpl)">
                <el-icon><component :is="Setting" /></el-icon>
                配置
              </el-button>
              <el-button size="small" @click="openPreview(tpl)">
                <el-icon><component :is="View" /></el-icon>
                预览
              </el-button>
              <el-dropdown trigger="click" @command="(cmd) => handleCommand(cmd, tpl)">
                <el-button size="small">
                  <el-icon><component :is="MoreFilled" /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="edit">
                      <el-icon><component :is="Edit" /></el-icon>编辑信息
                    </el-dropdown-item>
                    <el-dropdown-item command="publish" v-if="tpl.status !== 'published'" divided>
                      <el-icon><component :is="CircleCheck" /></el-icon>发布模板
                    </el-dropdown-item>
                    <el-dropdown-item command="versions">
                      <el-icon><component :is="Clock" /></el-icon>版本历史
                    </el-dropdown-item>
                    <el-dropdown-item command="filing" v-if="tpl.status === 'published'">
                      <el-icon><component :is="DocumentAdd" /></el-icon>发起建档
                    </el-dropdown-item>
                    <el-dropdown-item command="delete" divided>
                      <el-icon><component :is="Delete" /></el-icon>删除
                    </el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </div>
        </div>
        <el-empty v-if="filteredTemplates.length === 0" description="暂无模板数据" :image-size="100" />
      </div>

      <el-dialog v-model="showCreateDialog" :title="editingTemplate ? '编辑模板信息' : '新建模板'" width="560px" destroy-on-close>
        <el-form :model="templateForm" label-width="100px">
          <el-form-item label="模板名称" required>
            <el-input v-model="templateForm.name" placeholder="请输入模板名称" />
          </el-form-item>
          <el-form-item label="模板编码" required>
            <el-input v-model="templateForm.code" placeholder="请输入模板编码（英文大写+下划线）" :disabled="!!editingTemplate" />
          </el-form-item>
          <el-form-item label="模板分类">
            <el-select v-model="templateForm.category" placeholder="请选择分类" style="width: 100%;">
              <el-option label="客户管理" value="customer" />
              <el-option label="金融服务" value="finance" />
              <el-option label="默认" value="default" />
            </el-select>
          </el-form-item>
          <el-form-item label="表单布局">
            <el-radio-group v-model="templateForm.layout">
              <el-radio value="single">单列布局</el-radio>
              <el-radio value="double">双列布局</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="模板描述">
            <el-input v-model="templateForm.description" type="textarea" :rows="3" placeholder="请输入模板描述" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="showCreateDialog = false">取消</el-button>
          <el-button type="primary" @click="saveTemplate">保存</el-button>
        </template>
      </el-dialog>

      <el-dialog v-model="showVersionDialog" title="版本历史" width="700px" destroy-on-close>
        <el-timeline>
          <el-timeline-item
            v-for="ver in versionList"
            :key="ver.id"
            :timestamp="formatTime(ver.createdAt)"
            placement="top"
          >
            <div class="version-item">
              <div class="version-header">
                <el-tag type="primary" size="small">v{{ ver.version }}</el-tag>
                <span class="version-change">{{ ver.changeLog }}</span>
              </div>
              <div class="version-meta">
                <span>{{ ver.fields?.length || 0 }} 个字段</span>
                <span>{{ ver.layout === 'double' ? '双列布局' : '单列布局' }}</span>
              </div>
            </div>
          </el-timeline-item>
        </el-timeline>
        <el-empty v-if="versionList.length === 0" description="暂无版本记录" :image-size="60" />
      </el-dialog>

      <el-dialog v-model="showPublishDialog" title="发布模板" width="450px" destroy-on-close>
        <el-form label-width="100px">
          <el-form-item label="当前版本">
            <el-tag type="primary">v{{ publishingTemplate?.version || 0 }}</el-tag>
            <span style="margin-left: 8px; color: #888;">发布后将变为 v{{ (publishingTemplate?.version || 0) + 1 }}</span>
          </el-form-item>
          <el-form-item label="变更说明">
            <el-input v-model="publishChangeLog" type="textarea" :rows="3" placeholder="请描述本次发布变更内容" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="showPublishDialog = false">取消</el-button>
          <el-button type="primary" @click="confirmPublish">确认发布</el-button>
        </template>
      </el-dialog>
    </main>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import {
  Plus, Notebook, Edit, CircleCheck, FolderOpened, Search,
  Setting, View, MoreFilled, Key, Document, Clock, Delete, DocumentAdd
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '../utils/api.js'

const router = useRouter()

var templates = ref([])
var categoryFilter = ref('')
var statusFilter = ref('')
var keyword = ref('')
var selectedStat = ref('all')

var showCreateDialog = ref(false)
var editingTemplate = ref(null)
var templateForm = ref({ name: '', code: '', category: 'customer', layout: 'double', description: '' })

var showVersionDialog = ref(false)
var versionList = ref([])

var showPublishDialog = ref(false)
var publishingTemplate = ref(null)
var publishChangeLog = ref('')

var draftCount = computed(() => templates.value.filter(t => t.status === 'draft').length)
var publishedCount = computed(() => templates.value.filter(t => t.status === 'published').length)
var archivedCount = computed(() => templates.value.filter(t => t.status === 'archived').length)

var filteredTemplates = computed(() => {
  var result = templates.value
  if (statusFilter.value) result = result.filter(t => t.status === statusFilter.value)
  if (categoryFilter.value) result = result.filter(t => t.category === categoryFilter.value)
  if (keyword.value) {
    var kw = keyword.value.toLowerCase()
    result = result.filter(t => t.name.toLowerCase().includes(kw) || t.code.toLowerCase().includes(kw))
  }
  return result
})

onMounted(() => { loadTemplates() })

function loadTemplates() {
  api.get('/templates', { params: { category: categoryFilter.value, status: statusFilter.value, keyword: keyword.value } })
    .then(data => {
      var list = Array.isArray(data) ? data : (data.data || data.items || [])
      templates.value = list
    })
    .catch(() => {
      fetch('/api/templates')
        .then(r => r.json())
        .then(res => {
          var d = res.data || res
          var list = Array.isArray(d) ? d : (d.data || d.items || [])
          templates.value = list
        })
        .catch(() => { console.log('使用模拟数据') })
    })
}

function handleStatClick(status) {
  selectedStat.value = status
  statusFilter.value = status === 'all' ? '' : status
}

function getCategoryType(cat) {
  var types = { customer: 'primary', finance: 'warning', default: 'info' }
  return types[cat] || 'info'
}

function getCategoryLabel(cat) {
  var labels = { customer: '客户管理', finance: '金融服务', default: '默认' }
  return labels[cat] || cat
}

function getStatusType(status) {
  var types = { draft: 'warning', published: 'success', archived: 'info' }
  return types[status] || 'info'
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

function openCreateDialog() {
  editingTemplate.value = null
  templateForm.value = { name: '', code: '', category: 'customer', layout: 'double', description: '' }
  showCreateDialog.value = true
}

function saveTemplate() {
  if (!templateForm.value.name) { ElMessage.error('请输入模板名称'); return }
  if (!templateForm.value.code) { ElMessage.error('请输入模板编码'); return }

  if (editingTemplate.value) {
    api.put('/templates/' + editingTemplate.value.id, templateForm.value)
      .then(() => { ElMessage.success('更新成功'); showCreateDialog.value = false; loadTemplates() })
      .catch(err => { ElMessage.error(err.message || '更新失败') })
  } else {
    api.post('/templates', templateForm.value)
      .then(() => { ElMessage.success('创建成功'); showCreateDialog.value = false; loadTemplates() })
      .catch(err => { ElMessage.error(err.message || '创建失败') })
  }
}

function openDesigner(tpl) {
  router.push('/templates/designer/' + tpl.id)
}

function openPreview(tpl) {
  router.push('/templates/preview/' + tpl.id)
}

function handleCommand(cmd, tpl) {
  if (cmd === 'edit') {
    editingTemplate.value = tpl
    templateForm.value = { name: tpl.name, code: tpl.code, category: tpl.category, layout: tpl.layout, description: tpl.description }
    showCreateDialog.value = true
  } else if (cmd === 'publish') {
    publishingTemplate.value = tpl
    publishChangeLog.value = ''
    showPublishDialog.value = true
  } else if (cmd === 'versions') {
    loadVersions(tpl.id)
    showVersionDialog.value = true
  } else if (cmd === 'filing') {
    router.push('/templates/filing/' + tpl.id)
  } else if (cmd === 'delete') {
    ElMessageBox.confirm('确定要删除该模板吗？删除后不可恢复。', '删除确认', { type: 'warning' })
      .then(() => {
        api.delete('/templates/' + tpl.id)
          .then(() => { ElMessage.success('删除成功'); loadTemplates() })
          .catch(err => { ElMessage.error(err.message || '删除失败') })
      }).catch(() => {})
  }
}

function confirmPublish() {
  if (!publishingTemplate.value) return
  api.put('/templates/' + publishingTemplate.value.id + '/publish', { changeLog: publishChangeLog.value })
    .then(() => { ElMessage.success('发布成功'); showPublishDialog.value = false; loadTemplates() })
    .catch(err => { ElMessage.error(err.message || '发布失败') })
}

function loadVersions(templateId) {
  api.get('/templates/' + templateId + '/versions')
    .then(data => {
      var list = Array.isArray(data) ? data : (data.data || [])
      versionList.value = list
    })
    .catch(() => { versionList.value = [] })
}
</script>

<style scoped>
.main-content { flex: 1; display: flex; flex-direction: column; }
.header { background: white; padding: 20px 30px; display: flex; justify-content: space-between; align-items: center; box-shadow: 0 2px 8px rgba(0,0,0,0.05); }
.header h1 { font-size: 24px; color: #333; }
.header-actions { display: flex; align-items: center; }

.template-stats { display: flex; gap: 20px; padding: 20px 30px; }
.stat-card { flex: 1; background: white; border-radius: 12px; padding: 20px; display: flex; align-items: center; box-shadow: 0 2px 8px rgba(0,0,0,0.05); cursor: pointer; transition: all 0.3s ease; border: 2px solid transparent; }
.stat-card:hover { box-shadow: 0 4px 16px rgba(0,0,0,0.1); transform: translateY(-2px); }
.stat-card.active { border-color: #409EFF; background: linear-gradient(135deg, #f0f7ff 0%, #e6f0ff 100%); box-shadow: 0 4px 16px rgba(64,158,255,0.2); }
.stat-icon { width: 50px; height: 50px; border-radius: 12px; display: flex; align-items: center; justify-content: center; font-size: 24px; margin-right: 20px; }
.stat-value { display: block; font-size: 28px; font-weight: bold; color: #333; }
.stat-label { display: block; font-size: 14px; color: #888; }

.template-list { flex: 1; padding: 0 30px 30px; display: grid; grid-template-columns: repeat(auto-fill, minmax(440px, 1fr)); gap: 16px; }
.template-card { background: white; border-radius: 12px; box-shadow: 0 2px 8px rgba(0,0,0,0.05); display: flex; flex-direction: column; transition: all 0.2s ease; border-left: 4px solid #409EFF; }
.template-card:hover { box-shadow: 0 4px 16px rgba(0,0,0,0.1); transform: translateY(-1px); }

.card-header { padding: 16px 20px 0; display: flex; justify-content: space-between; align-items: flex-start; }
.card-title-row { display: flex; align-items: center; gap: 10px; flex: 1; min-width: 0; }
.card-title { font-weight: bold; color: #333; font-size: 16px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }

.card-body { padding: 12px 20px; flex: 1; }
.card-meta { display: flex; gap: 16px; margin-bottom: 8px; }
.meta-item { display: flex; align-items: center; gap: 4px; font-size: 13px; color: #888; }
.card-desc { font-size: 14px; color: #666; margin: 0; line-height: 1.5; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }

.card-footer { padding: 12px 20px; border-top: 1px solid #f5f5f5; display: flex; justify-content: space-between; align-items: center; }
.update-time { font-size: 12px; color: #aaa; }
.card-actions { display: flex; gap: 6px; }

.version-item { }
.version-header { display: flex; align-items: center; gap: 10px; margin-bottom: 6px; }
.version-change { font-size: 14px; color: #333; }
.version-meta { display: flex; gap: 16px; font-size: 13px; color: #888; }
</style>
