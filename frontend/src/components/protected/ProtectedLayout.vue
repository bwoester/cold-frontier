<script setup lang="ts">
import { ref } from 'vue'
import StarsBackground from '../StarsBackground.vue'
import ColonyNavigation from './ColonyNavigation.vue'
import { colonies } from './gameNavigationData'

const colony = ref<string>(colonies[0])

function selectColony(name: string) {
  colony.value = name
}
</script>

<template>
  <div class="relative isolate min-h-screen">
    <slot name="background"><StarsBackground /></slot>
    <div class="mx-auto min-h-screen max-w-screen-2xl md:flex">
      <slot name="navigation" :colony="colony" :select="selectColony">
        <ColonyNavigation v-model="colony" />
      </slot>
      <main class="min-w-0 flex-1 p-3 lg:p-5">
        <slot :colony="colony" />
      </main>
    </div>
  </div>
</template>
