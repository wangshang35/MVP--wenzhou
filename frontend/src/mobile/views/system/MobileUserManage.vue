<template>
  <div class="mobile-user-manage">
    <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
      <div class="search-bar">
        <van-search
          v-model="searchForm.userName"
          placeholder="搜索用户名"
          shape="round"
          @search="handleSearch"
        />
      </div>
      <div class="filter-bar">
        <van-dropdown-menu active-color="var(--primary-color)">
          <van-dropdown-item v-model="searchForm.status" :options="statusOptions" title="状态" />
        </van-dropdown-menu>
      </div>
      <div class="stats-bar">
        <span>共 <strong>{{ pagination.total }}</strong> 个用户</span>
      </div>
      <div class="user-list" v-if="users.length > 0">
        <van-swipe-cell v-for="user in users" :key="user.userId">
          <div class="user-card" @click="handleEdit(user)">
            <div class="user-card-header">
              <div class="user-title-row">
                <span class="user-name">{{ user.userName }}</span>
                <van-tag :type="getStatusType(user.status)" size="small" round>
                  {{ getStatusLabel(user.status) }}
                </van-tag>
              </div>
            </div>
            <div class="user-card-body">
              <div class="user-meta">
                <div class="meta-item">
                  <van-icon name="user-o" size="14" />
                  <span>{{ user.userId }}</span>
                </div>
                <div class="meta-item">
                  <van-icon name="card" size="14" />
                  <span>{{ user.employeeNo }}</span>
                </div>
              </div>
              <div class="user-roles" v-if="user.roles && user.roles.length > 0">
                <van-tag
                  v-for="role in user.roles"
                  :key="role.roleId"
                  type="primary"
                  size="small"
                  plain
                  round
                  class="role-tag"
                >
                  {{ role.roleName }}
                </van-tag>
              </div>
            </div>
          </div>
          <template #right>
            <van-button
              square
              type="warning"
              text="角色"
              class="swipe-btn"
              @click="handleAssignRole(user)"
            />
            <van-button
              square
              type="danger"
              text="删除"
              class="swipe-btn"
              @click="handleDelete(user)"
            />
          </template>
        </van-swipe-cell>
      </div>
      <van-empty v-else description="暂无用户数据" />
      <div class="load-more" v-if="users.length > 0 && users.length < pagination.total">
        <van-button plain type="primary" size="small" @click="loadMore" :loading="loadingMore">
          加载更多
        </van-button>
      </div>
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
          <h3>{{ isEditing ? '编辑用户' : '新增用户' }}</h3>
          <van-icon name="cross" size="20" @click="showForm = false" color="var(--text-secondary)" />
        </div>
        <van-form @submit="handleSubmit" class="manage-form">
          <van-cell-group inset>
            <van-field
              v-model="form.userId"
              label="登录账户"
              placeholder="请输入登录账户"
              :disabled="isEditing"
              :rules="[{ required: true, message: '请输入登录账户' }]"
              clearable
            />
            <van-field
              v-model="form.employeeNo"
              label="工号"
              placeholder="请输入工号"
              clearable
            />
            <van-field
              v-model="form.userName"
              label="用户名"
              placeholder="请输入用户名"
              :rules="[{ required: true, message: '请输入用户名' }]"
              clearable
            />
            <van-field
              v-if="!isEditing"
              v-model="form.password"
              label="密码"
              type="password"
              placeholder="请输入密码"
              :rules="[{ required: true, message: '请输入密码' }]"
              clearable
            />
            <van-field
              v-model="form.email"
              label="邮箱"
              placeholder="请输入邮箱"
              clearable
            />
            <van-field
              v-model="form.mobile"
              label="手机号"
              placeholder="请输入手机号"
              clearable
            />
            <van-field
              v-model="form.genderLabel"
              is-link
              readonly
              label="性别"
              placeholder="请选择"
              @click="showGenderPicker = true"
            />
            <van-field
              v-model="form.userTypeLabel"
              is-link
              readonly
              label="用户类型"
              placeholder="请选择"
              @click="showUserTypePicker = true"
            />
            <van-field
              v-model="form.orgId"
              label="所属组织"
              placeholder="请输入组织ID"
              clearable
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

    <van-popup v-model:show="showGenderPicker" position="bottom" round>
      <van-picker
        :columns="genderOptions"
        @confirm="onGenderConfirm"
        @cancel="showGenderPicker = false"
        title="选择性别"
      />
    </van-popup>

    <van-popup v-model:show="showUserTypePicker" position="bottom" round>
      <van-picker
        :columns="userTypeOptions"
        @confirm="onUserTypeConfirm"
        @cancel="showUserTypePicker = false"
        title="选择用户类型"
      />
    </van-popup>

    <van-popup v-model:show="showStatusPicker" position="bottom" round>
      <van-picker
        :columns="formStatusOptions"
        @confirm="onFormStatusConfirm"
        @cancel="showStatusPicker = false"
        title="选择状态"
      />
    </van-popup>

    <van-popup
      v-model:show="showRoleDialog"
      position="bottom"
      round
      :style="{ maxHeight: '70vh' }"
    >
      <div class="form-content">
        <div class="form-header">
          <h3>分配角色</h3>
          <van-icon name="cross" size="20" @click="showRoleDialog = false" color="var(--text-secondary)" />
        </div>
        <div class="role-list">
          <van-checkbox-group v-model="selectedRoles">
            <van-cell
              v-for="role in roleList"
              :key="role.roleId"
              :title="role.roleName"
              :label="role.description"
              clickable
              @click="toggleRole(role.roleId)"
            >
              <template #right-icon>
                <van-checkbox :name="role.roleId" :ref="function(el) { if (el) roleCheckboxRefs[role.roleId] = el }" />
              </template>
            </van-cell>
          </van-checkbox-group>
        </div>
        <div class="form-actions">
          <van-button block type="primary" round @click="handleSaveRoles" :loading="submitting">
            保存
          </van-button>
        </div>
      </div>
    </van-popup>

    <van-action-sheet
      v-model:show="showMoreActions"
      :actions="moreActions"
      @select="onMoreActionSelect"
      cancel-text="取消"
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed, nextTick } from 'vue'
import { showToast, showConfirmDialog } from 'vant'
import api from '../../../utils/api.js'

