<script setup>
import { isAuthenticated, logout } from './api.js'
import AuthForm from './components/AuthForm.vue'
import ProjectList from './components/ProjectList.vue'
import StatusList from './components/StatusList.vue'
import ComponentDemo from './components/demo/ComponentDemo.vue'

const showComponentDemo =
  import.meta.env.DEV && new URLSearchParams(window.location.search).get('demo') === 'true'
</script>

<template>
  <main :class="['taskhub', isAuthenticated ? 'taskhub--app' : 'taskhub--auth']">
    <header class="taskhub-header">
      <div class="taskhub-brand">
        <div class="taskhub-logo" aria-hidden="true">TH</div>
        <div>
          <h1>TaskHub</h1>
          <p class="taskhub-subtitle">Không gian quản lý dự án &amp; công việc đầy cảm hứng</p>
        </div>
      </div>

      <button
        v-if="isAuthenticated"
        type="button"
        class="btn-logout"
        @click="logout"
      >
        Đăng xuất
      </button>
    </header>

    <div v-if="isAuthenticated" class="taskhub-workspace">
      <ProjectList />
      <StatusList />
    </div>

    <AuthForm v-else />

    <ComponentDemo v-if="showComponentDemo" />
  </main>
</template>

<style src="./styles/taskhub.css"></style>
