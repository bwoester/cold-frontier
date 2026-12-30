<script setup lang="ts">
import type { Component } from 'vue'

defineProps<{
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
  <dl aria-label="Ressourcen" class="grid grid-cols-2 gap-tight xl:grid-cols-4">
    <div
      v-for="(resource, key) in resources"
      :key="key"
      class="cf-inset @container grid items-center gap-x-tight gap-y-1 p-tight sm:grid-cols-[auto_1fr] sm:p-panel"
    >
      <dt class="cf-label sm:col-start-2">{{ resource.name }}</dt>
      <dd
        class="hidden text-accent sm:col-start-1 sm:row-span-3 sm:row-start-1 sm:block"
        aria-hidden="true"
      >
        <span v-if="typeof resource.icon === 'string'">{{ resource.icon }}</span>
        <component :is="resource.icon" v-else :size="26" />
      </dd>
      <!-- Below the width of the longest stock, gap and rate, align all rates on a second row. -->
      <dd
        class="flex flex-wrap items-baseline justify-between gap-x-tight @max-[8.25rem]:flex-col sm:col-start-2"
      >
        <span>
          <strong class="cf-quantity">{{ resource.stock.toLocaleString('de-DE') }}</strong>
          <span class="cf-figure text-muted">
            / {{ resource.capacity.toLocaleString('de-DE') }}</span
          >
        </span>
        <span
          class="cf-figure"
          :class="resource.production.startsWith('-') ? 'text-warning' : 'text-gain'"
        >
          {{ resource.production }}
        </span>
      </dd>
      <dd class="sm:col-start-2">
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
