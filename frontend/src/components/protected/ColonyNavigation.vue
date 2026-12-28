<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  House,
  Factory,
  FlaskConical,
  ArrowLeftRight,
  ChartColumn,
  Rocket,
  Shield,
  Send,
  Crosshair,
  Orbit,
  Mail,
  User,
  Users,
  Snowflake,
  LogOut,
  Menu,
  X,
} from '@lucide/vue'
import { navigationGroups, planets } from './gameNavigationData'
import HoloCard from './holoCard/HoloCard.vue'

defineProps<{ variant: 'IceWars Modern' | 'Cold Frontier'; alternating: boolean }>()
const colonies = ['Frosthafen', ...planets.slice(1).map((planet) => planet.name)]
const colony = ref(colonies[0])
const open = ref(false)
const router = useRouter()
const route = useRoute()
onMounted(() => router.replace('/game'))

const destinations = {
  Overview: ['Übersicht', House],
  Buildings: ['Gebäude', Factory],
  Research: ['Forschung', FlaskConical],
  Trade: ['Handel', ArrowLeftRight],
  Economy: ['Wirtschaft', ChartColumn],
  Shipyard: ['Schiffbau', Rocket],
  Defense: ['Verteidigung', Shield],
  Fleet: ['Flotten', Send],
  Simulator: ['Simulator', Crosshair],
  Universe: ['Universum', Orbit],
  Messages: ['Nachrichten', Mail],
  Profile: ['Profil', User],
  Alliance: ['Allianzen', Users],
} as const
const groups = navigationGroups.map((group) => ({
  right: group.alignment === 'right',
  links: group.links.map((link) => {
    const [label, icon] = destinations[link.text]
    return { label, icon, route: link.route }
  }),
}))
const links = groups.flatMap((group) => group.links)
const page = computed(() => links.find((link) => link.route === route.path)?.label ?? 'Abmelden')
</script>

<template>
  <div :class="$slots.default ? 'w-full md:flex' : 'w-60 max-w-full'">
    <aside
      class="shrink-0"
      :class="[
        $slots.default && 'md:w-56',
        variant === 'Cold Frontier' ? 'border-cyan-300/25 bg-slate-950/60 p-2 md:border-r' : 'p-2',
      ]"
    >
      <component :is="variant === 'IceWars Modern' ? HoloCard : 'div'">
        <header class="flex items-center justify-between gap-2 px-1 py-2">
          <div class="flex items-center gap-2 text-sm font-bold tracking-widest uppercase">
            <Snowflake class="text-cyan-300" />Cold Frontier
          </div>
          <button
            v-if="$slots.default"
            class="p-1 md:hidden"
            aria-label="Spielmenü"
            :aria-expanded="open"
            @click="open = !open"
          >
            <component :is="open ? X : Menu" />
          </button>
        </header>
        <div :class="$slots.default && !open && 'hidden md:block'">
          <select
            v-model="colony"
            aria-label="Kolonie"
            class="my-2 w-full rounded-md border border-cyan-300/30 bg-slate-900 p-2 text-sm text-cyan-100"
          >
            <option v-for="name in colonies" :key="name">{{ name }}</option>
          </select>
          <nav aria-label="Spiel">
            <div
              v-for="(group, index) in groups"
              :key="index"
              class="my-2"
              :class="[
                variant === 'IceWars Modern'
                  ? 'rounded-lg bg-blue-400/5 py-1'
                  : 'border-t border-cyan-300/20 pt-2',
                variant === 'IceWars Modern' &&
                  (alternating && group.right
                    ? 'ml-3 border-r-2 border-cyan-300/50'
                    : 'mr-3 border-l-2 border-cyan-300/50'),
              ]"
            >
              <RouterLink
                v-for="link in group.links"
                :key="link.route"
                :to="link.route"
                class="nav-link gap-2.5 px-2 font-medium focus-visible:outline-cyan-200"
                :class="[
                  route.path !== link.route && 'text-slate-100',
                  alternating && group.right && 'flex-row-reverse',
                  variant === 'Cold Frontier' && 'rounded-none py-2.5',
                ]"
                exact-active-class="bg-cyan-400/15 text-cyan-200 inset-ring inset-ring-cyan-300/60"
                @click="open = false"
              >
                <component :is="link.icon" :size="17" aria-hidden="true" />
                {{ link.label }}
              </RouterLink>
            </div>
            <RouterLink
              to="/logout"
              class="nav-link gap-2 border-t border-cyan-300/20 text-slate-400"
              @click="open = false"
            >
              <LogOut :size="16" />Abmelden
            </RouterLink>
          </nav>
        </div>
      </component>
    </aside>
    <main v-if="$slots.default" class="min-w-0 flex-1 p-3 lg:p-5">
      <slot :colony="colony" :page="page" />
    </main>
  </div>
</template>
