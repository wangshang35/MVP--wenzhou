<template>
  <div class="mobile-menu-manage">
    <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
      <div class="stats-bar">
        <span>共 <strong>{{ menuCount }}</strong> 个菜单</span>
      </div>
      <div class="menu-tree" v-if="menuTree.length > 0">
        <van-collapse v-model="activeNames">
          <van-collapse-item
            v-for="menu in menuTree"
            :key="menu.menuId"
            :title="menu.menuName"
            :name="menu.menuId"
          >
            <template #title>
              <div class="menu-title-row">
                <van-icon :name="menu.icon || 'apps-o'" size="16" color="var(--primary-color)" />
                <span class="menu-title">{{ menu.menuName }}</span>
                <van-tag :type="getStatusType(menu.status)" size="small" round>
                  {{ getStatusLabel(menu.status) }}
                </van-tag>
                <van-tag type="primary" size="small" plain round class="type-tag">
                  {{ getTypeLabel(menu.menuType) }}
                </van-tag>
              </div>
            </template>
            <div class="menu-info">
              <div class="info-row">
                <span class="info-label">编码</span>
                <span class="info-value">{{ menu.menuCode }}</span>
              </div>
              <div class="info-row" v-if="menu.path">
                <span class="info-label">路径</span>
                <span class="info-value">{{ menu.path }}</span>
              </div>
              <div class="info-row" v-if="menu.sortOrder !== undefined">
                <span class="info-label">排序</span>
                <span class="info-value">{{ menu.sortOrder }}</span>
              </div>
              <div class="menu-actions">
                <van-button size="small" type="primary" plain @click="handleEdit(menu)">编辑</van-button>
                <van-button size="small" type="danger" plain @click="handleDelete(menu)">删除</van-button>
              </div>
            </div>
            <div v-if="menu.children && menu.children.length > 0" class="menu-children">
              <div
                v-for="child in menu.children"
                :key="child.menuId"
                class="menu-child-item"
              >
                <div class="child-title-row">
                  <van-icon :name="child.icon || 'label-o'" size="14" color="var(--text-secondary)" />
                  <span class="child-title">{{ child.menuName }}</span>
                  <van-tag :type="getStatusType(child.status)" size="small" round>
                    {{ getStatusLabel(child.status) }}
                  </van-tag>
                </div>
                <div class="child-info">
                  <span class="child-meta">{{ child.menuCode }}</span>
                  <span class="child-meta" v-if="child.path">{{ child.path }}</span>
                </div>
                <div class="child-actions">
                  <van-button size="mini" type="primary" plain @click="handleEdit(child)">编辑</van-button>
                  <van-button size="mini" type="danger" plain @click="handleDelete(child)">删除</van-button>
                </div>
              </div>
            </div>
          </van-collapse-item>
        </van-collapse>
      </div>
      <van-empty v-else description="暂无菜单数据" />
    </van-pull-refresh>

    <div class="fab-btn" @click="handleAdd">
      <van-icon name="plus" size="24" color="#fff" />
    </div>

    <van-popup
      v-model:show="showForm"
      position="bottom"
      round
      :style="{ maxHeight: '85vh' }"
    >
      <div class="form-content">
        <div class="form-header">
          <h3>{{ isEditing ? '编辑菜单' : '新增菜单' }}</h3>
          <van-icon name="cross" size="20" @click="showForm = false" color="var(--text-secondary)" />
        </div>
        <van-form @submit="handleSubmit" class="manage-form">
          <van-cell-group inset>
            <van-field
              v-model="form.menuName"
              label="菜单名称"
              placeholder="请输入菜单名称"
              :rules="[{ required: true, message: '请输入菜单名称' }]"
              clearable
            />
            <van-field
              v-model="form.menuCode"
              label="菜单编码"
              placeholder="请输入菜单编码"
              :rules="[{ required: true, message: '请输入菜单编码' }]"
              clearable
            />
            <van-field
              v-model="form.menuTypeLabel"
              is-link
              readonly
              label="菜单类型"
              placeholder="请选择"
              @click="showTypePicker = true"
            />
            <van-field
              v-model="form.path"
              label="路径"
              placeholder="请输入路径"
              clearable
            />
            <van-field
              v-model="form.icon"
              label="图标"
              placeholder="请输入图标名称"
              clearable
            />
            <van-field
              v-model="form.parentIdLabel"
              is-link
              readonly
              label="上级菜单"
              placeholder="请选择"
              @click="showParentPicker = true"
            />
            <van-field
              v-model="form.sortOrder"
              label="排序"
              type="digit"
              placeholder="请输入排序号"
            />
            <van-field
              v-model="form.statusLabel"
              is-link
              readonly
              label="状态"
              placeholder="请选择"
              @click="showStatusPicker = true"
            />
          </van-cell-group>
          <div class="form-actions">
            <van-button block type="primary" native-type="submit" round :loading="submitting">
              保存
            </van-button>
          </div>
        </van-form>
      </div>
    </van-popup>

    <van-popup v-model:show="showTypePicker" position="bottom" round>
      <van-picker
        :columns="typeOptions"
        @confirm="onTypeConfirm"
        @cancel="showTypePicker = false"
        title="选择菜单类型"
      />
    </van-popup>

    <van-popup v-model:show="showStatusPicker" position="bottom" round>
      <van-picker
        :columns="statusOptions"
        @confirm="onStatusConfirm"
        @cancel="showStatusPicker = false"
        title="选择状态"
      />
    </van-popup>

    <van-popup v-model:show="showParentPicker" position="bottom" round>
      <van-picker
        :columns="parentOptions"
        @confirm="onParentConfirm"
        @cancel="showParentPicker = false"
        title="选择上级菜单"
      />
    </van-popup>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { showToast, showConfirmDialog } from 'vant'
