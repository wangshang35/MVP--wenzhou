<template>
  <div class="page-container">
    <div class="page-header">
      <div class="header-left">
        <h2>团队信息管理</h2>
        <span class="header-desc">管理银行团队信息，支持团队创建、编辑与状态管理</span>
      </div>
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon> 新增团队
      </el-button>
    </div>

    <div class="content-layout">
      <!-- 左侧：团队列表 -->
      <div class="list-panel">
        <div class="panel-header">
          <div class="panel-title">
            <el-icon class="title-icon"><UserFilled /></el-icon>
            <span class="title-text">团队列表</span>
            <el-tag size="small" type="info" class="count-tag">{{ pagination.total }} 个</el-tag>
          </div>
        </div>
        <div class="search-area">
          <el-input
            v-model="searchForm.teamName"
            placeholder="搜索团队名称"
            clearable
            size="small"
            :prefix-icon="Search"
            @keyup.enter="handleSearch"
            @clear="handleSearch"
          />
          <el-select
            v-model="searchForm.orgId"
            placeholder="所属组织"
            clearable
            size="small"
            class="filter-select"
            @change="handleSearch"
          >
            <el-option
              v-for="org in orgOptions"
              :key="org.orgId"
              :label="org.orgName"
              :value="org.orgId"
            />
          </el-select>
          <el-select
            v-model="searchForm.status"
            placeholder="状态"
            clearable
            size="small"
            class="filter-select-sm"
            @change="handleSearch"
          >
            <el-option label="正常" value="active" />
            <el-option label="停用" value="inactive" />
            <el-option label="已解散" value="dissolved" />
          </el-select>
        </div>
        <div class="list-body" v-loading="loading">
          <div
            v-for="team in tableData"
            :key="team.teamId"
            class="team-item"
            :class="{ 'is-active': currentTeam && currentTeam.teamId === team.teamId }"
            @click="handleSelectTeam(team)"
          >
            <div class="team-item-top">
              <span class="team-name">{{ team.teamName }}</span>
              <el-tag
                size="small"
                :type="statusTagType(team.status)"
                class="team-status-tag"
              >{{ statusLabel(team.status) }}</el-tag>
            </div>
            <div class="team-item-bottom">
              <span class="team-org">{{ team.orgName || '-' }}</span>
              <span class="team-leader">{{ team.leaderName || '-' }}</span>
              <span class="team-count">{{ team.memberCount ?? 0 }} 人</span>
            </div>
          </div>
          <el-empty v-if="tableData.length === 0 && !loading" description="暂无团队数据" :image-size="80" />
        </div>
        <div class="list-pagination">
          <el-pagination
            v-model:current-page="pagination.page"
            v-model:page-size="pagination.pageSize"
            :total="pagination.total"
            :page-sizes="[10, 20, 50]"
            layout="total, prev, pager, next"
            small
            @size-change="fetchData"
            @current-change="fetchData"
          />
        </div>
      </div>

      <!-- 右侧：团队详情 -->
      <div class="detail-panel">
        <template v-if="currentTeam">
          <div class="detail-header">
            <div class="detail-title-row">
              <el-icon class="detail-icon"><UserFilled /></el-icon>
              <h3>{{ currentTeam.teamName }}</h3>
              <el-tag
                :type="statusTagType(currentTeam.status)"
                size="small"
                class="status-tag"
              >{{ statusLabel(currentTeam.status) }}</el-tag>
            </div>
            <div class="detail-actions">
              <el-button size="small" @click="handleEdit(currentTeam)">
                <el-icon><Edit /></el-icon> 编辑
              </el-button>
              <el-button
                v-if="currentTeam.status === 'inactive'"
                size="small"
                type="success"
                @click="handleChangeStatus(currentTeam, 'enable')"
              >启用</el-button>
              <el-button
                v-if="currentTeam.status === 'active'"
                size="small"
                type="warning"
                @click="handleChangeStatus(currentTeam, 'disable')"
              >停用</el-button>
              <el-button
                v-if="currentTeam.status !== 'dissolved'"
                size="small"
                type="danger"
                @click="handleDissolve(currentTeam)"
              >解散</el-button>
            </div>
          </div>

          <div class="detail-body">
            <div class="info-section">
              <div class="section-title">基本信息</div>
              <div class="info-grid">
                <div class="info-item">
                  <span class="info-label">团队名称</span>
                  <span class="info-value highlight">{{ currentTeam.teamName }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">团队编码</span>
                  <span class="info-value"><el-tag size="small" type="info">{{ currentTeam.teamCode }}</el-tag></span>
                </div>
                <div class="info-item">
                  <span class="info-label">所属组织</span>
                  <span class="info-value">{{ currentTeam.orgName || '-' }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">团队负责人</span>
                  <span class="info-value">{{ currentTeam.leaderName || '-' }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">成员数量</span>
                  <span class="info-value">{{ currentTeam.memberCount ?? 0 }} 人</span>
                </div>
                <div class="info-item">
                  <span class="info-label">团队状态</span>
                  <span class="info-value">
                    <el-tag size="small" :type="statusTagType(currentTeam.status)">{{ statusLabel(currentTeam.status) }}</el-tag>
                  </span>
                </div>
                <div class="info-item full-width">
                  <span class="info-label">团队描述</span>
                  <span class="info-value">{{ currentTeam.description || '-' }}</span>
                </div>
                <div class="info-item full-width">
                  <span class="info-label">职责描述</span>
                  <span class="info-value">{{ currentTeam.dutyDescription || '-' }}</span>
                </div>
                <div class="info-item full-width">
                  <span class="info-label">业务范围</span>
                  <span class="info-value">{{ currentTeam.businessScope || '-' }}</span>
                </div>
                <div class="info-item full-width">
                  <span class="info-label">工作目标</span>
                  <span class="info-value">{{ currentTeam.workGoal || '-' }}</span>
                </div>
              </div>
            </div>
          </div>
        </template>
        <div v-else class="empty-detail">
          <el-icon class="empty-icon"><UserFilled /></el-icon>
          <p class="empty-text">请从左侧选择团队查看详情</p>
          <p class="empty-hint">点击团队卡片即可查看详细信息</p>
        </div>
      </div>
    </div>

    <!-- 新增/编辑团队对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="680px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="团队名称" prop="teamName">
              <el-input v-model="form.teamName" placeholder="请输入团队名称（2-50字符）" maxlength="50" show-word-limit />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="团队编码" prop="teamCode">
              <el-input v-model="form.teamCode" placeholder="自动生成" disabled />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="所属组织" prop="orgId">
              <el-select v-model="form.orgId" placeholder="请选择所属组织" style="width: 100%" filterable>
                <el-option
                  v-for="org in orgOptions"
                  :key="org.orgId"
                  :label="org.orgName"
                  :value="org.orgId"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="团队负责人" prop="leaderId">
              <el-select
                v-model="form.leaderId"
                placeholder="请选择负责人"
                style="width: 100%"
                filterable
                remote
                :remote-method="handleUserSearch"
                :loading="userSearchLoading"
              >
                <el-option
                  v-for="user in userOptions"
                  :key="user.userId"
                  :label="user.userName"
                  :value="user.userId"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="业务范围" prop="businessScope">
          <el-select v-model="form.businessScope" placeholder="请选择业务范围" style="width: 100%" multiple filterable>
            <el-option label="个人存款" value="personal_deposit" />
            <el-option label="个人贷款" value="personal_loan" />
            <el-option label="企业存款" value="corporate_deposit" />
            <el-option label="企业贷款" value="corporate_loan" />
            <el-option label="理财服务" value="wealth_management" />
            <el-option label="信用卡" value="credit_card" />
            <el-option label="国际业务" value="international" />
            <el-option label="电子银行" value="e_banking" />
          </el-select>
        </el-form-item>
        <el-form-item label="职责描述" prop="dutyDescription">
          <el-input v-model="form.dutyDescription" type="textarea" :rows="3" placeholder="请输入职责描述" maxlength="2000" show-word-limit />
        </el-form-item>
        <el-form-item label="工作目标" prop="workGoal">
          <el-input v-model="form.workGoal" type="textarea" :rows="3" placeholder="请输入工作目标" maxlength="2000" show-word-limit />
        </el-form-item>
        <el-form-item label="团队描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入团队描述" maxlength="2000" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>

    <!-- 解散团队确认对话框 -->
    <el-dialog v-model="dissolveDialogVisible" title="解散团队" width="480px" destroy-on-close>
      <el-alert
        title="解散团队后将无法恢复，请谨慎操作！"
        type="error"
        :closable="false"
        show-icon
        style="margin-bottom: 20px;"
      />
      <el-form ref="dissolveFormRef" :model="dissolveForm" :rules="dissolveRules" label-width="80px">
        <el-form-item label="团队名称">
          <span>{{ dissolveTargetTeam?.teamName }}</span>
        </el-form-item>
        <el-form-item label="解散原因" prop="reason">
          <el-input v-model="dissolveForm.reason" type="textarea" :rows="3" placeholder="请输入解散原因" maxlength="500" show-word-limit />
        </el-form-item>
        <el-form-item prop="confirmed">
          <el-checkbox v-model="dissolveForm.confirmed">我已了解解散团队的后果，确认解散</el-checkbox>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dissolveDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="handleConfirmDissolve" :loading="submitting" :disabled="!dissolveForm.confirmed">确认解散</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { Plus, Edit, Search, UserFilled } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getTeams,
  getTeamDetail,
  createTeam,
  updateTeam,
  changeTeamStatus,
  dissolveTeam,
  getOrganizations,
  getAvailableUsers
} from '../../api/team.js'

// ==================== 状态定义 ====================
const loading = ref(false)
const submitting = ref(false)
const userSearchLoading = ref(false)
const tableData = ref([])
const currentTeam = ref(null)
const dialogVisible = ref(false)
const dissolveDialogVisible = ref(false)
const dissolveTargetTeam = ref(null)
const isEdit = ref(false)
const formRef = ref(null)
const dissolveFormRef = ref(null)
const orgOptions = ref([])
const userOptions = ref([])

const searchForm = reactive({ teamName: '', orgId: '', status: '' })
const pagination = reactive({ page: 1, pageSize: 20, total: 0 })

const form = reactive({
  teamId: '',
  teamCode: '',
  teamName: '',
  orgId: '',
  leaderId: '',
  businessScope: [],
  dutyDescription: '',
  workGoal: '',
  description: ''
})

const dissolveForm = reactive({ reason: '', confirmed: false })

// ==================== 校验规则 ====================
const validateTeamName = async (rule, value, callback) => {
  if (!value || value.trim().length < 2) {
    return callback(new Error('团队名称至少2个字符'))
  }
  if (value.trim().length > 50) {
    return callback(new Error('团队名称不能超过50个字符'))
  }
  // 同组织下团队名称唯一性校验
  if (form.orgId) {
    try {
      const res = await getTeams({ teamName: value.trim(), orgId: form.orgId, pageSize: 100 })
      const items = res.items || res || []
      const duplicate = items.find(t => t.teamName === value.trim() && t.teamId !== form.teamId)
      if (duplicate) {
        return callback(new Error('该组织下已存在同名团队'))
      }
    } catch (e) {
      // 校验接口异常时不阻塞提交
    }
  }
  callback()
}

const rules = {
  teamName: [
    { required: true, message: '请输入团队名称', trigger: 'blur' },
    { validator: validateTeamName, trigger: 'blur' }
  ],
  orgId: [{ required: true, message: '请选择所属组织', trigger: 'change' }],
  leaderId: [{ required: true, message: '请选择团队负责人', trigger: 'change' }]
}

const dissolveRules = {
  reason: [{ required: true, message: '请输入解散原因', trigger: 'blur' }],
  confirmed: [
    {
      validator: (rule, value, callback) => {
        if (!value) {
          callback(new Error('请确认解散操作'))
        } else {
          callback()
        }
      },
      trigger: 'change'
    }
  ]
}

// ==================== 计算属性 ====================
const dialogTitle = computed(() => isEdit.value ? '编辑团队' : '新增团队')

// ==================== 工具方法 ====================
const statusTagType = (status) => {
  const map = { active: 'success', inactive: 'info', dissolved: 'danger' }
  return map[status] || 'info'
}

const statusLabel = (status) => {
  const map = { active: '正常', inactive: '停用', dissolved: '已解散' }
  return map[status] || status
}

/** 自动生成团队编码 */
const generateTeamCode = () => {
  const prefix = 'TM'
  const now = new Date()
  const dateStr = [
    now.getFullYear(),
    String(now.getMonth() + 1).padStart(2, '0'),
    String(now.getDate()).padStart(2, '0')
  ].join('')
  const rand = String(Math.floor(Math.random() * 10000)).padStart(4, '0')
  return `${prefix}${dateStr}${rand}`
}

/** 自动生成团队ID */
const generateTeamId = () => {
  return `team_${Date.now()}_${String(Math.floor(Math.random() * 1000)).padStart(3, '0')}`
}

// ==================== 数据获取 ====================
const fetchData = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      pageSize: pagination.pageSize,
      ...searchForm
    }
    const res = await getTeams(params)
    if (Array.isArray(res)) {
      tableData.value = res
      pagination.total = res.length
    } else {
      tableData.value = res.items || []
      pagination.total = res.total || 0
    }
  } catch (e) {
    ElMessage.error('获取团队列表失败')
  } finally {
    loading.value = false
  }
}

