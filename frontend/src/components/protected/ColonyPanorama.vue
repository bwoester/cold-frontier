<script setup lang="ts">
import panorama from './frosthafen.svg'

defineProps<{ colony: string }>()
</script>

<template>
  <header class="relative overflow-hidden">
    <div class="cf-illustration absolute inset-0">
      <img
        :src="panorama"
        alt=""
        class="size-full object-cover object-[70%_center] sm:object-right"
      />
    </div>
    <div
      class="relative px-5 py-9 max-xl:bg-linear-to-r max-xl:from-night/90 max-xl:via-night/75 max-xl:via-[11rem] max-xl:to-transparent max-xl:to-[20rem] lg:to-[28rem] lg:py-12"
    >
      <p class="cf-label">Kolonie · Übersicht</p>
      <h1 class="cf-title mt-1 wrap-anywhere">{{ colony }}</h1>
    </div>
  </header>
</template>
