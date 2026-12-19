<script setup lang="ts">
import { computed, ref } from 'vue'
import { days, presets, startingPlanet } from './examples'
import { mining } from './mining'
import MiningChart from './MiningChart.vue'

const measures = {
  density: 'Ice density',
  perMine: 'Per mine',
  total: 'Total rate',
  gross: 'Gross extracted',
} as const
const metric = ref<keyof typeof measures>('density')
const preset = ref(2)
const planet = ref({ ...startingPlanet })
const additions = ref<number[]>([])
const day = ref(0)
function reset() {
  const example = presets[preset.value]!
  additions.value = [...example.events]
  day.value = example.day
  planet.value = { ...startingPlanet }
  metric.value = example.metric
}
reset()

function add() {
  additions.value.push(Math.min(days, Math.max(0, ...additions.value) + 50))
}

const valid = computed(() => {
  const { initial, floor, rated } = planet.value
  return (
    [initial, floor, rated, ...additions.value].every((n) => Number.isInteger(n) && n > 0) &&
    initial <= 1000000 &&
    floor <= initial &&
    rated <= 1000 &&
    additions.value.every((d) => d <= days)
  )
})
const edited = computed(() => {
  const { initial, floor, rated } = planet.value
  return (
    initial !== startingPlanet.initial ||
    floor !== startingPlanet.floor ||
    rated !== startingPlanet.rated ||
    additions.value.join() !== presets[preset.value]!.events.join()
  )
})

const a = computed(() => mining(planet.value, []))
const b = computed(() => mining(planet.value, additions.value))
const first = computed(() => a.value.at(day.value))
const second = computed(() => b.value.at(day.value))
const values = new Intl.NumberFormat('en', { maximumFractionDigits: 3 })
function format(value: number) {
  return value > 0 && value < 0.001 ? '<0.001' : values.format(value)
}

const insight = computed(() => {
  const now = second.value
  const prior = b.value.at(day.value, true)
  const messages = []
  if (now.count > prior.count) {
    messages.push(
      `B’s total rises from ${format(prior.total)} to ${format(now.total)} ice/h. Each new mine starts at the current density.`,
    )
  } else if (now.count === 1) {
    messages.push(
      'Both mines have worked for the same time at the same capacity. Their curves overlap.',
    )
  }
  if (now.perMine < first.value.perMine) {
    messages.push(
      `B drew down its reserve faster. At ${format(now.density)}% density each mine produces ${format(now.perMine)} ice/h, compared with ${format(first.value.perMine)} ice/h at ${format(first.value.density)}% on A.`,
    )
  }
  if (now.total < first.value.total) {
    messages.push(
      'In this example B has extracted more ice overall, even though its mines currently produce less per hour together.',
    )
  }
  if (now.atFloor) {
    messages.push(
      `${first.value.atFloor ? 'Both planets have' : 'B has'} reached the floor. Density stops falling, so each supplied mine keeps producing ${format(now.perMine)} ice/h.`,
    )
  }
  return messages.join(' ')
})
</script>

