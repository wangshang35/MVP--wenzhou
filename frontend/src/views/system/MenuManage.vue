<template>
  <div class="page-container">
      <div class="page-header">
        <h2>菜单权限管理</h2>
        <el-button type="primary" @click="handleAdd(null)">
          <el-icon><Plus /></el-icon> 新增菜单
        </el-button>
      </div>

      <el-table :data="menuTree" border row-key="menuId" :tree-props="{ children: 'children' }" v-loading="loading" default-expand-all>
        <el-table-column prop="menuName" label="菜单名称" width="200" />
        <el-table-column prop="menuCode" label="菜单编码" width="180" />
        <el-table-column prop="menuType" label="类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="{ directory: '', menu: 'success', button: 'warning', link: 'info' }[row.menuType]" size="small">
              {{ { directory: '目录', menu: '菜单', button: '按钮', link: '链接' }[row.menuType] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="icon" label="图标" width="100" align="center">
          <template #default="{ row }">
            <el-icon v-if="row.icon"><component :is="row.icon" /></el-icon>
          </template>
        </el-table-column>
        <el-table-column prop="path" label="路由路径" width="200" show-overflow-tooltip />
        <el-table-column prop="sortOrder" label="排序" width="80" align="center" />
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 'active' ? 'success' : 'danger'" size="small">
              {{ row.status === 'active' ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="260" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="handleAdd(row)">新增子菜单</el-button>
            <el-button size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-dialog v-model="dialogVisible" :title="dialogTitle" width="700px" destroy-on-close>
        <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="菜单名称" prop="menuName">
                <el-input v-model="form.menuName" placeholder="请输入菜单名称" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="菜单编码" prop="menuCode">
                <el-input v-model="form.menuCode" placeholder="请输入菜单编码" :disabled="isEdit" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="菜单类型" prop="menuType">
                <el-select v-model="form.menuType" placeholder="请选择" style="width: 100%">
                  <el-option label="目录" value="directory" />
                  <el-option label="菜单" value="menu" />
                  <el-option label="按钮" value="button" />
                  <el-option label="链接" value="link" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="上级菜单">
                <el-tree-select v-model="form.parentId" :data="parentMenuOptions" :props="{ label: 'menuName', value: 'id', children: 'children' }" check-strictly clearable placeholder="请选择上级菜单" style="width: 100%" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="路由路径" prop="path">
                <el-input v-model="form.path" placeholder="如 /system/users" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="组件路径">
                <el-input v-model="form.component" placeholder="如 views/system/UserManage" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="图标">
                <el-input v-model="form.icon" placeholder="图标名称" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="排序号">
                <el-input-number v-model="form.sortOrder" :min="0" :max="9999" style="width: 100%" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="是否外链">
                <el-switch v-model="form.isExternal" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="是否隐藏">
                <el-switch v-model="form.isHidden" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item label="状态">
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '../../utils/api.js'

const loading = ref(false)
const submitting = ref(false)
const menuTree = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const currentMenuId = ref('')

const form = reactive({
  menuName: '', menuCode: '', menuType: 'menu', parentId: null,
  path: '', component: '', icon: '', sortOrder: 0,
  isExternal: false, isHidden: false, isCache: false, status: 'active'
})

const rules = {
  menuName: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
  menuCode: [{ required: true, message: '请输入菜单编码', trigger: 'blur' }],
  menuType: [{ required: true, message: '请选择菜单类型', trigger: 'change' }]
}

const dialogTitle = computed(() => isEdit.value ? '编辑菜单' : '新增菜单')
const parentMenuOptions = computed(() => {
  const addEmpty = (items) => items.map(item => ({
    ...item,
    children: item.children?.length ? addEmpty(item.children) : undefined
  }))
  return addEmpty(menuTree.value)
})

const fetchData = async () => {
  loading.value = true
  try {
    const res = await api.get('/system/menus/tree')
    menuTree.value = res || []
  } catch (e) {
    ElMessage.error('获取数据失败')
  } finally {
    loading.value = false
  }
}

const handleAdd = (parent) => {
  isEdit.value = false
  Object.assign(form, { menuName: '', menuCode: '', menuType: 'menu', parentId: parent?.id || null, path: '', component: '', icon: '', sortOrder: 0, isExternal: false, isHidden: false, isCache: false, status: 'active' })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  currentMenuId.value = row.menuId
  Object.assign(form, {
    menuName: row.menuName, menuCode: row.menuCode, menuType: row.menuType,
    parentId: row.parentId, path: row.path, component: row.component,
    icon: row.icon, sortOrder: row.sortOrder, isExternal: row.isExternal,
    isHidden: row.isHidden, isCache: row.isCache, status: row.status
  })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  await formRef.value.validate()
  submitting.value = true
  try {
    if (isEdit.value) {
      await api.put(`/system/menus/${currentMenuId.value}`, form)
    } else {
      const payload = { ...form, menuId: `menu_${Date.now()}` }
      await api.post('/system/menus', payload)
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
  await ElMessageBox.confirm(`确定删除菜单"${row.menuName}"吗？`, '提示', { type: 'warning' })
  try {
    await api.delete(`/system/menus/${row.menuId}`)
    ElMessage.success('删除成功')
    fetchData()
  } catch (e) {
    ElMessage.error(e.message || '删除失败')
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
</style>
