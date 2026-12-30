<script setup lang="ts">
import { ref } from 'vue'
import { useRoute } from 'vue-router'
import ProtectedLayout from './ProtectedLayout.vue'
import ColonyOverview from './ColonyOverview.vue'
import ColonyPanorama from './ColonyPanorama.vue'
import ResourcePanel from './ResourcePanel.vue'
import HoloCard from './holoCard/HoloCard.vue'

const props = defineProps<{
  framedResources?: boolean
  framedPanorama?: boolean
  attack?: boolean
}>()
const route = useRoute()
const frame = ref(props.framedResources ? 'shared' : 'grid')
const panorama = ref(props.framedPanorama)
const attack = ref(props.attack)
const neutral = ref(false)
</script>

<template>
  <div lang="de">
    <div
      class="grid grid-cols-2 gap-tight border-b border-line bg-night p-panel cf-compact sm:flex sm:flex-wrap sm:justify-center sm:gap-inset"
    >
      <label class="grid gap-1">
        Ressourcen
        <select v-model="frame" class="game-field min-w-0">
          <option value="grid">Raster</option>
          <option value="shared">Display</option>
          <option value="ice">Display · Eis</option>
        </select>
      </label>
      <label class="grid gap-1">
        Panorama
        <select v-model="panorama" class="game-field min-w-0">
          <option :value="false">Panel</option>
          <option :value="true">Display</option>
        </select>
      </label>
      <label class="grid gap-1">
        Beleuchtung
        <select v-model="attack" class="game-field min-w-0">
          <option :value="false">Eisblau</option>
          <option :value="true">Angriff</option>
        </select>
      </label>
      <label class="grid gap-1">
        Hintergrund
        <select v-model="neutral" class="game-field min-w-0">
          <option :value="false">Sterne</option>
          <option :value="true">Neutral</option>
        </select>
      </label>
    </div>
    <ProtectedLayout>
      <template v-if="neutral" #background
        ><div class="absolute inset-0 -z-10 bg-surface" aria-hidden="true"
      /></template>
      <template #default="{ colony }">
        <ColonyOverview :colony="colony" :under-attack="attack">
          <template v-if="panorama" #panorama>
            <HoloCard>
              <ColonyPanorama :colony="colony" class="rounded-lg bg-night" />
            </HoloCard>
          </template>
          <template
            v-if="frame !== 'grid' && route.name === 'game-dashboard'"
            #resources="{ resources }"
          >
            <HoloCard :class="{ 'ice-only': frame === 'ice' }">
              <ResourcePanel :resources="resources" />
            </HoloCard>
          </template>
        </ColonyOverview>
      </template>
    </ProtectedLayout>
  </div>
</template>

<style scoped>
/* Cut inheritance here to compare the card's own defaults during an attack. */
.ice-only {
  --cf-holo-light: initial;
  --cf-holo-strength: initial;
}
</style>
