<script setup>
import { computed } from 'vue'

const props = defineProps({
  type: {
    type: String,
    default: 'button',
    validator: (value) => ['button', 'submit', 'reset'].includes(value),
  },
  variant: {
    type: String,
    default: 'primary',
    validator: (value) => ['primary', 'secondary', 'danger', 'success', 'outline'].includes(value),
  },
  size: {
    type: String,
    default: 'medium',
    validator: (value) => ['small', 'medium', 'large'].includes(value),
  },
  disabled: Boolean,
  loading: Boolean,
  loadingText: {
    type: String,
    default: 'Đang xử lý...',
  },
  block: Boolean,
})

const emit = defineEmits(['click'])

const isDisabled = computed(() => props.disabled || props.loading)
const buttonClasses = computed(() => [
  'base-button',
  `base-button--${props.variant}`,
  `base-button--${props.size}`,
  {
    'base-button--block': props.block,
    'base-button--loading': props.loading,
  },
])

function handleClick(event) {
  if (isDisabled.value) {
    event.preventDefault()
    return
  }

  emit('click', event)
}
</script>

<template>
  <button
    :type="type"
    :class="buttonClasses"
    :disabled="isDisabled"
    :aria-busy="loading"
    @click="handleClick"
  >
    <template v-if="loading">
      <span class="button-spinner" aria-hidden="true"></span>
      <span>{{ loadingText }}</span>
    </template>
    <template v-else>
      <slot name="icon"></slot>
      <slot>Nút bấm</slot>
    </template>
  </button>
</template>

<style scoped>
.base-button {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  border: 1px solid transparent;
  border-radius: 8px;
  font-family: inherit;
  font-weight: 600;
  line-height: 1.5;
  cursor: pointer;
  transition: background-color 0.2s, border-color 0.2s, opacity 0.2s;
}

.base-button--primary {
  background-color: #2563eb;
  color: #fff;
}

.base-button--primary:hover:not(:disabled) {
  background-color: #1d4ed8;
}

.base-button--secondary {
  background-color: #e5e7eb;
  color: #374151;
}

.base-button--secondary:hover:not(:disabled) {
  background-color: #d1d5db;
}

.base-button--danger {
  background-color: #dc2626;
  color: #fff;
}

.base-button--danger:hover:not(:disabled) {
  background-color: #b91c1c;
}

.base-button--success {
  background-color: #15803d;
  color: #fff;
}

.base-button--success:hover:not(:disabled) {
  background-color: #166534;
}

.base-button--outline {
  background-color: transparent;
  border-color: light-dark(#2563eb, #93c5fd);
  color: light-dark(#2563eb, #93c5fd);
}

.base-button--outline:hover:not(:disabled) {
  background-color: light-dark(#eff6ff, #172554);
}

.base-button--small {
  padding: 6px 12px;
  font-size: 12px;
}

.base-button--medium {
  padding: 10px 16px;
  font-size: 14px;
}

.base-button--large {
  padding: 12px 24px;
  font-size: 16px;
}

.base-button--block {
  width: 100%;
}

.base-button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.base-button--loading:disabled {
  cursor: wait;
}

.base-button:focus-visible {
  outline: 2px solid light-dark(#2563eb, #93c5fd);
  outline-offset: 3px;
}

.button-spinner {
  flex: 0 0 16px;
  height: 16px;
  box-sizing: border-box;
  border: 2px solid currentColor;
  border-right-color: transparent;
  border-radius: 50%;
  animation: button-spin 0.7s linear infinite;
}

@keyframes button-spin {
  to {
    transform: rotate(360deg);
  }
}

@media (prefers-reduced-motion: reduce) {
  .base-button {
    transition: none;
  }

  .button-spinner {
    animation: none;
  }
}
</style>
