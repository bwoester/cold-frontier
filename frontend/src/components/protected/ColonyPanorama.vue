<script setup lang="ts">
import panorama from './frosthafen.svg'

defineProps<{ colony: string }>()
</script>

<template>
  <header class="relative overflow-hidden">
    <img
      :src="panorama"
      alt=""
      class="absolute inset-0 size-full object-cover object-right opacity-40 lg:opacity-100"
    />
    <div
      class="relative px-5 py-9 max-lg:bg-linear-to-r max-lg:from-night/70 max-lg:to-transparent lg:py-12"
    >
      <p class="cf-label">Kolonie · Übersicht</p>
      <h1 class="cf-title mt-1">{{ colony }}</h1>
    </div>
  </header>
</template>
