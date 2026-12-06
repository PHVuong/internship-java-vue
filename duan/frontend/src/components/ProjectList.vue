<script setup>
import { computed, onMounted, ref } from 'vue'
import { api } from '../api.js'
import TaskList from './TaskList.vue'

const projects = ref([])
const selectedId = ref(null)
const name = ref('')
const editingId = ref(null)
const busy = ref(false)
const error = ref('')

const selectedProject = computed(() =>
  projects.value.find((project) => project.id === selectedId.value),
)

async function run(action) {
  busy.value = true
  error.value = ''

  try {
    await action()
  } catch (exception) {
    error.value = exception.message
  } finally {
    busy.value = false
  }
}

function resetForm() {
  editingId.value = null
  name.value = ''
}

function startEdit(project) {
  editingId.value = project.id
  name.value = project.name
  error.value = ''
}

function saveProject() {
  const body = { name: name.value.trim() }

  if (!body.name) {
    error.value = 'Vui lòng nhập tên dự án.'
    return
  }

  const id = editingId.value

  return run(async () => {
    if (id) {
      const updated = await api(`/projects/${id}`, { method: 'PUT', body })
      projects.value = projects.value.map((project) =>
        project.id === id ? updated : project,
      )
    } else {
      const created = await api('/projects', { method: 'POST', body })
      projects.value = [...projects.value, created]
    }

    resetForm()
  })
}

function deleteProject(project) {
  if (!window.confirm(`Xóa "${project.name}" và toàn bộ công việc trong dự án?`)) {
    return
  }

  return run(async () => {
    await api(`/projects/${project.id}`, { method: 'DELETE' })
    projects.value = projects.value.filter((item) => item.id !== project.id)

    if (editingId.value === project.id) {
      resetForm()
    }

    if (selectedId.value === project.id) {
      selectedId.value = null
    }
  })
}

onMounted(() => run(async () => {
  projects.value = await api('/projects')
}))
</script>

<template>
  <section>
    <h2>Dự án</h2>

    <form @submit.prevent="saveProject">
      <label for="project-name">Tên dự án</label>
      <input
        id="project-name"
        v-model="name"
        maxlength="100"
        :disabled="busy"
        required
      />

      <button type="submit" :disabled="busy">
        {{ editingId ? 'Lưu thay đổi' : 'Thêm dự án' }}
      </button>

      <button v-if="editingId" type="button" :disabled="busy" @click="resetForm">
        Hủy sửa
      </button>
    </form>

    <p v-if="error" class="error" role="alert">{{ error }}</p>
    <p v-if="!busy && !error && projects.length === 0">Bạn chưa có dự án nào.</p>

    <ul v-if="projects.length">
      <li v-for="project in projects" :key="project.id">
        {{ project.name }}

        <button
          type="button"
          :aria-pressed="selectedId === project.id"
          :disabled="busy"
          @click="selectedId = project.id"
        >
          Mở công việc
        </button>

        <button type="button" :disabled="busy" @click="startEdit(project)">
          Sửa
        </button>
        <button type="button" :disabled="busy" @click="deleteProject(project)">
          Xóa
        </button>
      </li>
    </ul>

    <TaskList
      v-if="selectedProject"
      :key="selectedProject.id"
      :project="selectedProject"
    />
  </section>
</template>