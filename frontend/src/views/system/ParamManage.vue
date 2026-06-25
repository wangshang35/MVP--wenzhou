<template>
  <div class="page-container">
      <div class="page-header">
        <h2>系统参数配置</h2>
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon> 新增参数
        </el-button>
      </div>

      <div class="search-bar">
        <el-form :inline="true" :model="searchForm">
          <el-form-item label="参数编码">
            <el-input v-model="searchForm.paramCode" placeholder="请输入参数编码" clearable @keyup.enter="handleSearch" />
          </el-form-item>
          <el-form-item label="参数名称">
            <el-input v-model="searchForm.paramName" placeholder="请输入参数名称" clearable @keyup.enter="handleSearch" />
          </el-form-item>
          <el-form-item label="参数分类">
            <el-input v-model="searchForm.paramCategory" placeholder="请输入分类" clearable />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column prop="paramCode" label="参数编码" width="200" />
        <el-table-column prop="paramName" label="参数名称" width="200" />
        <el-table-column prop="paramValue" label="参数值" width="200">
          <template #default="{ row }">{{ row.isSecret ? '******' : row.paramValue }}</template>
        </el-table-column>
        <el-table-column prop="paramType" label="类型" width="100" align="center" />
        <el-table-column prop="paramCategory" label="分类" width="120" />
        <el-table-column prop="isSystem" label="系统参数" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.isSystem ? 'danger' : 'info'" size="small">{{ row.isSystem ? '是' : '否' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="version" label="版本" width="80" align="center" />
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 'active' ? 'success' : 'warning'" size="small">
              {{ row.status === 'active' ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" type="info" @click="handleHistory(row)">历史</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)" :disabled="row.isSystem">删除</el-button>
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
          <el-form-item label="参数编码" prop="paramCode">
            <el-input v-model="form.paramCode" placeholder="请输入参数编码" :disabled="isEdit" />
          </el-form-item>
          <el-form-item label="参数名称" prop="paramName">
            <el-input v-model="form.paramName" placeholder="请输入参数名称" />
          </el-form-item>
          <el-form-item label="参数值" prop="paramValue">
            <el-input v-model="form.paramValue" placeholder="请输入参数值" :type="form.paramType === 'json' ? 'textarea' : 'text'" :rows="3" />
          </el-form-item>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="参数类型" prop="paramType">
                <el-select v-model="form.paramType" placeholder="请选择" style="width: 100%">
                  <el-option label="字符串" value="string" />
                  <el-option label="数字" value="number" />
                  <el-option label="布尔" value="boolean" />
                  <el-option label="日期" value="date" />
                  <el-option label="JSON" value="json" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="参数分类" prop="paramCategory">
                <el-input v-model="form.paramCategory" placeholder="请输入分类" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="是否密钥">
                <el-switch v-model="form.isSecret" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="系统参数">
                <el-switch v-model="form.isSystem" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item label="描述">
            <el-input v-model="form.description" type="textarea" :rows="2" />
          </el-form-item>
          <el-form-item label="变更原因" v-if="isEdit">
            <el-input v-model="form.changeReason" placeholder="请输入变更原因" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
        </template>
      </el-dialog>

      <el-dialog v-model="historyDialogVisible" title="参数变更历史" width="700px" destroy-on-close>
        <el-timeline>
          <el-timeline-item v-for="log in historyData" :key="log.version" :timestamp="formatDate(log.changedAt)" placement="top">
            <el-card>
              <p>版本：v{{ log.version }}</p>
              <p>变更人：{{ log.changedBy }}</p>
              <p>旧值：{{ log.oldValue ?? '无' }}</p>
              <p>新值：{{ log.newValue }}</p>
              <p v-if="log.changeReason">原因：{{ log.changeReason }}</p>
            </el-card>
          </el-timeline-item>
        </el-timeline>
        <el-empty v-if="!historyData.length" description="暂无变更记录" />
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
const historyDialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const currentParamCode = ref('')
const historyData = ref([])

const searchForm = reactive({ paramCode: '', paramName: '', paramCategory: '' })
const pagination = reactive({ page: 1, pageSize: 20, total: 0 })

const form = reactive({
  paramCode: '', paramName: '', paramValue: '', paramType: 'string',
  paramCategory: 'default', isSecret: false, isSystem: false, description: '', changeReason: ''
})

const rules = {
  paramCode: [{ required: true, message: '请输入参数编码', trigger: 'blur' }],
  paramName: [{ required: true, message: '请输入参数名称', trigger: 'blur' }],
  paramValue: [{ required: true, message: '请输入参数值', trigger: 'blur' }],
  paramType: [{ required: true, message: '请选择参数类型', trigger: 'change' }]
}

const dialogTitle = computed(() => isEdit.value ? '编辑参数' : '新增参数')
const formatDate = (date) => date ? new Date(date).toLocaleString('zh-CN') : ''

const fetchData = async () => {
  loading.value = true
  try {
    const params = { page: pagination.page, pageSize: pagination.pageSize, ...searchForm }
    const res = await api.get('/system/parameters', { params })
    tableData.value = res.items
    pagination.total = res.total
  } catch (e) {
    ElMessage.error('获取数据失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => { pagination.page = 1; fetchData() }
const resetSearch = () => { Object.assign(searchForm, { paramCode: '', paramName: '', paramCategory: '' }); handleSearch() }

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, { paramCode: '', paramName: '', paramValue: '', paramType: 'string', paramCategory: 'default', isSecret: false, isSystem: false, description: '', changeReason: '' })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  currentParamCode.value = row.paramCode
  Object.assign(form, { paramCode: row.paramCode, paramName: row.paramName, paramValue: row.isSecret ? '' : row.paramValue, paramType: row.paramType, paramCategory: row.paramCategory, isSecret: row.isSecret, isSystem: row.isSystem, description: row.description, changeReason: '' })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  await formRef.value.validate()
  submitting.value = true
  try {
    if (isEdit.value) {
      await api.put(`/system/parameters/${currentParamCode.value}`, { paramValue: form.paramValue, changeReason: form.changeReason })
    } else {
      await api.post('/system/parameters', form)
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
  await ElMessageBox.confirm(`确定删除参数"${row.paramName}"吗？`, '提示', { type: 'warning' })
  try {
    await api.delete(`/system/parameters/${row.paramCode}`)
    ElMessage.success('删除成功')
    fetchData()
  } catch (e) {
    ElMessage.error(e.message || '删除失败')
  }
}

const handleHistory = async (row) => {
  try {
    const res = await api.get(`/system/parameters/${row.paramCode}/history`)
    historyData.value = res || []
    historyDialogVisible.value = true
  } catch (e) {
    ElMessage.error('获取历史记录失败')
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
</style>
