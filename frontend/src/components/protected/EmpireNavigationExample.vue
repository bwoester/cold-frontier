<script setup lang="ts">
import { computed } from 'vue'
import ColonyNavigation from './ColonyNavigation.vue'
import ColonyOverview from './ColonyOverview.vue'
import ProtectedLayout from './ProtectedLayout.vue'
import { colonies } from './gameNavigationData'
import HoloCard from './holoCard/HoloCard.vue'

// Storybook only. Targets retain their identity when the player changes colony or route.
const { underAttack, ignis, pulse } = defineProps<{
  underAttack?: boolean
  ignis?: boolean
  pulse?: boolean
}>()
const targets = computed(() => {
  const names: string[] = []
  if (underAttack) names.push(colonies[0])
  if (ignis) names.push(colonies[1])
  return names
})

function light(alarm: boolean) {
  return { 'emergency-light': alarm, 'holo-pulse': alarm && pulse }
}
</script>

<template>
  <ProtectedLayout class="nav-review nav-holo">
    <template #navigation="{ colony, select }">
      <div class="empire" :class="light(targets.length > 0)">
        <HoloCard>
          <ColonyNavigation :model-value="colony" @update:model-value="select">
            <template #status>
              <span role="status" class="block cf-figure text-balance text-foreground normal-case">
                <template v-if="targets.length">Angriff auf {{ targets.join(' und ') }}</template>
              </span>
            </template>
            <template #option="{ colony: name }">
              {{ name }}{{ targets.includes(name) ? ' · Angriff' : '' }}
            </template>
          </ColonyNavigation>
        </HoloCard>
      </div>
    </template>
    <template #default="{ colony }">
      <ColonyOverview :colony="colony" :class="light(targets.includes(colony))" />
    </template>
  </ProtectedLayout>
</template>
