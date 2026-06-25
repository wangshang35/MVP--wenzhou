<template>
  <div class="page-container">
      <div class="page-header">
        <h2>角色管理</h2>
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon> 新增角色
        </el-button>
      </div>

      <div class="search-bar">
        <el-form :inline="true" :model="searchForm">
          <el-form-item label="角色名称">
            <el-input v-model="searchForm.roleName" placeholder="请输入角色名称" clearable @keyup.enter="handleSearch" />
          </el-form-item>
          <el-form-item label="角色编码">
            <el-input v-model="searchForm.roleCode" placeholder="请输入角色编码" clearable @keyup.enter="handleSearch" />
          </el-form-item>
          <el-form-item label="角色类型">
            <el-select v-model="searchForm.roleType" placeholder="请选择" clearable style="width: 140px">
              <el-option label="系统角色" value="system" />
              <el-option label="业务角色" value="business" />
              <el-option label="自定义角色" value="custom" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="searchForm.status" placeholder="请选择" clearable style="width: 120px">
              <el-option label="启用" value="active" />
              <el-option label="停用" value="inactive" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column prop="roleCode" label="角色编码" width="150" />
        <el-table-column prop="roleName" label="角色名称" width="150" />
        <el-table-column prop="roleType" label="角色类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getRoleTypeTag(row.roleType)">{{ getRoleTypeLabel(row.roleType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="level" label="层级" width="80" align="center" />
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 'active' ? 'success' : 'danger'">
              {{ row.status === 'active' ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180">
          <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="260" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" type="warning" @click="handlePermission(row)">权限</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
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

      <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" destroy-on-close>
        <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
          <el-form-item label="角色编码" prop="roleCode">
            <el-input v-model="form.roleCode" placeholder="请输入角色编码" :disabled="isEdit" />
          </el-form-item>
          <el-form-item label="角色名称" prop="roleName">
            <el-input v-model="form.roleName" placeholder="请输入角色名称" />
          </el-form-item>
          <el-form-item label="角色类型" prop="roleType">
            <el-select v-model="form.roleType" placeholder="请选择角色类型" style="width: 100%">
              <el-option label="系统角色" value="system" />
              <el-option label="业务角色" value="business" />
              <el-option label="自定义角色" value="custom" />
            </el-select>
          </el-form-item>
          <el-form-item label="排序号" prop="sortOrder">
            <el-input-number v-model="form.sortOrder" :min="0" :max="9999" style="width: 100%" />
          </el-form-item>
          <el-form-item label="描述" prop="description">
            <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入描述" />
          </el-form-item>
          <el-form-item label="状态" prop="status">
            <el-radio-group v-model="form.status">
              <el-radio value="active">启用</el-radio>
              <el-radio value="inactive">停用</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
        </template>
      </el-dialog>

      <el-dialog v-model="permDialogVisible" title="权限配置" width="900px" destroy-on-close>
        <div class="perm-layout">
          <div class="perm-left">
            <div class="perm-section-title">菜单权限</div>
            <el-tree
              ref="permTreeRef"
              :data="menuTree"
              show-checkbox
              node-key="menuId"
              :default-checked-keys="checkedKeys"
              :props="{ label: 'menuName', children: 'children' }"
              :check-strictly="false"
              @node-click="handleMenuNodeClick"
            />
          </div>
          <div class="perm-right">
            <div class="perm-section-title">操作权限</div>
            <div v-if="selectedMenuNode" class="perm-actions">
              <div class="perm-menu-label">{{ selectedMenuNode.menuName }}</div>
              <div class="perm-action-ops">
                <el-button size="small" link type="primary" @click="handleSelectAllActions">全选</el-button>
                <el-divider direction="vertical" />
                <el-button size="small" link type="info" @click="handleClearAllActions">清空</el-button>
              </div>
              <el-checkbox-group v-model="selectedActions" class="perm-checkbox-group">
                <el-checkbox v-for="action in currentMenuActions" :key="action.actionCode" :value="action.actionCode" class="perm-checkbox-item">
                  {{ action.actionName }}
                </el-checkbox>
              </el-checkbox-group>
            </div>
            <div v-else class="perm-empty">
              <span>请点击左侧菜单节点查看操作权限</span>
            </div>
          </div>
        </div>
        <template #footer>
          <el-button @click="permDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSavePermissions" :loading="submitting">保存</el-button>
        </template>
      </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '../../utils/api.js'

const loading = ref(false)
const submitting = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const permDialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const permTreeRef = ref(null)
const currentRoleId = ref('')
const menuTree = ref([])
const checkedKeys = ref([])
const selectedMenuNode = ref(null)
const currentMenuActions = ref([])
const selectedActions = ref([])
const savedPermData = ref({})
const allMenuActionsMap = ref({})

const STANDARD_ACTIONS = [
  { actionCode: 'access', actionName: '查看' },
  { actionCode: 'create', actionName: '新增' },
  { actionCode: 'update', actionName: '编辑' },
  { actionCode: 'delete', actionName: '删除' },
  { actionCode: 'export', actionName: '导出' },
  { actionCode: 'import', actionName: '导入' }
]

const searchForm = reactive({ roleName: '', roleCode: '', roleType: '', status: '' })
const pagination = reactive({ page: 1, pageSize: 20, total: 0 })

const form = reactive({
  roleCode: '', roleName: '', roleType: 'custom', sortOrder: 0, description: '', status: 'active'
})

const rules = {
  roleCode: [{ required: true, message: '请输入角色编码', trigger: 'blur' }],
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  roleType: [{ required: true, message: '请选择角色类型', trigger: 'change' }]
}

const dialogTitle = computed(() => isEdit.value ? '编辑角色' : '新增角色')

const getRoleTypeLabel = (type) => ({ system: '系统角色', business: '业务角色', custom: '自定义角色' }[type] || type)
const getRoleTypeTag = (type) => ({ system: 'danger', business: 'warning', custom: 'info' }[type] || 'info')
const formatDate = (date) => date ? new Date(date).toLocaleString('zh-CN') : ''

const fetchData = async () => {
  loading.value = true
  try {
    const params = { ...searchForm }
    const res = await api.get('/system/roles', { params })
    if (Array.isArray(res)) {
      tableData.value = res
      pagination.total = res.length
    } else {
      tableData.value = res.items || []
      pagination.total = res.total || 0
    }
  } catch (e) {
    ElMessage.error('获取数据失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => { pagination.page = 1; fetchData() }
const resetSearch = () => { Object.assign(searchForm, { roleName: '', roleCode: '', roleType: '', status: '' }); handleSearch() }

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, { roleCode: '', roleName: '', roleType: 'custom', sortOrder: 0, description: '', status: 'active' })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  currentRoleId.value = row.roleId
  Object.assign(form, { roleCode: row.roleCode, roleName: row.roleName, roleType: row.roleType, sortOrder: row.sortOrder, description: row.description, status: row.status })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  await formRef.value.validate()
  submitting.value = true
  try {
    if (isEdit.value) {
      await api.put(`/system/roles/${currentRoleId.value}`, form)
    } else {
      const payload = { ...form, roleId: `role_${Date.now()}` }
      await api.post('/system/roles', payload)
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

const handleDelete = async (row) => {
  await ElMessageBox.confirm(`确定删除角色"${row.roleName}"吗？`, '提示', { type: 'warning' })
  try {
    await api.delete(`/system/roles/${row.roleId}`)
    ElMessage.success('删除成功')
    fetchData()
  } catch (e) {
    ElMessage.error(e.message || '删除失败')
  }
}

const collectAllMenuIds = (nodes) => {
  const ids = []
  const walk = (list) => {
    for (const node of list) {
      if (node.children && node.children.length > 0) {
        walk(node.children)
      } else {
        ids.push(node.menuId)
      }
    }
  }
  walk(nodes)
  return ids
}

const findMenuNode = (nodes, menuId) => {
  for (const node of nodes) {
    if (node.menuId === menuId) return node
    if (node.children && node.children.length > 0) {
      const found = findMenuNode(node.children, menuId)
      if (found) return found
    }
  }
  return null
}

const buildAllMenuActions = (nodes) => {
  for (const node of nodes) {
    const menuPermissions = node.permissions || []
    let actions = []

    if (menuPermissions.length > 0) {
      actions = menuPermissions.map(p => ({
        actionCode: p.permissionCode || p.actionCode,
        actionName: p.permissionName || p.actionName
      }))
    } else {
      actions = STANDARD_ACTIONS.map(a => ({
        actionCode: `${node.menuCode}:${a.actionCode}`,
        actionName: a.actionName
      }))
    }

    allMenuActionsMap.value[node.menuId] = actions

    if (node.children && node.children.length > 0) {
      buildAllMenuActions(node.children)
    }
  }
}

const handleMenuNodeClick = (data) => {
  if (selectedMenuNode.value && selectedMenuNode.value.menuId === data.menuId) return
  if (selectedMenuNode.value) {
    savedPermData.value[selectedMenuNode.value.menuId] = [...selectedActions.value]
  }
  selectedMenuNode.value = data
  currentMenuActions.value = allMenuActionsMap.value[data.menuId] || []
  selectedActions.value = savedPermData.value[data.menuId]
    ? [...savedPermData.value[data.menuId]]
    : []
}

const handlePermission = async (row) => {
  currentRoleId.value = row.roleId
  selectedMenuNode.value = null
  currentMenuActions.value = []
  selectedActions.value = []
  savedPermData.value = {}
  allMenuActionsMap.value = {}
  try {
    const [menuRes, permRes] = await Promise.all([
      api.get('/system/menus/tree'),
      api.get(`/system/roles/${row.roleId}/permissions`)
    ])
    menuTree.value = menuRes || []
    buildAllMenuActions(menuTree.value)
    const permList = permRes || []
    const leafIds = collectAllMenuIds(menuTree.value)
    checkedKeys.value = permList.filter(p => leafIds.includes(p.menuId)).map(p => p.menuId)
    for (const perm of permList) {
      if (perm.actions && perm.actions.length > 0) {
        savedPermData.value[perm.menuId] = perm.actions.filter(a => a.allowed).map(a => a.actionCode)
      }
    }
    permDialogVisible.value = true
  } catch (e) {
    ElMessage.error('获取权限数据失败')
  }
}

const handleSavePermissions = async () => {
  submitting.value = true
  try {
    if (selectedMenuNode.value) {
      savedPermData.value[selectedMenuNode.value.menuId] = [...selectedActions.value]
    }
    const checkedNodes = permTreeRef.value.getCheckedNodes(true, false)
    const halfCheckedNodes = permTreeRef.value.getHalfCheckedNodes()
    const allNodes = [...checkedNodes, ...halfCheckedNodes]
    const leafIds = collectAllMenuIds(menuTree.value)
    const permissions = allNodes
      .filter(node => leafIds.includes(node.menuId))
      .map(node => {
        const savedCodes = savedPermData.value[node.menuId] || []
        const actions = savedCodes.map(actionCode => {
          const actionDef = (allMenuActionsMap.value[node.menuId] || []).find(a => a.actionCode === actionCode)
          return {
            actionCode,
            actionName: actionDef?.actionName || actionCode,
            allowed: true
          }
        })
        if (actions.length === 0) {
          actions.push({ actionCode: `${node.menuCode}:access`, actionName: '查看', allowed: true })
        }
        return { menuId: node.menuId, actions }
      })
    await api.post(`/system/roles/${currentRoleId.value}/permissions`, { permissions })
    ElMessage.success('权限保存成功')
    permDialogVisible.value = false
  } catch (e) {
    ElMessage.error(e.message || '保存失败')
  } finally {
    submitting.value = false
  }
}

const handleSelectAllActions = () => {
  selectedActions.value = currentMenuActions.value.map(a => a.actionCode)
}

const handleClearAllActions = () => {
  selectedActions.value = []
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
.perm-layout {
  display: flex;
  gap: 20px;
  min-height: 400px;
}
.perm-left {
  flex: 1;
  border: 1px solid #e4e7ed;
  border-radius: 6px;
  padding: 12px;
  overflow-y: auto;
  max-height: 500px;
}
.perm-right {
  flex: 1;
  border: 1px solid #e4e7ed;
  border-radius: 6px;
  padding: 12px;
  overflow-y: auto;
  max-height: 500px;
}
.perm-section-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px solid #e4e7ed;
}
.perm-actions {
  padding: 8px 0;
}
.perm-menu-label {
  font-size: 14px;
  font-weight: 500;
  color: #409eff;
  margin-bottom: 12px;
}
.perm-action-ops {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-bottom: 12px;
}
.perm-action-ops .el-divider--vertical {
  border-color: #dcdfe6;
}
.perm-checkbox-group {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 8px 16px;
}
.perm-checkbox-item {
  margin-right: 0 !important;
}
.perm-empty {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 200px;
  color: #909399;
  font-size: 14px;
}
</style>
