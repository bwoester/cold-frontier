<script setup lang="ts">
import { ref, useId } from 'vue'
import { LogOut, Menu, Snowflake, X } from '@lucide/vue'
import { colonies, navigationGroups } from './gameNavigationData'
import HoloCard from './holoCard/HoloCard.vue'

const { attacks = [] } = defineProps<{ attacks?: readonly string[] }>()
const colony = defineModel<string>({ default: colonies[0] })
const menuId = useId()
const toggle = ref<HTMLButtonElement>()
const open = ref(false)

function closeMenu() {
  if (open.value) {
    open.value = false
    toggle.value?.focus()
  }
}
</script>

<template>
  <aside @keydown.esc="closeMenu">
    <HoloCard class="menu-display flex flex-col">
      <header class="flex min-h-14 shrink-0 items-center justify-between gap-tight px-panel py-1">
        <div
          class="flex min-w-0 items-center gap-tight text-sm font-bold tracking-widest text-accent uppercase"
        >
          <Snowflake class="shrink-0" aria-hidden="true" />
          <div class="wrap-anywhere">
            Cold Frontier
            <span role="status" class="block cf-figure text-balance text-foreground normal-case">
              <template v-if="attacks.length === 1">Angriff auf {{ attacks[0] }}</template>
              <template v-else-if="attacks.length"
                >Angriff auf {{ attacks.length }} Kolonien</template
              >
            </span>
          </div>
        </div>
        <button
          ref="toggle"
          type="button"
          class="grid size-11 shrink-0 cursor-pointer place-items-center rounded-lg text-interactive hover:bg-interactive/10 aria-expanded:bg-(--cf-highlight) md:hidden"
          aria-label="Spielmenü"
          :aria-controls="menuId"
          :aria-expanded="open"
          @click="open = !open"
        >
          <component :is="open ? X : Menu" aria-hidden="true" />
        </button>
      </header>
      <div
        :id="menuId"
        class="overflow-y-auto overscroll-contain scroll-py-tight px-panel pb-tight"
        :class="{ 'hidden md:block': !open }"
      >
        <select
          v-model="colony"
          aria-label="Kolonie"
          class="game-field mt-1 mb-panel w-full md:px-tight"
        >
          <option v-for="name in colonies" :key="name" :value="name">
            {{ attacks.includes(name) ? '⚠ Angriff · ' : '' }}{{ name }}
          </option>
        </select>
        <nav aria-label="Spiel">
          <ul
            v-for="(group, index) in navigationGroups"
            :key="group.label"
            :aria-label="group.label"
            class="my-tight border-t border-line pt-tight first:mt-0 first:border-0 first:pt-0 last-of-type:border-b last-of-type:pb-tight"
          >
            <li v-for="link in group.links" :key="link.path">
              <RouterLink
                :to="link.path"
                class="game-link"
                :class="{ 'flex-row-reverse': index % 2 === 1 }"
                @click="closeMenu"
              >
                <component :is="link.icon" :size="20" aria-hidden="true" />
                {{ link.label }}
              </RouterLink>
            </li>
          </ul>
          <RouterLink to="/logout" class="game-link text-muted" @click="closeMenu">
            <LogOut :size="20" aria-hidden="true" />Abmelden
          </RouterLink>
        </nav>
      </div>
    </HoloCard>
  </aside>
</template>

<style scoped>
/* The header and scroll area supply the inset and leave room for focus outlines. */
.holo-card.menu-display {
  padding: 0;
  max-height: calc(100dvh - 2 * var(--cf-pad));
}

/* Only the navigation's current destination follows the empire's light. */
.emergency-light nav {
  --cf-selection: var(--cf-holo-light);
  --selected-label: var(--cf-interactive);
  --selected-marker: var(--cf-accent);
}
</style>
