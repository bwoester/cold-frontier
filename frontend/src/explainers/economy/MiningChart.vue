<script setup lang="ts">
import { computed } from 'vue'
import { days } from './examples'
import { sample, type Operation } from './mining'

const props = defineProps<{
  a: Operation
  b: Operation
  metric: 'total' | 'perMine' | 'density' | 'gross'
  day: number
}>()
const emit = defineEmits<{ select: [day: number] }>()

const series = computed(() => [props.a, props.b].map((plan) => sample(plan, days, days * 2)))
const peak = computed(() => Math.max(...series.value.flat().map((p) => p[props.metric])))
const left = (day: number) => (day / days) * 100 + '%'
const height = (value: number) => (value / peak.value) * 100
const lines = computed(() =>
  series.value.map((points) =>
    points.map((p) => p.day + ',' + (100 - height(p[props.metric]))).join(' '),
  ),
)
const tick = new Intl.NumberFormat('en', { notation: 'compact', maximumSignificantDigits: 3 })

function select(event: PointerEvent) {
  const box = (event.currentTarget as HTMLElement).getBoundingClientRect()
  emit(
    'select',
    Math.max(0, Math.min(days, Math.round(((event.clientX - box.left) / box.width) * days))),
  )
}
</script>

<template>
  <!-- The slider and comparison table provide the equivalent keyboard and text view. -->
  <div
    class="plot"
    aria-hidden="true"
    @pointerdown="select"
    @pointermove="$event.buttons === 1 && select($event)"
  >
    <div v-for="i in [0, 1, 2, 3, 4]" :key="i" class="gridline" :style="{ bottom: i * 25 + '%' }">
      <span>{{ tick.format((peak * i) / 4) }}</span>
    </div>
    <div v-for="t in [0, 90, 180, 270, days]" :key="t" class="tick" :style="{ left: left(t) }">
      {{ t }}
    </div>
    <div v-for="t in new Set(b.events)" :key="t" class="activation" :style="{ left: left(t) }">
      +
    </div>
    <svg :viewBox="`0 0 ${days} 100`" preserveAspectRatio="none">
      <polyline :points="lines[1]" stroke="var(--ice)" />
      <polyline :points="lines[0]" stroke="var(--gold)" stroke-dasharray="6 5" />
    </svg>
    <div class="cursor" :style="{ left: left(day) }"></div>
    <template v-for="(plan, i) in [a, b]" :key="i">
      <span
        v-if="plan.floorDay <= days"
        class="point threshold"
        :class="i ? 'b' : 'a'"
        :style="{ left: left(plan.floorDay), bottom: height(plan.at(plan.floorDay)[metric]) + '%' }"
      ></span>
      <span
        class="point"
        :class="i ? 'b' : 'a'"
        :style="{ left: left(day), bottom: height(plan.at(day)[metric]) + '%' }"
      ></span>
    </template>
  </div>
</template>

<style scoped>
.plot {
  position: relative;
  height: clamp(9rem, 27cqi, 13rem);
  margin: 1.8rem 1rem 2rem 2.8rem;
  color: #b7cde4;
  font-size: 0.78rem;
  cursor: crosshair;
  touch-action: pan-y;
  user-select: none;
  white-space: nowrap;
}
.gridline,
.tick,
.cursor,
.activation,
svg,
.point {
  position: absolute;
}
.gridline {
  width: 100%;
  border-top: 1px solid #2b4560;
}
.gridline span {
  position: absolute;
  right: calc(100% + 0.55rem);
  transform: translateY(-55%);
}
.tick {
  top: calc(100% + 0.35rem);
  transform: translateX(-50%);
}
.cursor,
.activation {
  height: 100%;
  border-left: 1px solid #d6ebffbd;
}
.activation {
  border-left: 1px dashed #75b7d4;
  color: var(--ice);
  font-size: 1.1rem;
  text-indent: -0.34em;
  line-height: 0;
  top: -0.75rem;
  height: calc(100% + 0.75rem);
}
svg {
  inset: 0;
  width: 100%;
  height: 100%;
  overflow: visible;
}
polyline {
  fill: none;
  stroke-width: 2.6;
  vector-effect: non-scaling-stroke;
  stroke-linejoin: round;
}
.point {
  transform: translate(-50%, 50%);
  width: 0.8rem;
  height: 0.8rem;
  border-radius: 50%;
  background: currentColor;
  border: 2px solid #0b1c31;
}
.threshold {
  border-radius: 0;
  transform: translate(-50%, 50%) rotate(45deg);
  width: 0.65rem;
  height: 0.65rem;
  border: 2px solid currentColor;
  background: #0b1c31;
}
.a {
  color: var(--gold);
}
.b {
  color: var(--ice);
}
</style>
