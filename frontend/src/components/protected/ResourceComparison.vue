<script setup lang="ts">
import { computed, reactive, ref, useId } from 'vue'
import { useRoute } from 'vue-router'
import {
  Anvil,
  Box,
  Cable,
  CircuitBoard,
  Diamond,
  Flame,
  Layers,
  Wrench,
  ChevronDown,
  SlidersHorizontal,
} from '@lucide/vue'
import ProtectedLayout from './ProtectedLayout.vue'
import ColonyOverview from './ColonyOverview.vue'
import ColonyPanorama from './ColonyPanorama.vue'
import ResourcePanel from './ResourcePanel.vue'
import HoloCard from './holoCard/HoloCard.vue'
import './ColonyOverview.stories.css'

const props = defineProps<{
  surface: 'continuous' | 'insets'
  count: 4 | 12
  metrics: boolean
  waterShortage: boolean
  first: 'resources' | 'panorama'
  lighting: 'ice' | 'attack' | 'pulse'
}>()

const route = useRoute()
const options = reactive({ ...props })
const controls = useId()
const expanded = ref(false)
const panoramaSlot = computed(() =>
  options.first === 'resources' ? 'panoramaAfterResources' : 'panorama',
)

// Story fixtures only. Keep the four dashboard readings first in every comparison.
const extra = {
  steel: { name: 'Stahl', stock: 2160, production: '+36/h', capacity: 4000, icon: Anvil },
  copper: { name: 'Kupfer', stock: 640, production: '+28/h', capacity: 2000, icon: Cable },
  titanium: { name: 'Titan', stock: 320, production: '+12/h', capacity: 1500, icon: Box },
  quartz: { name: 'Quarz', stock: 1850, production: '+24/h', capacity: 2000, icon: Diamond },
  glass: { name: 'Glas', stock: 930, production: '+18/h', capacity: 1500, icon: Layers },
  tools: { name: 'Werkzeug', stock: 560, production: '-12/h', capacity: 1000, icon: Wrench },
  chips: { name: 'Chips', stock: 170, production: '+8/h', capacity: 1000, icon: CircuitBoard },
  fuel: { name: 'Treibstoff', stock: 3450, production: '+42/h', capacity: 5000, icon: Flame },
}
const indicators = {
  Kolonie: { Bevölkerung: '1.480', 'Freie Wohnungen': '220' },
  Spielerkonto: { Credits: '27.450', Forschung: '840 FP' },
}
</script>

<template>
  <div lang="de">
    <div class="border-b border-line bg-night cf-compact">
      <button
        type="button"
        class="flex w-full items-center gap-tight p-panel text-interactive sm:hidden"
        :aria-controls="controls"
        :aria-expanded="expanded"
        @click="expanded = !expanded"
      >
        <SlidersHorizontal :size="18" aria-hidden="true" /> Vergleich
        <span class="ml-auto cf-figure text-muted"
          >{{ options.count }} Vorräte{{ options.metrics ? ' + Kennzahlen' : '' }}</span
        >
        <ChevronDown :size="16" aria-hidden="true" :class="{ 'rotate-180': expanded }" />
      </button>
      <div
        :id="controls"
        class="grid-cols-2 gap-tight p-panel sm:flex sm:flex-wrap sm:items-center sm:justify-center sm:gap-inset"
        :class="expanded ? 'grid' : 'hidden'"
      >
        <label class="grid gap-1">
          Fläche
          <select v-model="options.surface" class="game-field min-w-0">
            <option value="continuous">Durchgehend</option>
            <option value="insets">Einzelfelder</option>
          </select>
        </label>
        <label class="grid gap-1">
          Beispieldaten
          <select v-model="options.count" class="game-field min-w-0">
            <option :value="4">4 Vorräte</option>
            <option :value="12">12 Vorräte</option>
          </select>
        </label>
        <label class="grid gap-1">
          Zuerst
          <select v-model="options.first" class="game-field min-w-0">
            <option value="panorama">Panorama</option>
            <option value="resources">Ressourcen</option>
          </select>
        </label>
        <label class="grid gap-1">
          Beleuchtung
          <select v-model="options.lighting" class="game-field min-w-0">
            <option value="ice">Eisblau</option>
            <option value="attack">Angriff</option>
            <option value="pulse">Angriff · Puls</option>
          </select>
        </label>
        <div class="col-span-2 flex flex-wrap justify-between gap-x-panel sm:grid sm:gap-y-1">
          <label class="flex min-h-10 items-center gap-1 sm:min-h-7">
            <input v-model="options.metrics" type="checkbox" class="size-4 accent-interactive" />
            Kennzahlen
          </label>
          <label class="flex min-h-10 items-center gap-1 sm:min-h-7">
            <input
              v-model="options.waterShortage"
              type="checkbox"
              class="size-4 accent-interactive"
            />
            Wasserknappheit
          </label>
        </div>
      </div>
    </div>
    <ProtectedLayout v-slot="{ colony }">
      <ColonyOverview
        :colony="colony"
        :water-shortage="options.waterShortage"
        :under-attack="options.lighting !== 'ice'"
        :class="{ 'frosthafen-pulse': options.lighting === 'pulse' }"
      >
        <template #[panoramaSlot]>
          <HoloCard flush>
            <ColonyPanorama :colony="colony" />
          </HoloCard>
        </template>
        <template v-if="route.name === 'game-dashboard'" #resources="{ resources }">
          <HoloCard>
            <div class="mb-tight flex flex-wrap items-baseline justify-between gap-x-tight">
              <strong class="cf-quantity">{{ colony }} · Lager</strong>
              <span class="cf-figure text-muted">Bestand / Kapazität</span>
            </div>
            <ResourcePanel
              :resources="options.count === 12 ? { ...resources, ...extra } : resources"
              :continuous="options.surface === 'continuous'"
            />
            <div
              v-if="options.metrics"
              class="mt-panel grid grid-cols-2 gap-inset border-t border-line pt-panel"
            >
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
          </HoloCard>
        </template>
      </ColonyOverview>
    </ProtectedLayout>
  </div>
</template>
