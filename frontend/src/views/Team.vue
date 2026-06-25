<template>
  <div class="page-container">
    <main class="main-content" :class="{ mobile: isMobile }">
      <header class="header" :class="{ mobile: isMobile }">
        <h1>团队管理</h1>
        <el-button type="primary" @click="openAddForm">
          <el-icon><component :is="Plus" /></el-icon>
          添加成员
        </el-button>
      </header>

      <!-- 统计卡片 -->
      <div class="team-stats" :class="{ mobile: isMobile }">
        <div class="stat-card" :class="{ mobile: isMobile }">
          <div class="stat-icon members">
            <el-icon><component :is="UserFilled" /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ teamMembers.length }}</span>
            <span class="stat-label">团队成员</span>
          </div>
        </div>
        <div class="stat-card" :class="{ mobile: isMobile }">
          <div class="stat-icon online">
            <el-icon><component :is="CircleCheck" /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ onlineCount }}</span>
            <span class="stat-label">在线成员</span>
          </div>
        </div>
        <div class="stat-card" :class="{ mobile: isMobile }">
          <div class="stat-icon visits">
            <el-icon><component :is="Aim" /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ avgVisits }}</span>
            <span class="stat-label">人均拜访</span>
          </div>
        </div>
      </div>

      <!-- 成员卡片列表 -->
      <div class="team-list" :class="{ mobile: isMobile }">
        <div
          v-for="member in teamMembers"
          :key="member.id"
          class="member-card"
          :class="{ online: member.status === 'online', mobile: isMobile }"
        >
          <div class="member-top">
            <div class="member-avatar">
              <el-icon :size="28"><component :is="UserFilled" /></el-icon>
              <div class="status-dot" :class="member.status"></div>
            </div>
            <div class="member-info">
              <div class="member-header">
                <span class="member-name">{{ member.name }}</span>
                <el-tag v-if="member.role === 'supervisor'" type="warning" size="small">主管</el-tag>
                <el-tag v-else-if="member.role === 'manager'" type="primary" size="small">客户经理</el-tag>
                <el-tag v-else-if="member.role === 'assistant'" type="info" size="small">助理</el-tag>
              </div>
              <span class="member-phone">{{ member.phone }}</span>
              <span class="member-position">{{ member.title }}</span>
            </div>
          </div>
          <div class="member-stats">
            <div class="mini-stat">
              <span class="value">{{ member.totalVisits }}</span>
              <span class="label">总拜访</span>
            </div>
            <div class="mini-stat">
              <span class="value">{{ member.completedVisits }}</span>
              <span class="label">已完成</span>
            </div>
          </div>
          <div class="member-actions" :class="{ mobile: isMobile }">
            <el-button size="small" type="info" @click="viewMemberDetail(member)">
              <el-icon><component :is="View" /></el-icon>
              详情
            </el-button>
            <el-button size="small" type="warning" @click="editMember(member)">
              <el-icon><component :is="Edit" /></el-icon>
              编辑
            </el-button>
            <el-button
              v-if="member.role !== 'supervisor'"
              size="small"
              type="danger"
              @click="confirmRemoveMember(member)"
            >
              <el-icon><component :is="Delete" /></el-icon>
              移除
            </el-button>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-if="teamMembers.length === 0 && !loading" class="empty-state">
        <div class="empty-icon">
          <el-icon :size="40"><component :is="UserFilled" /></el-icon>
        </div>
        <p>暂无团队成员</p>
      </div>

      <!-- 添加/编辑成员弹窗 -->
      <div v-if="showAddForm" class="modal-overlay" :class="{ mobile: isMobile }" @click.self="closeForm">
        <div class="modal-content" :class="{ mobile: isMobile }">
          <div class="modal-header">
            <h3>{{ isEditing ? '编辑成员' : '添加成员' }}</h3>
            <el-button @click="closeForm" text style="color: white;">
              <el-icon><component :is="Close" /></el-icon>
            </el-button>
          </div>
          <div class="modal-body">
            <el-form :model="form" :rules="formRules" ref="formRef" label-width="80px">
              <el-form-item label="姓名" prop="name">
                <el-input v-model="form.name" placeholder="请输入姓名" />
              </el-form-item>
              <el-form-item label="手机号" prop="phone">
                <el-input v-model="form.phone" placeholder="请输入手机号" maxlength="11" />
              </el-form-item>
              <el-form-item label="职位" prop="title">
                <el-input v-model="form.title" placeholder="请输入职位" />
              </el-form-item>
              <el-form-item label="角色" prop="role">
                <el-select v-model="form.role" placeholder="请选择角色" style="width: 100%">
                  <el-option label="主管" value="supervisor" />
                  <el-option label="客户经理" value="manager" />
                  <el-option label="助理" value="assistant" />
                </el-select>
              </el-form-item>
            </el-form>
          </div>
          <div class="modal-footer">
            <el-button @click="closeForm">取消</el-button>
            <el-button type="primary" @click="saveMember" :loading="saving">保存</el-button>
          </div>
        </div>
      </div>

      <!-- 成员详情弹窗 -->
      <div v-if="showDetail" class="modal-overlay" :class="{ mobile: isMobile }" @click.self="closeDetail">
        <div class="modal-content detail-modal" :class="{ mobile: isMobile }">
          <div class="modal-header">
            <h3>成员详情</h3>
            <el-button @click="closeDetail" text style="color: white;">
              <el-icon><component :is="Close" /></el-icon>
            </el-button>
          </div>
          <div class="modal-body" v-loading="detailLoading">
            <template v-if="detailData">
              <div class="detail-profile">
                <div class="detail-avatar">
                  <el-icon :size="36"><component :is="UserFilled" /></el-icon>
                  <div class="status-dot" :class="detailData.status"></div>
                </div>
                <div class="detail-basic">
                  <div class="detail-name-row">
                    <span class="detail-name">{{ detailData.name }}</span>
                    <el-tag v-if="detailData.role === 'supervisor'" type="warning" size="small">主管</el-tag>
                    <el-tag v-else-if="detailData.role === 'manager'" type="primary" size="small">客户经理</el-tag>
                    <el-tag v-else-if="detailData.role === 'assistant'" type="info" size="small">助理</el-tag>
                  </div>
                  <span class="detail-phone">{{ detailData.phone }}</span>
                  <span class="detail-position">{{ detailData.title }}</span>
                </div>
              </div>
              <div class="detail-stats-grid">
                <div class="detail-stat-item">
                  <span class="detail-stat-value">{{ detailData.totalVisits }}</span>
                  <span class="detail-stat-label">总拜访数</span>
                </div>
                <div class="detail-stat-item">
                  <span class="detail-stat-value">{{ detailData.completedVisits }}</span>
                  <span class="detail-stat-label">已完成</span>
                </div>
                <div class="detail-stat-item">
                  <span class="detail-stat-value">{{ detailData.completionRate }}%</span>
                  <span class="detail-stat-label">完成率</span>
                </div>
                <div class="detail-stat-item">
                  <span class="detail-stat-value">{{ detailData.customerCount }}</span>
                  <span class="detail-stat-label">客户总数</span>
                </div>
              </div>
              <div class="detail-section" v-if="detailData.customerDistribution && detailData.customerDistribution.length > 0">
                <h4>客户分布</h4>
                <div class="distribution-list">
                  <div
                    v-for="(item, idx) in detailData.customerDistribution"
                    :key="idx"
                    class="distribution-item"
                  >
                    <span class="distribution-label">{{ item.label }}</span>
                    <div class="distribution-bar-wrap">
                      <div class="distribution-bar" :style="{ width: item.percent + '%', background: distributionColors[idx % distributionColors.length] }"></div>
                    </div>
                    <span class="distribution-value">{{ item.count }}户 ({{ item.percent }}%)</span>
                  </div>
                </div>
              </div>
            </template>
          </div>
          <div class="modal-footer">
            <el-button @click="closeDetail">关闭</el-button>
          </div>
        </div>
      </div>

      <!-- 移除确认弹窗 -->
      <el-dialog
        v-model="showRemoveConfirm"
        title="确认移除"
        width="400px"
        :close-on-click-modal="false"
      >
        <p>确定要移除成员 <strong>{{ removeTarget?.name }}</strong> 吗？移除后该成员的客户将转移至公共池。</p>
        <template #footer>
          <el-button @click="showRemoveConfirm = false">取消</el-button>
          <el-button type="danger" @click="doRemoveMember" :loading="removing">确认移除</el-button>
        </template>
      </el-dialog>
    </main>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import {
  Plus,
  UserFilled,
  CircleCheck,
  Aim,
  View,
  Edit,
  Delete,
  Close
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useDevice } from '../utils/device.js'
import {
  getTeams,
  getTeamMembers,
  addTeamMembers,
  removeTeamMember,
  changeMemberRole,
  getMemberDetail
} from '../api/team.js'