var refreshing = ref(false)
var loadingMore = ref(false)
var submitting = ref(false)
var users = ref([])
var showForm = ref(false)
var isEditing = ref(false)
var showGenderPicker = ref(false)
var showUserTypePicker = ref(false)
var showStatusPicker = ref(false)
var showRoleDialog = ref(false)
var showMoreActions = ref(false)
var currentUserId = ref('')
var roleList = ref([])
var selectedRoles = ref([])
var roleCheckboxRefs = reactive({})

var searchForm = reactive({ userName: '', employeeNo: '', status: '' })
var pagination = reactive({ page: 1, pageSize: 20, total: 0 })

var form = reactive({
  userId: '',
  employeeNo: '',
  userName: '',
  password: '',
  email: '',
  mobile: '',
  gender: 'unknown',
  genderLabel: '未知',
  userType: 'internal',
  userTypeLabel: '内部用户',
  orgId: '',
  status: 'active',
  statusLabel: '正常'
})

var statusOptions = [
  { text: '全部状态', value: '' },
  { text: '正常', value: 'active' },
  { text: '停用', value: 'inactive' },
  { text: '锁定', value: 'locked' },
  { text: '过期', value: 'expired' }
]

var genderOptions = [
  { text: '男', value: 'male' },
  { text: '女', value: 'female' },
  { text: '未知', value: 'unknown' }
]

var userTypeOptions = [
  { text: '内部用户', value: 'internal' },
  { text: '外部用户', value: 'external' }
]

