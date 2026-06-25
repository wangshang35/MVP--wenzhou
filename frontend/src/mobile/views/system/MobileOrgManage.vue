<template>
  <div class="mobile-org-manage">
    <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
      <div class="stats-bar">
        <span>共 <strong>{{ orgCount }}</strong> 个组织</span>
      </div>
      <div class="org-tree" v-if="orgTree.length > 0">
        <van-collapse v-model="activeNames">
          <van-collapse-item
            v-for="org in orgTree"
            :key="org.orgId"
            :name="org.orgId"
          >
            <template #title>
              <div class="org-title-row">
                <van-icon name="cluster-o" size="16" color="var(--primary-color)" />
                <span class="org-title">{{ org.orgName }}</span>
                <van-tag :type="getStatusType(org.status)" size="small" round>
                  {{ getStatusLabel(org.status) }}
                </van-tag>
              </div>
            </template>
            <div class="org-info">
              <div class="info-row">
                <span class="info-label">编码</span>
                <span class="info-value">{{ org.orgCode }}</span>
              </div>
              <div class="info-row" v-if="org.orgType">
                <span class="info-label">类型</span>
                <span class="info-value">{{ getOrgTypeLabel(org.orgType) }}</span>
              </div>
              <div class="info-row" v-if="org.leaderUserName">
                <span class="info-label">负责人</span>
                <span class="info-value">{{ org.leaderUserName }}</span>
              </div>
              <div class="info-row" v-if="org.contactPhone">
                <span class="info-label">电话</span>
                <span class="info-value">{{ org.contactPhone }}</span>
              </div>
              <div class="org-actions">
                <van-button size="small" type="primary" plain @click="handleEdit(org)">编辑</van-button>
                <van-button size="small" type="danger" plain @click="handleDelete(org)">删除</van-button>
              </div>
            </div>
            <div v-if="org.children && org.children.length > 0" class="org-children">
              <div
                v-for="child in org.children"
                :key="child.orgId"
                class="org-child-item"
              >
                <div class="child-title-row">
                  <van-icon name="shop-o" size="14" color="var(--text-secondary)" />
                  <span class="child-title">{{ child.orgName }}</span>
                  <van-tag :type="getStatusType(child.status)" size="small" round>
                    {{ getStatusLabel(child.status) }}
                  </van-tag>
                </div>
                <div class="child-info">
                  <span class="child-meta">{{ child.orgCode }}</span>
                  <span class="child-meta" v-if="child.orgType">{{ getOrgTypeLabel(child.orgType) }}</span>
                  <span class="child-meta" v-if="child.leaderUserName">{{ child.leaderUserName }}</span>
                </div>
                <div class="child-actions">
                  <van-button size="mini" type="primary" plain @click="handleEdit(child)">编辑</van-button>
                  <van-button size="mini" type="danger" plain @click="handleDelete(child)">删除</van-button>
                </div>
              </div>
            </div>
          </van-collapse-item>
        </van-collapse>
      </div>
      <van-empty v-else description="暂无组织数据" />
    </van-pull-refresh>

    <div class="fab-btn" @click="handleAdd">
      <van-icon name="plus" size="24" color="#fff" />
    </div>

    <van-popup
      v-model:show="showForm"
      position="bottom"
      round
      :style="{ maxHeight: '85vh' }"
    >
      <div class="form-content">
        <div class="form-header">
          <h3>{{ isEditing ? '编辑组织' : '新增组织' }}</h3>
          <van-icon name="cross" size="20" @click="showForm = false" color="var(--text-secondary)" />
        </div>
        <van-form @submit="handleSubmit" class="manage-form">
          <van-cell-group inset>
            <van-field
              v-model="form.orgCode"
              label="组织编码"
              placeholder="请输入组织编码"
              :rules="[{ required: true, message: '请输入组织编码' }]"
              clearable
            />
            <van-field
              v-model="form.orgName"
              label="组织名称"
              placeholder="请输入组织名称"
              :rules="[{ required: true, message: '请输入组织名称' }]"
              clearable
            />
            <van-field
              v-model="form.orgTypeLabel"
              is-link
              readonly
              label="组织类型"
              placeholder="请选择"
              @click="showOrgTypePicker = true"
            />
            <van-field
              v-model="form.leaderUserId"
              label="负责人ID"
              placeholder="请输入负责人用户ID"
              clearable
            />
            <van-field
              v-model="form.contactPhone"
              label="联系电话"
              placeholder="请输入联系电话"
              clearable
            />
            <van-field
              v-model="form.parentIdLabel"
              is-link
              readonly
              label="上级组织"
              placeholder="请选择"
              @click="showParentPicker = true"
            />
            <van-field
              v-model="form.statusLabel"
              is-link
              readonly
              label="状态"
              placeholder="请选择"
              @click="showStatusPicker = true"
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

    <van-popup v-model:show="showOrgTypePicker" position="bottom" round>
      <van-picker
        :columns="orgTypeOptions"
        @confirm="onOrgTypeConfirm"
        @cancel="showOrgTypePicker = false"
        title="选择组织类型"
      />
    </van-popup>

    <van-popup v-model:show="showStatusPicker" position="bottom" round>
      <van-picker
        :columns="statusOptions"
        @confirm="onStatusConfirm"
        @cancel="showStatusPicker = false"
        title="选择状态"
      />
    </van-popup>

    <van-popup v-model:show="showParentPicker" position="bottom" round>
      <van-picker
        :columns="parentOptions"
        @confirm="onParentConfirm"
        @cancel="showParentPicker = false"
        title="选择上级组织"
      />
    </van-popup>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { showToast, showConfirmDialog } from 'vant'
