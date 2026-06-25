<template>
  <div class="mobile-team-manage">
    <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
      <div class="search-bar">
        <van-search
          v-model="searchKeyword"
          placeholder="搜索团队名称"
          shape="round"
          @search="handleSearch"
          @clear="handleSearch"
        />
      </div>
      <div class="stats-bar">
        <span>共 <strong>{{ pagination.total }}</strong> 个团队</span>
      </div>
      <div class="team-list" v-if="teams.length > 0">
        <van-swipe-cell v-for="team in teams" :key="team.teamId">
          <div class="team-card" @click="handleViewMembers(team)">
            <div class="team-card-header">
              <div class="team-title-row">
                <span class="team-name">{{ team.teamName }}</span>
                <van-tag :type="getStatusType(team.status)" size="small" round>
                  {{ getStatusLabel(team.status) }}
                </van-tag>
              </div>
            </div>
            <div class="team-card-body">
              <div class="team-meta">
                <div class="meta-item">
                  <van-icon name="label-o" size="14" />
                  <span>{{ team.teamCode }}</span>
                </div>
                <div class="meta-item">
                  <van-icon name="friends-o" size="14" />
                  <span>{{ team.memberCount || 0 }} 人</span>
                </div>
              </div>
              <div class="team-desc" v-if="team.description">{{ team.description }}</div>
            </div>
          </div>
          <template #right>
            <van-button
              square
              type="primary"
              text="编辑"
              class="swipe-btn"
              @click="handleEdit(team)"
            />
            <van-button
              v-if="team.status === 'active'"
              square
              type="warning"
              text="停用"
              class="swipe-btn"
              @click="handleChangeStatus(team, 'inactive')"
            />
            <van-button
              v-if="team.status === 'inactive'"
              square
              type="success"
              text="启用"
              class="swipe-btn"
              @click="handleChangeStatus(team, 'active')"
            />
            <van-button
              v-if="team.status !== 'dissolved'"
              square
              type="danger"
              text="解散"
              class="swipe-btn"
              @click="handleChangeStatus(team, 'dissolved')"
            />
            <van-button
              square
              type="danger"
              text="删除"
              class="swipe-btn"
              @click="handleDelete(team)"
            />
          </template>
        </van-swipe-cell>
      </div>
      <van-empty v-else description="暂无团队数据" />
      <div class="load-more" v-if="teams.length > 0 && teams.length < pagination.total">
        <van-button plain type="primary" size="small" @click="loadMore" :loading="loadingMore">
          加载更多
        </van-button>
      </div>
    </van-pull-refresh>

    <div class="fab-btn" @click="handleAdd">
      <van-icon name="plus" size="24" color="#fff" />
    </div>

    <!-- 新增/编辑团队弹窗 -->
    <van-popup
      v-model:show="showForm"
      position="bottom"
      round
      :style="{ maxHeight: '85vh' }"
    >
      <div class="form-content">
        <div class="form-header">
          <h3>{{ isEditing ? '编辑团队' : '新增团队' }}</h3>
          <van-icon name="cross" size="20" @click="showForm = false" color="var(--text-secondary)" />
        </div>
        <van-form @submit="handleSubmit" class="manage-form">
          <van-cell-group inset>
            <van-field
              v-model="form.teamName"
              label="团队名称"
              placeholder="请输入团队名称"
              :rules="[{ required: true, message: '请输入团队名称' }]"
              clearable
            />
            <van-field
              v-model="form.teamCode"
              label="团队编码"
              placeholder="请输入团队编码"
              :rules="[{ required: true, message: '请输入团队编码' }]"
              :disabled="isEditing"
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

    <!-- 状态选择器 -->
    <van-popup v-model:show="showStatusPicker" position="bottom" round>
      <van-picker
        :columns="statusOptions"
        @confirm="onStatusConfirm"
        @cancel="showStatusPicker = false"
        title="选择状态"
      />
    </van-popup>

    <!-- 成员管理弹窗 -->
    <van-popup
      v-model:show="showMemberDialog"
      position="bottom"
      round
      :style="{ maxHeight: '80vh' }"
    >
      <div class="form-content">
        <div class="form-header">
          <h3>{{ currentTeam.teamName }} - 成员管理</h3>
          <van-icon name="cross" size="20" @click="showMemberDialog = false" color="var(--text-secondary)" />
        </div>
        <div class="member-actions">
          <van-button size="small" type="primary" round @click="showAddMember = true">
            <van-icon name="plus" /> 添加成员
          </van-button>
        </div>
        <div class="member-list" v-if="members.length > 0">
          <van-swipe-cell v-for="member in members" :key="member.userId">
            <div class="member-item">
              <div class="member-avatar">
                <van-icon name="manager-o" size="20" color="var(--primary-color)" />
              </div>
              <div class="member-info">
                <span class="member-name">{{ member.userName || member.name }}</span>
                <span class="member-id">{{ member.userId }}</span>
              </div>
              <van-tag v-if="member.isLeader" type="primary" size="small" round>负责人</van-tag>
            </div>
            <template #right>
              <van-button
                square
                type="danger"
                text="移除"
                class="swipe-btn"
                @click="handleRemoveMember(member)"
              />
            </template>
          </van-swipe-cell>
        </div>
        <van-empty v-else description="暂无成员" />
      </div>
    </van-popup>

    <!-- 添加成员弹窗 -->
    <van-dialog
      v-model:show="showAddMember"
      title="添加成员"
      show-cancel-button
      @confirm="handleAddMember"
    >
      <div class="add-member-form">
        <van-field
          v-model="newMemberUserId"
          label="用户ID"
          placeholder="请输入用户ID"
          clearable
        />
        <van-cell center title="设为负责人">
          <template #right-icon>
            <van-switch v-model="newMemberIsLeader" size="20" />
          </template>
        </van-cell>
      </div>
    </van-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { showToast, showConfirmDialog } from 'vant'
