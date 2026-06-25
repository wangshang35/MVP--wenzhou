<template>
  <div class="page-container">
      <div class="page-header">
        <h2>数据字典管理</h2>
        <el-button type="primary" @click="handleAddType">
          <el-icon><Plus /></el-icon> 新增字典类型
        </el-button>
      </div>

      <div class="content-layout">
        <div class="type-panel">
          <div class="panel-header"><span>字典类型</span></div>
          <el-table :data="dictTypes" border highlight-current-row @row-click="handleTypeClick" v-loading="typeLoading" size="small">
            <el-table-column prop="dictTypeCode" label="编码" width="140" />
            <el-table-column prop="dictTypeName" label="名称" />
            <el-table-column prop="dataCount" label="数据量" width="70" align="center" />
            <el-table-column label="操作" width="100">
              <template #default="{ row }">
                <el-button size="small" type="danger" link @click.stop="handleDeleteType(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <div class="data-panel">
          <template v-if="currentType">
            <div class="data-header">
              <h3>{{ currentType.dictTypeName }} ({{ currentType.dictTypeCode }})</h3>
              <div>
                <el-button type="primary" size="small" @click="handleAddData">新增字典项</el-button>
                <el-button size="small" @click="handleExport">导出</el-button>
              </div>
            </div>
            <el-table :data="dictDataList" border stripe v-loading="dataLoading" size="small">
              <el-table-column prop="dictCode" label="字典编码" width="150" />
              <el-table-column prop="dictValue" label="字典值" width="200" />
              <el-table-column prop="sortOrder" label="排序" width="80" align="center" />
              <el-table-column prop="isDefault" label="默认" width="60" align="center">
                <template #default="{ row }">
                  <el-tag v-if="row.isDefault" type="success" size="small">是</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="80" align="center">
                <template #default="{ row }">
                  <el-tag :type="row.status === 'active' ? 'success' : 'danger'" size="small">
                    {{ row.status === 'active' ? '启用' : '停用' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="150">
                <template #default="{ row }">
                  <el-button size="small" link @click="handleEditData(row)">编辑</el-button>
                  <el-button size="small" type="danger" link @click="handleDeleteData(row)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </template>
          <el-empty v-else description="请选择字典类型" />
        </div>
      </div>

      <el-dialog v-model="typeDialogVisible" title="新增字典类型" width="500px" destroy-on-close>
        <el-form ref="typeFormRef" :model="typeForm" :rules="typeRules" label-width="100px">
          <el-form-item label="类型编码" prop="dictTypeCode">
            <el-input v-model="typeForm.dictTypeCode" placeholder="请输入类型编码" />
          </el-form-item>
          <el-form-item label="类型名称" prop="dictTypeName">
            <el-input v-model="typeForm.dictTypeName" placeholder="请输入类型名称" />
          </el-form-item>
          <el-form-item label="树形结构">
            <el-switch v-model="typeForm.isTree" />
          </el-form-item>
          <el-form-item label="描述">
            <el-input v-model="typeForm.description" type="textarea" :rows="2" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="typeDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitType" :loading="submitting">确定</el-button>
        </template>
      </el-dialog>

      <el-dialog v-model="dataDialogVisible" :title="dataDialogTitle" width="500px" destroy-on-close>
        <el-form ref="dataFormRef" :model="dataForm" :rules="dataRules" label-width="100px">
          <el-form-item label="字典编码" prop="dictCode">
            <el-input v-model="dataForm.dictCode" placeholder="请输入字典编码" :disabled="isEditData" />
          </el-form-item>
          <el-form-item label="字典值" prop="dictValue">
            <el-input v-model="dataForm.dictValue" placeholder="请输入字典值" />
          </el-form-item>
          <el-form-item label="上级编码">
            <el-input v-model="dataForm.parentDictCode" placeholder="请输入上级编码（可选）" />
          </el-form-item>
          <el-form-item label="排序号">
            <el-input-number v-model="dataForm.sortOrder" :min="0" :max="9999" style="width: 100%" />
          </el-form-item>
          <el-form-item label="是否默认">
            <el-switch v-model="dataForm.isDefault" />
          </el-form-item>
          <el-form-item label="状态">
            <el-radio-group v-model="dataForm.status">
              <el-radio value="active">启用</el-radio>
              <el-radio value="inactive">停用</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="dataDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitData" :loading="submitting">确定</el-button>
        </template>
      </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '../../utils/api.js'

const typeLoading = ref(false)
const dataLoading = ref(false)
const submitting = ref(false)
const dictTypes = ref([])
const dictDataList = ref([])
const currentType = ref(null)
const typeDialogVisible = ref(false)
const dataDialogVisible = ref(false)
const isEditData = ref(false)
const typeFormRef = ref(null)
const dataFormRef = ref(null)

const typeForm = reactive({ dictTypeCode: '', dictTypeName: '', isTree: false, description: '' })
const dataForm = reactive({ dictCode: '', dictValue: '', parentDictCode: null, sortOrder: 0, isDefault: false, status: 'active' })

const typeRules = {
  dictTypeCode: [{ required: true, message: '请输入类型编码', trigger: 'blur' }],
  dictTypeName: [{ required: true, message: '请输入类型名称', trigger: 'blur' }]
}
const dataRules = {
  dictCode: [{ required: true, message: '请输入字典编码', trigger: 'blur' }],
  dictValue: [{ required: true, message: '请输入字典值', trigger: 'blur' }]
}

const dataDialogTitle = computed(() => isEditData.value ? '编辑字典项' : '新增字典项')

const fetchTypes = async () => {
  typeLoading.value = true
  try {
    const res = await api.get('/system/dictionaries/types', { params: { pageSize: 100 } })
    dictTypes.value = res.items || res
  } catch (e) {
    ElMessage.error('获取字典类型失败')
  } finally {
    typeLoading.value = false
  }
}

const fetchData = async () => {
  if (!currentType.value) return
  dataLoading.value = true
  try {
    const res = await api.get(`/system/dictionaries/${currentType.value.dictTypeCode}`)
    dictDataList.value = Array.isArray(res) ? res : []
  } catch (e) {
    ElMessage.error('获取字典数据失败')
  } finally {
    dataLoading.value = false
  }
}

const handleTypeClick = (row) => { currentType.value = row; fetchData() }

const handleAddType = () => {
  Object.assign(typeForm, { dictTypeCode: '', dictTypeName: '', isTree: false, description: '' })
  typeDialogVisible.value = true
}

const submitType = async () => {
  await typeFormRef.value.validate()
  submitting.value = true
  try {
    await api.post('/system/dictionaries/types', typeForm)
    ElMessage.success('创建成功')
    typeDialogVisible.value = false
    fetchTypes()
  } catch (e) {
    ElMessage.error(e.message || '创建失败')
  } finally {
    submitting.value = false
  }
}

const handleDeleteType = async (row) => {
  await ElMessageBox.confirm(`确定删除字典类型"${row.dictTypeName}"吗？`, '提示', { type: 'warning' })
  try {
    await api.delete(`/system/dictionaries/types/${row.dictTypeCode}`)
    ElMessage.success('删除成功')
    if (currentType.value?.dictTypeCode === row.dictTypeCode) {
      currentType.value = null
      dictDataList.value = []
    }
    fetchTypes()
  } catch (e) {
    ElMessage.error(e.message || '删除失败')
  }
}

const handleAddData = () => {
  isEditData.value = false
  Object.assign(dataForm, { dictCode: '', dictValue: '', parentDictCode: null, sortOrder: 0, isDefault: false, status: 'active' })
  dataDialogVisible.value = true
}

const handleEditData = (row) => {
  isEditData.value = true
  Object.assign(dataForm, { dictCode: row.dictCode, dictValue: row.dictValue, parentDictCode: row.parentDictCode, sortOrder: row.sortOrder, isDefault: row.isDefault, status: row.status })
  dataDialogVisible.value = true
}

const submitData = async () => {
  await dataFormRef.value.validate()
  submitting.value = true
  try {
    if (isEditData.value) {
      await api.put(`/system/dictionaries/${currentType.value.dictTypeCode}/${dataForm.dictCode}`, dataForm)
    } else {
      await api.post(`/system/dictionaries/${currentType.value.dictTypeCode}`, dataForm)
    }
    ElMessage.success(isEditData.value ? '更新成功' : '创建成功')
    dataDialogVisible.value = false
    fetchData()
  } catch (e) {
    ElMessage.error(e.message || '操作失败')
  } finally {
    submitting.value = false
  }
}

const handleDeleteData = async (row) => {
  await ElMessageBox.confirm(`确定删除字典项"${row.dictValue}"吗？`, '提示', { type: 'warning' })
  try {
    await api.delete(`/system/dictionaries/${currentType.value.dictTypeCode}/${row.dictCode}`)
    ElMessage.success('删除成功')
    fetchData()
  } catch (e) {
    ElMessage.error(e.message || '删除失败')
  }
}

const handleExport = async () => {
  try {
    const res = await api.get(`/system/dictionaries/${currentType.value.dictTypeCode}/export`)
    const blob = new Blob([JSON.stringify(res, null, 2)], { type: 'application/json' })
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `${currentType.value.dictTypeCode}.json`
    a.click()
    URL.revokeObjectURL(url)
  } catch (e) {
    ElMessage.error('导出失败')
  }
}

onMounted(fetchTypes)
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
.content-layout { display: flex; gap: 20px; }
.type-panel { width: 400px; background: #fff; border-radius: 10px; padding: 16px; flex-shrink: 0; box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04); }
.panel-header { font-weight: bold; margin-bottom: 12px; }
.data-panel { flex: 1; background: #fff; border-radius: 10px; padding: 16px; box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04); }
.data-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.data-header h3 { margin: 0; font-size: 16px; }
</style>
