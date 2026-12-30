<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { TriangleAlert } from '@lucide/vue'
import { normalSupply, resources, type Stocks } from './colonyResources'
import AttackAlarm from './AttackAlarm.vue'
import ResourcePanel from './ResourcePanel.vue'
import HoloCard from './holoCard/HoloCard.vue'
import ColonyPanorama from './ColonyPanorama.vue'

const props = withDefaults(
  defineProps<{
    colony: string
    waterShortage?: boolean
    underAttack?: boolean
    pulse?: boolean
    stocks?: Stocks
  }>(),
  {
    waterShortage: true,
  },
)
const route = useRoute()
const overview = computed(() => route.name === 'game-dashboard')
const supply = computed(() => (props.waterShortage ? resources : normalSupply))

const fleets = [
  ['Nordlicht', '12', 'Frosthafen', 'Im Orbit', '–'],
  ['Polaris', '4', 'Ignis Prime', 'Transport', '00:14:20'],
  ['Horizont', '8', 'Verdant Echo', 'Rückflug', '00:26:15'],
  ['Sternwind', '2', 'Sektor 07', 'Erkundung', '01:08:42'],
]
</script>

<template>
  <div
    :class="[
      overview ? 'space-y-inset' : 'space-y-panel',
      {
        'emergency-light': overview && underAttack,
        'holo-pulse': overview && underAttack && pulse,
      },
    ]"
  >
    <template v-if="overview">
      <AttackAlarm v-if="underAttack" :colony="colony" />
      <HoloCard>
        <div class="mb-tight flex flex-wrap items-baseline justify-between gap-x-tight">
          <strong class="cf-quantity">{{ colony }} · Lager</strong>
          <span class="cf-figure text-muted">Bestand / Kapazität</span>
        </div>
        <ResourcePanel :resources="stocks ?? supply" continuous />
        <slot name="indicators" />
      </HoloCard>
      <details v-if="waterShortage" class="game-warning">
        <summary class="flex cursor-pointer flex-wrap items-center gap-tight">
          <TriangleAlert :size="18" aria-hidden="true" />
          <span>Wasser reicht noch 6 Stunden</span>
          <span class="ml-auto underline underline-offset-4">Versorgung prüfen</span>
        </summary>
        <p class="mt-tight text-muted">Zufluss 40/h · Verbrauch 100/h · Fehlmenge 60/h</p>
      </details>
      <HoloCard flush>
        <ColonyPanorama :colony="colony" />
      </HoloCard>
      <div class="grid gap-inset lg:grid-cols-2">
        <HoloCard title="Bauaufträge">
          <div class="flex flex-wrap justify-between gap-tight">
            <strong>Eisförderanlage</strong><span>01:42:08</span>
          </div>
          <progress class="game-meter mt-tight" aria-label="Baufortschritt" value="38" max="100" />
          <div
            class="mt-inset flex flex-wrap justify-between gap-1 border-t border-line pt-panel cf-compact"
          >
            Wohnkomplex<span class="text-muted">In Warteschlange</span>
          </div>
        </HoloCard>
        <HoloCard title="Flotten">
          <dl class="@container grid grid-cols-2 gap-panel cf-heading">
            <div>
              <dt class="cf-compact text-muted">Im Orbit</dt>
              <dd class="@max-2xs:text-xl">12 Schiffe</dd>
            </div>
            <div>
              <dt class="cf-compact text-muted">Unterwegs</dt>
              <dd class="@max-2xs:text-xl">14 Schiffe</dd>
            </div>
          </dl>
          <RouterLink class="game-action mt-panel" to="/game/fleet">Flotten verwalten →</RouterLink>
        </HoloCard>
      </div>
    </template>
    <template v-else>
      <header class="flex flex-wrap items-baseline justify-between gap-tight">
        <h1 class="cf-heading">{{ route.meta.title }}</h1>
        <span class="text-ice">{{ colony }}</span>
      </header>
      <ResourcePanel :resources="supply" />
      <HoloCard v-if="route.name === 'fleet'" title="Flottenbewegungen">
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
        <p class="cf-compact">Dieser Bereich ist noch nicht verfügbar.</p>
        <RouterLink class="game-action mt-panel" to="/game">Zur Übersicht →</RouterLink>
      </HoloCard>
    </template>
  </div>
</template>

<style scoped>
.emergency-light {
  --cf-holo-light: var(--cf-attack);
  --cf-holo-strength: 100%;
}
</style>