import api from '../../../utils/api.js'

var refreshing = ref(false)
var loadingMore = ref(false)
var submitting = ref(false)
var teams = ref([])
var members = ref([])
var showForm = ref(false)
var isEditing = ref(false)
var showStatusPicker = ref(false)
var showMemberDialog = ref(false)
var showAddMember = ref(false)
var searchKeyword = ref('')
var currentTeam = reactive({ teamId: '', teamName: '' })
var currentTeamId = ref('')
var newMemberUserId = ref('')
var newMemberIsLeader = ref(false)

var pagination = reactive({ page: 1, pageSize: 20, total: 0 })

var form = reactive({
  teamId: '',
  teamName: '',
  teamCode: '',
  status: 'active',
  statusLabel: '正常',
  description: ''
})

var statusOptions = [
  { text: '正常', value: 'active' },
  { text: '停用', value: 'inactive' },
  { text: '已解散', value: 'dissolved' }
]

onMounted(function() {
  fetchTeams()
})

async function fetchTeams() {
  try {
    var params = {
      page: pagination.page,
      pageSize: pagination.pageSize,
      keyword: searchKeyword.value || undefined
    }
    var res = await api.get('/system/teams', { params: params })
    if (pagination.page === 1) {
      teams.value = res.items || []
    } else {
      teams.value = teams.value.concat(res.items || [])
    }
    pagination.total = res.total || 0
  } catch (e) {
    // 接口失败时使用模拟数据
    if (pagination.page === 1) {
      teams.value = getMockTeams()
      pagination.total = teams.value.length
    }
  }
}

function getMockTeams() {
  return [
    { teamId: '1', teamName: '温州总行营业部团队', teamCode: 'WZ-HQ-001', status: 'active', memberCount: 12, description: '负责总行周边区域客户拓展与维护' },
    { teamId: '2', teamName: '鹿城区营销团队', teamCode: 'WZ-LC-001', status: 'active', memberCount: 8, description: '鹿城区个人及小微企业金融服务' },
    { teamId: '3', teamName: '龙湾区信贷团队', teamCode: 'WZ-LW-001', status: 'inactive', memberCount: 6, description: '龙湾区信贷业务专项团队' },
    { teamId: '4', teamName: '瓯海区理财团队', teamCode: 'WZ-OH-001', status: 'active', memberCount: 10, description: '瓯海区财富管理与理财服务' },
    { teamId: '5', teamName: '瑞安支行团队', teamCode: 'WZ-RA-001', status: 'dissolved', memberCount: 0, description: '瑞安区域业务团队（已解散）' },
    { teamId: '6', teamName: '乐清支行团队', teamCode: 'WZ-YQ-001', status: 'active', memberCount: 9, description: '乐清区域综合金融服务' }
  ]
}

function onRefresh() {
  pagination.page = 1
  fetchTeams().then(function() {
    refreshing.value = false
    showToast('刷新成功')
  }).catch(function() {
    refreshing.value = false
  })
}

function handleSearch() {
  pagination.page = 1
  fetchTeams()
}

function loadMore() {
  pagination.page++
  loadingMore.value = true
  fetchTeams().finally(function() {
    loadingMore.value = false
  })
}

function getStatusType(status) {
  var types = { active: 'success', inactive: 'default', dissolved: 'danger' }
  return types[status] || 'default'
}

function getStatusLabel(status) {
  var labels = { active: '正常', inactive: '停用', dissolved: '已解散' }
  return labels[status] || status
}

function handleAdd() {
  isEditing.value = false
  Object.assign(form, {
    teamId: '', teamName: '', teamCode: '', status: 'active', statusLabel: '正常', description: ''
  })
  showForm.value = true
}

function handleEdit(team) {
  isEditing.value = true
  currentTeamId.value = team.teamId
  Object.assign(form, {
    teamId: team.teamId,
    teamName: team.teamName,
    teamCode: team.teamCode,
    status: team.status || 'active',
    statusLabel: getStatusLabel(team.status),
    description: team.description || ''
  })
  showForm.value = true
}

