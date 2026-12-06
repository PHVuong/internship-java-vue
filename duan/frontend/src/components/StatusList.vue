<script setup>
import { onMounted, ref } from 'vue'
import { api } from '../api.js'

const statuses = ref([])
const loading = ref(true)
const error = ref('')

onMounted(async () => {
  try {
    statuses.value = await api('/statuses')
  } catch (exception) {
    error.value = exception.message
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <section>
    <h2>Trạng thái công việc</h2>

    <p v-if="loading" role="status">Đang tải trạng thái…</p>
    <p v-else-if="error" class="error" role="alert">{{ error }}</p>

    <ul v-else>
      <li v-for="status in statuses" :key="status.code">
        {{ status.label }}
      </li>
    </ul>
  </section>
</template>