import api from '../../../utils/api.js'

var refreshing = ref(false)
var submitting = ref(false)
var menuTree = ref([])
var activeNames = ref([])
var showForm = ref(false)
var isEditing = ref(false)
var showTypePicker = ref(false)
var showStatusPicker = ref(false)
var showParentPicker = ref(false)
var currentMenuId = ref('')

var form = reactive({
  menuId: '',
  menuName: '',
  menuCode: '',
  menuType: 'menu',
  menuTypeLabel: '菜单',
  path: '',
  icon: '',
  parentId: '',
  parentIdLabel: '无',
  sortOrder: '0',
  status: 'active',
  statusLabel: '正常'
})

var typeOptions = [
  { text: '目录', value: 'directory' },
  { text: '菜单', value: 'menu' },
  { text: '按钮', value: 'button' }
]

var statusOptions = [
  { text: '正常', value: 'active' },
  { text: '停用', value: 'inactive' }
]

var parentOptions = computed(function() {
  var opts = [{ text: '无（顶级）', value: '' }]
  function flatten(menus, prefix) {
    menus.forEach(function(m) {
      opts.push({ text: prefix + m.menuName, value: m.menuId })
      if (m.children && m.children.length > 0) {
        flatten(m.children, prefix + '  ')
      }
    })
  }
  flatten(menuTree.value, '')
  return opts
})

var menuCount = computed(function() {
  var count = 0
  function countMenus(menus) {
    menus.forEach(function(m) {
      count++
      if (m.children && m.children.length > 0) {
        countMenus(m.children)
      }
    })
  }
  countMenus(menuTree.value)
  return count
})

onMounted(function() {
  fetchMenuTree()
})

async function fetchMenuTree() {
  try {
    var res = await api.get('/system/menus/tree')
    menuTree.value = res || []
  } catch (e) {
    showToast('获取菜单数据失败')
  }
}

function onRefresh() {
  fetchMenuTree().then(function() {
    refreshing.value = false
    showToast('刷新成功')
  }).catch(function() {
    refreshing.value = false
  })
}

function getStatusType(status) {
  var types = { active: 'success', inactive: 'default' }
  return types[status] || 'default'
}

function getStatusLabel(status) {
  var labels = { active: '正常', inactive: '停用' }
  return labels[status] || status
}

function getTypeLabel(type) {
  var labels = { directory: '目录', menu: '菜单', button: '按钮' }
  return labels[type] || type
}

function handleAdd() {
  isEditing.value = false
  Object.assign(form, {
    menuId: '', menuName: '', menuCode: '', menuType: 'menu', menuTypeLabel: '菜单',
    path: '', icon: '', parentId: '', parentIdLabel: '无', sortOrder: '0',
    status: 'active', statusLabel: '正常'
  })
  showForm.value = true
}

