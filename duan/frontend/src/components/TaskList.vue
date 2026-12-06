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
  <section class="task-panel">
    <div class="task-panel-header">
      <h3>
        <span class="section-dot section-dot--teal" aria-hidden="true"></span>
        Công việc của {{ project.name }}
      </h3>
      <span class="count-pill">{{ tasks.length }} công việc</span>
    </div>

    <form class="task-form" @submit.prevent="saveTask">
      <fieldset :disabled="busy || statuses.length === 0">
        <div class="task-form-row">
          <div class="field">
            <label class="form-label" for="task-title">Tên công việc</label>
            <input
              id="task-title"
              v-model="title"
              maxlength="120"
              placeholder="Nhập tên công việc..."
              required
            />
          </div>

          <div class="field">
            <label class="form-label" for="task-status">Trạng thái</label>
            <select id="task-status" v-model="statusCode">
              <option v-for="status in statuses" :key="status.code" :value="status.code">
                {{ status.label }}
              </option>
            </select>
          </div>
        </div>

        <div class="field">
          <label class="form-label" for="task-description">Mô tả</label>
          <textarea
            id="task-description"
            v-model="description"
            maxlength="1000"
            placeholder="Thêm ghi chú hoặc chi tiết công việc (không bắt buộc)..."
          ></textarea>
        </div>

        <div class="form-actions">
          <button type="submit" class="btn btn-teal">
            {{ editingId ? 'Lưu công việc' : 'Thêm công việc' }}
          </button>

          <button
            v-if="editingId"
            type="button"
            class="btn btn-ghost"
            @click="resetForm"
          >
            Hủy sửa
          </button>
        </div>
      </fieldset>
    </form>

    <p v-if="error" class="error" role="alert">{{ error }}</p>
    <p v-if="!busy && !error && tasks.length === 0" class="empty-state">
      Dự án chưa có công việc.
    </p>

    <ul v-if="tasks.length" class="task-list">
      <li
        v-for="task in tasks"
        :key="task.id"
        class="task-item"
        :data-status="task.statusCode"
      >
        <div class="task-content">
          <div class="task-head">
            <strong class="task-title">{{ task.title }}</strong>
            <span class="status-badge" :data-status="task.statusCode">
              {{ statusLabel(task.statusCode) }}
            </span>
          </div>
          <p v-if="task.description" class="task-desc">{{ task.description }}</p>
        </div>

        <div class="item-actions">
          <button
            type="button"
            class="btn btn-edit"
            :disabled="busy"
            @click="startEdit(task)"
          >
            Sửa
          </button>
          <button
            type="button"
            class="btn btn-danger"
            :disabled="busy"
            @click="deleteTask(task)"
          >
            Xóa
          </button>
        </div>
      </li>
    </ul>
  </section>
</template>