<template>
  <section class="ice-lab" aria-label="Ice mining comparison">
    <div class="masthead">
      <strong>Why does each mine produce less ice over time?</strong>
      <span>{{ edited ? 'Custom exploration' : 'Illustrative plan' }}</span>
    </div>
    <p>
      All mines on a planet tap the same deposit. Adding mines raises total output immediately and
      drains the reserve faster. As density falls, each mine produces less ice per hour until
      density reaches its minimum.
    </p>
    <p class="note">These curves are illustrative. Actual game yields and dates may differ.</p>
    <div class="controls">
      <select v-model="preset" aria-label="Expansion preset for planet B" @change="reset">
        <option v-for="(plan, i) in presets" :key="plan.title" :value="i">{{ plan.title }}</option>
      </select>
      <button type="button" @click="reset">Reset</button>
    </div>
    <details>
      <summary>Edit plan &amp; deposit</summary>
      <p>
        Each planet starts with one mine. Add one mine per activation on B. Equal days start
        together.
      </p>
      <div v-for="(_, i) in additions" :key="i" class="event">
        <label
          >Mine {{ i + 2 }} · day
          <input v-model.number="additions[i]" type="number" min="1" :max="days" required
        /></label>
        <button
          type="button"
          :aria-label="'Remove mine ' + (i + 2)"
          @click="additions.splice(i, 1)"
        >
          Remove
        </button>
      </div>
      <button type="button" :disabled="!valid" @click="add">+ Add mine</button>
      <p>
        Starting planets begin at 30% ice density. The example settings below apply to both planets.
      </p>
      <div class="parameters">
        <label
          >Deposit (ice)<input
            v-model.number="planet.initial"
            type="number"
            min="1"
            max="1000000"
            required
        /></label>
        <label
          >Floor reserve (ice)<input
            v-model.number="planet.floor"
            type="number"
            min="1"
            :max="planet.initial"
            required
        /></label>
        <label
          >Rated ice/h per mine<input
            v-model.number="planet.rated"
            type="number"
            min="1"
            max="1000"
            required
        /></label>
      </div>
      <p v-if="valid">
        At the start, {{ planet.rated }} × 30% gives
        {{ format(planet.rated * planet.density) }} ice/h per mine.
      </p>
    </details>
    <p v-if="!valid" role="alert">
      Use positive whole numbers. Choose days 1–365, a deposit up to 1,000,000 ice, a floor no
      larger than the deposit and a rated capacity up to 1,000 ice/h.
    </p>
    <template v-else>
      <div class="heading">
        <strong
          >{{ measures[metric] }} ·
          {{ metric === 'density' ? '%' : metric === 'gross' ? 'ice' : 'ice/h' }}</strong
        >
        <div class="legend">
          <span class="a"
            >A · 1 mine <b>{{ format(first[metric]) }}</b></span
          >
          <span class="b"
            >B · {{ second.count }} {{ second.count === 1 ? 'mine' : 'mines' }}
            <b>{{ format(second[metric]) }}</b></span
          >
        </div>
      </div>
      <MiningChart :a="a" :b="b" :day="day" :metric="metric" @select="day = $event" />
      <label class="time"
        >Day {{ format(day) }}
        <input
          :value="Math.round(day)"
          @input="day = ($event.target as HTMLInputElement).valueAsNumber"
          type="range"
          min="0"
          :max="days"
          aria-label="Selected day"
          :aria-valuetext="'Day ' + format(day)"
        />
      </label>
      <div class="markers" role="group" aria-label="Jump to an activation or the minimum density">
        <button v-for="t in new Set(b.events)" :key="t" type="button" @click="day = t">
          + Day {{ t }}
        </button>
        <template v-for="(plan, i) in [a, b]" :key="i">
          <button
            type="button"
            :class="i ? 'b' : 'a'"
            :disabled="plan.floorDay > days"
            @click="day = plan.floorDay"
          >
            ◇ {{ i ? 'B' : 'A' }} floor
            {{ plan.floorDay > days ? 'after 365' : '· ' + format(plan.floorDay) }}
          </button>
        </template>
      </div>
      <p class="insight" aria-live="polite">{{ insight }}</p>
      <table>
        <caption>
          Choose a measure to plot it for both planets.
        </caption>
        <thead>
          <tr>
            <th>Day {{ format(day) }}</th>
            <th class="a">Planet A</th>
            <th class="b">Planet B</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="(title, key) in measures" :key="key" :class="{ selected: metric === key }">
            <th scope="row">
              <button type="button" :aria-pressed="metric === key" @click="metric = key">
                {{ title }}
              </button>
            </th>
            <td v-for="(point, i) in [first, second]" :key="i">
              {{ format(point[key]) }}{{ key === 'density' ? '%' : '' }}
            </td>
          </tr>
          <tr>
            <th scope="row">Reserve</th>
            <td>{{ format(first.reserve) }}</td>
            <td>{{ format(second.reserve) }}</td>
          </tr>
        </tbody>
      </table>
      <p class="note">
        Rates in ice/h. Gross extraction includes fractions. Only whole ice can enter stock. The
        reserve stops shrinking at {{ format(a.at(a.floorDay).density) }}% density.
      </p>
    </template>
  </section>
</template>

<style scoped src="./ice.css"></style>