const fetchOrgOptions = async () => {
  try {
    const res = await getOrganizations()
    orgOptions.value = Array.isArray(res) ? res : (res.items || [])
  } catch (e) {
    orgOptions.value = []
  }
}

const handleUserSearch = async (keyword) => {
  if (!keyword) return
  userSearchLoading.value = true
  try {
    const res = await getAvailableUsers(keyword)
    userOptions.value = Array.isArray(res) ? res : (res.items || [])
  } catch (e) {
    userOptions.value = []
  } finally {
    userSearchLoading.value = false
  }
}

// ==================== 搜索与重置 ====================
const handleSearch = () => {
  pagination.page = 1
  fetchData()
}

const resetSearch = () => {
  Object.assign(searchForm, { teamName: '', orgId: '', status: '' })
  handleSearch()
}

// ==================== 团队选择 ====================
const handleSelectTeam = async (team) => {
  try {
    const detail = await getTeamDetail(team.teamId)
    currentTeam.value = detail || team
  } catch (e) {
    // 接口失败时使用列表数据
    currentTeam.value = team
  }
}

// ==================== 新增团队 ====================
const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, {
    teamId: '',
    teamCode: generateTeamCode(),
    teamName: '',
    orgId: '',
    leaderId: '',
    businessScope: [],
    dutyDescription: '',
    workGoal: '',
    description: ''
  })
  userOptions.value = []
  dialogVisible.value = true
}

