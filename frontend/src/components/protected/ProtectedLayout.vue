<script setup lang="ts">
import { ref } from 'vue'
import StarsBackground from '../StarsBackground.vue'
import ColonyNavigation from './ColonyNavigation.vue'
import { colonies } from './gameNavigationData'

const { attacks = [], pulse } = defineProps<{
  attacks?: readonly string[]
  pulse?: boolean
}>()
const colony = ref<string>(colonies[0])

function light(alarm: boolean) {
  return { 'emergency-light': alarm, 'holo-pulse': alarm && pulse }
}
</script>

<template>
  <div class="relative isolate min-h-screen">
    <slot name="background"><StarsBackground /></slot>
    <div class="mx-auto min-h-screen max-w-screen-2xl md:flex">
      <ColonyNavigation
        v-model="colony"
        :attacks="attacks"
        class="empire sticky top-0 z-10 self-start p-inset md:w-60 md:shrink-0 md:pr-0"
        :class="light(attacks.length > 0)"
      />
      <main class="min-w-0 flex-1 p-inset max-md:pt-0" :class="light(attacks.includes(colony))">
        <slot :colony="colony" />
      </main>
    </div>
  </div>
</template>

<style scoped>
@media (width < 48rem) {
  /* Mask scrolling text behind the translucent header, fading out between displays. */
  .empire {
    background: linear-gradient(var(--cf-surface) calc(100% - var(--cf-pad)), transparent);
  }

  /* Tabbing past logout must reveal the focused action below a full-height menu. */
  .empire:has(button[aria-expanded='true']):has(+ main :focus-visible) {
    top: auto;
  }
}
</style>
