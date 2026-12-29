<script setup lang="ts">
import { useRoute } from 'vue-router'
import { TriangleAlert } from '@lucide/vue'
import { resources } from './colonyResources'
import ResourcePanel from './ResourcePanel.vue'
import HoloCard from './holoCard/HoloCard.vue'
import panorama from './frosthafen.svg'

defineProps<{ colony: string }>()
const route = useRoute()

const fleets = [
  ['Nordlicht', '12', 'Frosthafen', 'Im Orbit', '–'],
  ['Polaris', '4', 'Ignis Prime', 'Transport', '00:14:20'],
  ['Horizont', '8', 'Verdant Echo', 'Rückflug', '00:26:15'],
  ['Sternwind', '2', 'Sektor 07', 'Erkundung', '01:08:42'],
]
</script>

<template>
  <div class="space-y-3">
    <header v-if="route.name === 'game-dashboard'" class="cf-panel relative overflow-hidden">
      <img
        :src="panorama"
        alt=""
        class="absolute inset-0 size-full object-cover object-right opacity-40 lg:opacity-100"
      />
      <div
        class="relative px-5 py-9 max-lg:bg-linear-to-r max-lg:from-night/70 max-lg:to-transparent lg:py-12"
      >
        <p class="cf-label">Kolonie · Übersicht</p>
        <h1 class="mt-1 text-3xl font-semibold tracking-tight lg:text-4xl">{{ colony }}</h1>
      </div>
    </header>
    <header v-else class="flex flex-wrap items-baseline justify-between gap-2">
      <h1 class="cf-heading">{{ route.meta.title }}</h1>
      <span class="text-ice">{{ colony }}</span>
    </header>
    <ResourcePanel :resources="resources" />
    <template v-if="route.name === 'game-dashboard'">
      <details class="game-warning">
        <summary class="flex cursor-pointer flex-wrap items-center gap-2">
          <TriangleAlert :size="18" /> Wasser reicht noch 6 Stunden
          <span class="ml-auto underline underline-offset-4">Versorgung prüfen</span>
        </summary>
        <p class="mt-2 text-muted">Zufluss 40/h · Verbrauch 100/h · Fehlmenge 60/h</p>
      </details>
      <div class="grid gap-3 lg:grid-cols-2">
        <HoloCard title="Bauaufträge">
          <div class="flex justify-between gap-2 text-sm">
            <strong>Eisförderanlage</strong><span class="tabular-nums">01:42:08</span>
          </div>
          <progress class="game-meter mt-2" aria-label="Baufortschritt" value="38" max="100" />
          <div class="mt-4 flex flex-wrap justify-between gap-1 border-t border-line pt-3 text-sm">
            Wohnkomplex<span class="text-muted">In Warteschlange</span>
          </div>
        </HoloCard>
        <HoloCard title="Flotten">
          <dl class="grid grid-cols-2 gap-3 text-sm">
            <div>
              <dt class="text-muted">Im Orbit</dt>
              <dd class="text-xl">12 Schiffe</dd>
            </div>
            <div>
              <dt class="text-muted">Unterwegs</dt>
              <dd class="text-xl">14 Schiffe</dd>
            </div>
          </dl>
          <RouterLink class="game-action mt-3" to="/game/fleet">Flotten verwalten →</RouterLink>
        </HoloCard>
      </div>
    </template>
    <HoloCard v-else-if="route.name === 'fleet'" title="Flottenbewegungen">
      <div class="overflow-x-auto">
        <table class="game-table" aria-label="Flottenbewegungen">
          <thead>
            <tr>
              <th
                v-for="title in ['Flotte', 'Schiffe', 'Position / Ziel', 'Auftrag', 'Restzeit']"
                :key="title"
                scope="col"
              >
                {{ title }}
              </th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="row in fleets" :key="row[0]">
              <td v-for="(cell, index) in row" :key="index">{{ cell }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </HoloCard>
    <HoloCard v-else>
      <p class="text-sm">Dieser Bereich ist noch nicht verfügbar.</p>
      <RouterLink class="game-action mt-3" to="/game">Zur Übersicht →</RouterLink>
    </HoloCard>
  </div>
</template>