// ==================== 编辑团队 ====================
const handleEdit = (team) => {
  isEdit.value = true
  Object.assign(form, {
    teamId: team.teamId,
    teamCode: team.teamCode,
    teamName: team.teamName,
    orgId: team.orgId,
    leaderId: team.leaderId || team.leaderUserId || '',
    businessScope: team.businessScope ? (Array.isArray(team.businessScope) ? team.businessScope : team.businessScope.split(',')) : [],
    dutyDescription: team.dutyDescription || '',
    workGoal: team.workGoal || '',
    description: team.description || ''
  })
  // 如果有负责人信息，预设到下拉选项
  if (team.leaderId || team.leaderUserId) {
    userOptions.value = [{
      userId: team.leaderId || team.leaderUserId,
      userName: team.leaderName || team.leaderId || team.leaderUserId
    }]
  }
  dialogVisible.value = true
}

// ==================== 提交表单 ====================
const handleSubmit = async () => {
  await formRef.value.validate()
  submitting.value = true
  try {
    const payload = {
      ...form,
      businessScope: Array.isArray(form.businessScope) ? form.businessScope.join(',') : form.businessScope
    }
    if (isEdit.value) {
      await updateTeam(form.teamId, payload)
    } else {
      payload.teamId = generateTeamId()
      await createTeam(payload)
    }
    ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
    dialogVisible.value = false
    fetchData()
    // 如果编辑的是当前选中的团队，刷新详情
    if (isEdit.value && currentTeam.value && currentTeam.value.teamId === form.teamId) {
      try {
        const detail = await getTeamDetail(form.teamId)
        currentTeam.value = detail
      } catch (e) { /* ignore */ }
    }
  } catch (e) {
    ElMessage.error(e.message || '操作失败')
  } finally {
    submitting.value = false
  }
}