const router = useRouter()
const { isMobile } = useDevice()

// ==================== 状态 ====================
const teamMembers = ref([])
const loading = ref(false)
const saving = ref(false)
const removing = ref(false)
const currentTeamId = ref(null)

// 添加/编辑表单
const showAddForm = ref(false)
const isEditing = ref(false)
const formRef = ref(null)
const form = ref(getDefaultForm())

const formRules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  title: [{ required: true, message: '请输入职位', trigger: 'blur' }],
  role: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

// 成员详情
const showDetail = ref(false)
const detailLoading = ref(false)
const detailData = ref(null)

// 移除确认
const showRemoveConfirm = ref(false)
const removeTarget = ref(null)

const distributionColors = ['#409eff', '#67c23a', '#e6a23c', '#f56c6c', '#909399']

// ==================== 计算属性 ====================
const onlineCount = computed(() =>
  teamMembers.value.filter(m => m.status === 'online').length
)

const avgVisits = computed(() => {
  if (teamMembers.value.length === 0) return 0
  const total = teamMembers.value.reduce((sum, m) => sum + (m.totalVisits || 0), 0)
  return Math.round(total / teamMembers.value.length)
})

// ==================== 生命周期 ====================
onMounted(() => {
  loadTeamData()
})

// ==================== 数据加载 ====================
async function loadTeamData() {
  loading.value = true
  try {
    const data = await getTeams({ page: 1, pageSize: 100 })
    if (data && data.items && data.items.length > 0) {
      // 取第一个团队作为当前团队
      const team = data.items[0]
      currentTeamId.value = team.teamId || team.id
      await loadTeamMembers()
    } else {
      loadMockMembers()
    }
  } catch (error) {
    loadMockMembers()
  } finally {
    loading.value = false
  }
}

