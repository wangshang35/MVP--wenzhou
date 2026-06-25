<template>
  <div class="customer-card" :class="{ cooling: cooling }" @click="$emit('click')">
    <div class="card-header">
      <span class="card-name">{{ customer.name }}</span>
      <slot name="action"></slot>
    </div>
    <div class="card-tags">
      <span class="card-tag">{{ customer.industry }}</span>
      <span class="card-tag">{{ customer.region }}</span>
    </div>
    <div class="card-address" v-if="customer.address">
      <van-icon name="location-o" size="14" color="var(--text-hint)" />
      <span>{{ customer.address }}</span>
    </div>
    <div class="card-meta" v-if="customer.returnReason">
      <span class="meta-label">退回原因：</span>
      <span class="meta-value">{{ customer.returnReason }}</span>
    </div>
    <div class="card-meta" v-if="customer.lastValidVisitAt">
      <span class="meta-label">上次跟进：</span>
      <span class="meta-value">{{ customer.lastValidVisitAt }}</span>
    </div>
    <div class="card-cooling" v-if="cooling">
      <van-icon name="underway-o" size="14" />
      <span>冷却中（可认领：{{ customer.coolingUntil }}）</span>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  customer: {
    type: Object,
    required: true
  }
})

defineEmits(['click'])

const cooling = computed(() => {
  return props.customer.coolingUntil && new Date(props.customer.coolingUntil) > new Date()
})
</script>

<style scoped>
.customer-card {
  background: var(--card-bg);
  border-radius: var(--radius-md);
  padding: 14px 16px;
  box-shadow: var(--shadow-sm);
  cursor: pointer;
  transition: transform 0.2s;
}

.customer-card:active {
  transform: scale(0.98);
}

.customer-card.cooling {
  opacity: 0.7;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.card-name {
  font-size: var(--font-md);
  font-weight: 600;
  color: var(--text-primary);
}

.card-tags {
  display: flex;
  gap: 6px;
  margin-bottom: 6px;
}

.card-tag {
  font-size: var(--font-xs);
  color: var(--text-secondary);
  background: var(--primary-bg);
  padding: 1px 8px;
  border-radius: var(--radius-xs);
}

.card-address {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: var(--font-sm);
  color: var(--text-hint);
  margin-bottom: 4px;
}

.card-meta {
  font-size: var(--font-sm);
  color: var(--text-secondary);
  margin-top: 4px;
}

.meta-label {
  color: var(--text-hint);
}

.card-cooling {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: var(--font-sm);
  color: var(--warning-color);
  margin-top: 6px;
}
</style>
