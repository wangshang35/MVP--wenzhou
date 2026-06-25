<template>
  <div class="mobile-role-manage">
    <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
      <div class="stats-bar">
        <span>共 <strong>{{ roles.length }}</strong> 个角色</span>
      </div>
      <div class="role-list" v-if="roles.length > 0">
        <van-swipe-cell v-for="role in roles" :key="role.roleId">
          <div class="role-card" @click="handleEdit(role)">
            <div class="role-card-header">
              <div class="role-title-row">
                <span class="role-name">{{ role.roleName }}</span>
                <van-tag :type="getStatusType(role.status)" size="small" round>
                  {{ getStatusLabel(role.status) }}
                </van-tag>
              </div>
            </div>
            <div class="role-card-body">
              <div class="role-meta">
                <div class="meta-item">
                  <van-icon name="label-o" size="14" />
                  <span>{{ role.roleCode }}</span>
                </div>
                <div class="meta-item">
                  <van-icon name="cluster-o" size="14" />
                  <span>{{ getTypeLabel(role.roleType) }}</span>
                </div>
              </div>
              <div class="role-desc" v-if="role.description">{{ role.description }}</div>
            </div>
          </div>
          <template #right>
            <van-button
              square
              type="primary"
              text="权限"
              class="swipe-btn"
              @click="handlePermission(role)"
            />
            <van-button
              square
              type="danger"
              text="删除"
              class="swipe-btn"
              @click="handleDelete(role)"
            />
          </template>
        </van-swipe-cell>
      </div>
      <van-empty v-else description="暂无角色数据" />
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
          <h3>{{ isEditing ? '编辑角色' : '新增角色' }}</h3>
          <van-icon name="cross" size="20" @click="showForm = false" color="var(--text-secondary)" />
        </div>
        <van-form @submit="handleSubmit" class="manage-form">
          <van-cell-group inset>
            <van-field
              v-model="form.roleName"
              label="角色名称"
              placeholder="请输入角色名称"
              :rules="[{ required: true, message: '请输入角色名称' }]"
              clearable
            />
            <van-field
              v-model="form.roleCode"
              label="角色编码"
              placeholder="请输入角色编码"
              :rules="[{ required: true, message: '请输入角色编码' }]"
              :disabled="isEditing"
              clearable
            />
            <van-field
              v-model="form.roleTypeLabel"
              is-link
              readonly
              label="角色类型"
              placeholder="请选择"
              @click="showTypePicker = true"
            />
            <van-field
              v-model="form.statusLabel"
              is-link
              readonly
              label="状态"
              placeholder="请选择"
              @click="showStatusPicker = true"
            />
            <van-field
              v-model="form.description"
              label="描述"
              type="textarea"
              placeholder="请输入描述"
              rows="3"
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

    <van-popup v-model:show="showTypePicker" position="bottom" round>
      <van-picker
        :columns="typeOptions"
        @confirm="onTypeConfirm"
        @cancel="showTypePicker = false"
        title="选择角色类型"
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

    <van-popup
      v-model:show="showPermDialog"
      position="bottom"
      round
      :style="{ maxHeight: '80vh' }"
    >
      <div class="form-content">
        <div class="form-header">
          <h3>权限配置</h3>
          <van-icon name="cross" size="20" @click="showPermDialog = false" color="var(--text-secondary)" />
        </div>
        <div class="perm-tree">
          <van-checkbox-group v-model="checkedPermissions">
            <div v-for="menu in menuTree" :key="menu.menuId" class="perm-group">
              <div class="perm-parent">
                <van-checkbox :name="menu.menuId" shape="square" @click="toggleParent(menu)">
                  {{ menu.menuName }}
                </van-checkbox>
              </div>
              <div class="perm-children" v-if="menu.children && menu.children.length > 0">
                <van-checkbox
                  v-for="child in menu.children"
                  :key="child.menuId"
                  :name="child.menuId"
                  shape="square"
                  class="perm-child"
                >
                  {{ child.menuName }}
                </van-checkbox>
              </div>
            </div>
          </van-checkbox-group>
        </div>
        <div class="form-actions">
          <van-button block type="primary" round @click="handleSavePermissions" :loading="submitting">
            保存
          </van-button>
        </div>
      </div>
    </van-popup>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { showToast, showConfirmDialog } from 'vant'
import api from '../../../utils/api.js'

var refreshing = ref(false)
var submitting = ref(false)
var roles = ref([])
var showForm = ref(false)
var isEditing = ref(false)
var showTypePicker = ref(false)
var showStatusPicker = ref(false)
var showPermDialog = ref(false)
var currentRoleId = ref('')
var menuTree = ref([])
var checkedPermissions = ref([])

var form = reactive({
  roleId: '',
  roleName: '',
  roleCode: '',
  roleType: 'custom',
  roleTypeLabel: '自定义',
  status: 'active',
  statusLabel: '正常',
  description: ''
})

var typeOptions = [
  { text: '系统角色', value: 'system' },
  { text: '业务角色', value: 'business' },
  { text: '自定义角色', value: 'custom' }
]

var statusOptions = [
  { text: '正常', value: 'active' },
  { text: '停用', value: 'inactive' }
]

onMounted(function() {
  fetchRoles()
})

