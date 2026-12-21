<script setup lang="ts">
import { ref } from 'vue'
import HoloCard from '../protected/holoCard/HoloCard.vue'

interface Line {
  speaker: string
  text: string
}

export interface Entry {
  id: string
  title: string
  description: string
  construction: {
    baseGameSeconds: number
    planetResources: Record<string, number>
    population: number
    accountCredits: number
  }
  productionPerGameHour: Record<string, number>
  fixedUpkeepPerGameHour: Record<string, number>
  storageCapacity: Record<string, number>
  story?: string
  comments?: Line[]
  dialogue?: Line[]
}

defineProps<{ entry?: Entry; artwork?: string }>()
const failedImage = ref<string>()
const number = new Intl.NumberFormat('en')
const label = (id: string) =>
  id
    .split('-')
    .map((word) => word[0]?.toUpperCase() + word.slice(1))
    .join(' ')
const amounts = (values: Record<string, number>) =>
  Object.entries(values)
    .map(([id, value]) => number.format(value) + ' ' + id)
    .join(' · ')
</script>

<template>
  <section v-if="entry" class="entry" :aria-labelledby="entry.id">
    <HoloCard>
      <div class="sheet">
        <div class="intro">
          <img
            v-if="artwork && failedImage !== artwork"
            :src="artwork"
            :alt="entry.title"
            @error="failedImage = artwork"
          />
          <div v-else class="monogram" aria-hidden="true">
            {{
              entry.title
                .split(' ')
                .map((word) => word[0])
                .join('')
            }}
          </div>
          <div>
            <h2 :id="entry.id">{{ entry.title }}</h2>
            <p>{{ entry.description }}</p>
          </div>
        </div>
        <dl>
          <div>
            <dt>Base construction time</dt>
            <dd>
              {{ number.format(entry.construction.baseGameSeconds) }} game
              {{ entry.construction.baseGameSeconds === 1 ? 'second' : 'seconds' }}
            </dd>
          </div>
          <div>
            <dt>Construction costs</dt>
            <dd>{{ amounts(entry.construction.planetResources) }}</dd>
          </div>
          <div>
            <dt>Population cost</dt>
            <dd>{{ number.format(entry.construction.population) }}</dd>
          </div>
          <div>
            <dt>Account credits</dt>
            <dd>{{ number.format(entry.construction.accountCredits) }}</dd>
          </div>
          <div>
            <dt>Production per game hour</dt>
            <dd>{{ amounts(entry.productionPerGameHour) }}</dd>
          </div>
          <div>
            <dt>Fixed upkeep per game hour</dt>
            <dd>{{ amounts(entry.fixedUpkeepPerGameHour) }}</dd>
          </div>
          <div>
            <dt>Added storage capacity</dt>
            <dd>{{ amounts(entry.storageCapacity) || 'None' }}</dd>
          </div>
        </dl>
        <p v-if="entry.story" class="lore">{{ entry.story }}</p>
        <div
          v-for="group in [
            { name: 'Advisor comments', lines: entry.comments },
            { name: 'Dialogue', lines: entry.dialogue },
          ]"
          :key="group.name"
        >
          <template v-if="group.lines?.length">
            <strong>{{ group.name }}</strong>
            <ol :aria-label="group.name" role="list">
              <li v-for="(line, index) in group.lines" :key="index">
                <b>{{ label(line.speaker) }}</b> {{ line.text }}
              </li>
            </ol>
          </template>
        </div>
      </div>
    </HoloCard>
  </section>
  <p v-else>No building selected.</p>
</template>

<style scoped>
.entry {
  max-width: 46rem;
  margin: 0 auto;
  border-radius: 12px;
  background: #071629;
  font:
    1rem/1.5 system-ui,
    sans-serif;
  overflow-wrap: anywhere;
  container-type: inline-size;
}
.sheet {
  padding: clamp(0.25rem, 3cqw, 1.5rem);
  color: #e6f4ff;
}
.intro {
  display: flex;
  align-items: center;
  gap: 1rem;
}
.monogram,
img {
  flex: none;
  width: 4.5rem;
  aspect-ratio: 1;
  object-fit: cover;
  border: 1px solid #5995b9;
  border-radius: 8px;
}
.monogram {
  display: grid;
  place-items: center;
  background: repeating-linear-gradient(-45deg, #163352, #163352 3px, #193c5f 3px, #193c5f 6px);
  color: #a9efff;
  font: bold 1.65rem monospace;
}
h2,
p,
ol,
dd {
  margin: 0;
}
h2 {
  font-size: 1.8rem;
  font-weight: 650;
  line-height: 1.25;
  margin-bottom: 0.3rem;
}
dl {
  margin: 1.4rem 0;
  background: #04152c99;
  font-variant-numeric: tabular-nums;
}
dl div {
  padding: 0.48rem 0.8rem;
  display: flex;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 0 1rem;
  border-bottom: 1px solid #35526e;
}
dt,
.lore {
  color: #bad1e6;
}
dd {
  font-weight: 650;
}
.lore {
  font-style: italic;
}
strong {
  display: block;
  margin: 1.4rem 0 0.6rem;
  text-transform: uppercase;
  letter-spacing: 0.12em;
  font-size: 0.8rem;
  color: #93e8ff;
}
ol {
  list-style: none;
  padding: 0;
}
li {
  border-left: 2px solid #439abc;
  padding-left: 0.8rem;
  margin-top: 0.7rem;
}
b {
  color: #b7ebff;
  margin-right: 0.35em;
}
@container (max-width: 27rem) {
  .intro {
    align-items: start;
  }
  img,
  .monogram {
    width: 3rem;
    font-size: 1.25rem;
  }
  dl div {
    display: block;
  }
}
</style>
