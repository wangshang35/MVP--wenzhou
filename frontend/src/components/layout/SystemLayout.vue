<template>
  <div class="system-layout">
    <Sidebar />
    <div class="layout-main" :class="{ 'sidebar-collapsed': sidebarCollapsed }">
      <TopNav />
      <TabNav />
      <div class="layout-content" :class="{ 'full-viewport': isFullViewport }">
        <router-view v-slot="{ Component }">
          <transition name="fade-slide" mode="out-in">
            <keep-alive :include="cachedViews">
              <component :is="Component" :key="$route.fullPath" />
            </keep-alive>
          </transition>
        </router-view>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import Sidebar from './Sidebar.vue'
import TopNav from './TopNav.vue'
import TabNav from './TabNav.vue'
import { useApp } from '../../composables/useApp.js'
import { useTabs } from '../../composables/useTabs.js'

const { sidebarCollapsed } = useApp()
const { tabs } = useTabs()
const route = useRoute()

const cachedViews = computed(() => tabs.value.map(t => t.title))

const isFullViewport = computed(() => {
  return route.path === '/map'
})
</script>

<style scoped>
.system-layout {
  display: flex;
  height: 100vh;
  overflow: hidden;
  background: var(--bg-color, #f0f2f5);
}

.layout-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
  margin-left: 220px;
  transition: margin-left 0.28s cubic-bezier(0.4, 0, 0.2, 1);
}

.layout-main.sidebar-collapsed {
  margin-left: 64px;
}

.layout-content {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  padding: 16px;
  background: var(--bg-color, #f0f2f5);
}

.layout-content.full-viewport {
  padding: 0;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: opacity 0.2s ease, transform 0.2s ease;
}

.fade-slide-enter-from {
  opacity: 0;
  transform: translateX(-8px);
}

.fade-slide-leave-to {
  opacity: 0;
  transform: translateX(8px);
}
</style>
