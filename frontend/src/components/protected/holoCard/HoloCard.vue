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
  /* Use the same hue for the saturated light and the near-white highlights. */
  --holo-light: var(--cf-holo-light, var(--cf-ice));
  --holo-beam: hsl(from var(--holo-light) h s 50%);
  --holo-strength: var(--cf-holo-strength, 45%);
  --holo-glow: color-mix(in srgb, var(--holo-beam) var(--holo-strength), transparent);
  --holo-highlight: color-mix(in srgb, var(--holo-light) 18%, white);
  --holo-edge: color-mix(in srgb, var(--holo-light) 55%, white);
  --holo-base: color-mix(in srgb, var(--cf-night) 25%, rgb(0 0 0 / 80%));

  position: relative;
  min-width: 0;
  padding: var(--cf-gap);
  border-color: var(--holo-edge);
  background:
    repeating-linear-gradient(
      transparent 0 2px,
      color-mix(in srgb, var(--holo-glow) 5%, transparent) 2px 3px
    ),
    color-mix(in srgb, var(--holo-glow) 13%, var(--holo-base));
  box-shadow:
    0 0 2px var(--holo-glow),
    inset 0 0 2px var(--holo-glow);
}

/* The halo sits on the same path as the border, independent of the content. */
.holo-card::before {
  content: '';
  position: absolute;
  inset: -1px;
  border: 1px solid transparent;
  border-radius: inherit;
  box-shadow:
    0 0 4px var(--holo-glow),
    0 0 10px var(--holo-glow),
    inset 0 0 6px var(--holo-glow),
    inset 0 0 18px var(--holo-glow);
  pointer-events: none;
}

.holo-card:has(> .card-title) {
  padding: var(--cf-pad);
}

.card-title {
  color: var(--holo-highlight);
  font-size: var(--cf-compact-size);
  text-align: center;
  margin-bottom: var(--cf-pad);
  text-shadow: 0 0 8px var(--holo-glow);
}

:slotted(.border-line) {
  border-color: var(--holo-edge);
}

:slotted(.game-meter) {
  color: color-mix(in srgb, var(--holo-edge) var(--holo-strength), var(--holo-beam));
  background-color: var(--holo-base);
  box-shadow:
    0 0 0 1px var(--holo-light),
    0 0 5px var(--holo-glow);
}

:slotted(.game-meter::-webkit-progress-value) {
  border-radius: var(--cf-radius);
  box-shadow: 0 0 6px var(--holo-glow);
}
:slotted(.game-meter::-moz-progress-bar) {
  border-radius: var(--cf-radius);
  box-shadow: 0 0 6px var(--holo-glow);
}

:slotted(.game-action) {
  color: var(--holo-highlight);
  text-shadow: 0 0 6px var(--holo-glow);
  box-shadow: inset 0 0 0 1px color-mix(in srgb, var(--holo-edge) 80%, transparent);
  background-color: color-mix(in srgb, var(--holo-glow) 18%, transparent);
}

@media (hover: hover) {
  :slotted(.game-action:hover) {
    background-color: color-mix(in srgb, var(--holo-glow) 32%, transparent);
  }
}

.corner-accent {
  position: absolute;
  width: 1.75rem;
  height: 1.75rem;
  border: 0 solid white;
  mask-image: radial-gradient(circle at var(--origin), black 1.375rem, transparent 1.75rem);
  filter: drop-shadow(0 0 2px var(--holo-beam)) drop-shadow(0 0 4px var(--holo-glow));
  pointer-events: none;
}

.top-left {
  --origin: top left;
  inset: -1px auto auto -1px;
  border-width: 2px 0 0 2px;
  border-radius: var(--cf-radius) 0 0;
}
.top-right {
  --origin: top right;
  inset: -1px -1px auto auto;
  border-width: 2px 2px 0 0;
  border-radius: 0 var(--cf-radius) 0 0;
}
.bottom-left {
  --origin: bottom left;
  inset: auto auto -1px -1px;
  border-width: 0 0 2px 2px;
  border-radius: 0 0 0 var(--cf-radius);
}
.bottom-right {
  --origin: bottom right;
  inset: auto -1px -1px auto;
  border-width: 0 2px 2px 0;
  border-radius: 0 0 var(--cf-radius);
}
</style>