import api from '../../../utils/api.js'

var refreshing = ref(false)
var submitting = ref(false)
var orgTree = ref([])
var activeNames = ref([])
var showForm = ref(false)
var isEditing = ref(false)
var showOrgTypePicker = ref(false)
var showStatusPicker = ref(false)
var showParentPicker = ref(false)
var currentOrgId = ref('')

var form = reactive({
  orgId: '',
  orgCode: '',
  orgName: '',
  orgType: 'department',
  orgTypeLabel: '部门',
  leaderUserId: '',
  contactPhone: '',
  parentId: '',
  parentIdLabel: '无',
  status: 'active',
  statusLabel: '正常'
})

var orgTypeOptions = [
  { text: '总行', value: 'headquarters' },
  { text: '分行', value: 'branch' },
  { text: '支行', value: 'sub_branch' },
  { text: '部门', value: 'department' },
  { text: '团队', value: 'team' }
]

var statusOptions = [
  { text: '正常', value: 'active' },
  { text: '停用', value: 'inactive' }
]

var parentOptions = computed(function() {
  var opts = [{ text: '无（顶级）', value: '' }]
  function flatten(orgs, prefix) {
    orgs.forEach(function(o) {
      opts.push({ text: prefix + o.orgName, value: o.orgId })
      if (o.children && o.children.length > 0) {
        flatten(o.children, prefix + '  ')
      }
    })
  }
  flatten(orgTree.value, '')
  return opts
})

var orgCount = computed(function() {
  var count = 0
  function countOrgs(orgs) {
    orgs.forEach(function(o) {
      count++
      if (o.children && o.children.length > 0) {
        countOrgs(o.children)
      }
    })
  }
  countOrgs(orgTree.value)
  return count
})

onMounted(function() {
  fetchOrgTree()
})

async function fetchOrgTree() {
  try {
    var res = await api.get('/system/orgs/tree')
    orgTree.value = res || []
  } catch (e) {
    showToast('获取组织数据失败')
  }
}

function onRefresh() {
  fetchOrgTree().then(function() {
    refreshing.value = false
    showToast('刷新成功')
  }).catch(function() {
    refreshing.value = false
  })
}

function getStatusType(status) {
  var types = { active: 'success', inactive: 'default' }
  return types[status] || 'default'
}

function getStatusLabel(status) {
  var labels = { active: '正常', inactive: '停用' }
  return labels[status] || status
}

function getOrgTypeLabel(type) {
  var labels = { headquarters: '总行', branch: '分行', sub_branch: '支行', department: '部门', team: '团队' }
  return labels[type] || type
}

function handleAdd() {
  isEditing.value = false
  Object.assign(form, {
    orgId: '', orgCode: '', orgName: '', orgType: 'department', orgTypeLabel: '部门',
    leaderUserId: '', contactPhone: '', parentId: '', parentIdLabel: '无',
    status: 'active', statusLabel: '正常'
  })
  showForm.value = true
}

