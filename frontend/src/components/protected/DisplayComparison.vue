<script setup lang="ts">
import { ref } from 'vue'
import { useRoute } from 'vue-router'
import ProtectedLayout from './ProtectedLayout.vue'
import ColonyOverview from './ColonyOverview.vue'
import ColonyPanorama from './ColonyPanorama.vue'
import ResourcePanel from './ResourcePanel.vue'
import HoloCard from './holoCard/HoloCard.vue'
import './ColonyOverview.stories.css'

const props = defineProps<{
  framedResources?: boolean
  framedPanorama?: boolean
  lighting?: 'ice' | 'attack' | 'pulse'
  overview?: boolean
}>()
const route = useRoute()
const frame = ref(props.framedResources ? 'shared' : 'grid')
const panorama = ref(props.framedPanorama)
const lighting = ref(props.lighting ?? 'ice')
const neutral = ref(false)
</script>

<template>
  <div lang="de">
    <div
      v-if="!overview"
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
        <select v-model="lighting" class="game-field min-w-0">
          <option value="ice">Eisblau</option>
          <option value="attack">Angriff</option>
          <option value="pulse">Angriff · Puls</option>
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
        <ColonyOverview
          :colony="colony"
          :water-shortage="!overview || lighting !== 'ice'"
          :under-attack="lighting !== 'ice'"
          :class="{ 'frosthafen-pulse': lighting === 'pulse' }"
        >
          <template v-if="panorama" #panorama>
            <HoloCard flush>
              <ColonyPanorama :colony="colony" />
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
  --frosthafen-halo: initial;
}
</style>
