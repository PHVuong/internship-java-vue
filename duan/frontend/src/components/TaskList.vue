<script setup>
import { onMounted, ref } from 'vue'
import { api } from '../api.js'

const props = defineProps({
  project: { type: Object, required: true },
})

const tasks = ref([])
const statuses = ref([])
const title = ref('')
const description = ref('')
const statusCode = ref('TODO')
const editingId = ref(null)
const busy = ref(false)
const error = ref('')

const tasksPath = `/projects/${props.project.id}/tasks`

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
  title.value = ''
  description.value = ''
  statusCode.value = 'TODO'
}

function startEdit(task) {
  editingId.value = task.id
  title.value = task.title
  description.value = task.description
  statusCode.value = task.statusCode
  error.value = ''
}

function saveTask() {
  const body = {
    title: title.value.trim(),
    description: description.value.trim(),
    statusCode: statusCode.value,
  }

  if (!body.title) {
    error.value = 'Vui lòng nhập tên công việc.'
    return
  }

  const id = editingId.value

  return run(async () => {
    if (id) {
      const updated = await api(`${tasksPath}/${id}`, { method: 'PUT', body })
      tasks.value = tasks.value.map((task) => task.id === id ? updated : task)
    } else {
      const created = await api(tasksPath, { method: 'POST', body })
      tasks.value = [...tasks.value, created]
    }

    resetForm()
  })
}

function deleteTask(task) {
  if (!window.confirm(`Xóa công việc "${task.title}"?`)) {
    return
  }

  return run(async () => {
    await api(`${tasksPath}/${task.id}`, { method: 'DELETE' })
    tasks.value = tasks.value.filter((item) => item.id !== task.id)

    if (editingId.value === task.id) {
      resetForm()
    }
  })
}

function statusLabel(code) {
  return statuses.value.find((status) => status.code === code)?.label ?? code
}

onMounted(() => run(async () => {
  const [taskList, statusList] = await Promise.all([
    api(tasksPath),
    api('/statuses'),
  ])

  tasks.value = taskList
  statuses.value = statusList
}))
</script>

<template>
  <section>
    <h3>Công việc của {{ project.name }}</h3>

    <form @submit.prevent="saveTask">
      <fieldset :disabled="busy || statuses.length === 0">
        <div>
          <label for="task-title">Tên công việc</label>
          <input id="task-title" v-model="title" maxlength="120" required />
        </div>

        <div>
          <label for="task-description">Mô tả</label>
          <textarea id="task-description" v-model="description" maxlength="1000"></textarea>
        </div>

        <div>
          <label for="task-status">Trạng thái</label>
          <select id="task-status" v-model="statusCode">
            <option v-for="status in statuses" :key="status.code" :value="status.code">
              {{ status.label }}
            </option>
          </select>
        </div>

        <button type="submit">
          {{ editingId ? 'Lưu công việc' : 'Thêm công việc' }}
        </button>

        <button v-if="editingId" type="button" @click="resetForm">
          Hủy sửa
        </button>
      </fieldset>
    </form>

    <p v-if="error" class="error" role="alert">{{ error }}</p>
    <p v-if="!busy && !error && tasks.length === 0">Dự án chưa có công việc.</p>

    <ul v-if="tasks.length">
      <li v-for="task in tasks" :key="task.id">
        <strong>{{ task.title }}</strong> · {{ statusLabel(task.statusCode) }}
        <p v-if="task.description">{{ task.description }}</p>

        <button type="button" :disabled="busy" @click="startEdit(task)">
          Sửa
        </button>
        <button type="button" :disabled="busy" @click="deleteTask(task)">
          Xóa
        </button>
      </li>
    </ul>
  </section>
</template>