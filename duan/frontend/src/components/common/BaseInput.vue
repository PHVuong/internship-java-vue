<script setup>
defineOptions({ inheritAttrs: false })

defineProps({
  modelValue: {
    type: [String, Number],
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
  type: {
    type: String,
    default: 'text',
  },
  placeholder: {
    type: String,
    default: '',
  },
  required: Boolean,
  disabled: Boolean,
  maxlength: Number,
  error: {
    type: String,
    default: '',
  },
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

    <input
      v-bind="$attrs"
      :id="id"
      :type="type"
      :value="modelValue"
      :placeholder="placeholder"
      :required="required"
      :disabled="disabled"
      :maxlength="maxlength"
      :class="{ 'input-error': error }"
      :aria-invalid="error ? true : $attrs['aria-invalid']"
      :aria-describedby="
        [$attrs['aria-describedby'], error && `${id}-error`].filter(Boolean).join(' ') || undefined
      "
      @input="handleInput"
    />

    <small v-if="error" :id="`${id}-error`" class="error-message" role="alert">
      {{ error }}
    </small>
  </div>
</template>

<style scoped>
.required-mark,
.error-message {
  color: light-dark(#dc2626, #fca5a5);
}

.required-mark {
  margin-left: 2px;
}

input.input-error,
input.input-error:focus {
  border-color: light-dark(#dc2626, #fca5a5);
}

.error-message {
  display: block;
  font-size: 0.75rem;
  margin-top: 4px;
}

input:disabled {
  cursor: not-allowed;
  opacity: 0.65;
}
</style>