async function handleSubmit() {
  submitting.value = true
  try {
    var payload = {
      teamName: form.teamName,
      teamCode: form.teamCode,
      status: form.status,
      description: form.description
    }
    if (isEditing.value) {
      await api.put('/system/teams/' + currentTeamId.value, payload)
    } else {
      await api.post('/system/teams', payload)
    }
    showToast(isEditing.value ? '更新成功' : '创建成功')
    showForm.value = false
    pagination.page = 1
    fetchTeams()
  } catch (e) {
    showToast(e.message || '操作失败')
  } finally {
    submitting.value = false
  }
}

function onStatusConfirm(value) {
  form.status = value.selectedOptions[0].value
  form.statusLabel = value.selectedOptions[0].text
  showStatusPicker.value = false
}

async function handleChangeStatus(team, newStatus) {
  var actionLabels = {
    inactive: '停用',
    active: '启用',
    dissolved: '解散'
  }
  var actionLabel = actionLabels[newStatus] || '变更'
  try {
    await showConfirmDialog({
      title: '确认' + actionLabel,
      message: '确定' + actionLabel + '团队"' + team.teamName + '"吗？' + (newStatus === 'dissolved' ? '解散后不可恢复！' : '')
    })
    await api.put('/system/teams/' + team.teamId + '/status', { status: newStatus })
    showToast(actionLabel + '成功')
    pagination.page = 1
    fetchTeams()
  } catch (e) {
    if (e !== 'cancel') showToast(e.message || actionLabel + '失败')
  }
}

async function handleViewMembers(team) {
  Object.assign(currentTeam, { teamId: team.teamId, teamName: team.teamName })
  try {
    var res = await api.get('/system/teams/' + team.teamId + '/members')
    members.value = res || []
  } catch (e) {
    // 接口失败时使用模拟数据
    members.value = getMockMembers(team.teamId)
  }
  showMemberDialog.value = true
}

function getMockMembers(teamId) {
  return [
    { userId: 'U001', userName: '王建国', isLeader: true },
    { userId: 'U002', userName: '李明华', isLeader: false },
    { userId: 'U003', userName: '张秀英', isLeader: false },
    { userId: 'U004', userName: '陈志强', isLeader: false }
  ]
}

async function handleAddMember() {
  if (!newMemberUserId.value) {
    showToast('请输入用户ID')
    return
  }
  try {
    await api.post('/system/teams/' + currentTeam.teamId + '/members', {
      userId: newMemberUserId.value,
      isLeader: newMemberIsLeader.value
    })
    showToast('添加成功')
    newMemberUserId.value = ''
    newMemberIsLeader.value = false
    var res = await api.get('/system/teams/' + currentTeam.teamId + '/members')
    members.value = res || []
  } catch (e) {
    showToast(e.message || '添加失败')
  }
}

async function handleRemoveMember(member) {
  try {
    await showConfirmDialog({ title: '确认', message: '确定移除该成员吗？' })
    await api.delete('/system/teams/' + currentTeam.teamId + '/members/' + member.userId)
    showToast('移除成功')
    var res = await api.get('/system/teams/' + currentTeam.teamId + '/members')
    members.value = res || []
  } catch (e) {
    if (e !== 'cancel') showToast(e.message || '移除失败')
  }
}

async function handleDelete(team) {
  try {
    await showConfirmDialog({ title: '确认删除', message: '确定删除团队"' + team.teamName + '"吗？此操作不可恢复！' })
    await api.delete('/system/teams/' + team.teamId)
    showToast('删除成功')
    pagination.page = 1
    fetchTeams()
  } catch (e) {
    if (e !== 'cancel') showToast(e.message || '删除失败')
  }
}
</script>

<style scoped>
.mobile-team-manage {
  min-height: 100%;
  background: var(--bg-color);
}

.search-bar {
  background: var(--card-bg);
  padding: 0 8px;
}

.stats-bar {
  padding: 8px 16px;
  font-size: var(--font-sm);
  color: var(--text-hint);
}

.team-list {
  padding: 0 16px 90px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.team-card {
  background: var(--card-bg);
  border-radius: var(--radius-md);
  padding: 14px 16px;
  box-shadow: var(--shadow-sm);
}

.team-card:active {
  background: var(--divider-color);
}

.team-card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 10px;
}

.team-title-row {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
  min-width: 0;
}

.team-name {
  font-size: var(--font-md);
  font-weight: 600;
  color: var(--text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.team-card-body {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.team-meta {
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

.team-desc {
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

.member-actions {
  padding: 12px 16px;
}

.member-list {
  padding: 0 16px 16px;
}

.member-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 0;
  border-bottom: 1px solid var(--divider-color);
}

.member-avatar {
  width: 36px;
  height: 36px;
  background: var(--primary-bg);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.member-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.member-name {
  font-size: var(--font-sm);
  font-weight: 600;
  color: var(--text-primary);
}

.member-id {
  font-size: var(--font-xs);
  color: var(--text-hint);
}

.add-member-form {
  padding: 16px;
}
</style>
