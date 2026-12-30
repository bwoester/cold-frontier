<script setup lang="ts">
import { computed } from 'vue'

const props = defineProps({
  flush: Boolean,
  title: { type: String, default: '' },
  accent: {
    type: String,
    default: 'all',
    validator: (value: string) => ['all', 'none', 'top', 'bottom', 'left', 'right'].includes(value),
  },
})

// All halos use the document timeline, even when a card appears mid-cycle.
// Align each CSS animation once. No frame-by-frame work in Vue or inherited styles.
function alignHalo(event: AnimationEvent) {
  if (event.pseudoElement !== '::before') return
  const card = event.currentTarget as HTMLElement
  const halo = card
    .getAnimations({ subtree: true })
    .find(
      (animation) =>
        animation instanceof CSSAnimation && animation.animationName === event.animationName,
    )
  if (halo) halo.startTime = 0
}

const corners = computed(() =>
  ['top-left', 'top-right', 'bottom-left', 'bottom-right'].filter(
    (corner) => props.accent === 'all' || corner.split('-').includes(props.accent),
  ),
)
</script>

<template>
  <div class="cf-panel holo-card" :class="{ flush }" @animationstart.self="alignHalo">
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
    <div v-if="flush" class="media"><slot /></div>
    <slot v-else />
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
  --holo-lines: repeating-linear-gradient(
    transparent 0 2px,
    color-mix(in srgb, var(--holo-glow) 5%, transparent) 2px 3px
  );

  /* Resolve neutral roles once at the display boundary. Status and focus stay independent. */
  --cf-accent: color-mix(in srgb, var(--holo-light) 65%, white);
  --cf-text: color-mix(in srgb, var(--holo-light) 7%, white);
  --cf-muted: color-mix(in srgb, var(--holo-light) 24%, #d2d6dc);
  --cf-interactive: var(--holo-highlight);
  --cf-line: color-mix(in srgb, var(--holo-edge) 32%, transparent);
  --cf-highlight: color-mix(in srgb, var(--holo-glow) 18%, transparent);
  --cf-control-edge: color-mix(in srgb, var(--holo-edge) 75%, transparent);
  --cf-control-light: color-mix(in srgb, var(--holo-glow) 55%, transparent);
  --cf-night: color-mix(in srgb, var(--holo-light) 6%, black);
  --cf-surface: color-mix(in srgb, var(--holo-light) 12%, black);
  --cf-panel-fill: var(--cf-surface);
  --cf-inset-fill: color-mix(in srgb, var(--cf-night) 70%, transparent);
  --cf-glow: none;
  --cf-image-overlay: var(--holo-lines), color-mix(in srgb, var(--holo-glow) 12%, transparent);

  position: relative;
  isolation: isolate;
  min-width: 0;
  padding: var(--cf-gap);
  border-color: var(--holo-edge);
  background: var(--holo-lines), color-mix(in srgb, var(--holo-glow) 13%, rgb(0 2 6 / 85%));
  box-shadow:
    0 0 2px var(--holo-glow),
    inset 0 0 2px var(--holo-glow);
}

/* The halo sits on the same path as the border, independent of the content. */
.holo-card::before {
  content: '';
  position: absolute;
  inset: -1px;
  z-index: 1;
  border: 1px solid transparent;
  border-radius: inherit;
  box-shadow:
    0 0 4px var(--holo-glow),
    0 0 10px var(--holo-glow),
    inset 0 0 6px var(--holo-glow),
    inset 0 0 18px var(--holo-glow);
  pointer-events: none;
}

@media (prefers-reduced-motion: no-preference) {
  .holo-pulse .holo-card::before {
    animation: halo var(--pulse-period, 5s) ease-in-out infinite;
  }
}

@keyframes halo {
  0%,
  100% {
    opacity: 0.4;
  }
  50% {
    opacity: 1;
  }
}

.holo-card:has(> .card-title) {
  padding: var(--cf-pad);
}

.holo-card.flush {
  padding: 0;
}

.flush .card-title {
  margin: var(--cf-pad);
}

/* Clip full-bleed content, leaving the halo free to extend outside the card. */
.media {
  overflow: hidden;
  border-radius: calc(var(--cf-radius) - 1px);
}

.card-title {
  color: var(--holo-highlight);
  font-size: var(--cf-compact-size);
  text-align: center;
  margin-bottom: var(--cf-pad);
  text-shadow: 0 0 8px var(--holo-glow);
}

.corner-accent {
  position: absolute;
  z-index: 2;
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