function handleEdit(org) {
  isEditing.value = true
  currentOrgId.value = org.orgId
  Object.assign(form, {
    orgId: org.orgId,
    orgCode: org.orgCode,
    orgName: org.orgName,
    orgType: org.orgType || 'department',
    orgTypeLabel: getOrgTypeLabel(org.orgType),
    leaderUserId: org.leaderUserId || '',
    contactPhone: org.contactPhone || '',
    parentId: org.parentId || '',
    parentIdLabel: org.parentId ? '已选择' : '无',
    status: org.status || 'active',
    statusLabel: getStatusLabel(org.status)
  })
  showForm.value = true
}

async function handleSubmit() {
  submitting.value = true
  try {
    var payload = {
      orgCode: form.orgCode,
      orgName: form.orgName,
      orgType: form.orgType,
      leaderUserId: form.leaderUserId || null,
      contactPhone: form.contactPhone,
      parentId: form.parentId || null,
      status: form.status
    }
    if (isEditing.value) {
      await api.put('/system/orgs/' + currentOrgId.value, payload)
    } else {
      await api.post('/system/orgs', payload)
    }
    showToast(isEditing.value ? '更新成功' : '创建成功')
    showForm.value = false
    fetchOrgTree()
  } catch (e) {
    showToast(e.message || '操作失败')
  } finally {
    submitting.value = false
  }
}

function onOrgTypeConfirm(value) {
  form.orgType = value.selectedOptions[0].value
  form.orgTypeLabel = value.selectedOptions[0].text
  showOrgTypePicker.value = false
}

function onStatusConfirm(value) {
  form.status = value.selectedOptions[0].value
  form.statusLabel = value.selectedOptions[0].text
  showStatusPicker.value = false
}

function onParentConfirm(value) {
  form.parentId = value.selectedOptions[0].value
  form.parentIdLabel = value.selectedOptions[0].text
  showParentPicker.value = false
}

async function handleDelete(org) {
  try {
    await showConfirmDialog({ title: '确认删除', message: '确定删除组织"' + org.orgName + '"吗？' })
    await api.delete('/system/orgs/' + org.orgId)
    showToast('删除成功')
    fetchOrgTree()
  } catch (e) {
    if (e !== 'cancel') showToast(e.message || '删除失败')
  }
}
</script>

<style scoped>
.mobile-org-manage {
  min-height: 100%;
  background: var(--bg-color);
}

.stats-bar {
  padding: 12px 16px 8px;
  font-size: var(--font-sm);
  color: var(--text-hint);
}

.org-tree {
  padding: 0 16px 90px;
}

.org-tree :deep(.van-collapse-item) {
  margin-bottom: 8px;
  border-radius: var(--radius-md);
  overflow: hidden;
  box-shadow: var(--shadow-sm);
}

.org-tree :deep(.van-collapse-item__title) {
  background: var(--card-bg);
}

.org-tree :deep(.van-collapse-item__content) {
  background: var(--card-bg);
}

.org-title-row {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
  min-width: 0;
}

.org-title {
  font-size: var(--font-md);
  font-weight: 600;
  color: var(--text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.org-info {
  display: flex;
  flex-direction: column;
  gap: 6px;
  padding-bottom: 10px;
  border-bottom: 1px solid var(--divider-color);
}

.info-row {
  display: flex;
  align-items: center;
  gap: 8px;
}

.info-label {
  font-size: var(--font-xs);
  color: var(--text-hint);
  width: 40px;
  flex-shrink: 0;
}

.info-value {
  font-size: var(--font-sm);
  color: var(--text-secondary);
  word-break: break-all;
}

.org-actions {
  display: flex;
  gap: 8px;
  margin-top: 6px;
}

.org-children {
  margin-top: 10px;
}

.org-child-item {
  padding: 10px;
  background: var(--bg-color);
  border-radius: var(--radius-sm);
  margin-bottom: 8px;
}

.child-title-row {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 6px;
}

.child-title {
  font-size: var(--font-sm);
  font-weight: 600;
  color: var(--text-primary);
}

.child-info {
  display: flex;
  gap: 12px;
  margin-bottom: 6px;
  flex-wrap: wrap;
}

.child-meta {
  font-size: var(--font-xs);
  color: var(--text-hint);
}

.child-actions {
  display: flex;
  gap: 8px;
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