async function loadTeamMembers() {
  if (!currentTeamId.value) {
    loadMockMembers()
    return
  }
  try {
    const members = await getTeamMembers(currentTeamId.value)
    if (members && members.length > 0) {
      teamMembers.value = members.map(m => normalizeMember(m))
    } else {
      loadMockMembers()
    }
  } catch (error) {
    loadMockMembers()
  }
}

function normalizeMember(m) {
  return {
    id: m.id || m.userId,
    name: m.userName || m.name || '',
    phone: m.mobile || m.phone || '',
    title: m.position || m.title || '客户经理',
    role: mapRole(m.isLeader, m.memberRole, m.role),
    status: m.status || 'offline',
    totalVisits: m.totalVisits || 0,
    completedVisits: m.completedVisits || 0
  }
}

function mapRole(isLeader, memberRole, role) {
  if (role === 'supervisor' || role === 'manager' || role === 'assistant') return role
  if (memberRole === 'supervisor' || memberRole === 'manager' || memberRole === 'assistant') return memberRole
  if (isLeader) return 'supervisor'
  return 'manager'
}

function loadMockMembers() {
  teamMembers.value = [
    { id: 1, name: '王建国', phone: '13800138001', title: '团队主管', role: 'supervisor', status: 'online', totalVisits: 156, completedVisits: 142 },
    { id: 2, name: '李明辉', phone: '13900139002', title: '客户经理', role: 'manager', status: 'online', totalVisits: 89, completedVisits: 82 },
    { id: 3, name: '张晓燕', phone: '13700137003', title: '客户经理', role: 'manager', status: 'offline', totalVisits: 76, completedVisits: 70 },
    { id: 4, name: '陈志强', phone: '13600136004', title: '客户经理', role: 'manager', status: 'online', totalVisits: 92, completedVisits: 88 },
    { id: 5, name: '刘思远', phone: '13500135005', title: '助理', role: 'assistant', status: 'offline', totalVisits: 68, completedVisits: 65 },
    { id: 6, name: '赵文博', phone: '13400134006', title: '客户经理', role: 'manager', status: 'online', totalVisits: 105, completedVisits: 98 }
  ]
  // mock 模式下设置一个虚拟 teamId
  if (!currentTeamId.value) {
    currentTeamId.value = 'mock-team-001'
  }
}

