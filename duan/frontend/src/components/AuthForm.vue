<script setup>
import { ref } from 'vue'
import { login, register } from '../api.js'

const username = ref('')
const password = ref('')
const registering = ref(false)
const busy = ref(false)
const error = ref('')
const notice = ref('')

function toggleMode() {
  registering.value = !registering.value
  password.value = ''
  error.value = ''
  notice.value = ''
}

async function submit() {
  busy.value = true
  error.value = ''
  notice.value = ''

  const credentials = {
    username: username.value.trim(),
    password: password.value,
  }

  try {
    if (registering.value) {
      await register(credentials)
      registering.value = false
      notice.value = 'Đã tạo tài khoản. Bạn có thể đăng nhập.'
    } else {
      await login(credentials)
    }

    password.value = ''
  } catch (exception) {
    error.value = exception.message
  } finally {
    busy.value = false
  }
}
</script>

<template>
  <form class="auth-form" @submit.prevent="submit">
    <h2>{{ registering ? 'Tạo tài khoản' : 'Đăng nhập' }}</h2>

    <p v-if="notice" role="status">{{ notice }}</p>
    <p v-if="error" class="error" role="alert">{{ error }}</p>

    <label for="username">Tên đăng nhập</label>
    <input id="username" v-model="username" autocomplete="username" required />

    <label for="password">Mật khẩu</label>
    <input
      id="password"
      v-model="password"
      type="password"
      :autocomplete="registering ? 'new-password' : 'current-password'"
      required
    />

    <button type="submit" :disabled="busy">
      {{ busy ? 'Đang xử lý…' : registering ? 'Đăng ký' : 'Đăng nhập' }}
    </button>

    <button type="button" :disabled="busy" @click="toggleMode">
      {{ registering ? 'Quay lại đăng nhập' : 'Tạo tài khoản' }}
    </button>
  </form>
</template>