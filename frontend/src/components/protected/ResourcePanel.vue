<script setup lang="ts">
import type { Component } from 'vue'

defineProps<{
  continuous?: boolean
  resources: Record<
    string,
    {
      name: string
      stock: number
      capacity: number
      production: string
      icon: string | Component
    }
  >
}>()
</script>

<template>
  <dl
    aria-label="Ressourcen"
    class="grid grid-cols-2"
    :class="
      continuous
        ? 'continuous gap-x-inset gap-y-tight sm:gap-y-inset lg:grid-cols-4'
        : 'gap-tight xl:grid-cols-4'
    "
  >
    <div
      v-for="(resource, key) in resources"
      :key="key"
      class="@container grid items-center"
      :class="
        continuous
          ? 'relative grid-cols-[1fr_auto] gap-x-1 gap-y-0.5 sm:grid-cols-[auto_1fr_auto] sm:gap-x-tight sm:gap-y-1'
          : 'cf-inset gap-x-tight gap-y-1 p-tight sm:grid-cols-[auto_1fr] sm:p-panel'
      "
    >
      <dt class="cf-label sm:col-start-2">{{ resource.name }}</dt>
      <dd
        class="hidden text-accent sm:col-start-1 sm:row-span-3 sm:row-start-1 sm:block"
        aria-hidden="true"
      >
        <span v-if="typeof resource.icon === 'string'">{{ resource.icon }}</span>
        <component :is="resource.icon" v-else :size="26" />
      </dd>
      <!-- Align rates with labels on the continuous surface. In narrow insets, give every rate its own row. -->
      <dd
        :class="
          continuous
            ? 'contents'
            : 'flex flex-wrap items-baseline justify-between gap-x-tight @max-[8.25rem]:flex-col sm:col-start-2'
        "
      >
        <span :class="{ 'col-span-2 sm:col-start-2': continuous }">
          <strong class="cf-quantity">{{ resource.stock.toLocaleString('de-DE') }}</strong>
          <span class="cf-figure text-muted">
            / {{ resource.capacity.toLocaleString('de-DE') }}</span
          >
        </span>
        <span
          class="cf-figure"
          :class="[
            resource.production.startsWith('-') ? 'text-warning' : 'text-gain',
            { '-col-start-2 row-start-1 text-right': continuous },
          ]"
        >
          {{ resource.production }}
        </span>
      </dd>
      <dd class="sm:col-start-2" :class="{ 'col-span-2': continuous }">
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
  .continuous dt {
    text-transform: none;
    letter-spacing: normal;
    overflow-wrap: anywhere;
  }
}

/* Place separators in the column gaps so every reading has the same width. */
.continuous > :nth-child(even)::before,
.continuous > :nth-child(4n + 3)::before {
  content: '';
  position: absolute;
  inset-block: 0;
  inset-inline-start: calc(var(--cf-pad) / -2);
  border-inline-start: 1px solid var(--cf-line);
}

@media (width < 64rem) {
  .continuous > :nth-child(4n + 3)::before {
    content: none;
  }
}
</style>
