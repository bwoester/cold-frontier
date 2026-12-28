<script setup lang="ts">
import { ref } from 'vue'
import { navigationGroups, planets } from './gameNavigationData'
import HoloCard from './holoCard/HoloCard.vue'

defineProps<{ columns: 1 | 2 }>()
const colony = ref(planets[0])
</script>

<template>
  <aside class="w-full max-w-72">
    <HoloCard title="Cold Frontier">
      <label class="block text-xs tracking-widest text-cyan-200 uppercase">
        Active colony
        <select
          v-model="colony"
          class="mt-2 block w-full rounded-lg border border-cyan-300/30 bg-slate-900 p-2 text-sm tracking-normal text-light focus-visible:outline-cyan-200"
        >
          <option v-for="planet in planets" :key="planet.id" :value="planet">
            {{ planet.name }} · {{ planet.type }}
          </option>
        </select>
      </label>
      <nav aria-label="Game" class="mt-5 space-y-4">
        <section v-for="group in navigationGroups" :key="group.title">
          <h2 class="mb-1 flex items-center gap-3 text-xs tracking-widest text-cyan-200">
            {{ group.title }}
            <span class="grow border-t border-cyan-300/20"></span>
          </h2>
          <div class="grid gap-x-1" :class="{ 'grid-cols-2': columns === 2 }">
            <RouterLink
              v-for="link in group.links"
              :key="link.route"
              v-tooltip="link.description"
              :to="link.route"
              class="nav-link focus-visible:outline-cyan-200"
              exact-active-class="bg-cyan-300/15 font-semibold text-cyan-100 inset-ring inset-ring-cyan-300/40"
            >
              {{ link.text }}
            </RouterLink>
          </div>
        </section>
      </nav>
      <div class="mt-3 border-t border-cyan-300/20 pt-2">
        <RouterLink to="/logout" class="nav-link text-slate-300 focus-visible:outline-cyan-200">
          Disconnect
        </RouterLink>
      </div>
    </HoloCard>
  </aside>
</template>
