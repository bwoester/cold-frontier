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
            <h2 :id="entry.id" class="cf-heading">{{ entry.title }}</h2>
            <p>{{ entry.description }}</p>
          </div>
        </div>
        <dl class="cf-inset">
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
            <strong class="cf-label">{{ group.name }}</strong>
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
  overflow-wrap: anywhere;
  container-type: inline-size;
}
.sheet {
  padding: clamp(var(--cf-unit), 3cqw, var(--cf-pad));
}
.intro {
  display: flex;
  align-items: center;
  gap: var(--cf-pad);
}
.monogram,
img {
  flex: none;
  width: 4.5rem;
  aspect-ratio: 1;
  object-fit: cover;
  border: 1px solid var(--cf-line);
  border-radius: calc(2 * var(--cf-unit));
}
.monogram {
  display: grid;
  place-items: center;
  background: var(--cf-highlight);
  color: var(--cf-ice);
  font-size: 1.5rem;
  font-weight: bold;
}
h2,
p,
ol,
dd {
  margin: 0;
}
dl {
  margin: var(--cf-pad) 0;
}
dl div {
  padding: calc(2 * var(--cf-unit)) var(--cf-gap);
  display: flex;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 0 var(--cf-pad);
}
dl div + div {
  border-top: 1px solid var(--cf-line);
}
dt,
.lore {
  color: var(--cf-muted);
}
dd {
  font-weight: 600;
}
.lore {
  font-style: italic;
}
strong {
  display: block;
  margin-top: var(--cf-pad);
}
ol {
  list-style: none;
  padding: 0;
}
li {
  border-left: 2px solid var(--cf-line);
  padding-left: var(--cf-gap);
  margin-top: var(--cf-gap);
}
b {
  color: var(--cf-ice);
  margin-right: var(--cf-unit);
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
