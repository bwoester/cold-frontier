<script setup lang="ts">
import {computed, onBeforeUnmount, onMounted, ref} from 'vue';

const props = defineProps<{
  quotes: Array<{
    text: string;
    author?: string;
  }>;
  autoplay?: boolean;
  interval?: number;
}>();

const currentIndex = ref(0);
const timer = ref<number | null>(null);
const isHovering = ref(false);

const totalQuotes = computed(() => props.quotes.length);

function nextQuote() {
  currentIndex.value = (currentIndex.value + 1) % totalQuotes.value;
}

function prevQuote() {
  currentIndex.value = (currentIndex.value - 1 + totalQuotes.value) % totalQuotes.value;
}

function setQuote(index: number) {
  currentIndex.value = index;
}

function startAutoplay() {
  if (props.autoplay && !timer.value && !isHovering.value) {
    timer.value = window.setInterval(() => {
      nextQuote();
    }, props.interval || 5000);
  }
}

function stopAutoplay() {
  if (timer.value) {
    clearInterval(timer.value);
    timer.value = null;
  }
}

function handleMouseEnter() {
  isHovering.value = true;
  stopAutoplay();
}

function handleMouseLeave() {
  isHovering.value = false;
  startAutoplay();
}

onMounted(() => {
  startAutoplay();
});

onBeforeUnmount(() => {
  stopAutoplay();
});
</script>

<template>
  <div
    class="testimonial-carousel relative overflow-hidden rounded-xl border border-brand/30 bg-surface/40 backdrop-blur-sm"
    @mouseenter="handleMouseEnter"
    @mouseleave="handleMouseLeave"
  >
    <div class="quotes-container grid min-h-96 p-inset sm:p-8">
      <transition-group name="quote-fade">
        <div
          v-for="(quote, index) in quotes"
          :key="index"
          v-show="index === currentIndex"
          class="quote-item col-start-1 row-start-1 flex flex-col justify-center"
        >
          <div class="text-brand text-5xl mb-2" aria-hidden="true">"</div>
          <p class="text-blue-100 text-lg italic leading-relaxed mb-4">{{
              quote.text
            }}</p>
          <div v-if="quote.author" class="text-brand text-right">
            — {{ quote.author }}
          </div>
        </div>
      </transition-group>
    </div>

    <div
      class="controls-container flex justify-between items-center p-4 border-t border-brand/20">
      <button
        @click="prevQuote"
        class="carousel-control flex items-center justify-center w-10 h-10 rounded-full bg-brand/10 hover:bg-brand/20 motion-safe:transition-colors"
        aria-label="Previous quote"
      >
        <span class="sr-only">Previous</span>
        <span class="text-xl">←</span>
      </button>

      <div class="indicators flex gap-1 sm:gap-tight">
        <button
          v-for="(_, index) in quotes"
          :key="index"
          @click="setQuote(index)"
          class="w-3 h-3 rounded-full motion-safe:transition-colors"
          :class="index === currentIndex ? 'bg-brand' : 'bg-brand/30 hover:bg-brand/50'"
          :aria-label="`Go to quote ${index + 1}`"
          :aria-current="index === currentIndex ? 'true' : 'false'"
        ></button>
      </div>

      <button
        @click="nextQuote"
        class="carousel-control flex items-center justify-center w-10 h-10 rounded-full bg-brand/10 hover:bg-brand/20 motion-safe:transition-colors"
        aria-label="Next quote"
      >
        <span class="sr-only">Next</span>
        <span class="text-xl">→</span>
      </button>
    </div>
  </div>
</template>

<style scoped>
@media (prefers-reduced-motion: no-preference) {
  .quote-fade-enter-active,
  .quote-fade-leave-active {
    transition: opacity 0.5s ease, transform 0.5s ease;
  }
}

.quote-fade-enter-from {
  opacity: 0;
  transform: translateY(20px);
}

.quote-fade-leave-to {
  opacity: 0;
  transform: translateY(-20px);
}
</style>
