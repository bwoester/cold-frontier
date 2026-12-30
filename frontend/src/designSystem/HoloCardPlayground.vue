<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { RotateCcw } from '@lucide/vue'
import StarsBackground from '../components/StarsBackground.vue'
import { resources } from '../components/protected/colonyResources'
import HoloCard from '../components/protected/holoCard/HoloCard.vue'
import '../components/protected/ColonyOverview.stories.css'

const props = defineProps<{
  title: string
  accent: string
  light: 'Ice' | 'Attack' | 'Custom'
  custom?: string
  strength: number
  scanlines: boolean
  pulse: boolean
  period?: number
  backdrop: 'Sterne' | 'Neutral'
  padding: 'Auto' | 'tight' | 'gap' | 'pad'
}>()
defineEmits<{ reset: [] }>()

const lighting = computed(() => ({
  '--cf-holo-light': { Ice: 'var(--cf-ice)', Attack: 'var(--cf-attack)', Custom: props.custom }[
    props.light
  ],
  '--cf-holo-strength': props.strength + '%',
  '--pulse-period': props.period && props.period + 's',
}))
const display = computed(() => ({
  title: props.title,
  accent: props.accent,
  style: {
    backgroundImage: props.scanlines ? undefined : 'none',
    padding: props.padding === 'Auto' ? undefined : 'var(--cf-' + props.padding + ')',
  },
}))
const samples = [
  { label: 'Gemeinsame Beleuchtung', readings: [resources.water, resources.ice], shared: true },
  { label: 'Referenz · Standard', readings: [resources.water], shared: false },
]
const canvas = ref<HTMLElement>()
const values = ref<string[][]>([])

// Read the card's resolved fallbacks as well as inherited values, including the reference.
function measure() {
  values.value = Array.from(canvas.value!.querySelectorAll('section'), (group) =>
    Array.from(group.querySelectorAll('.holo-card'), (card) => {
      const css = getComputedStyle(card)
      return [
        css.getPropertyValue('--holo-light'),
        css.getPropertyValue('--holo-strength'),
        css.paddingTop,
      ].join(' · ')
    }),
  )
}
onMounted(measure)
watch(props, measure, { flush: 'post' })
</script>

<template>
  <main lang="de" class="relative isolate min-h-screen p-inset sm:p-6">
    <StarsBackground v-if="backdrop === 'Sterne'" />
    <div class="mx-auto max-w-6xl">
      <header class="flex flex-wrap items-center justify-between gap-tight">
        <h1 class="cf-heading">HoloCard Playground</h1>
        <button type="button" class="game-action min-h-11 cursor-pointer" @click="$emit('reset')">
          <RotateCcw :size="16" aria-hidden="true" /> Zurücksetzen
        </button>
      </header>
      <p class="cf-compact mt-tight text-muted">
        Über Controls änderst du das Licht für Wasser und Eis. Die Referenz zeigt dieselben
        Wasserwerte im Standardlicht.
      </p>
      <div ref="canvas" class="mt-6 grid gap-6 lg:grid-cols-3">
        <section
          v-for="(group, index) in samples"
          :key="group.label"
          class="grid content-start gap-inset"
          :class="{
            'holo-pulse': group.shared && pulse,
            'sm:grid-cols-2 lg:col-span-2': group.shared,
          }"
          :style="group.shared ? lighting : undefined"
        >
          <h2 class="cf-label col-span-full">{{ group.label }}</h2>
          <div v-for="(item, i) in group.readings" :key="item.name" class="min-w-0">
            <HoloCard class="wrap-anywhere" v-bind="group.shared ? display : {}">
              <div class="flex items-center gap-tight">
                <component :is="item.icon" aria-hidden="true" class="text-accent" :size="22" />
                <strong>{{ item.name }}</strong>
                <span
                  class="ml-auto cf-compact"
                  :class="item.production.startsWith('-') ? 'text-warning' : 'text-gain'"
                  >{{ item.production }}</span
                >
              </div>
              <p class="mt-tight">
                <span class="cf-heading">{{ item.stock.toLocaleString('de-DE') }}</span>
                <span class="cf-compact text-muted">
                  / {{ item.capacity.toLocaleString('de-DE') }}</span
                >
              </p>
              <progress
                class="game-meter mt-tight"
                :aria-label="item.name"
                :value="item.stock"
                :max="item.capacity"
              />
              <details class="mt-inset border-t border-line pt-panel">
                <summary class="game-action cursor-pointer">Freie Kapazität</summary>
                <p class="mt-tight cf-compact">
                  {{ (item.capacity - item.stock).toLocaleString('de-DE') }} Einheiten frei
                </p>
              </details>
            </HoloCard>
            <output class="mt-panel block text-center font-mono text-sm wrap-anywhere">{{
              values[index]?.[i]
            }}</output>
          </div>
        </section>
      </div>
      <div class="mt-6 space-y-tight border-t border-line pt-inset cf-compact text-muted">
        <p class="flex flex-wrap gap-x-inset">
          <span>Licht <code>--cf-holo-light</code></span>
          <span>Stärke <code>--cf-holo-strength</code></span>
          <span>Innenabstand in Pixeln</span>
        </p>
        <p>
          Rahmen, Schrift, Symbole, Balken und Aktionen übernehmen die Lichtfarbe. Die Raten für
          Verbrauch und Zuwachs sowie der weiße Tastaturfokus behalten ihre eigenen Farben.
        </p>
      </div>
    </div>
  </main>
</template>