var formStatusOptions = [
  { text: '正常', value: 'active' },
  { text: '停用', value: 'inactive' }
]

var moreActions = computed(function() {
  return [
    { name: '重置密码', color: '#1989fa' },
    { name: '锁定', color: '#ed6a0c' },
    { name: '解锁', color: '#07c160' }
  ]
})

var currentUser = ref(null)

onMounted(function() {
  fetchData()
})

async function fetchData() {
  try {
    var params = {
      page: pagination.page,
      pageSize: pagination.pageSize,
      userName: searchForm.userName || undefined,
      employeeNo: searchForm.employeeNo || undefined,
      status: searchForm.status || undefined
    }
    var res = await api.get('/system/users', { params: params })
    if (pagination.page === 1) {
      users.value = res.items || []
    } else {
      users.value = users.value.concat(res.items || [])
    }
    pagination.total = res.total || 0
  } catch (e) {
    showToast('获取数据失败')
  }
}

function onRefresh() {
  pagination.page = 1
  fetchData().then(function() {
    refreshing.value = false
    showToast('刷新成功')
  }).catch(function() {
    refreshing.value = false
  })
}

function handleSearch() {
  pagination.page = 1
  fetchData()
}

function loadMore() {
  pagination.page++
  loadingMore.value = true
  fetchData().finally(function() {
    loadingMore.value = false
  })
}

function getStatusType(status) {
  var types = { active: 'success', inactive: 'default', locked: 'danger', expired: 'warning' }
  return types[status] || 'default'
}

function getStatusLabel(status) {
  var labels = { active: '正常', inactive: '停用', locked: '锁定', expired: '过期' }
  return labels[status] || status
}

function handleAdd() {
  isEditing.value = false
  Object.assign(form, {
    userId: '', employeeNo: '', userName: '', password: '', email: '', mobile: '',
    gender: 'unknown', genderLabel: '未知', userType: 'internal', userTypeLabel: '内部用户',
    orgId: '', status: 'active', statusLabel: '正常'
  })
  showForm.value = true
}

function handleEdit(user) {
  currentUser.value = user
  isEditing.value = true
  currentUserId.value = user.userId
  Object.assign(form, {
    userId: user.userId,
    employeeNo: user.employeeNo || '',
    userName: user.userName || '',
    password: '',
    email: user.email || '',
    mobile: user.mobile || '',
    gender: user.gender || 'unknown',
    genderLabel: { male: '男', female: '女', unknown: '未知' }[user.gender] || '未知',
    userType: user.userType || 'internal',
    userTypeLabel: { internal: '内部用户', external: '外部用户' }[user.userType] || '内部用户',
    orgId: user.orgId || '',
    status: user.status || 'active',
    statusLabel: getStatusLabel(user.status)
  })
  showMoreActions.value = true
}

async function handleSubmit() {
  submitting.value = true
  try {
    var payload = {
      userId: form.userId,
      employeeNo: form.employeeNo,
      userName: form.userName,
      email: form.email,
      mobile: form.mobile,
      gender: form.gender,
      userType: form.userType,
      orgId: form.orgId,
      status: form.status
    }
    if (isEditing.value) {
      await api.put('/system/users/' + currentUserId.value, payload)
    } else {
      payload.password = form.password
      await api.post('/system/users', payload)
    }
    showToast(isEditing.value ? '更新成功' : '创建成功')
    showForm.value = false
    pagination.page = 1
    fetchData()
  } catch (e) {
    showToast(e.message || '操作失败')
  } finally {
    submitting.value = false
  }
}

function onGenderConfirm(value) {
  form.gender = value.selectedOptions[0].value
  form.genderLabel = value.selectedOptions[0].text
  showGenderPicker.value = false
}

function onUserTypeConfirm(value) {
  form.userType = value.selectedOptions[0].value
  form.userTypeLabel = value.selectedOptions[0].text
  showUserTypePicker.value = false
}

