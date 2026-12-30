<script setup lang="ts">
import { ref, useId } from 'vue'
import { LogOut, Menu, Snowflake, X } from '@lucide/vue'
import { colonies, navigationGroups } from './gameNavigationData'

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
  <aside
    class="border-line bg-night/80 p-2 md:w-56 md:shrink-0 md:border-r"
    @keydown.esc="closeMenu"
  >
    <header class="flex items-center justify-between gap-2 px-1 py-2">
      <div class="flex items-center gap-2 text-sm font-bold tracking-widest uppercase">
        <Snowflake class="shrink-0 text-accent" aria-hidden="true" />
        <div>Cold Frontier<slot name="status" /></div>
      </div>
      <button
        ref="toggle"
        type="button"
        class="grid size-10 cursor-pointer place-items-center md:hidden"
        aria-label="Spielmenü"
        :aria-controls="menuId"
        :aria-expanded="open"
        @click="open = !open"
      >
        <component :is="open ? X : Menu" aria-hidden="true" />
      </button>
    </header>
    <div :id="menuId" :class="{ 'hidden md:block': !open }">
      <select v-model="colony" aria-label="Kolonie" class="game-field my-2 w-full">
        <option v-for="name in colonies" :key="name" :value="name">
          <slot name="option" :colony="name">{{ name }}</slot>
        </option>
      </select>
      <nav aria-label="Spiel">
        <ul
          v-for="(group, index) in navigationGroups"
          :key="group.label"
          :aria-label="group.label"
          class="my-2 border-t border-line pt-2"
        >
          <li v-for="link in group.links" :key="link.path">
            <RouterLink
              :to="link.path"
              class="game-link"
              :class="{ 'flex-row-reverse': index % 2 === 1 }"
              @click="closeMenu"
            >
              <component :is="link.icon" :size="17" aria-hidden="true" />
              {{ link.label }}
            </RouterLink>
          </li>
        </ul>
        <RouterLink
          to="/logout"
          class="game-link border-t border-line text-muted"
          @click="closeMenu"
        >
          <LogOut :size="17" aria-hidden="true" />Abmelden
        </RouterLink>
      </nav>
    </div>
  </aside>
</template>
