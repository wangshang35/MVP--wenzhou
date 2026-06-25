<template>
  <div class="page-container">
      <div class="page-header">
        <h2>用户管理</h2>
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon> 新增用户
        </el-button>
      </div>

      <div class="search-bar">
        <el-form :inline="true" :model="searchForm">
          <el-form-item label="用户名">
            <el-input v-model="searchForm.userName" placeholder="请输入用户名" clearable @keyup.enter="handleSearch" />
          </el-form-item>
          <el-form-item label="账户/工号">
            <el-input v-model="searchForm.employeeNo" placeholder="登录账户或工号" clearable @keyup.enter="handleSearch" />
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="searchForm.status" placeholder="请选择" clearable style="width: 120px">
              <el-option label="正常" value="active" />
              <el-option label="停用" value="inactive" />
              <el-option label="锁定" value="locked" />
              <el-option label="过期" value="expired" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column prop="userId" label="登录账户" width="140" />
        <el-table-column prop="employeeNo" label="工号" width="110" />
        <el-table-column prop="userName" label="用户名" width="120" />
        <el-table-column prop="email" label="邮箱" width="180" />
        <el-table-column prop="phone" label="电话" width="140" />
        <el-table-column prop="orgId" label="所属组织" width="140" />
        <el-table-column prop="userType" label="用户类型" width="100">
          <template #default="{ row }">
            <el-tag>{{ { internal: '内部', external: '外部', system: '系统' }[row.userType] || row.userType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="角色" width="160">
          <template #default="{ row }">
            <el-tag v-for="role in (row.roles || [])" :key="role.roleId" size="small" style="margin: 2px;">
              {{ role.roleName }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="lastLoginAt" label="最后登录" width="180">
          <template #default="{ row }">{{ formatDate(row.lastLoginAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="320" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" type="warning" @click="handleAssignRole(row)">角色</el-button>
            <el-button size="small" type="info" @click="handleResetPwd(row)">重置密码</el-button>
            <el-dropdown trigger="click" @command="(cmd) => handleCommand(cmd, row)">
              <el-button size="small">更多<el-icon><ArrowDown /></el-icon></el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="lock" v-if="row.status !== 'locked'">锁定</el-dropdown-item>
                  <el-dropdown-item command="unlock" v-if="row.status === 'locked'">解锁</el-dropdown-item>
                  <el-dropdown-item command="delete" divided>删除</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="fetchData"
          @current-change="fetchData"
        />
      </div>

      <el-dialog v-model="dialogVisible" :title="dialogTitle" width="650px" destroy-on-close>
        <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="登录账户" prop="userId">
                <el-input v-model="form.userId" placeholder="请输入登录账户号" :disabled="isEdit" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="工号" prop="employeeNo">
                <el-input v-model="form.employeeNo" placeholder="请输入工号" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="用户名" prop="userName">
                <el-input v-model="form.userName" placeholder="请输入用户名" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20" v-if="!isEdit">
            <el-col :span="12">
              <el-form-item label="密码" prop="password">
                <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="邮箱" prop="email">
                <el-input v-model="form.email" placeholder="请输入邮箱" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="手机号" prop="mobile">
                <el-input v-model="form.mobile" placeholder="请输入手机号" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="性别" prop="gender">
                <el-select v-model="form.gender" placeholder="请选择" style="width: 100%">
                  <el-option label="男" value="male" />
                  <el-option label="女" value="female" />
                  <el-option label="未知" value="unknown" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="用户类型" prop="userType">
                <el-select v-model="form.userType" placeholder="请选择" style="width: 100%">
                  <el-option label="内部用户" value="internal" />
                  <el-option label="外部用户" value="external" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="所属组织" prop="orgId">
                <el-input v-model="form.orgId" placeholder="请输入组织ID" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="状态" prop="status">
                <el-radio-group v-model="form.status">
                  <el-radio value="active">正常</el-radio>
                  <el-radio value="inactive">停用</el-radio>
                </el-radio-group>
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
        <template #footer>
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
        </template>
      </el-dialog>

      <el-dialog v-model="roleDialogVisible" title="分配角色" width="500px" destroy-on-close>
        <el-checkbox-group v-model="selectedRoles">
          <div v-for="role in roleList" :key="role.roleId" class="role-item">
            <el-checkbox :value="role.roleId">
              {{ role.roleName }}
            </el-checkbox>
            <span class="role-desc" v-if="role.description">{{ role.description }}</span>
          </div>
        </el-checkbox-group>
        <template #footer>
          <el-button @click="roleDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSaveRoles" :loading="submitting">保存</el-button>
        </template>
      </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { Plus, ArrowDown } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '../../utils/api.js'

const loading = ref(false)
const submitting = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const roleDialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const currentUserId = ref('')
const roleList = ref([])
const selectedRoles = ref([])

const searchForm = reactive({ userName: '', employeeNo: '', status: '' })
const pagination = reactive({ page: 1, pageSize: 20, total: 0 })

const form = reactive({
  userId: '', employeeNo: '', userName: '', password: '', email: '', phone: '', mobile: '',
  gender: 'unknown', orgId: '', userType: 'internal', status: 'active'
})

const rules = {
  userId: [{ required: true, message: '请输入登录账户号', trigger: 'blur' }],
  userName: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const dialogTitle = computed(() => isEdit.value ? '编辑用户' : '新增用户')
const statusTagType = (s) => ({ active: 'success', inactive: 'info', locked: 'danger', expired: 'warning' }[s] || 'info')
const statusLabel = (s) => ({ active: '正常', inactive: '停用', locked: '锁定', expired: '过期' }[s] || s)
const formatDate = (date) => date ? new Date(date).toLocaleString('zh-CN') : ''

const fetchData = async () => {
  loading.value = true
  try {
    const params = { page: pagination.page, pageSize: pagination.pageSize, ...searchForm }
    const res = await api.get('/system/users', { params })
    tableData.value = res.items
    pagination.total = res.total
  } catch (e) {
    ElMessage.error('获取数据失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => { pagination.page = 1; fetchData() }
const resetSearch = () => { Object.assign(searchForm, { userName: '', employeeNo: '', status: '' }); handleSearch() }

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, { userId: '', employeeNo: '', userName: '', password: '', email: '', phone: '', mobile: '', gender: 'unknown', orgId: '', userType: 'internal', status: 'active' })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  currentUserId.value = row.userId
  Object.assign(form, { userId: row.userId, employeeNo: row.employeeNo, userName: row.userName, email: row.email, phone: row.phone, mobile: row.mobile, gender: row.gender, orgId: row.orgId, userType: row.userType, status: row.status })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  await formRef.value.validate()
  submitting.value = true
  try {
    if (isEdit.value) {
      await api.put(`/system/users/${currentUserId.value}`, form)
    } else {
      await api.post('/system/users', form)
    }
    ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
    dialogVisible.value = false
    fetchData()
  } catch (e) {
    ElMessage.error(e.message || '操作失败')
  } finally {
    submitting.value = false
  }
}

const handleResetPwd = async (row) => {
  await ElMessageBox.confirm(`确定重置用户"${row.userName}"的密码吗？`, '提示', { type: 'warning' })
  try {
    await api.post(`/system/users/${row.userId}/password/reset`, { newPassword: 'Wz@123456' })
    ElMessage.success('密码已重置为默认密码')
  } catch (e) {
    ElMessage.error(e.message || '重置失败')
  }
}

const handleAssignRole = async (row) => {
  currentUserId.value = row.userId
  try {
    const [rolesRes, userRolesRes] = await Promise.all([
      api.get('/system/roles', { params: { pageSize: 100 } }),
      api.get(`/system/users/${row.userId}/roles`)
    ])
    roleList.value = Array.isArray(rolesRes) ? rolesRes : (rolesRes.items || [])
    selectedRoles.value = (userRolesRes || []).map(ur => ur.roleId)
    roleDialogVisible.value = true
  } catch (e) {
    ElMessage.error('获取角色数据失败')
  }
}

const handleSaveRoles = async () => {
  submitting.value = true
  try {
    await api.post(`/system/users/${currentUserId.value}/roles`, { roleIds: selectedRoles.value })
    ElMessage.success('角色分配成功')
    roleDialogVisible.value = false
  } catch (e) {
    ElMessage.error(e.message || '分配失败')
  } finally {
    submitting.value = false
  }
}

const handleCommand = async (cmd, row) => {
  try {
    if (cmd === 'lock') {
      await api.post(`/system/users/${row.userId}/lock`, { lockReason: '管理员锁定' })
      ElMessage.success('用户已锁定')
    } else if (cmd === 'unlock') {
      await api.post(`/system/users/${row.userId}/unlock`)
      ElMessage.success('用户已解锁')
    } else if (cmd === 'delete') {
      await ElMessageBox.confirm(`确定删除用户"${row.userName}"吗？`, '提示', { type: 'warning' })
      await api.delete(`/system/users/${row.userId}`)
      ElMessage.success('删除成功')
    }
    fetchData()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e.message || '操作失败')
    }
  }
}

onMounted(fetchData)
</script>

<style scoped>
.page-container {
  min-height: 100%;
}
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 20px 24px;
  background: #ffffff;
  border-radius: 10px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
}
.page-header h2 {
  margin: 0;
  font-size: 18px;
  color: #1a1a2e;
  font-weight: 600;
}
.search-bar {
  background: #ffffff;
  padding: 20px 24px;
  border-radius: 10px;
  margin-bottom: 16px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
}
.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
.role-item {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
}
.role-desc {
  font-size: 12px;
  color: #909399;
  margin-left: 8px;
}
</style>