function handleEdit(menu) {
  isEditing.value = true
  currentMenuId.value = menu.menuId
  Object.assign(form, {
    menuId: menu.menuId,
    menuName: menu.menuName,
    menuCode: menu.menuCode,
    menuType: menu.menuType || 'menu',
    menuTypeLabel: getTypeLabel(menu.menuType),
    path: menu.path || '',
    icon: menu.icon || '',
    parentId: menu.parentId || '',
    parentIdLabel: menu.parentId ? '已选择' : '无',
    sortOrder: String(menu.sortOrder || 0),
    status: menu.status || 'active',
    statusLabel: getStatusLabel(menu.status)
  })
  showForm.value = true
}

async function handleSubmit() {
  submitting.value = true
  try {
    var payload = {
      menuName: form.menuName,
      menuCode: form.menuCode,
      menuType: form.menuType,
      path: form.path,
      icon: form.icon,
      parentId: form.parentId || null,
      sortOrder: Number(form.sortOrder) || 0,
      status: form.status
    }
    if (isEditing.value) {
      await api.put('/system/menus/' + currentMenuId.value, payload)
    } else {
      await api.post('/system/menus', payload)
    }
    showToast(isEditing.value ? '更新成功' : '创建成功')
    showForm.value = false
    fetchMenuTree()
  } catch (e) {
    showToast(e.message || '操作失败')
  } finally {
    submitting.value = false
  }
}

function onTypeConfirm(value) {
  form.menuType = value.selectedOptions[0].value
  form.menuTypeLabel = value.selectedOptions[0].text
  showTypePicker.value = false
}

function onStatusConfirm(value) {
  form.status = value.selectedOptions[0].value
  form.statusLabel = value.selectedOptions[0].text
  showStatusPicker.value = false
}

function onParentConfirm(value) {
  form.parentId = value.selectedOptions[0].value
  form.parentIdLabel = value.selectedOptions[0].text
  showParentPicker.value = false
}

async function handleDelete(menu) {
  try {
    await showConfirmDialog({ title: '确认删除', message: '确定删除菜单"' + menu.menuName + '"吗？' })
    await api.delete('/system/menus/' + menu.menuId)
    showToast('删除成功')
    fetchMenuTree()
  } catch (e) {
    if (e !== 'cancel') showToast(e.message || '删除失败')
  }
}
</script>

<style scoped>
.mobile-menu-manage {
  min-height: 100%;
  background: var(--bg-color);
}

.stats-bar {
  padding: 12px 16px 8px;
  font-size: var(--font-sm);
  color: var(--text-hint);
}

.menu-tree {
  padding: 0 16px 90px;
}

.menu-tree :deep(.van-collapse-item) {
  margin-bottom: 8px;
  border-radius: var(--radius-md);
  overflow: hidden;
  box-shadow: var(--shadow-sm);
}

.menu-tree :deep(.van-collapse-item__title) {
  background: var(--card-bg);
}

.menu-tree :deep(.van-collapse-item__content) {
  background: var(--card-bg);
}

.menu-title-row {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
  min-width: 0;
}

.menu-title {
  font-size: var(--font-md);
  font-weight: 600;
  color: var(--text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.type-tag {
  margin-left: auto;
}

.menu-info {
  display: flex;
  flex-direction: column;
  gap: 6px;
  padding-bottom: 10px;
  border-bottom: 1px solid var(--divider-color);
}

.info-row {
  display: flex;
  align-items: center;
  gap: 8px;
}

.info-label {
  font-size: var(--font-xs);
  color: var(--text-hint);
  width: 40px;
  flex-shrink: 0;
}

.info-value {
  font-size: var(--font-sm);
  color: var(--text-secondary);
  word-break: break-all;
}

.menu-actions {
  display: flex;
  gap: 8px;
  margin-top: 6px;
}

.menu-children {
  margin-top: 10px;
}

.menu-child-item {
  padding: 10px;
  background: var(--bg-color);
  border-radius: var(--radius-sm);
  margin-bottom: 8px;
}

.child-title-row {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 6px;
}

.child-title {
  font-size: var(--font-sm);
  font-weight: 600;
  color: var(--text-primary);
}

.child-info {
  display: flex;
  gap: 12px;
  margin-bottom: 6px;
}

.child-meta {
  font-size: var(--font-xs);
  color: var(--text-hint);
}

.child-actions {
  display: flex;
  gap: 8px;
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

.manage-form {
  padding: 16px 0;
}

.manage-form :deep(.van-cell-group--inset) {
  margin: 0;
}

.manage-form :deep(.van-field__label) {
  color: var(--text-secondary);
  width: 80px;
}

.form-actions {
  padding: 16px;
}
</style>