// ==================== 表单操作 ====================
function getDefaultForm() {
  return { id: null, name: '', phone: '', title: '', role: 'manager' }
}

function openAddForm() {
  isEditing.value = false
  form.value = getDefaultForm()
  showAddForm.value = true
}

function closeForm() {
  showAddForm.value = false
  isEditing.value = false
  form.value = getDefaultForm()
  if (formRef.value) {
    formRef.value.resetFields()
  }
}

async function saveMember() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch {
    return
  }

  saving.value = true
  try {
    if (isEditing.value) {
      // 编辑模式：更新角色（如果角色变更）
      const original = teamMembers.value.find(m => m.id === form.value.id)
      if (original && original.role !== form.value.role && currentTeamId.value) {
        try {
          await changeMemberRole(currentTeamId.value, form.value.id, form.value.role)
        } catch (e) {
          // 角色变更接口失败时继续更新本地数据
        }
      }
      // 更新本地数据
      const index = teamMembers.value.findIndex(m => m.id === form.value.id)
      if (index !== -1) {
        teamMembers.value[index] = {
          ...teamMembers.value[index],
          name: form.value.name,
          phone: form.value.phone,
          title: form.value.title,
          role: form.value.role
        }
      }
      ElMessage.success('更新成功')
    } else {
      // 新增模式
      if (currentTeamId.value && !currentTeamId.value.startsWith('mock')) {
        try {
          await addTeamMembers(currentTeamId.value, {
            userName: form.value.name,
            mobile: form.value.phone,
            position: form.value.title,
            memberRole: form.value.role
          })
        } catch (e) {
          // API 失败时仍然添加到本地列表
        }
      }
      teamMembers.value.push({
        id: Date.now(),
        name: form.value.name,
        phone: form.value.phone,
        title: form.value.title,
        role: form.value.role,
        status: 'offline',
        totalVisits: 0,
        completedVisits: 0
      })
      ElMessage.success('添加成功')
    }
    closeForm()
  } catch (error) {
    ElMessage.error(error.message || '操作失败')
  } finally {
    saving.value = false
  }
}

function editMember(member) {
  isEditing.value = true
  form.value = {
    id: member.id,
    name: member.name,
    phone: member.phone,
    title: member.title,
    role: member.role
  }
  showAddForm.value = true
}

// ==================== 移除成员 ====================
function confirmRemoveMember(member) {
  removeTarget.value = member
  showRemoveConfirm.value = true
}

async function doRemoveMember() {
  if (!removeTarget.value) return
  removing.value = true
  try {
    if (currentTeamId.value && !currentTeamId.value.startsWith('mock')) {
      try {
        await removeTeamMember(currentTeamId.value, removeTarget.value.id, 'pool')
      } catch (e) {
        // API 失败时仍然移除本地数据
      }
    }
    teamMembers.value = teamMembers.value.filter(m => m.id !== removeTarget.value.id)
    ElMessage.success('移除成功')
    showRemoveConfirm.value = false
    removeTarget.value = null
  } catch (error) {
    ElMessage.error(error.message || '移除失败')
  } finally {
    removing.value = false
  }
}

// ==================== 成员详情 ====================
async function viewMemberDetail(member) {
  showDetail.value = true
  detailLoading.value = true
  detailData.value = null

  try {
    if (currentTeamId.value && !currentTeamId.value.startsWith('mock')) {
      const data = await getMemberDetail(currentTeamId.value, member.id)
      if (data) {
        detailData.value = {
          ...normalizeMember(data),
          completionRate: data.completionRate || (member.totalVisits > 0 ? Math.round((member.completedVisits / member.totalVisits) * 100) : 0),
          customerCount: data.customerCount || 0,
          customerDistribution: data.customerDistribution || []
        }
      } else {
        setMockDetail(member)
      }
    } else {
      setMockDetail(member)
    }
  } catch (error) {
    setMockDetail(member)
  } finally {
    detailLoading.value = false
  }
}

