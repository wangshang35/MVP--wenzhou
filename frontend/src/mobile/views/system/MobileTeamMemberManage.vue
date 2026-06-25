<template>
  <div class="mobile-team-member-manage">
    <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
      <!-- 团队搜索与选择 -->
      <div class="search-bar">
        <van-search
          v-model="teamSearchKeyword"
          placeholder="搜索团队名称"
          shape="round"
          @search="handleTeamSearch"
          @clear="handleTeamSearch"
        />
      </div>

      <!-- 团队选择下拉 -->
      <div class="team-selector" v-if="filteredTeams.length > 0">
        <van-dropdown-menu active-color="var(--primary-color)">
          <van-dropdown-item
            v-model="currentTeamId"
            :options="teamDropdownOptions"
            title="选择团队"
            @change="handleTeamChange"
          />
        </van-dropdown-menu>
      </div>

      <!-- 成员筛选栏 -->
      <div class="filter-bar" v-if="currentTeamId">
        <van-dropdown-menu active-color="var(--primary-color)">
          <van-dropdown-item v-model="filterRole" :options="roleFilterOptions" title="角色" />
          <van-dropdown-item v-model="filterWorkStatus" :options="workStatusFilterOptions" title="工作状态" />
        </van-dropdown-menu>
      </div>

      <!-- 统计栏 -->
      <div class="stats-bar">
        <span v-if="currentTeamId">共 <strong>{{ filteredMembers.length }}</strong> 名成员</span>
        <span v-else>请先选择团队</span>
      </div>

      <!-- 成员列表 -->
      <div class="member-list" v-if="currentTeamId && filteredMembers.length > 0">
        <van-swipe-cell v-for="member in filteredMembers" :key="member.userId">
          <div class="member-card" @click="handleShowDetail(member)">
            <div class="member-card-header">
              <div class="member-avatar" :class="'member-avatar--' + member.memberRole">
                <van-icon name="manager-o" size="20" />
              </div>
              <div class="member-main">
                <div class="member-title-row">
                  <span class="member-name">{{ member.userName }}</span>
                  <van-tag :type="getRoleTagType(member.memberRole)" size="small" round>
                    {{ getRoleLabel(member.memberRole) }}
                  </van-tag>
                </div>
                <div class="member-meta">
                  <div class="meta-item">
                    <van-icon name="card" size="12" />
                    <span>{{ member.employeeNo }}</span>
                  </div>
                  <div class="meta-item">
                    <van-tag :type="getWorkStatusTagType(member.workStatus)" size="small" plain round>
                      {{ getWorkStatusLabel(member.workStatus) }}
                    </van-tag>
                  </div>
                  <div class="meta-item online-item">
                    <span class="online-dot" :class="member.onlineStatus === 'online' ? 'online-dot--on' : 'online-dot--off'"></span>
                    <span>{{ member.onlineStatus === 'online' ? '在线' : '离线' }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
          <template #right>
            <van-button
              square
              type="primary"
              text="角色"
              class="swipe-btn"
              @click="handleOpenChangeRole(member)"
            />
            <van-button
              square
              type="warning"
              text="状态"
              class="swipe-btn"
              @click="handleOpenChangeStatus(member)"
            />
            <van-button
              square
              type="danger"
              text="移除"
              class="swipe-btn"
              @click="handleOpenRemoveMember(member)"
            />
          </template>
        </van-swipe-cell>
      </div>
      <van-empty v-if="currentTeamId && filteredMembers.length === 0 && !memberLoading" description="暂无成员数据" />
      <van-empty v-if="!currentTeamId" description="请先选择团队" />

      <!-- 加载更多 -->
      <div class="load-more" v-if="currentTeamId && members.length > 0 && members.length < memberPagination.total">
        <van-button plain type="primary" size="small" @click="loadMoreMembers" :loading="loadingMore">
          加载更多
        </van-button>
      </div>
    </van-pull-refresh>

    <!-- 添加成员按钮 -->
    <div class="fab-btn" v-if="currentTeamId" @click="handleOpenAddMember">
      <van-icon name="plus" size="24" color="#fff" />
    </div>

    <!-- 添加成员弹窗 -->
    <van-dialog
      v-model:show="showAddMemberDialog"
      title="添加成员"
      show-cancel-button
      @confirm="handleSubmitAddMember"
      :before-close="handleAddMemberBeforeClose"
    >
      <div class="add-member-form">
        <van-field
          v-model="addMemberForm.searchKeyword"
          label="搜索用户"
          placeholder="输入姓名或工号搜索"
          clearable
          @update:model-value="handleSearchAvailableUsers"
        />
        <div class="available-user-list" v-if="availableUsers.length > 0">
          <van-checkbox-group v-model="addMemberForm.selectedUsers">
            <van-cell
              v-for="user in availableUsers"
              :key="user.userId"
              clickable
              @click="toggleAvailableUser(user.userId)"
            >
              <template #title>
                <div class="available-user-info">
                  <span class="available-user-name">{{ user.userName }}</span>
                  <span class="available-user-no">{{ user.employeeNo }}</span>
                  <van-tag v-if="user.currentTeam" type="warning" size="small" plain round>
                    已在: {{ user.currentTeam }}
                  </van-tag>
                </div>
              </template>
              <template #right-icon>
                <van-checkbox :name="user.userId" />
              </template>
            </van-cell>
          </van-checkbox-group>
        </div>
        <van-empty v-if="addMemberForm.searchKeyword && availableUsers.length === 0 && !availableUserLoading" description="未找到用户" :image-size="40" />
        <van-field
          v-model="addMemberForm.roleLabel"
          is-link
          readonly
          label="分配角色"
          placeholder="请选择"
          @click="showAddRolePicker = true"
        />
        <div class="add-member-warning" v-if="hasUserInOtherTeam">
          <van-notice-bar
            text="所选用户中存在已加入其他团队的成员，添加后将从原团队移除"
            left-icon="warning-o"
            :scrollable="false"
            wrapable
          />
        </div>
      </div>
    </van-dialog>

    <!-- 添加成员角色选择器 -->
    <van-popup v-model:show="showAddRolePicker" position="bottom" round>
      <van-picker
        :columns="rolePickerOptions"
        @confirm="onAddRoleConfirm"
        @cancel="showAddRolePicker = false"
        title="选择角色"
      />
    </van-popup>

    <!-- 变更角色弹窗 -->
    <van-dialog
      v-model:show="showChangeRoleDialog"
      title="变更角色"
      show-cancel-button
      @confirm="handleSubmitChangeRole"
    >
      <div class="change-role-form">
        <van-cell title="成员" :value="changeRoleTarget?.userName" />
        <van-cell title="当前角色">
          <template #value>
            <van-tag :type="getRoleTagType(changeRoleTarget?.memberRole)" size="small" round>
              {{ getRoleLabel(changeRoleTarget?.memberRole) }}
            </van-tag>
          </template>
        </van-cell>
        <van-field
          v-model="changeRoleForm.roleLabel"
          is-link
          readonly
          label="新角色"
          placeholder="请选择"
          @click="showChangeRolePicker = true"
        />
      </div>
    </van-dialog>

    <!-- 变更角色选择器 -->
    <van-popup v-model:show="showChangeRolePicker" position="bottom" round>
      <van-picker
        :columns="rolePickerOptions"
        @confirm="onChangeRoleConfirm"
        @cancel="showChangeRolePicker = false"
        title="选择新角色"
      />
    </van-popup>

    <!-- 变更工作状态弹窗 -->
    <van-popup
      v-model:show="showChangeStatusDialog"
      position="bottom"
      round
      :style="{ maxHeight: '80vh' }"
    >
      <div class="form-content">
        <div class="form-header">
          <h3>变更工作状态</h3>
          <van-icon name="cross" size="20" @click="showChangeStatusDialog = false" color="var(--text-secondary)" />
        </div>
        <div class="status-form">
          <van-cell title="成员" :value="changeStatusTarget?.userName" />
          <van-cell title="当前状态">
            <template #value>
              <van-tag :type="getWorkStatusTagType(changeStatusTarget?.workStatus)" size="small" round>
                {{ getWorkStatusLabel(changeStatusTarget?.workStatus) }}
              </van-tag>
            </template>
          </van-cell>
          <van-field
            v-model="changeStatusForm.statusLabel"
            is-link
            readonly
            label="新状态"
            placeholder="请选择"
            @click="showChangeStatusPicker = true"
          />
          <template v-if="changeStatusForm.workStatus === 'resigned'">
            <van-notice-bar
              text="离职操作将召回该成员名下所有客户，请确认客户处理方式"
              left-icon="warning-o"
              :scrollable="false"
              wrapable
            />
            <van-cell title="客户处理方式">
              <template #value>
                <van-radio-group v-model="changeStatusForm.customerHandleType" direction="horizontal">
                  <van-radio name="pool">退回公海池</van-radio>
                  <van-radio name="transfer">转移成员</van-radio>
                </van-radio-group>
              </template>
            </van-cell>
            <van-field
              v-if="changeStatusForm.customerHandleType === 'transfer'"
              v-model="changeStatusForm.targetMemberLabel"
              is-link
              readonly
              label="转移目标"
              placeholder="请选择成员"
              @click="showTransferPicker = true"
            />
          </template>
          <div class="form-actions">
            <van-button block type="primary" round @click="handleSubmitChangeStatus" :loading="submitting">
              确认变更
            </van-button>
          </div>
        </div>
      </div>
    </van-popup>

    <!-- 变更状态选择器 -->
    <van-popup v-model:show="showChangeStatusPicker" position="bottom" round>
      <van-picker
        :columns="workStatusPickerOptions"
        @confirm="onChangeStatusConfirm"
        @cancel="showChangeStatusPicker = false"
        title="选择状态"
      />
    </van-popup>

    <!-- 转移目标成员选择器 -->
    <van-popup v-model:show="showTransferPicker" position="bottom" round>
      <van-picker
        :columns="transferTargetOptions"
        @confirm="onTransferTargetConfirm"
        @cancel="showTransferPicker = false"
        title="选择转移目标"
      />
    </van-popup>

    <!-- 移除成员弹窗 -->
    <van-popup
      v-model:show="showRemoveDialog"
      position="bottom"
      round
      :style="{ maxHeight: '80vh' }"
    >
      <div class="form-content">
        <div class="form-header">
          <h3>移除成员</h3>
          <van-icon name="cross" size="20" @click="showRemoveDialog = false" color="var(--text-secondary)" />
        </div>
        <div class="remove-form">
          <van-notice-bar
            :text="'确定移除成员「' + (removeTarget?.userName || '') + '」吗？此操作不可恢复！'"
            left-icon="warning-o"
            color="var(--danger-color)"
            background="var(--danger-light)"
            :scrollable="false"
            wrapable
          />
          <van-cell title="客户处理方式">
            <template #value>
              <van-radio-group v-model="removeForm.customerHandleType" direction="horizontal">
                <van-radio name="pool">退回公海池</van-radio>
                <van-radio name="transfer">转移成员</van-radio>
              </van-radio-group>
            </template>
          </van-cell>
          <van-field
            v-if="removeForm.customerHandleType === 'transfer'"
            v-model="removeForm.targetMemberLabel"
            is-link
            readonly
            label="转移目标"
            placeholder="请选择成员"
            @click="showRemoveTransferPicker = true"
          />
          <div class="form-actions">
            <van-button block type="danger" round @click="handleSubmitRemoveMember" :loading="submitting">
              确认移除
            </van-button>
          </div>
        </div>
      </div>
    </van-popup>

    <!-- 移除时转移目标选择器 -->
    <van-popup v-model:show="showRemoveTransferPicker" position="bottom" round>
      <van-picker
        :columns="removeTransferTargetOptions"
        @confirm="onRemoveTransferTargetConfirm"
        @cancel="showRemoveTransferPicker = false"
        title="选择转移目标"
      />
    </van-popup>

    <!-- 成员详情弹窗 -->
    <van-popup
      v-model:show="showDetailPopup"
      position="bottom"
      round
      :style="{ maxHeight: '85vh' }"
    >
      <div class="form-content" v-if="selectedMember">
        <div class="form-header">
          <h3>成员详情</h3>
          <van-icon name="cross" size="20" @click="showDetailPopup = false" color="var(--text-secondary)" />
        </div>
        <div class="detail-content">
          <!-- 基本信息 -->
          <div class="detail-section">
            <div class="detail-section__title">基本信息</div>
            <van-cell-group inset>
              <van-cell title="姓名" :value="memberDetail.userName || '-'" />
              <van-cell title="工号" :value="memberDetail.employeeNo || '-'" />
              <van-cell title="手机号" :value="memberDetail.mobile || '-'" />
              <van-cell title="邮箱" :value="memberDetail.email || '-'" />
              <van-cell title="加入日期" :value="formatDate(memberDetail.joinDate)" />
              <van-cell title="角色">
                <template #value>
                  <van-tag :type="getRoleTagType(memberDetail.memberRole)" size="small" round>
                    {{ getRoleLabel(memberDetail.memberRole) }}
                  </van-tag>
                </template>
              </van-cell>
              <van-cell title="工作状态">
                <template #value>
                  <van-tag :type="getWorkStatusTagType(memberDetail.workStatus)" size="small" round>
                    {{ getWorkStatusLabel(memberDetail.workStatus) }}
                  </van-tag>
                </template>
              </van-cell>
              <van-cell title="在线状态">
                <template #value>
                  <span class="online-dot" :class="memberDetail.onlineStatus === 'online' ? 'online-dot--on' : 'online-dot--off'"></span>
                  {{ memberDetail.onlineStatus === 'online' ? '在线' : '离线' }}
                </template>
              </van-cell>
            </van-cell-group>
          </div>

          <!-- 客户分布统计 -->
          <div class="detail-section">
            <div class="detail-section__title">客户分布统计</div>
            <div class="stat-grid">
              <div class="stat-grid__item stat-grid__item--total">
                <div class="stat-grid__value">{{ customerStats.total }}</div>
                <div class="stat-grid__label">客户总数</div>
              </div>
              <div class="stat-grid__item stat-grid__item--strong">
                <div class="stat-grid__value">{{ customerStats.strong }}</div>
                <div class="stat-grid__label">强意向</div>
              </div>
              <div class="stat-grid__item stat-grid__item--cultivating">
                <div class="stat-grid__value">{{ customerStats.cultivating }}</div>
                <div class="stat-grid__label">培育中</div>
              </div>
              <div class="stat-grid__item stat-grid__item--no-intention">
                <div class="stat-grid__value">{{ customerStats.noIntention }}</div>
                <div class="stat-grid__label">无意向</div>
              </div>
              <div class="stat-grid__item stat-grid__item--lost">
                <div class="stat-grid__value">{{ customerStats.lost }}</div>
                <div class="stat-grid__label">流失</div>
              </div>
              <div class="stat-grid__item stat-grid__item--protected">
                <div class="stat-grid__value">{{ customerStats.protected }}</div>
                <div class="stat-grid__label">保护期</div>
              </div>
              <div class="stat-grid__item stat-grid__item--warning">
                <div class="stat-grid__value">{{ customerStats.warning }}</div>
                <div class="stat-grid__label">预警</div>
              </div>
            </div>
          </div>

          <!-- 操作按钮 -->
          <div class="detail-actions">
            <van-button block type="primary" round @click="handleOpenChangeRole(selectedMember); showDetailPopup = false">
              变更角色
            </van-button>
            <van-button block type="warning" round @click="handleOpenChangeStatus(selectedMember); showDetailPopup = false">
              变更状态
            </van-button>
            <van-button block type="danger" round @click="handleOpenRemoveMember(selectedMember); showDetailPopup = false">
              移除成员
            </van-button>
          </div>
        </div>
      </div>
    </van-popup>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { showToast, showConfirmDialog } from 'vant'
import api from '../../../utils/api.js'

// ==================== 通用工具 ====================
function formatDate(date) {
  return date ? new Date(date).toLocaleString('zh-CN') : '-'
}

function getRoleTagType(role) {
  var types = { supervisor: 'danger', manager: 'primary', assistant: 'success' }
  return types[role] || 'default'
}

function getRoleLabel(role) {
  var labels = { supervisor: '主管', manager: '客户经理', assistant: '助理' }
  return labels[role] || role
}

function getWorkStatusTagType(status) {
  var types = { active: 'success', vacation: 'warning', resigned: 'danger' }
  return types[status] || 'default'
}

function getWorkStatusLabel(status) {
  var labels = { active: '在职', vacation: '休假', resigned: '离职' }
  return labels[status] || status
}

// ==================== 团队列表 ====================
var teams = ref([])
var teamSearchKeyword = ref('')
var currentTeamId = ref('')
var currentTeamName = ref('')
var refreshing = ref(false)

var filteredTeams = computed(function() {
  if (!teamSearchKeyword.value) return teams.value
  var keyword = teamSearchKeyword.value.toLowerCase()
  return teams.value.filter(function(t) {
    return t.teamName.toLowerCase().includes(keyword)
  })
})

var teamDropdownOptions = computed(function() {
  var options = [{ text: '请选择团队', value: '' }]
  filteredTeams.value.forEach(function(t) {
    options.push({
      text: t.teamName + ' (' + (t.memberCount || 0) + '人)',
      value: t.teamId
    })
  })
  return options
})

async function fetchTeams() {
  try {
    var res = await api.get('/system/teams', { params: { pageSize: 200 } })
    teams.value = Array.isArray(res) ? res : (res.items || [])
  } catch (e) {
    teams.value = getMockTeams()
  }
}

function getMockTeams() {
  return [
    { teamId: '1', teamName: '温州总行营业部团队', teamCode: 'WZ-HQ-001', status: 'active', memberCount: 12 },
    { teamId: '2', teamName: '鹿城区营销团队', teamCode: 'WZ-LC-001', status: 'active', memberCount: 8 },
    { teamId: '3', teamName: '龙湾区信贷团队', teamCode: 'WZ-LW-001', status: 'inactive', memberCount: 6 },
    { teamId: '4', teamName: '瓯海区理财团队', teamCode: 'WZ-OH-001', status: 'active', memberCount: 10 },
    { teamId: '6', teamName: '乐清支行团队', teamCode: 'WZ-YQ-001', status: 'active', memberCount: 9 }
  ]
}

function handleTeamSearch() {
  // filteredTeams is computed, auto-updates
}

function handleTeamChange(value) {
  currentTeamId.value = value
  var team = teams.value.find(function(t) { return t.teamId === value })
  currentTeamName.value = team ? team.teamName : ''
  selectedMember.value = null
  memberDetail.value = {}
  fetchMembers()
}

// ==================== 成员列表 ====================
var members = ref([])
var memberLoading = ref(false)
var loadingMore = ref(false)
var filterRole = ref('')
var filterWorkStatus = ref('')
var memberPagination = reactive({ page: 1, pageSize: 20, total: 0 })

var roleFilterOptions = [
  { text: '全部角色', value: '' },
  { text: '主管', value: 'supervisor' },
  { text: '客户经理', value: 'manager' },
  { text: '助理', value: 'assistant' }
]

var workStatusFilterOptions = [
  { text: '全部状态', value: '' },
  { text: '在职', value: 'active' },
  { text: '休假', value: 'vacation' },
  { text: '离职', value: 'resigned' }
]

var filteredMembers = computed(function() {
  var result = members.value
  if (filterRole.value) {
    result = result.filter(function(m) { return m.memberRole === filterRole.value })
  }
  if (filterWorkStatus.value) {
    result = result.filter(function(m) { return m.workStatus === filterWorkStatus.value })
  }
  return result
})

async function fetchMembers() {
  if (!currentTeamId.value) return
  memberLoading.value = true
  try {
    var res = await api.get('/system/teams/' + currentTeamId.value + '/members', {
      params: { page: memberPagination.page, pageSize: memberPagination.pageSize }
    })
    var items = Array.isArray(res) ? res : (res.items || [])
    if (memberPagination.page === 1) {
      members.value = items
    } else {
      members.value = members.value.concat(items)
    }
    memberPagination.total = res.total || items.length
  } catch (e) {
    if (memberPagination.page === 1) {
      members.value = getMockMembers()
      memberPagination.total = members.value.length
    }
  } finally {
    memberLoading.value = false
  }
}

function getMockMembers() {
  return [
    { userId: 'U001', userName: '王建国', employeeNo: 'WZ001', memberRole: 'supervisor', workStatus: 'active', onlineStatus: 'online', lastLoginTime: '2026-06-08T09:30:00' },
    { userId: 'U002', userName: '李明华', employeeNo: 'WZ002', memberRole: 'manager', workStatus: 'active', onlineStatus: 'offline', lastLoginTime: '2026-06-07T17:20:00' },
    { userId: 'U003', userName: '张秀英', employeeNo: 'WZ003', memberRole: 'manager', workStatus: 'vacation', onlineStatus: 'offline', lastLoginTime: '2026-06-05T10:15:00' },
    { userId: 'U004', userName: '陈志强', employeeNo: 'WZ004', memberRole: 'assistant', workStatus: 'active', onlineStatus: 'online', lastLoginTime: '2026-06-08T08:45:00' },
    { userId: 'U005', userName: '刘美玲', employeeNo: 'WZ005', memberRole: 'manager', workStatus: 'active', onlineStatus: 'online', lastLoginTime: '2026-06-08T10:00:00' },
    { userId: 'U006', userName: '赵大伟', employeeNo: 'WZ006', memberRole: 'assistant', workStatus: 'resigned', onlineStatus: 'offline', lastLoginTime: '2026-05-20T14:30:00' }
  ]
}

function loadMoreMembers() {
  memberPagination.page++
  loadingMore.value = true
  fetchMembers().finally(function() {
    loadingMore.value = false
  })
}

function onRefresh() {
  memberPagination.page = 1
  var refreshTasks = [fetchTeams()]
  if (currentTeamId.value) {
    refreshTasks.push(fetchMembers())
  }
  Promise.all(refreshTasks).then(function() {
    refreshing.value = false
    showToast('刷新成功')
  }).catch(function() {
    refreshing.value = false
  })
}

// ==================== 成员详情 ====================
var showDetailPopup = ref(false)
var selectedMember = ref(null)
var memberDetail = ref({})
var detailLoading = ref(false)

var customerStats = computed(function() {
  var stats = memberDetail.value.customerStats || {}
  return {
    total: stats.total || 0,
    strong: stats.strong || 0,
    cultivating: stats.cultivating || 0,
    noIntention: stats.noIntention || 0,
    lost: stats.lost || 0,
    protected: stats.protected || 0,
    warning: stats.warning || 0
  }
})

async function handleShowDetail(member) {
  selectedMember.value = member
  showDetailPopup.value = true
  detailLoading.value = true
  try {
    var res = await api.get('/system/teams/' + currentTeamId.value + '/members/' + member.userId + '/detail')
    memberDetail.value = res || {}
  } catch (e) {
    memberDetail.value = getMockMemberDetail(member)
  } finally {
    detailLoading.value = false
  }
}

function getMockMemberDetail(member) {
  return {
    userName: member.userName,
    employeeNo: member.employeeNo,
    mobile: '138****' + Math.floor(1000 + Math.random() * 9000),
    email: member.employeeNo.toLowerCase() + '@wzbank.com',
    joinDate: '2024-03-15',
    memberRole: member.memberRole,
    workStatus: member.workStatus,
    onlineStatus: member.onlineStatus,
    customerStats: {
      total: Math.floor(20 + Math.random() * 80),
      strong: Math.floor(3 + Math.random() * 10),
      cultivating: Math.floor(5 + Math.random() * 15),
      noIntention: Math.floor(2 + Math.random() * 8),
      lost: Math.floor(1 + Math.random() * 5),
      protected: Math.floor(1 + Math.random() * 4),
      warning: Math.floor(0 + Math.random() * 6)
    }
  }
}

// ==================== 可转移目标成员 ====================
var transferTargetMembers = computed(function() {
  var targetId = removeTarget.value?.userId || changeStatusTarget.value?.userId || ''
  return members.value.filter(function(m) {
    return m.userId !== targetId && m.workStatus !== 'resigned'
  })
})

var transferTargetOptions = computed(function() {
  return transferTargetMembers.value.map(function(m) {
    return { text: m.userName + '（' + m.employeeNo + '）', value: m.userId }
  })
})

var removeTransferTargetOptions = computed(function() {
  if (!removeTarget.value) return []
  return members.value.filter(function(m) {
    return m.userId !== removeTarget.value.userId && m.workStatus !== 'resigned'
  }).map(function(m) {
    return { text: m.userName + '（' + m.employeeNo + '）', value: m.userId }
  })
})

// ==================== 添加成员 ====================
var showAddMemberDialog = ref(false)
var showAddRolePicker = ref(false)
var availableUsers = ref([])
var availableUserLoading = ref(false)
var addMemberForm = reactive({
  searchKeyword: '',
  selectedUsers: [],
  role: 'manager',
  roleLabel: '客户经理'
})

var rolePickerOptions = [
  { text: '主管', value: 'supervisor' },
  { text: '客户经理', value: 'manager' },
  { text: '助理', value: 'assistant' }
]

var hasUserInOtherTeam = computed(function() {
  return addMemberForm.selectedUsers.some(function(uid) {
    var user = availableUsers.value.find(function(u) { return u.userId === uid })
    return user && user.currentTeam
  })
})

function handleOpenAddMember() {
  addMemberForm.searchKeyword = ''
  addMemberForm.selectedUsers = []
  addMemberForm.role = 'manager'
  addMemberForm.roleLabel = '客户经理'
  availableUsers.value = []
  showAddMemberDialog.value = true
}

var searchTimer = null
function handleSearchAvailableUsers(query) {
  if (!query) {
    availableUsers.value = []
    return
  }
  clearTimeout(searchTimer)
  searchTimer = setTimeout(async function() {
    availableUserLoading.value = true
    try {
      var res = await api.get('/system/users/available', { params: { keyword: query } })
      availableUsers.value = Array.isArray(res) ? res : (res.items || [])
    } catch (e) {
      availableUsers.value = getMockAvailableUsers(query)
    } finally {
      availableUserLoading.value = false
    }
  }, 300)
}

function getMockAvailableUsers(query) {
  var allMock = [
    { userId: 'U010', userName: '周小明', employeeNo: 'WZ010', currentTeam: null },
    { userId: 'U011', userName: '吴丽芳', employeeNo: 'WZ011', currentTeam: '龙湾区信贷团队' },
    { userId: 'U012', userName: '孙伟杰', employeeNo: 'WZ012', currentTeam: null },
    { userId: 'U013', userName: '黄晓峰', employeeNo: 'WZ013', currentTeam: null },
    { userId: 'U014', userName: '林雅琴', employeeNo: 'WZ014', currentTeam: '瓯海区理财团队' }
  ]
  var q = query.toLowerCase()
  return allMock.filter(function(u) {
    return u.userName.toLowerCase().includes(q) || u.employeeNo.toLowerCase().includes(q)
  })
}

function toggleAvailableUser(userId) {
  var idx = addMemberForm.selectedUsers.indexOf(userId)
  if (idx !== -1) {
    addMemberForm.selectedUsers.splice(idx, 1)
  } else {
    addMemberForm.selectedUsers.push(userId)
  }
}

function onAddRoleConfirm(value) {
  addMemberForm.role = value.selectedOptions[0].value
  addMemberForm.roleLabel = value.selectedOptions[0].text
  showAddRolePicker.value = false
}

function handleAddMemberBeforeClose(action, done) {
  if (action === 'confirm') {
    handleSubmitAddMember().then(done).catch(done)
  } else {
    done()
  }
}

async function handleSubmitAddMember() {
  if (addMemberForm.selectedUsers.length === 0) {
    showToast('请选择要添加的用户')
    return Promise.reject()
  }
  submitting.value = true
  try {
    await api.post('/system/teams/' + currentTeamId.value + '/members', {
      userIds: addMemberForm.selectedUsers,
      memberRole: addMemberForm.role
    })
    showToast('成员添加成功')
    showAddMemberDialog.value = false
    memberPagination.page = 1
    fetchMembers()
    fetchTeams()
  } catch (e) {
    showToast(e.message || '添加失败')
    return Promise.reject()
  } finally {
    submitting.value = false
  }
}

// ==================== 变更角色 ====================
var showChangeRoleDialog = ref(false)
var showChangeRolePicker = ref(false)
var changeRoleTarget = ref(null)
var changeRoleForm = reactive({ memberRole: '', roleLabel: '' })

function handleOpenChangeRole(member) {
  changeRoleTarget.value = member
  changeRoleForm.memberRole = member.memberRole
  changeRoleForm.roleLabel = getRoleLabel(member.memberRole)
  showChangeRoleDialog.value = true
}

function onChangeRoleConfirm(value) {
  changeRoleForm.memberRole = value.selectedOptions[0].value
  changeRoleForm.roleLabel = value.selectedOptions[0].text
  showChangeRolePicker.value = false
}

async function handleSubmitChangeRole() {
  if (!changeRoleTarget.value) return
  if (changeRoleForm.memberRole === changeRoleTarget.value.memberRole) {
    showToast('角色未变更')
    return
  }
  // 检查是否为最后一个主管
  if (changeRoleTarget.value.memberRole === 'supervisor' && changeRoleForm.memberRole !== 'supervisor') {
    var supervisors = members.value.filter(function(m) { return m.memberRole === 'supervisor' })
    if (supervisors.length <= 1) {
      showToast('该团队至少需要保留一名主管，无法变更当前角色')
      return
    }
  }
  submitting.value = true
  try {
    await api.put('/system/teams/' + currentTeamId.value + '/members/' + changeRoleTarget.value.userId + '/role', {
      memberRole: changeRoleForm.memberRole
    })
    showToast('角色变更成功')
    showChangeRoleDialog.value = false
    memberPagination.page = 1
    fetchMembers()
  } catch (e) {
    showToast(e.message || '角色变更失败')
  } finally {
    submitting.value = false
  }
}

// ==================== 变更工作状态 ====================
var showChangeStatusDialog = ref(false)
var showChangeStatusPicker = ref(false)
var showTransferPicker = ref(false)
var changeStatusTarget = ref(null)
var changeStatusForm = reactive({
  workStatus: '',
  statusLabel: '',
  customerHandleType: 'pool',
  targetMemberId: null,
  targetMemberLabel: ''
})

var workStatusPickerOptions = [
  { text: '在职', value: 'active' },
  { text: '休假', value: 'vacation' },
  { text: '离职', value: 'resigned' }
]

function handleOpenChangeStatus(member) {
  changeStatusTarget.value = member
  changeStatusForm.workStatus = member.workStatus
  changeStatusForm.statusLabel = getWorkStatusLabel(member.workStatus)
  changeStatusForm.customerHandleType = 'pool'
  changeStatusForm.targetMemberId = null
  changeStatusForm.targetMemberLabel = ''
  showChangeStatusDialog.value = true
}

function onChangeStatusConfirm(value) {
  changeStatusForm.workStatus = value.selectedOptions[0].value
  changeStatusForm.statusLabel = value.selectedOptions[0].text
  showChangeStatusPicker.value = false
  if (value.selectedOptions[0].value === 'resigned') {
    changeStatusForm.customerHandleType = 'pool'
    changeStatusForm.targetMemberId = null
    changeStatusForm.targetMemberLabel = ''
  }
}

function onTransferTargetConfirm(value) {
  changeStatusForm.targetMemberId = value.selectedOptions[0].value
  changeStatusForm.targetMemberLabel = value.selectedOptions[0].text
  showTransferPicker.value = false
}

async function handleSubmitChangeStatus() {
  if (!changeStatusTarget.value) return
  if (changeStatusForm.workStatus === changeStatusTarget.value.workStatus) {
    showToast('状态未变更')
    return
  }
  if (changeStatusForm.workStatus === 'resigned' && changeStatusForm.customerHandleType === 'transfer' && !changeStatusForm.targetMemberId) {
    showToast('请选择转移目标成员')
    return
  }
  submitting.value = true
  try {
    var data = { workStatus: changeStatusForm.workStatus }
    if (changeStatusForm.workStatus === 'resigned') {
      data.customerHandleType = changeStatusForm.customerHandleType
      if (changeStatusForm.customerHandleType === 'transfer') {
        data.targetMemberId = changeStatusForm.targetMemberId
      }
    }
    await api.put('/system/teams/' + currentTeamId.value + '/members/' + changeStatusTarget.value.userId + '/status', data)
    showToast('状态变更成功')
    showChangeStatusDialog.value = false
    memberPagination.page = 1
    fetchMembers()
  } catch (e) {
    showToast(e.message || '状态变更失败')
  } finally {
    submitting.value = false
  }
}

// ==================== 移除成员 ====================
var showRemoveDialog = ref(false)
var showRemoveTransferPicker = ref(false)
var removeTarget = ref(null)
var removeForm = reactive({
  customerHandleType: 'pool',
  targetMemberId: null,
  targetMemberLabel: ''
})

function handleOpenRemoveMember(member) {
  // 检查是否为最后一个主管
  var supervisors = members.value.filter(function(m) { return m.memberRole === 'supervisor' })
  if (supervisors.length === 1 && supervisors[0].userId === member.userId) {
    showToast('该团队至少需要保留一名主管，无法移除')
    return
  }
  removeTarget.value = member
  removeForm.customerHandleType = 'pool'
  removeForm.targetMemberId = null
  removeForm.targetMemberLabel = ''
  showRemoveDialog.value = true
}

function onRemoveTransferTargetConfirm(value) {
  removeForm.targetMemberId = value.selectedOptions[0].value
  removeForm.targetMemberLabel = value.selectedOptions[0].text
  showRemoveTransferPicker.value = false
}

async function handleSubmitRemoveMember() {
  if (!removeTarget.value) return
  if (removeForm.customerHandleType === 'transfer' && !removeForm.targetMemberId) {
    showToast('请选择转移目标成员')
    return
  }
  try {
    await showConfirmDialog({
      title: '二次确认',
      message: '确定移除成员"' + removeTarget.value.userName + '"吗？此操作不可恢复！'
    })
  } catch (e) {
    return
  }
  submitting.value = true
  try {
    var data = {
      customerHandleType: removeForm.customerHandleType
    }
    if (removeForm.customerHandleType === 'transfer') {
      data.targetMemberId = removeForm.targetMemberId
    }
    await api.delete('/system/teams/' + currentTeamId.value + '/members/' + removeTarget.value.userId, { data: data })
    showToast('成员已移除')
    showRemoveDialog.value = false
    // 如果移除的是当前选中详情的成员，清空详情
    if (selectedMember.value && selectedMember.value.userId === removeTarget.value.userId) {
      selectedMember.value = null
      memberDetail.value = {}
    }
    memberPagination.page = 1
    fetchMembers()
    fetchTeams()
  } catch (e) {
    if (e !== 'cancel') showToast(e.message || '移除失败')
  } finally {
    submitting.value = false
  }
}

// ==================== 全局状态 ====================
var submitting = ref(false)

// ==================== 初始化 ====================
onMounted(function() {
  fetchTeams()
})
</script>

<style scoped>
.mobile-team-member-manage {
  min-height: 100%;
  background: var(--bg-color);
}

.search-bar {
  background: var(--card-bg);
  padding: 0 8px;
}

.team-selector {
  margin-bottom: 4px;
}

.filter-bar {
  margin-bottom: 4px;
}

.stats-bar {
  padding: 8px 16px;
  font-size: var(--font-sm);
  color: var(--text-hint);
}

.member-list {
  padding: 0 16px 90px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.member-card {
  background: var(--card-bg);
  border-radius: var(--radius-md);
  padding: 14px 16px;
  box-shadow: var(--shadow-sm);
}

.member-card:active {
  background: var(--divider-color);
}

.member-card-header {
  display: flex;
  align-items: center;
  gap: 12px;
}

.member-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  color: #fff;
}

.member-avatar--supervisor {
  background: linear-gradient(135deg, #ef4444, #f97316);
}

.member-avatar--manager {
  background: linear-gradient(135deg, #4A7CF7, #6B98F5);
}

.member-avatar--assistant {
  background: linear-gradient(135deg, #22c55e, #4ade80);
}

.member-main {
  flex: 1;
  min-width: 0;
}

.member-title-row {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 6px;
}

.member-name {
  font-size: var(--font-md);
  font-weight: 600;
  color: var(--text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.member-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: var(--font-xs);
  color: var(--text-secondary);
}

.online-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: var(--font-xs);
  color: var(--text-secondary);
}

.online-dot {
  display: inline-block;
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.online-dot--on {
  background-color: var(--success-color);
  box-shadow: 0 0 4px rgba(46, 125, 50, 0.4);
}

.online-dot--off {
  background-color: #D0D0D0;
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

/* ==================== 表单通用 ==================== */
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

.form-actions {
  padding: 16px;
}

/* ==================== 添加成员 ==================== */
.add-member-form {
  padding: 16px;
}

.available-user-list {
  max-height: 200px;
  overflow-y: auto;
  border: 1px solid var(--divider-color);
  border-radius: var(--radius-sm);
  margin-top: 8px;
  margin-bottom: 8px;
}

.available-user-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.available-user-name {
  font-size: var(--font-sm);
  font-weight: 500;
  color: var(--text-primary);
}

.available-user-no {
  font-size: var(--font-xs);
  color: var(--text-hint);
}

.add-member-warning {
  margin-top: 8px;
}

.add-member-warning :deep(.van-notice-bar) {
  border-radius: var(--radius-sm);
}

/* ==================== 变更角色 ==================== */
.change-role-form {
  padding: 16px;
}

/* ==================== 变更状态 ==================== */
.status-form {
  padding: 16px 0;
}

.status-form :deep(.van-cell-group--inset) {
  margin: 0;
}

.status-form :deep(.van-notice-bar) {
  margin: 8px 16px;
  border-radius: var(--radius-sm);
}

/* ==================== 移除成员 ==================== */
.remove-form {
  padding: 16px 0;
}

.remove-form :deep(.van-notice-bar) {
  margin: 8px 16px;
  border-radius: var(--radius-sm);
}

/* ==================== 成员详情 ==================== */
.detail-content {
  padding: 16px;
  max-height: 70vh;
  overflow-y: auto;
}

.detail-section {
  margin-bottom: 20px;
}

.detail-section__title {
  font-size: var(--font-sm);
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 12px;
  padding-left: 10px;
  border-left: 3px solid var(--primary-color);
}

.detail-section :deep(.van-cell-group--inset) {
  margin: 0;
}

.detail-section :deep(.van-cell__title) {
  color: var(--text-secondary);
  font-size: var(--font-sm);
}

.detail-section :deep(.van-cell__value) {
  color: var(--text-primary);
  font-size: var(--font-sm);
}

/* 客户分布统计网格 */
.stat-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
}

.stat-grid__item {
  padding: 14px 12px;
  border-radius: var(--radius-sm);
  text-align: center;
}

.stat-grid__value {
  font-size: 22px;
  font-weight: 700;
  line-height: 1.3;
}

.stat-grid__label {
  font-size: var(--font-xs);
  margin-top: 4px;
  color: var(--text-secondary);
}

.stat-grid__item--total {
  background: var(--primary-bg);
}
.stat-grid__item--total .stat-grid__value {
  color: var(--primary-color);
}

.stat-grid__item--strong {
  background: var(--danger-light);
}
.stat-grid__item--strong .stat-grid__value {
  color: var(--danger-color);
}

.stat-grid__item--cultivating {
  background: var(--info-light);
}
.stat-grid__item--cultivating .stat-grid__value {
  color: var(--info-color);
}

.stat-grid__item--no-intention {
  background: #F3F4F6;
}
.stat-grid__item--no-intention .stat-grid__value {
  color: #6B7280;
}

.stat-grid__item--lost {
  background: #FFF3E0;
}
.stat-grid__item--lost .stat-grid__value {
  color: #E65100;
}

.stat-grid__item--protected {
  background: var(--success-light);
}
.stat-grid__item--protected .stat-grid__value {
  color: var(--success-color);
}

.stat-grid__item--warning {
  background: var(--warning-light);
}
.stat-grid__item--warning .stat-grid__value {
  color: var(--warning-color);
}

/* 详情操作按钮 */
.detail-actions {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-top: 8px;
}
</style>
