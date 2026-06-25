<template>
  <div class="team-member-manage">
    <!-- 左侧面板：团队列表 -->
    <div class="panel panel-left">
      <div class="panel-header">
        <h3>团队列表</h3>
      </div>
      <div class="team-search">
        <el-input
          v-model="teamSearchKeyword"
          placeholder="搜索团队名称"
          clearable
          :prefix-icon="Search"
          @input="handleTeamSearch"
        />
      </div>
      <div class="team-list" v-loading="teamLoading">
        <div
          v-for="team in filteredTeams"
          :key="team.teamId"
          class="team-item"
          :class="{ 'team-item--active': currentTeamId === team.teamId }"
          @click="handleSelectTeam(team)"
        >
          <div class="team-item__info">
            <div class="team-item__name">{{ team.teamName }}</div>
            <div class="team-item__meta">
              <span class="team-item__count">{{ team.memberCount || 0 }} 人</span>
              <el-tag
                :type="teamStatusTagType(team.status)"
                size="small"
                effect="light"
              >
                {{ teamStatusLabel(team.status) }}
              </el-tag>
            </div>
          </div>
        </div>
        <el-empty v-if="!teamLoading && filteredTeams.length === 0" description="暂无团队数据" :image-size="60" />
      </div>
    </div>

    <!-- 中间面板：成员列表 -->
    <div class="panel panel-center">
      <div class="panel-header">
        <h3>{{ currentTeamName ? `${currentTeamName} - 成员列表` : '成员列表' }}</h3>
        <el-button type="primary" :disabled="!currentTeamId" @click="handleOpenAddMember">
          <el-icon><Plus /></el-icon> 添加成员
        </el-button>
      </div>

      <div class="member-toolbar" v-if="currentTeamId">
        <el-form :inline="true" :model="memberSearchForm">
          <el-form-item>
            <el-input
              v-model="memberSearchForm.keyword"
              placeholder="搜索姓名"
              clearable
              :prefix-icon="Search"
              @keyup.enter="handleMemberSearch"
            />
          </el-form-item>
          <el-form-item>
            <el-select v-model="memberSearchForm.role" placeholder="角色筛选" clearable style="width: 130px">
              <el-option label="主管" value="supervisor" />
              <el-option label="客户经理" value="manager" />
              <el-option label="协管员" value="assistant" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-select v-model="memberSearchForm.workStatus" placeholder="工作状态" clearable style="width: 130px">
              <el-option label="在职" value="active" />
              <el-option label="休假" value="vacation" />
              <el-option label="离职" value="resigned" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleMemberSearch">查询</el-button>
            <el-button @click="handleResetMemberSearch">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <div class="member-table-wrapper" v-loading="memberLoading">
        <el-table
          v-if="currentTeamId"
          :data="filteredMembers"
          border
          stripe
          @row-click="handleRowClick"
          highlight-current-row
          style="width: 100%"
        >
          <el-table-column prop="userName" label="姓名" width="100" />
          <el-table-column prop="employeeNo" label="工号" width="110" />
          <el-table-column prop="memberRole" label="角色" width="110" align="center">
            <template #default="{ row }">
              <el-tag :type="roleTagType(row.memberRole)" effect="light">
                {{ roleLabel(row.memberRole) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="workStatus" label="工作状态" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="workStatusTagType(row.workStatus)" size="small" effect="light">
                {{ workStatusLabel(row.workStatus) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="onlineStatus" label="在线状态" width="90" align="center">
            <template #default="{ row }">
              <span class="online-dot" :class="row.onlineStatus === 'online' ? 'online-dot--on' : 'online-dot--off'" />
              {{ row.onlineStatus === 'online' ? '在线' : '离线' }}
            </template>
          </el-table-column>
          <el-table-column prop="lastLoginTime" label="最后登录" min-width="160">
            <template #default="{ row }">{{ formatDate(row.lastLoginTime) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="240" fixed="right">
            <template #default="{ row }">
              <el-button size="small" @click.stop="handleOpenChangeRole(row)">变更角色</el-button>
              <el-button size="small" type="warning" @click.stop="handleOpenChangeStatus(row)">变更状态</el-button>
              <el-button size="small" type="danger" @click.stop="handleOpenRemoveMember(row)">移除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-if="!currentTeamId" description="请先选择左侧团队" :image-size="80" />
        <el-empty v-if="currentTeamId && !memberLoading && filteredMembers.length === 0" description="暂无成员数据" :image-size="60" />
      </div>
    </div>

    <!-- 右侧面板：成员详情 -->
    <div class="panel panel-right">
      <div class="panel-header">
        <h3>成员详情</h3>
      </div>
      <div class="detail-content" v-loading="detailLoading">
        <template v-if="selectedMember">
          <!-- 基本信息 -->
          <div class="detail-section">
            <div class="detail-section__title">基本信息</div>
            <el-descriptions :column="1" border size="small">
              <el-descriptions-item label="姓名">{{ memberDetail.userName }}</el-descriptions-item>
              <el-descriptions-item label="工号">{{ memberDetail.employeeNo }}</el-descriptions-item>
              <el-descriptions-item label="手机号">{{ memberDetail.mobile || '-' }}</el-descriptions-item>
              <el-descriptions-item label="邮箱">{{ memberDetail.email || '-' }}</el-descriptions-item>
              <el-descriptions-item label="加入日期">{{ formatDate(memberDetail.joinDate) || '-' }}</el-descriptions-item>
              <el-descriptions-item label="角色">
                <el-tag :type="roleTagType(memberDetail.memberRole)" effect="light" size="small">
                  {{ roleLabel(memberDetail.memberRole) }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="工作状态">
                <el-tag :type="workStatusTagType(memberDetail.workStatus)" effect="light" size="small">
                  {{ workStatusLabel(memberDetail.workStatus) }}
                </el-tag>
              </el-descriptions-item>
            </el-descriptions>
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
            <el-button type="primary" @click="handleOpenChangeRole(selectedMember)">变更角色</el-button>
            <el-button type="warning" @click="handleOpenChangeStatus(selectedMember)">变更状态</el-button>
            <el-button type="danger" @click="handleOpenRemoveMember(selectedMember)">移除成员</el-button>
          </div>
        </template>
        <el-empty v-else description="点击成员查看详情" :image-size="80" />
      </div>
    </div>

    <!-- 添加成员对话框 -->
    <el-dialog v-model="addMemberDialogVisible" title="添加成员" width="620px" destroy-on-close>
      <el-form :model="addMemberForm" label-width="100px">
        <el-form-item label="选择用户">
          <el-select
            v-model="addMemberForm.selectedUsers"
            multiple
            filterable
            remote
            reserve-keyword
            placeholder="输入姓名搜索用户"
            :remote-method="handleSearchAvailableUsers"
            :loading="availableUserLoading"
            style="width: 100%"
          >
            <el-option
              v-for="user in availableUsers"
              :key="user.userId"
              :label="`${user.userName}（${user.employeeNo}）`"
              :value="user.userId"
            >
              <div class="available-user-option">
                <span>{{ user.userName }}（{{ user.employeeNo }}）</span>
                <el-tag v-if="user.currentTeam" type="warning" size="small">已在: {{ user.currentTeam }}</el-tag>
              </div>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="分配角色">
          <el-select v-model="addMemberForm.role" style="width: 100%">
            <el-option label="主管" value="supervisor" />
            <el-option label="客户经理" value="manager" />
            <el-option label="协管员" value="assistant" />
          </el-select>
        </el-form-item>
        <el-alert
          v-if="hasUserInOtherTeam"
          title="所选用户中存在已加入其他团队的成员，添加后将从原团队移除"
          type="warning"
          :closable="false"
          show-icon
          style="margin-top: -8px; margin-bottom: 12px;"
        />
      </el-form>
      <template #footer>
        <el-button @click="addMemberDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitAddMember" :loading="submitting" :disabled="addMemberForm.selectedUsers.length === 0">确定添加</el-button>
      </template>
    </el-dialog>

    <!-- 移除成员对话框 -->
    <el-dialog v-model="removeMemberDialogVisible" title="移除成员" width="520px" destroy-on-close>
      <el-alert
        :title="`确定移除成员「${removeTargetMember?.userName}」吗？此操作不可恢复！`"
        type="error"
        :closable="false"
        show-icon
        style="margin-bottom: 16px;"
      />
      <el-form :model="removeMemberForm" label-width="120px">
        <el-form-item label="客户处理方式">
          <el-radio-group v-model="removeMemberForm.customerHandleType">
            <el-radio value="pool">退回公海池</el-radio>
            <el-radio value="transfer">转移给其他成员</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="removeMemberForm.customerHandleType === 'transfer'" label="转移目标成员">
          <el-select v-model="removeMemberForm.targetMemberId" placeholder="请选择成员" style="width: 100%">
            <el-option
              v-for="m in transferTargetMembers"
              :key="m.userId"
              :label="`${m.userName}（${m.employeeNo}）`"
              :value="m.userId"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="removeMemberDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="handleSubmitRemoveMember" :loading="submitting" :disabled="removeMemberForm.customerHandleType === 'transfer' && !removeMemberForm.targetMemberId">确认移除</el-button>
      </template>
    </el-dialog>

    <!-- 变更角色对话框 -->
    <el-dialog v-model="changeRoleDialogVisible" title="变更角色" width="440px" destroy-on-close>
      <el-form :model="changeRoleForm" label-width="80px">
        <el-form-item label="成员">
          <span>{{ changeRoleTargetMember?.userName }}</span>
        </el-form-item>
        <el-form-item label="当前角色">
          <el-tag :type="roleTagType(changeRoleTargetMember?.memberRole)" effect="light">
            {{ roleLabel(changeRoleTargetMember?.memberRole) }}
          </el-tag>
        </el-form-item>
        <el-form-item label="新角色">
          <el-select v-model="changeRoleForm.memberRole" style="width: 100%">
            <el-option label="主管" value="supervisor" />
            <el-option label="客户经理" value="manager" />
            <el-option label="协管员" value="assistant" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="changeRoleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitChangeRole" :loading="submitting">确认变更</el-button>
      </template>
    </el-dialog>

    <!-- 变更工作状态对话框 -->
    <el-dialog v-model="changeStatusDialogVisible" title="变更工作状态" width="520px" destroy-on-close>
      <el-form :model="changeStatusForm" label-width="120px">
        <el-form-item label="成员">
          <span>{{ changeStatusTargetMember?.userName }}</span>
        </el-form-item>
        <el-form-item label="当前状态">
          <el-tag :type="workStatusTagType(changeStatusTargetMember?.workStatus)" effect="light">
            {{ workStatusLabel(changeStatusTargetMember?.workStatus) }}
          </el-tag>
        </el-form-item>
        <el-form-item label="新状态">
          <el-select v-model="changeStatusForm.workStatus" style="width: 100%" @change="handleStatusChange">
            <el-option label="在职" value="active" />
            <el-option label="休假" value="vacation" />
            <el-option label="离职" value="resigned" />
          </el-select>
        </el-form-item>
        <template v-if="changeStatusForm.workStatus === 'resigned'">
          <el-alert
            title="离职操作将召回该成员名下所有客户，请确认客户处理方式"
            type="warning"
            :closable="false"
            show-icon
            style="margin-bottom: 12px;"
          />
          <el-form-item label="客户处理方式">
            <el-radio-group v-model="changeStatusForm.customerHandleType">
              <el-radio value="pool">退回公海池</el-radio>
              <el-radio value="transfer">转移给其他成员</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item v-if="changeStatusForm.customerHandleType === 'transfer'" label="转移目标成员">
            <el-select v-model="changeStatusForm.targetMemberId" placeholder="请选择成员" style="width: 100%">
              <el-option
                v-for="m in transferTargetMembers"
                :key="m.userId"
                :label="`${m.userName}（${m.employeeNo}）`"
                :value="m.userId"
              />
            </el-select>
          </el-form-item>
        </template>
      </el-form>
      <template #footer>
        <el-button @click="changeStatusDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitChangeStatus" :loading="submitting">确认变更</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { Plus, Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getTeams,
  getTeamMembers,
  addTeamMembers,
  removeTeamMember,
  changeMemberRole,
  changeMemberWorkStatus,
  getMemberDetail,
  getAvailableUsers,
  getOrganizations
} from '../../api/team.js'

// ==================== 通用工具 ====================
const formatDate = (date) => date ? new Date(date).toLocaleString('zh-CN') : ''

const roleTagType = (role) => ({ supervisor: 'warning', manager: '', assistant: 'info' }[role] || 'info')
const roleLabel = (role) => ({ supervisor: '主管', manager: '客户经理', assistant: '协管员' }[role] || role)

const workStatusTagType = (status) => ({ active: 'success', vacation: 'warning', resigned: 'danger' }[status] || 'info')
const workStatusLabel = (status) => ({ active: '在职', vacation: '休假', resigned: '离职' }[status] || status)

const teamStatusTagType = (status) => ({ active: 'success', inactive: 'warning', dissolved: 'danger' }[status] || 'info')
const teamStatusLabel = (status) => ({ active: '正常', inactive: '停用', dissolved: '已解散' }[status] || status)

// ==================== 左侧面板：团队列表 ====================
const teamLoading = ref(false)
const teams = ref([])
const teamSearchKeyword = ref('')
const currentTeamId = ref('')
const currentTeamName = ref('')

const filteredTeams = computed(() => {
  if (!teamSearchKeyword.value) return teams.value
  const keyword = teamSearchKeyword.value.toLowerCase()
  return teams.value.filter(t => t.teamName.toLowerCase().includes(keyword))
})

const fetchTeams = async () => {
  teamLoading.value = true
  try {
    const res = await getTeams({ pageSize: 200 })
    teams.value = Array.isArray(res) ? res : (res.items || [])
  } catch (e) {
    ElMessage.error('获取团队列表失败')
  } finally {
    teamLoading.value = false
  }
}

const handleTeamSearch = () => {
  // filteredTeams is computed, auto-updates
}

const handleSelectTeam = (team) => {
  currentTeamId.value = team.teamId
  currentTeamName.value = team.teamName
  selectedMember.value = null
  fetchMembers()
}

// ==================== 中间面板：成员列表 ====================
const memberLoading = ref(false)
const members = ref([])
const memberSearchForm = reactive({ keyword: '', role: '', workStatus: '' })

const filteredMembers = computed(() => {
  let result = [...members.value]
  if (memberSearchForm.keyword) {
    const kw = memberSearchForm.keyword.toLowerCase()
    result = result.filter(m => m.userName?.toLowerCase().includes(kw))
  }
  if (memberSearchForm.role) {
    result = result.filter(m => m.memberRole === memberSearchForm.role)
  }
  if (memberSearchForm.workStatus) {
    result = result.filter(m => m.workStatus === memberSearchForm.workStatus)
  }
  // 按最后登录时间降序排列
  result.sort((a, b) => {
    const ta = a.lastLoginTime ? new Date(a.lastLoginTime).getTime() : 0
    const tb = b.lastLoginTime ? new Date(b.lastLoginTime).getTime() : 0
    return tb - ta
  })
  return result
})

const fetchMembers = async () => {
  if (!currentTeamId.value) return
  memberLoading.value = true
  try {
    const res = await getTeamMembers(currentTeamId.value)
    members.value = Array.isArray(res) ? res : (res.items || [])
  } catch (e) {
    ElMessage.error('获取成员列表失败')
  } finally {
    memberLoading.value = false
  }
}

const handleMemberSearch = () => {
  // filteredMembers is computed, auto-updates
}

const handleResetMemberSearch = () => {
  Object.assign(memberSearchForm, { keyword: '', role: '', workStatus: '' })
}

// ==================== 右侧面板：成员详情 ====================
const detailLoading = ref(false)
const selectedMember = ref(null)
const memberDetail = ref({})

const customerStats = computed(() => {
  const stats = memberDetail.value.customerStats || {}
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

const fetchMemberDetail = async (userId) => {
  if (!currentTeamId.value || !userId) return
  detailLoading.value = true
  try {
    const res = await getMemberDetail(currentTeamId.value, userId)
    memberDetail.value = res || {}
  } catch (e) {
    ElMessage.error('获取成员详情失败')
  } finally {
    detailLoading.value = false
  }
}

const handleRowClick = (row) => {
  selectedMember.value = row
  fetchMemberDetail(row.userId)
}

// ==================== 可转移目标成员（排除当前成员） ====================
const transferTargetMembers = computed(() => {
  if (!selectedMember.value && !removeTargetMember.value && !changeStatusTargetMember.value) return []
  const targetId = removeTargetMember.value?.userId || changeStatusTargetMember.value?.userId || selectedMember.value?.userId
  return members.value.filter(m => m.userId !== targetId && m.workStatus !== 'resigned')
})

// ==================== 添加成员对话框 ====================
const addMemberDialogVisible = ref(false)
const addMemberForm = reactive({ selectedUsers: [], role: 'manager' })
const availableUsers = ref([])
const availableUserLoading = ref(false)

const hasUserInOtherTeam = computed(() => {
  return addMemberForm.selectedUsers.some(uid => {
    const user = availableUsers.value.find(u => u.userId === uid)
    return user && user.currentTeam
  })
})

const handleOpenAddMember = () => {
  addMemberForm.selectedUsers = []
  addMemberForm.role = 'manager'
  availableUsers.value = []
  addMemberDialogVisible.value = true
}

const handleSearchAvailableUsers = async (query) => {
  if (!query) return
  availableUserLoading.value = true
  try {
    const res = await getAvailableUsers(query)
    availableUsers.value = Array.isArray(res) ? res : (res.items || [])
  } catch (e) {
    ElMessage.error('搜索用户失败')
  } finally {
    availableUserLoading.value = false
  }
}

const handleSubmitAddMember = async () => {
  if (addMemberForm.selectedUsers.length === 0) {
    ElMessage.warning('请选择要添加的用户')
    return
  }
  submitting.value = true
  try {
    await addTeamMembers(currentTeamId.value, {
      userIds: addMemberForm.selectedUsers,
      memberRole: addMemberForm.role
    })
    ElMessage.success('成员添加成功')
    addMemberDialogVisible.value = false
    fetchMembers()
    // 刷新左侧团队列表的成员数
    fetchTeams()
  } catch (e) {
    ElMessage.error(e.message || '添加失败')
  } finally {
    submitting.value = false
  }
}

// ==================== 移除成员对话框 ====================
const removeMemberDialogVisible = ref(false)
const removeTargetMember = ref(null)
const removeMemberForm = reactive({ customerHandleType: 'pool', targetMemberId: null })

const handleOpenRemoveMember = (row) => {
  // 检查是否为最后一个主管
  const supervisors = members.value.filter(m => m.memberRole === 'supervisor')
  if (supervisors.length === 1 && supervisors[0].userId === row.userId) {
    ElMessage.warning('该团队至少需要保留一名主管，无法移除')
    return
  }
  removeTargetMember.value = row
  removeMemberForm.customerHandleType = 'pool'
  removeMemberForm.targetMemberId = null
  removeMemberDialogVisible.value = true
}

const handleSubmitRemoveMember = async () => {
  if (removeMemberForm.customerHandleType === 'transfer' && !removeMemberForm.targetMemberId) {
    ElMessage.warning('请选择转移目标成员')
    return
  }
  try {
    await ElMessageBox.confirm(
      `确定移除成员「${removeTargetMember.value.userName}」吗？此操作不可恢复！`,
      '二次确认',
      { type: 'warning', confirmButtonText: '确认移除', cancelButtonText: '取消' }
    )
  } catch {
    return
  }
  submitting.value = true
  try {
    await removeTeamMember(
      currentTeamId.value,
      removeTargetMember.value.userId,
      removeMemberForm.customerHandleType,
      removeMemberForm.customerHandleType === 'transfer' ? removeMemberForm.targetMemberId : null
    )
    ElMessage.success('成员已移除')
    removeMemberDialogVisible.value = false
    // 如果移除的是当前选中详情的成员，清空详情
    if (selectedMember.value?.userId === removeTargetMember.value.userId) {
      selectedMember.value = null
      memberDetail.value = {}
    }
    fetchMembers()
    fetchTeams()
  } catch (e) {
    ElMessage.error(e.message || '移除失败')
  } finally {
    submitting.value = false
  }
}

// ==================== 变更角色对话框 ====================
const changeRoleDialogVisible = ref(false)
const changeRoleTargetMember = ref(null)
const changeRoleForm = reactive({ memberRole: '' })

const handleOpenChangeRole = (row) => {
  changeRoleTargetMember.value = row
  changeRoleForm.memberRole = row.memberRole
  changeRoleDialogVisible.value = true
}

const handleSubmitChangeRole = async () => {
  if (changeRoleForm.memberRole === changeRoleTargetMember.value.memberRole) {
    ElMessage.info('角色未变更')
    return
  }
  // 如果将主管变更为其他角色，检查是否为最后一个主管
  if (changeRoleTargetMember.value.memberRole === 'supervisor' && changeRoleForm.memberRole !== 'supervisor') {
    const supervisors = members.value.filter(m => m.memberRole === 'supervisor')
    if (supervisors.length <= 1) {
      ElMessage.warning('该团队至少需要保留一名主管，无法变更当前角色')
      return
    }
  }
  submitting.value = true
  try {
    await changeMemberRole(currentTeamId.value, changeRoleTargetMember.value.userId, changeRoleForm.memberRole)
    ElMessage.success('角色变更成功')
    changeRoleDialogVisible.value = false
    fetchMembers()
    // 刷新详情
    if (selectedMember.value?.userId === changeRoleTargetMember.value.userId) {
      fetchMemberDetail(changeRoleTargetMember.value.userId)
    }
  } catch (e) {
    ElMessage.error(e.message || '角色变更失败')
  } finally {
    submitting.value = false
  }
}

// ==================== 变更工作状态对话框 ====================
const changeStatusDialogVisible = ref(false)
const changeStatusTargetMember = ref(null)
const changeStatusForm = reactive({ workStatus: '', customerHandleType: 'pool', targetMemberId: null })

const handleOpenChangeStatus = (row) => {
  changeStatusTargetMember.value = row
  changeStatusForm.workStatus = row.workStatus
  changeStatusForm.customerHandleType = 'pool'
  changeStatusForm.targetMemberId = null
  changeStatusDialogVisible.value = true
}

const handleStatusChange = (val) => {
  if (val === 'resigned') {
    changeStatusForm.customerHandleType = 'pool'
    changeStatusForm.targetMemberId = null
  }
}

const handleSubmitChangeStatus = async () => {
  if (changeStatusForm.workStatus === changeStatusTargetMember.value.workStatus) {
    ElMessage.info('状态未变更')
    return
  }
  if (changeStatusForm.workStatus === 'resigned' && changeStatusForm.customerHandleType === 'transfer' && !changeStatusForm.targetMemberId) {
    ElMessage.warning('请选择转移目标成员')
    return
  }
  submitting.value = true
  try {
    const data = { workStatus: changeStatusForm.workStatus }
    if (changeStatusForm.workStatus === 'resigned') {
      data.customerHandleType = changeStatusForm.customerHandleType
      if (changeStatusForm.customerHandleType === 'transfer') {
        data.targetMemberId = changeStatusForm.targetMemberId
      }
    }
    await changeMemberWorkStatus(currentTeamId.value, changeStatusTargetMember.value.userId, data)
    ElMessage.success('状态变更成功')
    changeStatusDialogVisible.value = false
    fetchMembers()
    // 刷新详情
    if (selectedMember.value?.userId === changeStatusTargetMember.value.userId) {
      fetchMemberDetail(changeStatusTargetMember.value.userId)
    }
  } catch (e) {
    ElMessage.error(e.message || '状态变更失败')
  } finally {
    submitting.value = false
  }
}

// ==================== 全局状态 ====================
const submitting = ref(false)

// ==================== 初始化 ====================
onMounted(() => {
  fetchTeams()
})
</script>

<style scoped>
.team-member-manage {
  display: flex;
  gap: 16px;
  min-height: 100%;
  padding: 0;
}

/* ==================== 通用面板样式 ==================== */
.panel {
  background: var(--card-bg, #ffffff);
  border-radius: 10px;
  box-shadow: var(--shadow-sm, 0 1px 4px rgba(0, 0, 0, 0.04));
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid var(--border-color, #E5E7EB);
  flex-shrink: 0;
}

.panel-header h3 {
  margin: 0;
  font-size: 16px;
  color: var(--text-primary, #1a1a2e);
  font-weight: 600;
}

/* ==================== 左侧面板：团队列表 ==================== */
.panel-left {
  width: 260px;
  flex-shrink: 0;
}

.team-search {
  padding: 12px 16px;
  border-bottom: 1px solid var(--divider-color, #F3F4F6);
}

.team-list {
  flex: 1;
  overflow-y: auto;
  padding: 8px;
}

.team-item {
  display: flex;
  align-items: center;
  padding: 12px 14px;
  border-radius: 8px;
  cursor: pointer;
  transition: background-color 0.2s, box-shadow 0.2s;
  margin-bottom: 4px;
}

.team-item:hover {
  background-color: var(--card-hover, #F8FAFC);
}

.team-item--active {
  background-color: var(--primary-bg, #EBF0FF);
  box-shadow: inset 3px 0 0 var(--primary-color, #4A7CF7);
}

.team-item__info {
  flex: 1;
  min-width: 0;
}

.team-item__name {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-primary, #1a1a2e);
  margin-bottom: 6px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.team-item__meta {
  display: flex;
  align-items: center;
  gap: 8px;
}

.team-item__count {
  font-size: 12px;
  color: var(--text-secondary, #6B7280);
}

/* ==================== 中间面板：成员列表 ==================== */
.panel-center {
  flex: 1;
  min-width: 0;
}

.member-toolbar {
  padding: 12px 20px;
  border-bottom: 1px solid var(--divider-color, #F3F4F6);
}

.member-toolbar :deep(.el-form-item) {
  margin-bottom: 0;
}

.member-table-wrapper {
  flex: 1;
  padding: 16px;
  overflow-y: auto;
}

/* 在线状态圆点 */
.online-dot {
  display: inline-block;
  width: 8px;
  height: 8px;
  border-radius: 50%;
  margin-right: 4px;
  vertical-align: middle;
}

.online-dot--on {
  background-color: var(--success-color, #2E7D32);
  box-shadow: 0 0 4px rgba(46, 125, 50, 0.4);
}

.online-dot--off {
  background-color: #D0D0D0;
}

/* ==================== 右侧面板：成员详情 ==================== */
.panel-right {
  width: 320px;
  flex-shrink: 0;
}

.detail-content {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
}

.detail-section {
  margin-bottom: 20px;
}

.detail-section__title {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary, #1a1a2e);
  margin-bottom: 12px;
  padding-left: 10px;
  border-left: 3px solid var(--primary-color, #4A7CF7);
}

.detail-section :deep(.el-descriptions) {
  margin-bottom: 0;
}

/* 客户分布统计网格 */
.stat-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
}

.stat-grid__item {
  padding: 14px 12px;
  border-radius: 8px;
  text-align: center;
  transition: transform 0.2s;
}

.stat-grid__item:hover {
  transform: translateY(-1px);
}

.stat-grid__value {
  font-size: 22px;
  font-weight: 700;
  line-height: 1.3;
}

.stat-grid__label {
  font-size: 12px;
  margin-top: 4px;
  color: var(--text-secondary, #6B7280);
}

.stat-grid__item--total {
  background: var(--primary-bg, #EBF0FF);
}
.stat-grid__item--total .stat-grid__value {
  color: var(--primary-color, #4A7CF7);
}

.stat-grid__item--strong {
  background: var(--danger-light, #FFEBEE);
}
.stat-grid__item--strong .stat-grid__value {
  color: var(--danger-color, #C62828);
}

.stat-grid__item--cultivating {
  background: var(--info-light, #E3F2FD);
}
.stat-grid__item--cultivating .stat-grid__value {
  color: var(--info-color, #1976D2);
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
  background: var(--success-light, #E8F5E9);
}
.stat-grid__item--protected .stat-grid__value {
  color: var(--success-color, #2E7D32);
}

.stat-grid__item--warning {
  background: var(--warning-light, #FFF3E0);
}
.stat-grid__item--warning .stat-grid__value {
  color: var(--warning-color, #F57C00);
}

/* 详情操作按钮 */
.detail-actions {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-top: 8px;
}

.detail-actions .el-button {
  width: 100%;
}

/* ==================== 可选用户下拉选项 ==================== */
.available-user-option {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
}

/* ==================== 响应式适配 ==================== */
@media (max-width: 1200px) {
  .panel-left {
    width: 220px;
  }
  .panel-right {
    width: 280px;
  }
}

@media (max-width: 1000px) {
  .team-member-manage {
    flex-direction: column;
  }
  .panel-left,
  .panel-right {
    width: 100%;
  }
  .panel-left {
    max-height: 240px;
  }
  .panel-right {
    max-height: 400px;
  }
}
</style>
