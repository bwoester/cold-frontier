import '../src/assets/frontier.css'
import { h } from 'vue'
import { renderToString } from 'vue/server-renderer'
import catalog from '../../tooling/generated/players.json'
import BuildingEncyclopediaEntry from '../src/components/buildings/BuildingEncyclopediaEntry.vue'

export async function renderBuildings() {
  const entries = []
  for (const entry of catalog) {
    const html = await renderToString(h(BuildingEncyclopediaEntry, { entry }))
    entries.push({ id: entry.id, title: entry.title, html })
  }
  return entries
}