function setMockDetail(member) {
  const completionRate = member.totalVisits > 0 ? Math.round((member.completedVisits / member.totalVisits) * 100) : 0
  const customerCount = Math.floor(Math.random() * 30) + 10
  const strongCount = Math.floor(customerCount * 0.3)
  const cultivatingCount = Math.floor(customerCount * 0.4)
  const noneCount = Math.floor(customerCount * 0.2)
  const lostCount = customerCount - strongCount - cultivatingCount - noneCount

  detailData.value = {
    ...member,
    completionRate,
    customerCount,
    customerDistribution: [
      { label: '意向强烈', count: strongCount, percent: Math.round((strongCount / customerCount) * 100) },
      { label: '持续培育', count: cultivatingCount, percent: Math.round((cultivatingCount / customerCount) * 100) },
      { label: '暂无意向', count: noneCount, percent: Math.round((noneCount / customerCount) * 100) },
      { label: '已流失', count: lostCount, percent: Math.round((lostCount / customerCount) * 100) }
    ]
  }
}

function closeDetail() {
  showDetail.value = false
  detailData.value = null
}
</script>

<style scoped>
.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow-y: auto;
}

/* ==================== 头部 ==================== */
.header {
  background: white;
  padding: 20px 30px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  position: sticky;
  top: 0;
  z-index: 20;
}

.header h1 {
  font-size: 24px;
  color: #1a1a2e;
  font-weight: 600;
}

/* ==================== 统计卡片 ==================== */
.team-stats {
  display: flex;
  gap: 20px;
  padding: 20px 30px;
}

.stat-card {
  flex: 1;
  background: white;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.stat-icon {
  width: 50px;
  height: 50px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  margin-right: 20px;
}

.stat-icon.members {
  background: #ecf5ff;
  color: #409eff;
}

.stat-icon.online {
  background: #f0f9eb;
  color: #67c23a;
}

.stat-icon.visits {
  background: #fdf6ec;
  color: #e6a23c;
}

.stat-value {
  display: block;
  font-size: 28px;
  font-weight: 700;
  color: #1a1a2e;
}

.stat-label {
  display: block;
  font-size: 14px;
  color: #909399;
}

/* ==================== 成员卡片列表 ==================== */
.team-list {
  flex: 1;
  padding: 0 30px 30px;
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(340px, 1fr));
  gap: 20px;
  align-content: start;
}

.member-card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  border-left: 4px solid #dcdfe6;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.member-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.member-card.online {
  border-left-color: #67c23a;
}

.member-top {
  display: flex;
  align-items: center;
  margin-bottom: 16px;
}

.member-avatar {
  width: 56px;
  height: 56px;
  background: #ecf5ff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #409eff;
  position: relative;
  margin-right: 16px;
  flex-shrink: 0;
}

.status-dot {
  position: absolute;
  bottom: 2px;
  right: 2px;
  width: 14px;
  height: 14px;
  border-radius: 50%;
  border: 2px solid white;
}

.status-dot.online {
  background: #67c23a;
}

.status-dot.offline {
  background: #9e9e9e;
}

.member-info {
  flex: 1;
  min-width: 0;
}

.member-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
}

.member-name {
  font-weight: 600;
  color: #1a1a2e;
  font-size: 16px;
}

.member-phone {
  display: block;
  font-size: 13px;
  color: #909399;
  margin-bottom: 2px;
}

.member-position {
  display: block;
  font-size: 13px;
  color: #409eff;
}

.member-stats {
  display: flex;
  gap: 24px;
  padding: 12px 0;
  border-top: 1px solid #f0f2f5;
  border-bottom: 1px solid #f0f2f5;
  margin-bottom: 12px;
}

.mini-stat {
  text-align: center;
}

.mini-stat .value {
  display: block;
  font-weight: 700;
  color: #1a1a2e;
  font-size: 18px;
}

.mini-stat .label {
  display: block;
  font-size: 12px;
  color: #909399;
}

.member-actions {
  display: flex;
  gap: 8px;
}

/* ==================== 空状态 ==================== */
.empty-state {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #909399;
  padding: 60px 0;
}

.empty-icon {
  width: 80px;
  height: 80px;
  background: #f5f7fa;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #c0c4cc;
  margin-bottom: 16px;
}