function onFormStatusConfirm(value) {
  form.status = value.selectedOptions[0].value
  form.statusLabel = value.selectedOptions[0].text
  showStatusPicker.value = false
}

async function handleAssignRole(user) {
  currentUserId.value = user.userId
  try {
    var rolesRes = await api.get('/system/roles', { params: { pageSize: 100 } })
    var userRolesRes = await api.get('/system/users/' + user.userId + '/roles')
    roleList.value = Array.isArray(rolesRes) ? rolesRes : (rolesRes.items || [])
    selectedRoles.value = (userRolesRes || []).map(function(ur) { return ur.roleId })
    showRoleDialog.value = true
  } catch (e) {
    showToast('获取角色数据失败')
  }
}

function toggleRole(roleId) {
  var idx = selectedRoles.value.indexOf(roleId)
  if (idx !== -1) {
    selectedRoles.value.splice(idx, 1)
  } else {
    selectedRoles.value.push(roleId)
  }
}

async function handleSaveRoles() {
  submitting.value = true
  try {
    await api.post('/system/users/' + currentUserId.value + '/roles', { roleIds: selectedRoles.value })
    showToast('角色分配成功')
    showRoleDialog.value = false
    fetchData()
  } catch (e) {
    showToast(e.message || '分配失败')
  } finally {
    submitting.value = false
  }
}

async function onMoreActionSelect(action) {
  showMoreActions.value = false
  if (!currentUser.value) return
  var user = currentUser.value
  if (action.name === '重置密码') {
    try {
      await showConfirmDialog({ title: '确认', message: '确定重置用户"' + user.userName + '"的密码吗？' })
      await api.post('/system/users/' + user.userId + '/password/reset', { newPassword: 'Wz@123456' })
      showToast('密码已重置为默认密码')
    } catch (e) {
      if (e !== 'cancel') showToast(e.message || '重置失败')
    }
  } else if (action.name === '锁定') {
    try {
      await api.post('/system/users/' + user.userId + '/lock', { lockReason: '管理员锁定' })
      showToast('用户已锁定')
      fetchData()
    } catch (e) {
      showToast(e.message || '操作失败')
    }
  } else if (action.name === '解锁') {
    try {
      await api.post('/system/users/' + user.userId + '/unlock')
      showToast('用户已解锁')
      fetchData()
    } catch (e) {
      showToast(e.message || '操作失败')
    }
  }
}

async function handleDelete(user) {
  try {
    await showConfirmDialog({ title: '确认删除', message: '确定删除用户"' + user.userName + '"吗？' })
    await api.delete('/system/users/' + user.userId)
    showToast('删除成功')
    pagination.page = 1
    fetchData()
  } catch (e) {
    if (e !== 'cancel') showToast(e.message || '删除失败')
  }
}
</script>

<style scoped>
.mobile-user-manage {
  min-height: 100%;
  background: var(--bg-color);
}

.search-bar {
  background: var(--card-bg);
  padding: 0 8px;
}

.filter-bar {
  margin-bottom: 4px;
}

.stats-bar {
  padding: 8px 16px;
  font-size: var(--font-sm);
  color: var(--text-hint);
}

.user-list {
  padding: 0 16px 90px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.user-card {
  background: var(--card-bg);
  border-radius: var(--radius-md);
  padding: 14px 16px;
  box-shadow: var(--shadow-sm);
}

.user-card:active {
  background: var(--divider-color);
}

.user-card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 10px;
}

.user-title-row {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
  min-width: 0;
}

.user-name {
  font-size: var(--font-md);
  font-weight: 600;
  color: var(--text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.user-card-body {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.user-meta {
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

.user-roles {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}

.role-tag {
  font-size: var(--font-xs) !important;
}

.swipe-btn {
  height: 100% !important;
}

.load-more {
  padding: 12px 16px 90px;
  text-align: center;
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

.role-list {
  padding: 0 16px;
  max-height: 50vh;
  overflow-y: auto;
}
</style>
