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
  <div class="resource-panel grid grid-cols-2 gap-2 xl:grid-cols-4">
    <div v-for="(resource, key) in resources" :key="key" class="resource-card gap-2 p-2 sm:p-3">
      <div class="hidden text-cyan-200 sm:block">
        <span v-if="typeof resource.icon === 'string'">{{ resource.icon }}</span>
        <component :is="resource.icon" v-else :size="26" />
      </div>
      <div class="resource-info tabular-nums">
        <h3>{{ resource.name }}</h3>
        <div class="flex flex-wrap items-baseline justify-between gap-x-1">
          <span
            ><strong>{{ resource.stock.toLocaleString('de-DE') }}</strong>
            <span class="text-xs text-slate-400"
              >/ {{ resource.capacity.toLocaleString('de-DE') }}</span
            ></span
          >
          <span
            class="text-xs"
            :class="resource.production.startsWith('-') ? 'text-amber-300' : 'text-cyan-200'"
            >{{ resource.production }}</span
          >
        </div>
        <div class="resource-bar">
          <div
            class="resource-progress bg-cyan-400"
            :style="{ width: Math.min(100, (resource.stock / resource.capacity) * 100) + '%' }"
          ></div>
        </div>
      </div>
    </div>
  </div>
</template>
