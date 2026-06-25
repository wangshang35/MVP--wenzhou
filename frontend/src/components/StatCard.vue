<template>
  <div
    class="stat-card"
    :class="{ 'stat-card--clickable': clickable }"
    @click="handleClick"
  >
    <div class="stat-card__icon" :style="iconStyle">
      <component :is="icon" class="stat-card__icon-img" />
    </div>
    <div class="stat-card__content">
      <div class="stat-card__title">{{ title }}</div>
      <div class="stat-card__value">{{ value }}</div>
    </div>
    <div v-if="trend" class="stat-card__trend" :class="`stat-card__trend--${trendType}`">
      <el-icon v-if="trendType === 'positive'" :size="12"><Top /></el-icon>
      <el-icon v-else :size="12"><Bottom /></el-icon>
      <span>{{ trend }}</span>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { Top, Bottom } from '@element-plus/icons-vue'

const props = defineProps({
  title: { type: String, required: true },
  value: { type: [Number, String], required: true },
  icon: { type: [Object, Function], required: true },
  color: { type: String, default: '#4A7CF7' },
  trend: { type: String, default: '' },
  trendType: { type: String, default: 'positive' },
  clickable: { type: Boolean, default: false }
})

const emit = defineEmits(['click'])

const iconStyle = computed(() => ({
  backgroundColor: props.color + '26',
  color: props.color
}))

const handleClick = () => {
  if (props.clickable) {
    emit('click')
  }
}
</script>

<style scoped>
.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background-color: #ffffff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  transition: box-shadow 0.3s ease, transform 0.3s ease;
}

.stat-card--clickable {
  cursor: pointer;
}

.stat-card--clickable:hover {
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

.stat-card__icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 48px;
  height: 48px;
  border-radius: 12px;
  flex-shrink: 0;
}

.stat-card__icon-img {
  width: 24px;
  height: 24px;
}

.stat-card__content {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.stat-card__title {
  font-size: 13px;
  color: #909399;
  line-height: 1.4;
}

.stat-card__value {
  font-size: 24px;
  font-weight: 700;
  color: #303133;
  line-height: 1.3;
}

.stat-card__trend {
  display: flex;
  align-items: center;
  gap: 2px;
  font-size: 12px;
  font-weight: 500;
  flex-shrink: 0;
}

.stat-card__trend--positive {
  color: #67C23A;
}

.stat-card__trend--negative {
  color: #F56C6C;
}
</style>
