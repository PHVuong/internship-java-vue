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
  <section class="card card--statuses">
    <div class="section-header">
      <h2 class="section-title">
        <span class="section-dot section-dot--warm" aria-hidden="true"></span>
        Trạng thái công việc
      </h2>
      <span v-if="!loading && !error" class="count-pill">
        {{ statuses.length }} trạng thái
      </span>
    </div>

    <p v-if="loading" class="status-loading" role="status">Đang tải trạng thái…</p>
    <p v-else-if="error" class="error" role="alert">{{ error }}</p>

    <ul v-else class="status-list">
      <li
        v-for="status in statuses"
        :key="status.code"
        class="status-chip"
        :data-status="status.code"
      >
        {{ status.label }}
      </li>
    </ul>
  </section>
</template>