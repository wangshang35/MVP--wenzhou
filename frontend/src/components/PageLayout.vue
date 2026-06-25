<template>
  <div class="page-layout" :class="{ mobile: isMobile }">
    <PcSidebar v-if="!isMobile" :active-menu="activeMenu" />
    <main class="main-content" :class="{ 'has-tabbar': isMobile }">
      <slot></slot>
    </main>
    <MobileTabbar v-if="isMobile" />
  </div>
</template>

<script setup>
import { useDevice } from '../utils/device.js'
import PcSidebar from './PcSidebar.vue'
import MobileTabbar from './MobileTabbar.vue'

defineProps({
  activeMenu: {
    type: String,
    default: '/'
  }
})

const { isMobile } = useDevice()
</script>

<style scoped>
.page-layout {
  display: flex;
  min-height: 100vh;
  background: #f5f7fa;
}

.page-layout.mobile {
  flex-direction: column;
}

.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.main-content.has-tabbar {
  padding-bottom: 56px;
}
</style>