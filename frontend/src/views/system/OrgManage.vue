<template>
  <div class="page-container">
    <div class="page-header">
      <div class="header-left">
        <h2>组织机构管理</h2>
        <span class="header-desc">管理银行组织架构，支持多级组织层级配置</span>
      </div>
      <el-button type="primary" @click="handleAdd(null)">
        <el-icon><Plus /></el-icon> 新增组织
      </el-button>
    </div>

    <div class="content-layout">
      <div class="tree-panel">
        <div class="panel-header">
          <div class="panel-title">
            <el-icon class="title-icon"><OfficeBuilding /></el-icon>
            <span class="title-text">组织架构</span>
            <el-tag size="small" type="info" class="count-tag">{{ totalCount }} 个</el-tag>
          </div>
          <el-input
            v-model="filterText"
            placeholder="搜索组织"
            clearable
            size="small"
            class="search-input"
            :prefix-icon="Search"
          />
        </div>
        <div class="tree-body" v-loading="loading">
          <el-tree
            ref="treeRef"
            :data="orgTree"
            :props="{ label: 'orgName', children: 'children' }"
            node-key="orgId"
            :filter-node-method="filterNode"
            :default-expanded-keys="defaultExpandedKeys"
            highlight-current
            :expand-on-click-node="false"
            @node-click="handleNodeClick"
          >
            <template #default="{ node, data }">
              <div class="tree-node" :class="{ 'is-inactive': data.status === 'inactive' }">
                <el-icon class="node-icon" :style="{ color: getNodeColor(data.orgType) }">
                  <component :is="getNodeIcon(data.orgType)" />
                </el-icon>
                <span class="node-label">{{ data.orgName }}</span>
                <el-tag
                  v-if="data.orgType"
                  size="small"
                  :type="getOrgTypeTagType(data.orgType)"
                  class="node-tag"
                >{{ getOrgTypeLabel(data.orgType) }}</el-tag>
              </div>
            </template>
          </el-tree>
          <el-empty v-if="orgTree.length === 0 && !loading" description="暂无组织数据" :image-size="80" />
        </div>
      </div>

      <div class="detail-panel">
        <template v-if="currentOrg">
          <div class="detail-header">
            <div class="detail-title-row">
              <el-icon class="detail-icon" :style="{ color: getNodeColor(currentOrg.orgType) }">
                <component :is="getNodeIcon(currentOrg.orgType)" />
              </el-icon>
              <h3>{{ currentOrg.orgName }}</h3>
              <el-tag
                :type="currentOrg.status === 'active' ? 'success' : 'danger'"
                size="small"
                class="status-tag"
              >{{ currentOrg.status === 'active' ? '正常' : '停用' }}</el-tag>
            </div>
            <div class="detail-actions">
              <el-button size="small" @click="handleAdd(currentOrg)">
                <el-icon><Plus /></el-icon> 新增子组织
              </el-button>
              <el-button size="small" @click="handleEdit(currentOrg)">
                <el-icon><Edit /></el-icon> 编辑
              </el-button>
              <el-button size="small" type="danger" @click="handleDelete(currentOrg)">
                <el-icon><Delete /></el-icon> 删除
              </el-button>
            </div>
          </div>

          <div class="detail-body">
            <div class="info-section">
              <div class="section-title">基本信息</div>
              <div class="info-grid">
                <div class="info-item">
                  <span class="info-label">组织编码</span>
                  <span class="info-value"><el-tag size="small" type="info">{{ currentOrg.orgCode }}</el-tag></span>
                </div>
                <div class="info-item">
                  <span class="info-label">组织名称</span>
                  <span class="info-value highlight">{{ currentOrg.orgName }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">组织类型</span>
                  <span class="info-value">
                    <el-tag size="small" :type="getOrgTypeTagType(currentOrg.orgType)">{{ getOrgTypeLabel(currentOrg.orgType) }}</el-tag>
                  </span>
                </div>
                <div class="info-item">
                  <span class="info-label">组织层级</span>
                  <span class="info-value">
                    <span class="level-badge">L{{ currentOrg.orgLevel }}</span>
                  </span>
                </div>
                <div class="info-item">
                  <span class="info-label">负责人</span>
                  <span class="info-value">{{ currentOrg.leaderUserId || '-' }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">联系电话</span>
                  <span class="info-value">{{ currentOrg.contactPhone || '-' }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">联系邮箱</span>
                  <span class="info-value">{{ currentOrg.contactEmail || '-' }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">排序号</span>
                  <span class="info-value">{{ currentOrg.sortOrder ?? '-' }}</span>
                </div>
                <div class="info-item full-width">
                  <span class="info-label">地址</span>
                  <span class="info-value">{{ formatAddress(currentOrg) }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">成立日期</span>
                  <span class="info-value">{{ currentOrg.establishDate || '-' }}</span>
                </div>
              </div>
            </div>
          </div>
        </template>
        <div v-else class="empty-detail">
          <el-icon class="empty-icon"><OfficeBuilding /></el-icon>
          <p class="empty-text">请从左侧选择组织查看详情</p>
          <p class="empty-hint">点击组织节点即可查看详细信息</p>
        </div>
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="650px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="组织编码" prop="orgCode">
              <el-input v-model="form.orgCode" placeholder="请输入组织编码" :disabled="isEdit" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="组织名称" prop="orgName">
              <el-input v-model="form.orgName" placeholder="请输入组织名称" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="组织类型" prop="orgType">
              <el-select v-model="form.orgType" placeholder="请选择" style="width: 100%">
                <el-option label="总行" value="head_office" />
                <el-option label="分行" value="branch" />
                <el-option label="支行" value="sub_branch" />
                <el-option label="部门" value="department" />
                <el-option label="网点" value="outlet" />
                <el-option label="团队" value="team" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="组织层级">
              <el-input-number v-model="form.orgLevel" :min="1" :max="10" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="负责人">
              <el-input v-model="form.leaderUserId" placeholder="请输入负责人ID" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话">
              <el-input v-model="form.contactPhone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="联系邮箱">
          <el-input v-model="form.contactEmail" placeholder="请输入联系邮箱" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="省份">
              <el-input v-model="form.province" placeholder="省份" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="城市">
              <el-input v-model="form.city" placeholder="城市" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="区县">
              <el-input v-model="form.district" placeholder="区县" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="详细地址">
          <el-input v-model="form.detailAddress" placeholder="请输入详细地址" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="成立日期">
              <el-date-picker v-model="form.establishDate" type="date" value-format="YYYY-MM-DD" placeholder="请选择成立日期" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="排序号">
              <el-input-number v-model="form.sortOrder" :min="0" :max="9999" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio value="active">正常</el-radio>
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
import { ref, reactive, onMounted, computed, watch, nextTick } from 'vue'
import { Plus, Edit, Delete, Search, OfficeBuilding, HomeFilled, Location, UserFilled, Coordinate, Flag } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '../../utils/api.js'

const loading = ref(false)
const submitting = ref(false)
const orgTree = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const treeRef = ref(null)
const filterText = ref('')
const currentOrg = ref(null)
const currentOrgId = ref('')

const form = reactive({
  orgCode: '', orgName: '', orgType: 'department', orgLevel: 1,
  parentId: null, sortOrder: 0, leaderUserId: '', contactPhone: '', contactEmail: '',
  province: '', city: '', district: '', detailAddress: '', establishDate: '', status: 'active'
})

const rules = {
  orgCode: [{ required: true, message: '请输入组织编码', trigger: 'blur' }],
  orgName: [{ required: true, message: '请输入组织名称', trigger: 'blur' }],
  orgType: [{ required: true, message: '请选择组织类型', trigger: 'change' }]
}

const dialogTitle = computed(() => isEdit.value ? '编辑组织' : '新增组织')

const totalCount = computed(() => {
  var count = 0
  function countNodes(nodes) {
    nodes.forEach(n => { count++; if (n.children) countNodes(n.children) })
  }
  countNodes(orgTree.value)
  return count
})

const defaultExpandedKeys = computed(() => {
  var keys = []
  orgTree.value.forEach(root => {
    keys.push(root.orgId)
    if (root.children) {
      root.children.forEach(child => { keys.push(child.orgId) })
    }
  })
  return keys
})

watch(filterText, (val) => { treeRef.value?.filter(val) })
const filterNode = (value, data) => !value || data.orgName.includes(value)
const formatAddress = (org) => {
  if (!org) return '-'
  const parts = [org.province, org.city, org.district, org.detailAddress].filter(Boolean)
  return parts.length > 0 ? parts.join('') : '-'
}

const getOrgTypeLabel = (type) => {
  var labels = { head_office: '总行', branch: '分行', sub_branch: '支行', department: '部门', outlet: '网点', team: '团队' }
  return labels[type] || type
}

const getOrgTypeTagType = (type) => {
  var types = { head_office: 'danger', branch: 'warning', sub_branch: 'success', department: '', outlet: 'info', team: 'info' }
  return types[type] || 'info'
}

const getNodeIcon = (type) => {
  var icons = { head_office: HomeFilled, branch: OfficeBuilding, sub_branch: Location, department: Flag, outlet: Coordinate, team: UserFilled }
  return icons[type] || OfficeBuilding
}

const getNodeColor = (type) => {
  var colors = { head_office: '#e6a23c', branch: '#409eff', sub_branch: '#67c23a', department: '#909399', outlet: '#f56c6c', team: '#b37feb' }
  return colors[type] || '#909399'
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await api.get('/system/orgs/tree')
    orgTree.value = res || []
    if (orgTree.value.length > 0 && !currentOrg.value) {
      await nextTick()
      var firstNode = orgTree.value[0]
      currentOrg.value = firstNode
      treeRef.value?.setCurrentKey(firstNode.orgId)
    }
  } catch (e) {
    ElMessage.error('获取数据失败')
  } finally {
    loading.value = false
  }
}

const handleNodeClick = (data) => { currentOrg.value = data }

const handleAdd = (parent) => {
  isEdit.value = false
  Object.assign(form, { orgCode: '', orgName: '', orgType: 'department', orgLevel: (parent?.orgLevel || 0) + 1, parentId: parent?.id || null, sortOrder: 0, leaderUserId: '', contactPhone: '', contactEmail: '', province: '', city: '', district: '', detailAddress: '', establishDate: '', status: 'active' })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  currentOrgId.value = row.orgId
  Object.assign(form, { orgCode: row.orgCode, orgName: row.orgName, orgType: row.orgType, orgLevel: row.orgLevel, parentId: row.parentId, sortOrder: row.sortOrder, leaderUserId: row.leaderUserId, contactPhone: row.contactPhone, contactEmail: row.contactEmail, province: row.province || '', city: row.city || '', district: row.district || '', detailAddress: row.detailAddress || '', establishDate: row.establishDate || '', status: row.status })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  await formRef.value.validate()
  submitting.value = true
  try {
    if (isEdit.value) {
      await api.put(`/system/orgs/${currentOrgId.value}`, form)
    } else {
      await api.post('/system/orgs', { ...form, orgId: `org_${Date.now()}` })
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
  await ElMessageBox.confirm(`确定删除组织"${row.orgName}"吗？`, '提示', { type: 'warning' })
  try {
    await api.delete(`/system/orgs/${row.orgId}`)
    ElMessage.success('删除成功')
    currentOrg.value = null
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

.tree-panel {
  width: 340px;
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
  margin-bottom: 12px;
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

.search-input {
  width: 100%;
}

.tree-body {
  flex: 1;
  overflow-y: auto;
  padding: 8px 0;
}

.tree-body :deep(.el-tree-node__content) {
  height: 36px;
  border-radius: 6px;
  margin: 1px 8px;
  padding-right: 8px;
  transition: background-color 0.2s;
}

.tree-body :deep(.el-tree-node__content:hover) {
  background-color: #f5f7fa;
}

.tree-body :deep(.el-tree-node.is-current > .el-tree-node__content) {
  background-color: #ecf5ff;
}

.tree-node {
  display: flex;
  align-items: center;
  gap: 6px;
  flex: 1;
  overflow: hidden;
}

.tree-node.is-inactive {
  opacity: 0.55;
}

.node-icon {
  font-size: 15px;
  flex-shrink: 0;
}

.node-label {
  font-size: 13px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  flex: 1;
}

.node-tag {
  flex-shrink: 0;
  transform: scale(0.85);
  transform-origin: right center;
}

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

.info-item:nth-last-child(-n+2) {
  border-bottom: none;
}

.info-item.full-width {
  grid-column: 1 / -1;
  border-right: none;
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

.level-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 32px;
  height: 22px;
  padding: 0 8px;
  background: linear-gradient(135deg, #409eff 0%, #66b1ff 100%);
  color: #fff;
  border-radius: 11px;
  font-size: 12px;
  font-weight: 600;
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
