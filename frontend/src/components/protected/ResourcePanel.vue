<script setup lang="ts">
import type { Stocks } from './colonyResources'
import ProductionRate from './ProductionRate.vue'

defineProps<{ resources: Stocks }>()
</script>

<template>
  <dl
    aria-label="Ressourcen"
    class="grid grid-cols-2 gap-x-inset gap-y-tight sm:gap-y-inset lg:grid-cols-4"
  >
    <div
      v-for="(resource, key) in resources"
      :key="key"
      class="@container relative grid grid-cols-[1fr_auto] items-center gap-x-1 gap-y-0.5 sm:grid-cols-[auto_1fr_auto] sm:gap-x-tight sm:gap-y-1"
    >
      <dt class="cf-label sm:col-start-2">{{ resource.name }}</dt>
      <dd
        class="hidden text-accent sm:col-start-1 sm:row-span-3 sm:row-start-1 sm:block"
        aria-hidden="true"
      >
        <component :is="resource.icon" :size="26" />
      </dd>
      <dd class="contents">
        <span class="col-span-2 sm:col-start-2">
          <strong class="cf-quantity">{{ resource.stock.toLocaleString('de-DE') }}</strong>
          <span class="cf-figure text-muted">
            / {{ resource.capacity.toLocaleString('de-DE') }}</span
          >
        </span>
        <ProductionRate
          :rate="resource.production"
          class="cf-figure -col-start-2 row-start-1 text-right"
        />
      </dd>
      <dd class="col-span-2 sm:col-start-2">
        <progress
          class="game-meter"
          :aria-label="resource.name"
          :value="resource.stock"
          :max="resource.capacity"
        />
      </dd>
    </div>
  </dl>
</template>

<style scoped>
/* Narrow columns need room for the rate and, on larger screens, the icon. */
@container (width < 12rem) {
  dt {
    text-transform: none;
    letter-spacing: normal;
    overflow-wrap: anywhere;
  }
}

/* Place separators in the column gaps so every reading has the same width. */
dl > :nth-child(even)::before,
dl > :nth-child(4n + 3)::before {
  content: '';
  position: absolute;
  inset-block: 0;
  inset-inline-start: calc(var(--cf-pad) / -2);
  border-inline-start: 1px solid var(--cf-line);
}

@media (width < 64rem) {
  dl > :nth-child(4n + 3)::before {
    content: none;
  }
}
</style>
