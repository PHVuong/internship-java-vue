<script setup>
import BaseInputDemo from './BaseInputDemo.vue'
import BaseTextareaDemo from './BaseTextareaDemo.vue'
import BaseSelectDemo from './BaseSelectDemo.vue'
import BaseButtonDemo from './BaseButtonDemo.vue'
</script>

<template>
  <section class="component-demo" aria-labelledby="component-demo-title">
    <header class="demo-header">
      <h2 id="component-demo-title">TaskHub - Component Demo</h2>
      <p>Danh sách các component giao diện dùng chung trong dự án TaskHub.</p>
    </header>

    <BaseInputDemo />
    <BaseTextareaDemo />
    <BaseSelectDemo />
    <BaseButtonDemo />
  </section>
</template>

<style scoped>
.component-demo {
  display: grid;
  justify-items: center;
  gap: 1.4rem;
  width: 100%;
  max-width: 1000px;
  margin: 1.875rem auto;
}

.demo-header {
  text-align: center;
}

.demo-header h2 {
  margin-bottom: 0.75rem;
  font-size: 1.625rem;
}

.demo-header p {
  color: var(--text-muted);
  font-size: 0.875rem;
  line-height: 1.6;
}
</style>
