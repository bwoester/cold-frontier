<script setup lang="ts">
defineProps<{
  footerLinks?: { title: string; links: { text: string; href: string }[] }[]
}>()
</script>

<template>
  <footer class="relative z-10 bg-night px-6 py-12 border-t-1 border-brand/20">
    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-12 max-w-7xl mx-auto">
      <div>
        <a href="#" class="text-2xl font-bold text-foreground inline-block mb-4">COLD<span
          class="text-brand">FRONTIER</span></a>
        <p class="text-muted leading-relaxed mb-6">
          An immersive space strategy game where you build planets and command fleets in an
          ever-expanding universe.
        </p>
      </div>
      <div v-for="(linkGroup, groupIndex) in footerLinks" :key="groupIndex">
        <h4 class="text-foreground mb-6 text-lg">{{ linkGroup.title }}</h4>
        <ul class="list-none">
          <li v-for="(link, linkIndex) in linkGroup.links" :key="linkIndex" class="mb-3">
            <!--
            TODO  Those trigger re-loads.
                  Use RouterLinks for internal links, <a href="..."> for external links
            -->
            <a
              :href="link.href"
              class="text-muted no-underline motion-safe:transition-colors motion-safe:duration-300 hover:text-interactive"
            >
              {{ link.text }}
            </a>
          </li>
        </ul>
      </div>
    </div>
    <div class="text-center pt-12 text-muted text-sm">
      <p>&copy; 2023 Cold Frontier. All rights reserved.</p>
    </div>
  </footer>
</template>

<style scoped>
</style>
