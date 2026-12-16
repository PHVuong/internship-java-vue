<script setup>
defineOptions({ inheritAttrs: false })

defineProps({
  modelValue: {
    type: String,
    default: '',
  },
  id: {
    type: String,
    required: true,
  },
  label: {
    type: String,
    default: '',
  },
  placeholder: {
    type: String,
    default: '',
  },
  rows: {
    type: Number,
    default: 4,
  },
  required: Boolean,
  disabled: Boolean,
  maxlength: Number,
  error: {
    type: String,
    default: '',
  },
  showCount: Boolean,
})

const emit = defineEmits(['update:modelValue'])

function handleInput(event) {
  emit('update:modelValue', event.target.value)
}
</script>

<template>
  <div class="field">
    <label v-if="label" :for="id" class="form-label">
      {{ label }}
      <span v-if="required" class="required-mark" aria-hidden="true">*</span>
    </label>

    <textarea
      v-bind="$attrs"
      :id="id"
      :value="modelValue"
      :placeholder="placeholder"
      :rows="rows"
      :required="required"
      :disabled="disabled"
      :maxlength="maxlength"
      :class="{ 'textarea-error': error }"
      :aria-invalid="error ? true : $attrs['aria-invalid']"
      :aria-describedby="
        [$attrs['aria-describedby'], error && `${id}-error`, showCount && `${id}-count`]
          .filter(Boolean)
          .join(' ') || undefined
      "
      @input="handleInput"
    ></textarea>

    <div v-if="error || showCount" class="textarea-footer">
      <small v-if="error" :id="`${id}-error`" class="error-message" role="alert">
        {{ error }}
      </small>

      <small v-if="showCount" :id="`${id}-count`" class="character-count">
        {{ modelValue.length }}<template v-if="maxlength !== undefined">/{{ maxlength }}</template>
        ký tự
      </small>
    </div>
  </div>
</template>

<style scoped>
textarea {
  width: 100%;
  box-sizing: border-box;
  font: inherit;
  resize: vertical;
}

.required-mark,
.error-message {
  color: light-dark(#dc2626, #fca5a5);
}

.required-mark {
  margin-left: 2px;
}

textarea.textarea-error,
textarea.textarea-error:focus {
  border-color: light-dark(#dc2626, #fca5a5);
}

.textarea-footer {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  margin-top: 4px;
}

.error-message,
.character-count {
  font-size: 0.75rem;
}

.character-count {
  color: var(--text-muted);
  margin-left: auto;
  white-space: nowrap;
}

textarea:disabled {
  opacity: 0.65;
  cursor: not-allowed;
}
</style>