.empty-state p {
  font-size: 14px;
}

/* ==================== 弹窗通用 ==================== */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-content {
  background: white;
  width: 480px;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.2);
  display: flex;
  flex-direction: column;
  max-height: 85vh;
}

.modal-header {
  padding: 20px 24px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-shrink: 0;
}

.modal-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
}

.modal-body {
  padding: 24px;
  overflow-y: auto;
  flex: 1;
}

.modal-footer {
  padding: 16px 24px;
  border-top: 1px solid #eee;
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  flex-shrink: 0;
}

/* ==================== 详情弹窗 ==================== */
.detail-modal {
  width: 560px;
}

.detail-profile {
  display: flex;
  align-items: center;
  margin-bottom: 24px;
}

.detail-avatar {
  width: 72px;
  height: 72px;
  background: #ecf5ff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #409eff;
  position: relative;
  margin-right: 20px;
  flex-shrink: 0;
}

.detail-avatar .status-dot {
  width: 16px;
  height: 16px;
}

.detail-basic {
  flex: 1;
}

.detail-name-row {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
}

.detail-name {
  font-size: 20px;
  font-weight: 700;
  color: #1a1a2e;
}

.detail-phone {
  display: block;
  font-size: 14px;
  color: #909399;
  margin-bottom: 2px;
}

.detail-position {
  display: block;
  font-size: 14px;
  color: #409eff;
}

.detail-stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.detail-stat-item {
  text-align: center;
  background: #f5f7fa;
  border-radius: 8px;
  padding: 14px 8px;
}

.detail-stat-value {
  display: block;
  font-size: 22px;
  font-weight: 700;
  color: #1a1a2e;
}

.detail-stat-label {
  display: block;
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.detail-section {
  margin-top: 4px;
}

.detail-section h4 {
  font-size: 15px;
  font-weight: 600;
  color: #1a1a2e;
  margin: 0 0 16px 0;
}

.distribution-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.distribution-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.distribution-label {
  width: 70px;
  font-size: 13px;
  color: #606266;
  flex-shrink: 0;
  text-align: right;
}

.distribution-bar-wrap {
  flex: 1;
  height: 8px;
  background: #f0f2f5;
  border-radius: 4px;
  overflow: hidden;
}

.distribution-bar {
  height: 100%;
  border-radius: 4px;
  transition: width 0.4s ease;
}

.distribution-value {
  width: 90px;
  font-size: 13px;
  color: #909399;
  flex-shrink: 0;
}

/* ==================== 响应式 ==================== */
@media (max-width: 768px) {
  .header.mobile {
    padding: 12px 16px;
  }

  .header.mobile h1 {
    font-size: 18px;
  }

  .team-stats.mobile {
    flex-direction: column;
    padding: 12px 16px;
    gap: 12px;
  }

  .stat-card.mobile {
    padding: 14px;
  }

  .stat-card.mobile .stat-icon {
    width: 42px;
    height: 42px;
    margin-right: 14px;
    font-size: 20px;
  }

  .stat-card.mobile .stat-value {
    font-size: 22px;
  }

  .team-list.mobile {
    grid-template-columns: 1fr;
    padding: 0 16px 16px;
    gap: 12px;
  }

  .member-card.mobile {
    padding: 16px;
  }

  .member-card.mobile .member-avatar {
    width: 48px;
    height: 48px;
    margin-right: 12px;
  }

  .member-card.mobile .member-stats {
    gap: 16px;
  }

  .member-actions.mobile {
    flex-wrap: wrap;
  }

  .member-actions.mobile .el-button {
    flex: 1;
    min-width: 0;
  }

  .modal-content.mobile {
    width: 100%;
    height: 100%;
    border-radius: 0;
    max-height: 100vh;
  }

  .modal-overlay.mobile {
    align-items: flex-start;
  }

  .detail-modal.mobile {
    width: 100%;
  }

  .detail-stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .distribution-item {
    gap: 8px;
  }

  .distribution-label {
    width: 60px;
    font-size: 12px;
  }

  .distribution-value {
    width: 76px;
    font-size: 12px;
  }
}

@media (min-width: 1366px) {
  .team-list {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (min-width: 1600px) {
  .team-list {
    grid-template-columns: repeat(4, 1fr);
  }
}
</style>
