<script setup lang="ts">
import { Droplet, Snowflake, Mountain, Gem, TriangleAlert } from '@lucide/vue'
import ResourcePanel from './ResourcePanel.vue'
import HoloCard from './holoCard/HoloCard.vue'
import panorama from './frosthafen.svg'

defineProps<{ colony: string; page: string }>()
const resources = {
  water: { name: 'Wasser', stock: 360, production: '-60/h', capacity: 1200, icon: Droplet },
  ice: { name: 'Eis', stock: 4820, production: '+120/h', capacity: 8000, icon: Snowflake },
  iron: { name: 'Eisen', stock: 1240, production: '+80/h', capacity: 3000, icon: Mountain },
  silicon: { name: 'Silizium', stock: 790, production: '+15/h', capacity: 1500, icon: Gem },
}
const fleets = [
  ['Nordlicht', '12', 'Frosthafen', 'Im Orbit', '–'],
  ['Polaris', '4', 'Ignis Prime', 'Transport', '00:14:20'],
  ['Horizont', '8', 'Verdant Echo', 'Rückflug', '00:26:15'],
  ['Sternwind', '2', 'Sektor 07', 'Erkundung', '01:08:42'],
]
</script>

<template>
  <div class="space-y-3">
    <header
      v-if="page === 'Übersicht'"
      class="relative overflow-hidden rounded-xl border border-cyan-300/25 bg-slate-950"
    >
      <img
        :src="panorama"
        alt=""
        class="absolute inset-0 size-full object-cover object-right opacity-40 lg:opacity-100"
      />
      <div class="relative px-5 py-9 lg:py-12">
        <p class="text-xs tracking-widest text-cyan-100 uppercase">Kolonie · Übersicht</p>
        <h1 class="mt-1 text-3xl font-semibold tracking-tight lg:text-4xl">{{ colony }}</h1>
      </div>
    </header>
    <header v-else class="flex flex-wrap items-baseline justify-between gap-2">
      <h1 class="text-xl font-semibold">{{ page }}</h1>
      <span class="text-cyan-200">{{ colony }}</span>
    </header>
    <ResourcePanel :resources="resources" />
    <template v-if="page === 'Übersicht'">
      <details
        class="rounded-lg border border-amber-300/50 bg-amber-400/5 px-4 py-3 text-sm text-amber-200"
      >
        <summary class="flex cursor-pointer flex-wrap items-center gap-2">
          <TriangleAlert :size="18" /> Wasser reicht noch 6 Stunden
          <span class="ml-auto underline underline-offset-4">Versorgung prüfen</span>
        </summary>
        <p class="mt-2 text-slate-200">Zufluss 40/h · Verbrauch 100/h · Fehlmenge 60/h</p>
      </details>
      <div class="grid gap-3 lg:grid-cols-2">
        <HoloCard title="Bauaufträge">
          <div class="flex justify-between gap-2 text-sm">
            <strong>Eisförderanlage</strong><span class="tabular-nums">01:42:08</span>
          </div>
          <div
            class="resource-bar mt-2"
            role="progressbar"
            aria-label="Baufortschritt"
            aria-valuenow="38"
          >
            <div class="resource-progress w-[38%] bg-cyan-300"></div>
          </div>
          <div
            class="mt-4 flex flex-wrap justify-between gap-1 border-t border-cyan-300/20 pt-3 text-sm"
          >
            Wohnkomplex<span class="text-blue-200">In Warteschlange</span>
          </div>
        </HoloCard>
        <HoloCard title="Flotten">
          <dl class="grid grid-cols-2 gap-3 text-sm">
            <div>
              <dt class="text-blue-200">Im Orbit</dt>
              <dd class="text-xl">12 Schiffe</dd>
            </div>
            <div>
              <dt class="text-blue-200">Unterwegs</dt>
              <dd class="text-xl">14 Schiffe</dd>
            </div>
          </dl>
          <RouterLink class="nav-link mt-3 bg-cyan-400/10 text-cyan-200" to="/game/fleet"
            >Flotten verwalten →</RouterLink
          >
        </HoloCard>
      </div>
    </template>
    <HoloCard v-else-if="page === 'Flotten'" title="Flottenbewegungen">
      <div class="overflow-x-auto">
        <table class="w-full text-left text-sm whitespace-nowrap tabular-nums">
          <thead class="text-cyan-200">
            <tr>
              <th
                v-for="title in ['Flotte', 'Schiffe', 'Position / Ziel', 'Auftrag', 'Restzeit']"
                :key="title"
                class="p-2"
              >
                {{ title }}
              </th>
            </tr>
          </thead>
          <tbody>
            <tr
              v-for="row in fleets"
              :key="row[0]"
              class="border-t border-cyan-300/15 hover:bg-cyan-300/5"
            >
              <td v-for="(cell, index) in row" :key="index" class="p-2">{{ cell }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </HoloCard>
    <HoloCard v-else>
      <p class="text-sm">In dieser Studie sind Übersicht und Flotten ausgearbeitet.</p>
      <RouterLink class="nav-link" to="/game">Zur Übersicht →</RouterLink>
    </HoloCard>
  </div>
</template>
