<script setup lang="ts">
interface NavLink {
  text: string;
  href: string;
}

const props = defineProps<{
  showFullNav?: boolean;
  navLinks?: NavLink[];
}>();

// Default props for the navigation component
const navLinks = props.navLinks || [
  {text: 'Features', href: '#features'},
  {text: 'Gameplay', href: '#gameplay'},
  {text: 'Community', href: '#community'},
  {text: 'FAQ', href: '#faq'},
  {text: 'Quarkus', href: '/q/dev-ui/welcome'}
];
</script>

<template>
  <nav class="sticky top-0 z-100
      flex flex-wrap justify-center sm:justify-between items-center gap-tight p-3 lg:p-6 w-full
      bg-surface/80 backdrop-blur-sm border-b-1 border-brand/20
      min-h-24">
    <RouterLink to="/" class="text-3xl font-bold text-foreground">COLD<span class="text-brand">FRONTIER</span></RouterLink>

    <!-- Navigation links (shown on home page) -->
    <ul v-if="showFullNav" class="hidden md:flex max-lg:order-last max-lg:w-full justify-center gap-8 list-none">
      <li v-for="(link, index) in navLinks" :key="index">
        <a
          :href="link.href"
          class="text-foreground no-underline font-medium py-2 px-0 motion-safe:transition-colors motion-safe:duration-300 relative
                hover:text-interactive after:content-[''] after:absolute after:w-0 after:h-0.5
                after:bg-brand after:bottom-0 after:left-0 motion-safe:after:transition-[width] motion-safe:after:duration-300
                hover:after:w-full"
        >
          {{ link.text }}
        </a>
      </li>
    </ul>

    <!-- Action buttons -->
    <div v-if="$slots.actions" class="flex gap-inset">
      <slot name="actions"></slot>
    </div>
  </nav>
</template>

<style scoped>
</style>