async function fetchRoles() {
  try {
    var res = await api.get('/system/roles', { params: { pageSize: 200 } })
    roles.value = Array.isArray(res) ? res : (res.items || [])
  } catch (e) {
    showToast('获取角色数据失败')
  }
}

function onRefresh() {
  fetchRoles().then(function() {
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

function getTypeLabel(type) {
  var labels = { system: '系统角色', business: '业务角色', custom: '自定义角色' }
  return labels[type] || type
}

function handleAdd() {
  isEditing.value = false
  Object.assign(form, {
    roleId: '', roleName: '', roleCode: '', roleType: 'custom', roleTypeLabel: '自定义',
    status: 'active', statusLabel: '正常', description: ''
  })
  showForm.value = true
}

function handleEdit(role) {
  isEditing.value = true
  currentRoleId.value = role.roleId
  Object.assign(form, {
    roleId: role.roleId,
    roleName: role.roleName,
    roleCode: role.roleCode,
    roleType: role.roleType || 'custom',
    roleTypeLabel: getTypeLabel(role.roleType),
    status: role.status || 'active',
    statusLabel: getStatusLabel(role.status),
    description: role.description || ''
  })
  showForm.value = true
}

async function handleSubmit() {
  submitting.value = true
  try {
    var payload = {
      roleName: form.roleName,
      roleCode: form.roleCode,
      roleType: form.roleType,
      status: form.status,
      description: form.description
    }
    if (isEditing.value) {
      await api.put('/system/roles/' + currentRoleId.value, payload)
    } else {
      await api.post('/system/roles', payload)
    }
    showToast(isEditing.value ? '更新成功' : '创建成功')
    showForm.value = false
    fetchRoles()
  } catch (e) {
    showToast(e.message || '操作失败')
  } finally {
    submitting.value = false
  }
}

function onTypeConfirm(value) {
  form.roleType = value.selectedOptions[0].value
  form.roleTypeLabel = value.selectedOptions[0].text
  showTypePicker.value = false
}

function onStatusConfirm(value) {
  form.status = value.selectedOptions[0].value
  form.statusLabel = value.selectedOptions[0].text
  showStatusPicker.value = false
}

async function handlePermission(role) {
  currentRoleId.value = role.roleId
  try {
    var treeRes = await api.get('/system/menus/tree')
    var permRes = await api.get('/system/roles/' + role.roleId + '/permissions')
    menuTree.value = treeRes || []
    checkedPermissions.value = (permRes || []).map(function(p) { return p.menuId || p.permissionId })
    showPermDialog.value = true
  } catch (e) {
    showToast('获取权限数据失败')
  }
}

function toggleParent(menu) {
  var idx = checkedPermissions.value.indexOf(menu.menuId)
  if (idx !== -1) {
    if (menu.children && menu.children.length > 0) {
      menu.children.forEach(function(child) {
        var childIdx = checkedPermissions.value.indexOf(child.menuId)
        if (childIdx !== -1) checkedPermissions.value.splice(childIdx, 1)
      })
    }
  } else {
    if (menu.children && menu.children.length > 0) {
      menu.children.forEach(function(child) {
        if (checkedPermissions.value.indexOf(child.menuId) === -1) {
          checkedPermissions.value.push(child.menuId)
        }
      })
    }
  }
}

async function handleSavePermissions() {
  submitting.value = true
  try {
    await api.post('/system/roles/' + currentRoleId.value + '/permissions', {
      permissionIds: checkedPermissions.value
    })
    showToast('权限配置成功')
    showPermDialog.value = false
  } catch (e) {
    showToast(e.message || '配置失败')
  } finally {
    submitting.value = false
  }
}

async function handleDelete(role) {
  try {
    await showConfirmDialog({ title: '确认删除', message: '确定删除角色"' + role.roleName + '"吗？' })
    await api.delete('/system/roles/' + role.roleId)
    showToast('删除成功')
    fetchRoles()
  } catch (e) {
    if (e !== 'cancel') showToast(e.message || '删除失败')
  }
}
</script>

<style scoped>
.mobile-role-manage {
  min-height: 100%;
  background: var(--bg-color);
}

.stats-bar {
  padding: 12px 16px 8px;
  font-size: var(--font-sm);
  color: var(--text-hint);
}

.role-list {
  padding: 0 16px 90px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.role-card {
  background: var(--card-bg);
  border-radius: var(--radius-md);
  padding: 14px 16px;
  box-shadow: var(--shadow-sm);
}

.role-card:active {
  background: var(--divider-color);
}

.role-card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 10px;
}

.role-title-row {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
  min-width: 0;
}

.role-name {
  font-size: var(--font-md);
  font-weight: 600;
  color: var(--text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.role-card-body {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.role-meta {
  display: flex;
  gap: 16px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: var(--font-xs);
  color: var(--text-secondary);
}

.role-desc {
  font-size: var(--font-sm);
  color: var(--text-hint);
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.swipe-btn {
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

.perm-tree {
  padding: 16px;
  max-height: 55vh;
  overflow-y: auto;
}

.perm-group {
  margin-bottom: 12px;
}

.perm-parent {
  margin-bottom: 6px;
}

.perm-children {
  padding-left: 24px;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.perm-child {
  font-size: var(--font-sm);
}
</style>