// ==================== 状态变更（启用/停用） ====================
const handleChangeStatus = async (team, action) => {
  const actionLabel = action === 'enable' ? '启用' : '停用'
  try {
    await ElMessageBox.confirm(
      `确定${actionLabel}团队"${team.teamName}"吗？`,
      '提示',
      { type: action === 'enable' ? 'success' : 'warning', confirmButtonText: '确定', cancelButtonText: '取消' }
    )
    submitting.value = true
    await changeTeamStatus(team.teamId, { action, confirmed: true })
    ElMessage.success(`${actionLabel}成功`)
    fetchData()
    // 刷新详情
    try {
      const detail = await getTeamDetail(team.teamId)
      currentTeam.value = detail
    } catch (e) { /* ignore */ }
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e.message || `${actionLabel}失败`)
    }
  } finally {
    submitting.value = false
  }
}

// ==================== 解散团队 ====================
const handleDissolve = (team) => {
  dissolveTargetTeam.value = team
  Object.assign(dissolveForm, { reason: '', confirmed: false })
  dissolveDialogVisible.value = true
}

const handleConfirmDissolve = async () => {
  await dissolveFormRef.value.validate()
  submitting.value = true
  try {
    await dissolveTeam(dissolveTargetTeam.value.teamId, dissolveForm.reason)
    ElMessage.success('团队已解散')
    dissolveDialogVisible.value = false
    // 如果解散的是当前选中的团队，清除详情
    if (currentTeam.value && currentTeam.value.teamId === dissolveTargetTeam.value.teamId) {
      currentTeam.value = null
    }
    fetchData()
  } catch (e) {
    ElMessage.error(e.message || '解散失败')
  } finally {
    submitting.value = false
  }
}

