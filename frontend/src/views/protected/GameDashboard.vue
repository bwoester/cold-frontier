<script setup lang="ts">
import ProtectedLayout from '@/components/protected/ProtectedLayout.vue'
import ColonyOverview from '@/components/protected/ColonyOverview.vue'
</script>

<template>
  <ProtectedLayout v-slot="{ colony }">
    <ColonyOverview :colony="colony" />
  </ProtectedLayout>
</template>
