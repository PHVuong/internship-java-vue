<script setup>
import { onUnmounted, ref } from 'vue'
import BaseButton from '../common/BaseButton.vue'

const loading = ref(false)
const disabled = ref(false)
const clickCount = ref(0)
const message = ref('')

let timerId = null

function handleClick() {
  clickCount.value++
}

function simulateRequest() {
  if (loading.value) return

  loading.value = true
  message.value = ''

  timerId = setTimeout(() => {
    loading.value = false
    message.value = 'Xử lý thành công!'
    timerId = null
  }, 2000)
}

function clearRequestTimer() {
  if (timerId !== null) {
    clearTimeout(timerId)
    timerId = null
  }
}

function resetDemo() {
  clearRequestTimer()
  loading.value = false
  disabled.value = false
  clickCount.value = 0
  message.value = ''
}

onUnmounted(clearRequestTimer)
</script>

<template>
  <section class="card demo-container" aria-labelledby="base-button-demo-title">
    <h2 id="base-button-demo-title" class="section-title">Kiểm thử BaseButton</h2>

    <div class="demo-group">
      <h3>Các kiểu nút bấm</h3>
      <div class="button-row">
        <BaseButton variant="primary">Thêm mới</BaseButton>
        <BaseButton variant="secondary">Hủy bỏ</BaseButton>
        <BaseButton variant="danger">Xóa</BaseButton>
        <BaseButton variant="success">Lưu</BaseButton>
        <BaseButton variant="outline">Chi tiết</BaseButton>
      </div>
    </div>

    <div class="demo-group">
      <h3>Các kích thước</h3>
      <div class="button-row">
        <BaseButton size="small">Small</BaseButton>
        <BaseButton size="medium">Medium</BaseButton>
        <BaseButton size="large">Large</BaseButton>
      </div>
    </div>

    <div class="demo-group">
      <h3>Nội dung và biểu tượng</h3>
      <BaseButton>
        <template #icon><span aria-hidden="true">+</span></template>
        Thêm công việc
      </BaseButton>
    </div>

    <div class="demo-group">
      <h3>Vô hiệu hóa</h3>
      <label class="disabled-toggle">
        <input v-model="disabled" type="checkbox" />
        Vô hiệu hóa nút bấm
      </label>
      <BaseButton :disabled="disabled" @click="handleClick">Nhấn thử</BaseButton>
      <p>Số lần nhấn: {{ clickCount }}</p>
    </div>

    <div class="demo-group">
      <h3>Đang xử lý</h3>
      <BaseButton
        variant="success"
        :loading="loading"
        loading-text="Đang lưu dữ liệu..."
        @click="simulateRequest"
      >
        Lưu dữ liệu
      </BaseButton>
      <p v-if="message" class="success-message" role="status">{{ message }}</p>
    </div>

    <div class="demo-group">
      <h3>Chiều rộng</h3>
      <BaseButton block>Nút toàn bộ chiều rộng</BaseButton>
    </div>

    <BaseButton variant="secondary" block @click="resetDemo">Đặt lại Demo</BaseButton>
  </section>
</template>

<style scoped>
.demo-container {
  display: grid;
  gap: 1rem;
  width: 100%;
  max-width: 37.5rem;
  align-self: center;
}

.demo-group {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 0.75rem;
}

.demo-group h3 {
  font-size: 1rem;
}

.button-row {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 0.625rem;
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

.success-message {
  color: light-dark(#15803d, #86efac);
  font-weight: 600;
}
</style>
