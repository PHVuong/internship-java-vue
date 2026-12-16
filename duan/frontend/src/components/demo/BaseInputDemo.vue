<script setup>
import { ref } from 'vue'
import BaseInput from '../common/BaseInput.vue'

const username = ref('')
const password = ref('')
const email = ref('')
const disabled = ref(false)

const usernameError = ref('')
const passwordError = ref('')
const emailError = ref('')

function validateForm() {
  usernameError.value = username.value.trim() ? '' : 'Tên đăng nhập không được để trống'
  passwordError.value = password.value.length >= 6 ? '' : 'Mật khẩu phải có ít nhất 6 ký tự'
  emailError.value = /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.value) ? '' : 'Email không hợp lệ'

  if (!usernameError.value && !passwordError.value && !emailError.value) {
    alert('Dữ liệu hợp lệ!')
  }
}
</script>

<template>
  <section class="card demo-container" aria-labelledby="base-input-demo-title">
    <h2 id="base-input-demo-title" class="section-title">Kiểm thử BaseInput</h2>

    <form novalidate @submit.prevent="validateForm">
      <BaseInput
        id="demo-username"
        v-model="username"
        label="Tên đăng nhập"
        placeholder="Nhập tên đăng nhập"
        :maxlength="30"
        :disabled="disabled"
        :error="usernameError"
        autocomplete="username"
        required
      />

      <BaseInput
        id="demo-password"
        v-model="password"
        label="Mật khẩu"
        type="password"
        placeholder="Nhập mật khẩu"
        :disabled="disabled"
        :error="passwordError"
        autocomplete="new-password"
        required
      />

      <BaseInput
        id="demo-email"
        v-model="email"
        label="Email"
        type="email"
        placeholder="Nhập email"
        :disabled="disabled"
        :error="emailError"
        required
      />

      <label class="disabled-toggle">
        <input v-model="disabled" type="checkbox" />
        Vô hiệu hóa ô nhập
      </label>

      <button type="submit" class="btn btn-primary" :disabled="disabled">
        Kiểm tra dữ liệu
      </button>
    </form>

    <h3>Dữ liệu nhận được</h3>
    <pre>{{ JSON.stringify({ username, email }, null, 2) }}</pre>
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

pre {
  margin: 0;
  padding: 0.75rem;
  overflow: auto;
  border: 1px solid var(--border);
  border-radius: 6px;
  background-color: var(--surface-soft);
  font-family: var(--font-mono);
}
</style>
