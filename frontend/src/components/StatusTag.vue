<template>
  <span class="status-tag" :style="tagStyle">
    {{ label }}
  </span>
</template>

<script setup>
import { computed } from 'vue'
import { intentionLevelOptions, poolStatusOptions } from '../utils/mockPool.js'

const props = defineProps({
  type: {
    type: String,
    default: 'intention'
  },
  value: {
    type: String,
    default: ''
  }
})

const tagStyle = computed(() => {
  if (props.type === 'intention') {
    const opt = intentionLevelOptions.find(o => o.value === props.value)
    if (opt) return { backgroundColor: opt.bgColor, color: opt.color, border: `1px solid ${opt.color}` }
  }
  if (props.type === 'pool') {
    const opt = poolStatusOptions[props.value]
    if (opt) return { backgroundColor: opt.bgColor, color: opt.color, border: `1px solid ${opt.color}` }
  }
  return { backgroundColor: '#F3F4F6', color: '#6B7280', border: '1px solid #E5E7EB' }
})

const label = computed(() => {
  if (props.type === 'intention') {
    const opt = intentionLevelOptions.find(o => o.value === props.value)
    return opt ? opt.label : props.value
  }
  if (props.type === 'pool') {
    const opt = poolStatusOptions[props.value]
    return opt ? opt.label : props.value
  }
  return props.value
})
</script>

<style scoped>
.status-tag {
  display: inline-flex;
  align-items: center;
  padding: 2px 10px;
  border-radius: 9999px;
  font-size: 12px;
  font-weight: 500;
  line-height: 1.6;
  white-space: nowrap;
}
</style>
