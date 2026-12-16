<script setup>
import { ref } from 'vue'
import BaseSelect from '../common/BaseSelect.vue'

const statusCode = ref('')
const priority = ref('')
const disabled = ref(false)
const statusError = ref('')

const statusOptions = [
  { value: 'TODO', label: 'Cần làm' },
  { value: 'DOING', label: 'Đang làm' },
  { value: 'DONE', label: 'Hoàn thành' },
]

const priorityOptions = [
  { value: 'LOW', label: 'Thấp' },
  { value: 'MEDIUM', label: 'Trung bình' },
  { value: 'HIGH', label: 'Cao' },
  { value: 'URGENT', label: 'Khẩn cấp (chưa hỗ trợ)', disabled: true },
]

function validateForm() {
  statusError.value = statusCode.value ? '' : 'Vui lòng chọn trạng thái công việc'

  if (!statusError.value) {
    alert('Dữ liệu hợp lệ!')
  }
}

function resetForm() {
  statusCode.value = ''
  priority.value = ''
  statusError.value = ''
  disabled.value = false
}
</script>

<template>
  <section class="card demo-container" aria-labelledby="base-select-demo-title">
    <h2 id="base-select-demo-title" class="section-title">Kiểm thử BaseSelect</h2>

    <form novalidate @submit.prevent="validateForm">
      <BaseSelect
        id="demo-status"
        v-model="statusCode"
        label="Trạng thái công việc"
        :options="statusOptions"
        placeholder="Chọn trạng thái"
        :disabled="disabled"
        :error="statusError"
        required
      />

      <BaseSelect
        id="demo-priority"
        v-model="priority"
        label="Mức độ ưu tiên"
        :options="priorityOptions"
        placeholder="Chọn mức độ ưu tiên"
        :disabled="disabled"
      />

      <label class="disabled-toggle">
        <input v-model="disabled" type="checkbox" />
        Vô hiệu hóa danh sách lựa chọn
      </label>

      <div class="demo-actions">
        <button type="submit" class="btn btn-primary" :disabled="disabled">
          Kiểm tra dữ liệu
        </button>
        <button type="button" class="btn btn-secondary" @click="resetForm">Đặt lại</button>
      </div>
    </form>

    <h3>Dữ liệu nhận được</h3>
    <pre>{{ JSON.stringify({ statusCode, priority }, null, 2) }}</pre>
  </section>
</template>

<style scoped>
.demo-container {
  display: grid;
  gap: 1rem;
  width: 100%;
  max-width: 31.25rem;
  align-self: center;
}

form {
  display: grid;
  gap: 1rem;
}

.disabled-toggle {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.disabled-toggle input {
  width: auto;
  margin: 0;
}

.demo-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 0.75rem;
}

pre {
  margin: 0;
  padding: 0.75rem;
  border: 1px solid var(--border);
  border-radius: 6px;
  background-color: var(--surface-soft);
  font-family: var(--font-mono);
  white-space: pre-wrap;
  overflow-wrap: anywhere;
}
</style>