// ==================== 初始化 ====================
onMounted(() => {
  fetchData()
  fetchOrgOptions()
})
</script>

<style scoped>
.page-container {
  min-height: 100%;
  display: flex;
  flex-direction: column;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding: 18px 24px;
  background: #ffffff;
  border-radius: 12px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
}

.header-left {
  display: flex;
  align-items: baseline;
  gap: 12px;
}

.page-header h2 {
  margin: 0;
  font-size: 18px;
  color: #1a1a2e;
  font-weight: 600;
}

.header-desc {
  font-size: 13px;
  color: #909399;
}

.content-layout {
  display: flex;
  gap: 16px;
  flex: 1;
  min-height: 0;
}

/* ==================== 左侧列表面板 ==================== */
.list-panel {
  width: 380px;
  background: #fff;
  border-radius: 12px;
  flex-shrink: 0;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.panel-header {
  padding: 16px 16px 12px;
  border-bottom: 1px solid #f0f0f0;
  flex-shrink: 0;
}

.panel-title {
  display: flex;
  align-items: center;
  gap: 8px;
}

.title-icon {
  font-size: 18px;
  color: #409eff;
}

.title-text {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  letter-spacing: 0.5px;
}

.count-tag {
  margin-left: auto;
}

.search-area {
  padding: 12px 16px;
  border-bottom: 1px solid #f0f0f0;
  display: flex;
  flex-direction: column;
  gap: 8px;
  flex-shrink: 0;
}

.filter-select {
  width: 100%;
}

.filter-select-sm {
  width: 100%;
}

.list-body {
  flex: 1;
  overflow-y: auto;
  padding: 8px;
}

.team-item {
  padding: 12px 14px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
  margin-bottom: 4px;
  border: 1px solid transparent;
}

.team-item:hover {
  background-color: #f5f7fa;
}

.team-item.is-active {
  background-color: #ecf5ff;
  border-color: #b3d8ff;
}

.team-item-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 6px;
}

