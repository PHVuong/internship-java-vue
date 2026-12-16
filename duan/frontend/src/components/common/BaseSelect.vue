<script setup>
import { computed } from 'vue'

defineOptions({ inheritAttrs: false })

const props = defineProps({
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
  options: {
    type: Array,
    default: () => [],
  },
  placeholder: {
    type: String,
    default: 'Vui lòng lựa chọn',
  },
  required: Boolean,
  disabled: Boolean,
  error: {
    type: String,
    default: '',
  },
})

const emit = defineEmits(['update:modelValue'])

const selectedValue = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value),
})
</script>

<template>
  <div class="field">
    <label v-if="label" :for="id" class="form-label">
      {{ label }}
      <span v-if="required" class="required-mark" aria-hidden="true">*</span>
    </label>

    <select
      v-bind="$attrs"
      :id="id"
      v-model="selectedValue"
      :required="required"
      :disabled="disabled"
      :class="{ 'select-error': error }"
      :aria-invalid="error ? true : $attrs['aria-invalid']"
      :aria-describedby="
        [$attrs['aria-describedby'], error && `${id}-error`].filter(Boolean).join(' ') || undefined
      "
    >
      <option value="" :disabled="required">{{ placeholder }}</option>

      <option
        v-for="option in options"
        :key="option.value"
        :value="option.value"
        :disabled="option.disabled"
      >
        {{ option.label }}
      </option>
    </select>

    <small v-if="error" :id="`${id}-error`" class="error-message" role="alert">
      {{ error }}
    </small>
  </div>
</template>

<style scoped>
select {
  width: 100%;
  box-sizing: border-box;
  font: inherit;
  cursor: pointer;
}

.required-mark,
.error-message {
  color: light-dark(#dc2626, #fca5a5);
}

.required-mark {
  margin-left: 2px;
}

select.select-error,
select.select-error:focus {
  border-color: light-dark(#dc2626, #fca5a5);
}

.error-message {
  display: block;
  font-size: 0.75rem;
  margin-top: 4px;
}

select:disabled {
  opacity: 0.65;
  cursor: not-allowed;
}
</style>
