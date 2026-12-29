<script setup lang="ts">
import { Siren } from '@lucide/vue'

defineProps<{ colony: string }>()
</script>

<template>
  <div class="game-attack">
    <span aria-hidden="true"><Siren :size="30" /></span>
    <strong>Angriff auf {{ colony }}</strong>
  </div>
</template>

<style scoped>
.game-attack {
  display: flex;
  align-items: stretch;
  gap: var(--cf-gap);
  overflow: hidden;
  border: 2px solid var(--cf-attack);
  border-radius: var(--cf-radius);
  background-color: color-mix(in srgb, var(--cf-attack) 42%, black);
  box-shadow:
    inset 0 0 20px color-mix(in srgb, var(--cf-attack) 40%, transparent),
    0 0 16px color-mix(in srgb, var(--cf-attack) 32%, transparent);
  color: var(--cf-text);
}

span {
  display: grid;
  place-items: center;
  padding-inline: var(--cf-gap);
  background: var(--cf-attack);
  color: var(--cf-night);
}

strong {
  padding-block: var(--cf-pad);
  padding-inline-end: var(--cf-gap);
  font: 700 1.25rem/1.25 var(--cf-font);
  overflow-wrap: anywhere;
}
</style>