.team-name {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  flex: 1;
  margin-right: 8px;
}

.team-status-tag {
  flex-shrink: 0;
}

.team-item-bottom {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 12px;
  color: #909399;
}

.team-org {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 120px;
}

.team-leader {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 80px;
}

.team-count {
  margin-left: auto;
  flex-shrink: 0;
}

.list-pagination {
  padding: 12px 16px;
  border-top: 1px solid #f0f0f0;
  display: flex;
  justify-content: center;
  flex-shrink: 0;
}

/* ==================== 右侧详情面板 ==================== */
.detail-panel {
  flex: 1;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.detail-header {
  padding: 20px 24px 16px;
  border-bottom: 1px solid #f0f0f0;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-shrink: 0;
}

.detail-title-row {
  display: flex;
  align-items: center;
  gap: 10px;
}

.detail-icon {
  font-size: 22px;
  color: #409eff;
}

.detail-header h3 {
  margin: 0;
  font-size: 17px;
  color: #1a1a2e;
  font-weight: 600;
}

.status-tag {
  margin-left: 4px;
}

.detail-actions {
  display: flex;
  gap: 8px;
}

.detail-body {
  padding: 20px 24px;
  overflow-y: auto;
  flex: 1;
}

.info-section {
  margin-bottom: 24px;
}

.section-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
  padding-left: 10px;
  border-left: 3px solid #409eff;
}

.info-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  overflow: hidden;
}

.info-item {
  display: flex;
  align-items: center;
  padding: 14px 16px;
  border-bottom: 1px solid #ebeef5;
  border-right: 1px solid #ebeef5;
  min-height: 44px;
  transition: background-color 0.15s;
}

.info-item:hover {
  background-color: #fafbfc;
}

.info-item:nth-child(2n) {
  border-right: none;
}

.info-item.full-width {
  grid-column: 1 / -1;
  border-right: none;
}

.info-item:last-child {
  border-bottom: none;
}

.info-item:nth-last-child(2):not(.full-width) {
  border-bottom: none;
}

.info-item.full-width:nth-last-child(2) {
  border-bottom: 1px solid #ebeef5;
}

.info-label {
  font-size: 13px;
  color: #909399;
  width: 80px;
  flex-shrink: 0;
}

.info-value {
  font-size: 13px;
  color: #303133;
  flex: 1;
  word-break: break-all;
}

.info-value.highlight {
  font-weight: 600;
  color: #1a1a2e;
  font-size: 14px;
}

.empty-detail {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  flex: 1;
  color: #c0c4cc;
  gap: 8px;
}

.empty-icon {
  font-size: 56px;
  color: #dcdfe6;
}

.empty-text {
  font-size: 15px;
  color: #909399;
  margin: 0;
}

.empty-hint {
  font-size: 13px;
  color: #c0c4cc;
  margin: 0;
}
</style>
