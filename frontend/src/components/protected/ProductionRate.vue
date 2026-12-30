<script setup lang="ts">
defineProps<{ rate: number }>()
</script>

<template>
  <span :class="rate < 0 ? 'text-warning' : rate > 0 ? 'text-accent' : 'text-muted'"
    >{{ rate > 0 ? '+' : '' }}{{ rate }}/h</span
  >
</template>
