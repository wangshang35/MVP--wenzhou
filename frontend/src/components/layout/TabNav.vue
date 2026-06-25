<template>
  <div class="tab-nav" v-if="tabs.length > 0">
    <div class="tab-scroll-wrapper">
      <div class="tab-list" ref="tabListRef">
        <div
          v-for="tab in tabs"
          :key="tab.id"
          class="tab-item"
          :class="{ active: tab.id === activeTabId }"
          @click="switchTab(tab)"
          @contextmenu.prevent="showContextMenu($event, tab)"
        >
          <span class="tab-title">{{ tab.title }}</span>
          <el-icon
            v-if="tab.closable"
            class="tab-close"
            :size="12"
            @click.stop="closeTab(tab.id)"
          >
            <Close />
          </el-icon>
        </div>
      </div>
    </div>
    <div class="tab-actions">
      <el-dropdown trigger="click" @command="handleCommand">
        <div class="tab-action-btn">
          <el-icon :size="14"><ArrowDown /></el-icon>
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="closeOther">关闭其他</el-dropdown-item>
            <el-dropdown-item command="closeAll">关闭所有</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>

    <teleport to="body">
      <div
        v-if="contextMenuVisible"
        class="tab-context-menu"
        :style="{ left: contextMenuX + 'px', top: contextMenuY + 'px' }"
        @click="contextMenuVisible = false"
      >
        <div class="context-menu-item" @click="refreshTab">刷新当前页</div>
        <div class="context-menu-item" v-if="contextMenuTab?.closable" @click="closeTab(contextMenuTab.id)">关闭</div>
        <div class="context-menu-item" @click="closeOtherTabs(contextMenuTab?.id)">关闭其他</div>
        <div class="context-menu-item" @click="closeAllTabs">关闭所有</div>
      </div>
    </teleport>
  </div>
</template>

<script setup>
import { ref, watch, nextTick } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { Close, ArrowDown } from '@element-plus/icons-vue'
import { useTabs } from '../../composables/useTabs.js'

const router = useRouter()
const route = useRoute()
const { tabs, activeTabId, closeTab, closeOtherTabs, closeAllTabs, setActiveTab } = useTabs()

const tabListRef = ref(null)
const contextMenuVisible = ref(false)
const contextMenuX = ref(0)
const contextMenuY = ref(0)
const contextMenuTab = ref(null)

const switchTab = (tab) => {
  setActiveTab(tab.id)
  router.push(tab.path)
}

const handleCommand = (command) => {
  if (command === 'closeOther') {
    closeOtherTabs(activeTabId.value)
    const activeTab = tabs.value.find(t => t.id === activeTabId.value)
    if (activeTab) router.push(activeTab.path)
  } else if (command === 'closeAll') {
    closeAllTabs()
    router.push('/')
  }
}

const showContextMenu = (e, tab) => {
  contextMenuTab.value = tab
  contextMenuX.value = e.clientX
  contextMenuY.value = e.clientY
  contextMenuVisible.value = true
}

const refreshTab = () => {
  router.replace({ path: '/redirect' + route.fullPath })
}

const handleClickOutside = () => {
  contextMenuVisible.value = false
}

watch(contextMenuVisible, (val) => {
  if (val) {
    document.addEventListener('click', handleClickOutside, { once: true })
  }
})

watch(() => route.path, (newPath) => {
  if (!tabs.value.find(t => t.id === newPath)) {
    const titleMap = {
      '/': '首页', '/map': '周边客户', '/visits': '拜访记录',
      '/team': '团队管理', '/trajectory': '团队轨迹', '/tasks': '任务管理',
      '/statistics': '数据统计', '/pool/rules': '退回规则配置',
      '/pool/monitor': '池流转监控', '/pool/intervention': '管理干预',
      '/system/roles': '角色管理', '/system/users': '用户管理',
      '/system/menus': '菜单权限', '/system/orgs': '组织机构',
      '/system/teams': '团队协作', '/system/params': '参数配置',
      '/system/dicts': '数据字典', '/system/logs': '操作日志'
    }
    const { addTab } = useTabs()
    addTab({
      id: newPath,
      title: titleMap[newPath] || newPath,
      path: newPath,
      closable: newPath !== '/'
    })
  }
  setActiveTab(newPath)
}, { immediate: true })

watch(activeTabId, () => {
  nextTick(() => {
    const activeEl = tabListRef.value?.querySelector('.tab-item.active')
    if (activeEl) {
      activeEl.scrollIntoView({ behavior: 'smooth', block: 'nearest', inline: 'nearest' })
    }
  })
})
</script>

<style scoped>
.tab-nav {
  height: 40px;
  background: #ffffff;
  border-bottom: 1px solid #eef0f5;
  display: flex;
  align-items: center;
  flex-shrink: 0;
  padding: 0 4px 0 8px;
}

.tab-scroll-wrapper {
  flex: 1;
  overflow-x: auto;
  overflow-y: hidden;
}

.tab-scroll-wrapper::-webkit-scrollbar {
  height: 0;
}

.tab-list {
  display: flex;
  align-items: center;
  gap: 4px;
  white-space: nowrap;
  padding: 4px 0;
}

.tab-item {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  height: 30px;
  padding: 0 12px;
  border-radius: 6px;
  font-size: 13px;
  color: #606266;
  cursor: pointer;
  transition: all 0.2s ease;
  flex-shrink: 0;
  border: 1px solid transparent;
  user-select: none;
}

.tab-item:hover {
  background: #f0f2f5;
  color: #303133;
}

.tab-item.active {
  background: #ecf5ff;
  color: #409eff;
  border-color: #d9ecff;
  font-weight: 500;
}

.tab-title {
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.tab-close {
  border-radius: 50%;
  padding: 2px;
  transition: all 0.15s;
  opacity: 0;
}

.tab-item:hover .tab-close,
.tab-item.active .tab-close {
  opacity: 1;
}

.tab-close:hover {
  background: #c0c4cc;
  color: #ffffff;
}

.tab-actions {
  display: flex;
  align-items: center;
  padding-left: 4px;
  border-left: 1px solid #eef0f5;
  margin-left: 4px;
}

.tab-action-btn {
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 6px;
  cursor: pointer;
  color: #909399;
  transition: all 0.2s;
}

.tab-action-btn:hover {
  background: #f0f2f5;
  color: #606266;
}

.tab-context-menu {
  position: fixed;
  z-index: 9999;
  background: #ffffff;
  border-radius: 8px;
  padding: 4px 0;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
  min-width: 140px;
}

.context-menu-item {
  padding: 8px 16px;
  font-size: 13px;
  color: #606266;
  cursor: pointer;
  transition: all 0.15s;
}

.context-menu-item:hover {
  background: #ecf5ff;
  color: #409eff;
}
</style>
