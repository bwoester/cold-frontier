<script setup lang="ts">
const indicators = {
  Kolonie: { Bevölkerung: '1.480', 'Freie Wohnungen': '220' },
  Spielerkonto: { Credits: '27.450', Forschung: '840 FP' },
}
</script>

<template>
  <div class="mt-panel grid grid-cols-2 gap-inset border-t border-line pt-panel">
    <div v-for="(values, group) in indicators" :key="group">
      <p class="cf-label">{{ group }}</p>
      <dl :aria-label="group" class="mt-1 grid gap-x-inset gap-y-1 sm:grid-cols-2">
        <div v-for="(value, label) in values" :key="label">
          <dt class="cf-figure text-muted">{{ label }}</dt>
          <dd class="cf-quantity">{{ value }}</dd>
        </div>
      </dl>
    </div>
  </div>
</template>
