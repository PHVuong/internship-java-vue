<script setup>
import { isAuthenticated, logout } from './api.js'
import AuthForm from './components/AuthForm.vue'
import ProjectList from './components/ProjectList.vue'
import StatusList from './components/StatusList.vue'
</script>

<template>
  <main class="taskhub">
    <header class="taskhub-header">
      <h1>TaskHub</h1>

      <button v-if="isAuthenticated" type="button" @click="logout">
        Đăng xuất
      </button>
    </header>

    <template v-if="isAuthenticated">
      <ProjectList />
      <StatusList />
    </template>

    <AuthForm v-else />
  </main>
</template>

<style src="./styles/taskhub.css"></style>