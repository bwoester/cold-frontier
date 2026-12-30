<script setup lang="ts">
import { computed } from 'vue'

const props = defineProps({
  title: { type: String, default: '' },
  accent: {
    type: String,
    default: 'all',
    validator: (value: string) => ['all', 'none', 'top', 'bottom', 'left', 'right'].includes(value),
  },
})

const corners = computed(() =>
  ['top-left', 'top-right', 'bottom-left', 'bottom-right'].filter(
    (corner) => props.accent === 'all' || corner.split('-').includes(props.accent),
  ),
)
</script>

<template>
  <div class="cf-panel holo-card">
    <i
      v-for="corner in corners"
      :key="corner"
      class="corner-accent"
      :class="corner"
      aria-hidden="true"
    />
    <div v-if="title" class="cf-label card-title">
      <span aria-hidden="true">«</span> {{ title }} <span aria-hidden="true">»</span>
    </div>
    <slot />
  </div>
</template>

<style scoped>
.holo-card {
  position: relative;
  min-width: 0;
  padding: var(--cf-gap);
  border-color: var(--cf-holo-edge, var(--cf-line));
  box-shadow: var(--cf-holo-glow, var(--cf-glow));
  backdrop-filter: blur(12px);
}

.card-title {
  text-align: center;
  margin-bottom: var(--cf-gap);
  text-shadow: 0 0 10px var(--cf-highlight);
}

.corner-accent {
  position: absolute;
  width: 1.75rem;
  height: 1.75rem;
  border: 0 solid var(--cf-holo-corner, color-mix(in srgb, var(--cf-ice) 45%, transparent));
  pointer-events: none;
}

.top-left {
  inset: 0 auto auto 0;
  border-width: 2px 0 0 2px;
  border-radius: var(--cf-radius) 0 0;
}
.top-right {
  inset: 0 0 auto auto;
  border-width: 2px 2px 0 0;
  border-radius: 0 var(--cf-radius) 0 0;
}
.bottom-left {
  inset: auto auto 0 0;
  border-width: 0 0 2px 2px;
  border-radius: 0 0 0 var(--cf-radius);
}
.bottom-right {
  inset: auto 0 0 auto;
  border-width: 0 2px 2px 0;
  border-radius: 0 0 var(--cf-radius);
}
</style>
