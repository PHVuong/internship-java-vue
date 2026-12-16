<script setup>
import { ref } from 'vue'
import BaseTextarea from '../common/BaseTextarea.vue'

const description = ref('')
const note = ref('')
const descriptionError = ref('')
const disabled = ref(false)

function validateForm() {
  descriptionError.value = description.value.trim() ? '' : 'Mô tả công việc không được để trống'

  if (!descriptionError.value) {
    alert('Dữ liệu hợp lệ!')
  }
}

function resetForm() {
  description.value = ''
  note.value = ''
  descriptionError.value = ''
  disabled.value = false
}
</script>

<template>
  <section class="card demo-container" aria-labelledby="base-textarea-demo-title">
    <h2 id="base-textarea-demo-title" class="section-title">Kiểm thử BaseTextarea</h2>

    <form novalidate @submit.prevent="validateForm">
      <BaseTextarea
        id="demo-description"
        v-model="description"
        label="Mô tả công việc"
        placeholder="Nhập mô tả công việc..."
        :rows="4"
        :maxlength="1000"
        :disabled="disabled"
        :error="descriptionError"
        show-count
        required
      />

      <BaseTextarea
        id="demo-note"
        v-model="note"
        label="Ghi chú"
        placeholder="Nhập ghi chú..."
        :rows="3"
        :maxlength="200"
        :disabled="disabled"
        show-count
      />

      <label class="disabled-toggle">
        <input v-model="disabled" type="checkbox" />
        Vô hiệu hóa ô nhập
      </label>

      <div class="demo-actions">
        <button type="submit" class="btn btn-primary" :disabled="disabled">
          Kiểm tra dữ liệu
        </button>
        <button type="button" class="btn btn-secondary" @click="resetForm">Đặt lại</button>
      </div>
    </form>

    <h3>Dữ liệu nhận được</h3>
    <pre>{{ JSON.stringify({ description, note }, null, 2) }}</pre>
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
