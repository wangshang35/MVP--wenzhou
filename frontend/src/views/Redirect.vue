<script setup>
import { onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'

const router = useRouter()
const route = useRoute()

onMounted(() => {
  const { path } = route.params
  router.replace('/' + path)
})
</script>

<template>
  <div />
</template>
