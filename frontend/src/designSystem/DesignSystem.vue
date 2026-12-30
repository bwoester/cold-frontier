<script setup lang="ts">
import { computed, ref } from 'vue'
import { Snowflake } from '@lucide/vue'
import StarsBackground from '../components/StarsBackground.vue'
import AttackAlarm from '../components/protected/AttackAlarm.vue'
import ColonyNavigation from '../components/protected/ColonyNavigation.vue'
import HoloCard from '../components/protected/holoCard/HoloCard.vue'
import ColonyOverview from '../components/protected/ColonyOverview.vue'
import { resources } from '../components/protected/colonyResources'
import { colonies } from '../components/protected/gameNavigationData'
import panorama from '../components/protected/frosthafen.svg'
import BuildingEncyclopediaEntry, {
  type Entry,
} from '../components/buildings/BuildingEncyclopediaEntry.vue'
import catalog from '../../../tooling/generated/players.json'
import BackToTop from './BackToTop.vue'
import { buildingRoles, pairs, palettes, spacing, typography } from './examples'
import { contrast, swatchValue, useReadouts } from './readouts'

const entries: Entry[] = catalog
const mine = entries.find((entry) => entry.id === 'iron-mine')
const metrics = {
  fontSize: 'Größe',
  fontWeight: 'Stärke',
  lineHeight: 'Zeile',
  letterSpacing: 'Laufweite',
} as const
const guide = ref<HTMLElement | null>(null)
const styles = useReadouts(guide)
const alarmContrast = computed(() => contrast(styles.value.alarm))
const contrasts = computed(() =>
  pairs.map(([sample, classes]) => ({
    sample,
    classes,
    ratio: contrast(styles.value[classes]),
  })),
)
const colony = ref<string>(colonies[0])
const sections = ['Farben', 'Typografie', 'Abstände', 'Flächen', 'Interaktion']
</script>

<template>
  <main ref="guide" lang="de" class="mx-auto max-w-6xl space-y-8 p-3 sm:p-6">
    <header id="start" tabindex="-1" class="cf-panel overflow-hidden">
      <div class="relative">
        <img
          :src="panorama"
          alt=""
          class="absolute inset-0 size-full object-cover object-right opacity-40 sm:opacity-100"
        />
        <div class="relative bg-linear-to-r from-night via-night/70 to-transparent p-5 sm:p-8">
          <div class="cf-label flex items-center gap-2">
            <Snowflake aria-hidden="true" /> Cold Frontier
          </div>
          <h1 class="cf-title mt-tight">Design System</h1>
          <p class="mt-1 text-sm text-muted">
            Gestaltungsregeln für Spiel und öffentlichen Bereich
          </p>
        </div>
      </div>
      <nav aria-label="Abschnitte" class="flex flex-wrap gap-x-6 px-5 text-sm sm:px-8">
        <a
          v-for="name in sections"
          :key="name"
          class="cf-link inline-flex min-h-11 items-center"
          target="_self"
          :href="'#' + name"
        >
          {{ name }}
        </a>
      </nav>
    </header>

    <section id="Farben" class="space-y-4">
      <h2 class="cf-heading">Farben</h2>
      <p class="cf-body text-muted">
        Links, Auswahl und Zuwachs teilen den Eiston. Die aktive Seite hat eine gefüllte Fläche, der
        Tastaturfokus einen weißen Außenring. Öffentliche Hauptaktionen zeigen hellen Text auf
        kräftigem Blau. Die Wortmarke nutzt helles Blau auf dunklem Grund.
      </p>
      <div v-for="(colors, title) in palettes" :key="title">
        <h3 class="cf-label mb-2">{{ title }}</h3>
        <div class="grid grid-cols-2 gap-3 sm:grid-cols-4 lg:grid-cols-8">
          <div v-for="[name, use, swatch] in colors" :key="name" class="min-w-0">
            <div
              class="mb-2 h-12 rounded-lg border border-line"
              :data-sample="name"
              :class="swatch"
            />
            <p class="text-sm">{{ use }}</p>
            <code class="block text-xs text-muted wrap-anywhere">{{ name }}</code>
            <code class="block text-xs text-muted" :title="styles[name]?.backgroundColor">{{
              swatchValue(styles[name]?.backgroundColor)
            }}</code>
          </div>
        </div>
      </div>

      <div class="grid items-center gap-panel lg:grid-cols-2">
        <div>
          <AttackAlarm colony="Frosthafen" data-sample="alarm" />
          <p class="cf-compact mt-tight text-muted">
            <code>AttackAlarm</code> · Text auf Grundfarbe
            <span v-if="alarmContrast" :class="{ 'text-warning': alarmContrast < 4.5 }">
              {{ alarmContrast.toFixed(2) }} : 1 {{ alarmContrast < 4.5 ? '· unter AA' : '' }}
            </span>
            <span v-else>Nicht messbar</span>
          </p>
        </div>
        <p class="cf-compact">
          Rot bleibt dem Angriff auf die eigene Kolonie vorbehalten. Sirene, Fettdruck und
          Koloniename machen die Gefahr auch ohne Farbe erkennbar. Knappheit bleibt bernsteinfarben.
          Vergleiche die Karten bei gleicher Wasserknappheit in
          <a class="cf-link" target="_top" href="./?path=/story/kolonie-frosthafen--wasserknappheit"
            >Eisblau</a
          >, bei
          <a class="cf-link" target="_top" href="./?path=/story/kolonie-frosthafen--angriffsalarm"
            >Angriffsalarm</a
          >
          und im
          <a
            class="cf-link"
            target="_top"
            href="./?path=/story/kolonie-frosthafen--angriffsalarm-puls"
            >Puls-Experiment</a
          >. Im
          <a class="cf-link" target="_top" href="./?path=/story/kolonie-frosthafen--normalbetrieb"
            >Normalbetrieb</a
          >
          wächst der Wasservorrat.
        </p>
      </div>
      <div class="cf-inset space-y-panel p-inset">
        <h3 class="cf-label">Textkontrast · sRGB</h3>
        <div class="grid gap-3 sm:grid-cols-2 lg:grid-cols-4">
          <div v-for="{ sample, classes, ratio } in contrasts" :key="classes">
            <div
              :data-sample="classes"
              :class="[
                classes,
                classes === 'btn-primary' ? 'w-full' : 'rounded-md px-panel py-tight',
              ]"
            >
              {{ sample }}
            </div>
            <div class="mt-1 flex flex-col gap-1">
              <code class="text-xs text-muted">{{ classes }}</code>
              <strong v-if="ratio" class="text-sm" :class="{ 'text-warning': ratio < 4.5 }">
                {{ ratio.toFixed(2) }} : 1 {{ ratio < 4.5 ? '· unter AA' : '' }}
              </strong>
              <span v-else class="text-xs">Nicht messbar</span>
            </div>
          </div>
        </div>
        <p class="text-sm text-muted">
          Unter 4,5 : 1 ist der Kontrast für normalen Text nach WCAG AA zu gering. Die Messung gilt
          für diese deckenden Farbpaare. Verläufe und durchscheinende Karten hängen vom Hintergrund
          ab.
        </p>
      </div>
      <BackToTop />
    </section>

    <section id="Typografie" class="space-y-3">
      <h2 class="cf-heading">Typografie</h2>
      <p class="cf-compact text-muted">
        Der Kolonietitel steht über dem Panorama. Für Flotten, Gebäude und andere Arbeitsbereiche
        genügt <code>cf-heading</code>. Mengen und Raten nutzen tabellarische Ziffern.
        <br />Schriftfamilie · <code>{{ styles.Kartentext?.fontFamily }}</code>
      </p>
      <div v-for="(roles, group) in typography" :key="group">
        <h3 class="cf-label mb-2">{{ group }}</h3>
        <div class="cf-inset divide-y divide-line px-3">
          <div class="type-row cf-label hidden md:grid" aria-hidden="true">
            <span>Rolle</span>
            <span>Beispiel</span>
            <span v-for="label in metrics" :key="label">{{ label }}</span>
          </div>
          <div v-for="[role, sample, classes, from] in roles" :key="role" class="type-row grid">
            <div class="min-w-0">
              <p class="text-sm">{{ role }}</p>
              <code class="block text-xs text-muted wrap-anywhere">{{ classes ?? from }}</code>
            </div>
            <div class="min-w-0 wrap-anywhere">
              <span
                :data-sample="role"
                :data-from="from"
                class="pointer-events-none"
                :class="classes"
                >{{ sample }}</span
              >
              <code
                v-if="styles[role]?.fontFamily !== styles.Kartentext?.fontFamily"
                class="block text-xs text-muted"
              >
                {{ styles[role]?.fontFamily }}
              </code>
            </div>
            <div
              class="grid grid-cols-2 gap-1 font-mono text-xs text-muted sm:flex sm:gap-3 md:contents"
            >
              <span v-for="(label, property) in metrics" :key="property">
                <span class="me-1 md:sr-only">{{ label }}</span
                >{{ styles[role]?.[property] }}
              </span>
            </div>
          </div>
        </div>
        <BackToTop class="mt-2" />
      </div>
      <p class="text-sm text-muted">
        Gleich große Texte wirken verschieden. Vergleiche Uhr und Bereichstitel oder Wortmarke und
        Menüeintrag. Der Browser meldet das angeforderte Gewicht. Welche Schnitte tatsächlich
        verfügbar sind, hängt vom System ab.
      </p>

      <div v-if="mine" class="grid items-start gap-4 lg:grid-cols-[3fr_2fr]">
        <BuildingEncyclopediaEntry
          class="w-full"
          lang="en"
          :entry="{ ...mine, comments: undefined, dialogue: undefined }"
        />
        <div>
          <h3 class="cf-label mb-2">Gebäudelexikon · lokale Rollen</h3>
          <p class="text-sm text-muted">
            Die tatsächliche Karte kombiniert cf-heading und cf-inset mit eigenen Regeln. Das
            Monogramm richtet sich nach der Breite der Karte.
          </p>
          <dl class="divide-y divide-line">
            <template v-for="(label, selector) in buildingRoles" :key="selector">
              <div v-if="styles[selector]" class="py-3">
                <dt>
                  {{ label }} <code class="text-xs text-muted">{{ selector }}</code>
                </dt>
                <dd class="flex flex-wrap gap-x-3 text-xs text-muted">
                  <span v-for="(metric, property) in metrics" :key="property">
                    {{ metric }} {{ styles[selector][property] }}
                  </span>
                </dd>
              </div>
            </template>
          </dl>
        </div>
      </div>
      <BackToTop v-if="mine" />
    </section>

    <section id="Abstände" class="space-y-3">
      <h2 class="cf-heading">Abstände</h2>
      <div class="grid items-start gap-3 lg:grid-cols-2">
        <div class="cf-inset grid gap-2 p-3">
          <div
            v-for="[name, width, use] in spacing"
            :key="name"
            class="grid grid-cols-[5rem_6rem_1fr] items-center gap-x-2 text-xs sm:grid-cols-[6rem_7rem_8rem_1fr]"
          >
            <code>{{ name }}</code>
            <div class="h-2 rounded-full bg-ice" :class="width" :data-sample="name" />
            <code v-if="styles[name]">
              {{ styles[name].width }} ·
              {{ parseFloat(styles[name].width) / parseFloat(styles.root.fontSize) }}rem
            </code>
            <span class="col-span-3 text-muted sm:col-span-1">{{ use }}</span>
          </div>
        </div>
        <div class="space-y-3 text-sm">
          <p class="text-muted">
            Cyan zeigt den freien Raum. Zwischen zwei HoloCards lässt <code>gap-inset</code>
            Platz für beide Leuchtkanten. Die Karte mit Titel nutzt denselben Abstand innen und
            unter dem Titel. Ohne Titel bleibt der Rahmen kompakt, etwa im Gebäudelexikon.
          </p>
          <div
            v-for="(label, gap) in {
              'gap-tight': 'Ressourcen',
              'gap-panel': 'Gruppen',
              'gap-inset': 'HoloCards',
            }"
            :key="gap"
            class="grid grid-cols-2 rounded-lg bg-ice"
            :class="gap"
          >
            <code class="bg-night p-2">{{ gap }}</code>
            <span class="bg-night p-2">{{ label }}</span>
          </div>
          <div class="rounded-lg bg-ice p-inset">
            <p class="bg-night p-2"><code>p-inset</code> · Innenabstand</p>
          </div>
        </div>
      </div>
      <BackToTop />
    </section>

    <section id="Flächen" class="space-y-3">
      <h2 class="cf-heading">Flächen und Effekte</h2>
      <p class="cf-compact text-muted">
        Im
        <a class="cf-link" target="_top" href="./?path=/story/design-system--holo-card-playground"
          >HoloCard Playground</a
        >
        beleuchtest du zwei Displays gemeinsam. Im
        <a class="cf-link" target="_top" href="./?path=/story/kolonie-displayvergleich--ressourcen"
          >Displayvergleich</a
        >
        wechselst du zwischen dem ruhigen Raster und einem gemeinsamen Rahmen für alle vier
        Ressourcen. Vergleiche alle vier Displays mit Panorama im
        <a
          class="cf-link"
          target="_top"
          href="./?path=/story/kolonie-displayvergleich--normalbetrieb"
          >Normalbetrieb</a
        >, bei
        <a class="cf-link" target="_top" href="./?path=/story/kolonie-displayvergleich--alarm"
          >statischem Alarm</a
        >
        und bei
        <a class="cf-link" target="_top" href="./?path=/story/kolonie-displayvergleich--puls"
          >pulsierendem Alarm</a
        >.
      </p>
      <p class="cf-compact text-muted">
        Im
        <a class="cf-link" target="_top" href="./?path=/story/kolonie-ressourcenvergleich--dicht"
          >Ressourcenvergleich</a
        >
        wechselst du zwischen Einzelfeldern und einer durchgehenden Fläche. Vergleiche vier und
        zwölf Vorräte und wähle, ob das Panorama zuerst erscheint.
      </p>
      <div
        v-for="context in ['Neutral', 'Sternenhimmel']"
        :key="context"
        class="relative isolate p-3"
      >
        <StarsBackground v-if="context === 'Sternenhimmel'" />
        <h3 class="cf-label mb-3">{{ context }}</h3>
        <div class="grid gap-3 md:grid-cols-3">
          <div class="cf-inset grid place-content-center p-3 text-center" data-sample="inset">
            <p class="cf-label">cf-inset</p>
            <p class="mt-3">Frosthafen · {{ resources.water.stock }}</p>
          </div>
          <div class="cf-panel grid place-content-center p-3 text-center" data-sample="panel">
            <p class="cf-label">cf-panel</p>
            <p class="mt-3">Frosthafen · {{ resources.water.stock }}</p>
          </div>
          <HoloCard title="HoloCard" class="text-center" data-sample="holo">
            Frosthafen · {{ resources.water.stock }}
          </HoloCard>
        </div>
      </div>
      <dl class="grid gap-3 text-sm text-muted sm:grid-cols-2">
        <div
          v-for="[key, label] in [
            ['inset', 'cf-inset'],
            ['panel', 'cf-panel'],
            ['holo', 'HoloCard'],
            ['.card-title', 'Kartentitel'],
          ]"
          :key="key"
        >
          <dt class="font-medium text-ice">{{ label }}</dt>
          <dd v-if="key !== '.card-title'">
            Radius {{ styles[key]?.borderRadius }} · Rand {{ styles[key]?.borderTop }}
          </dd>
          <dd v-if="key === 'inset'">Hintergrund {{ styles[key]?.backgroundColor }}</dd>
          <dd v-if="key === 'panel'">
            Schatten und Licht · <code>{{ styles[key]?.boxShadow }}</code>
          </dd>
          <dd v-if="key === 'holo'">
            Innenabstand {{ styles[key]?.paddingTop }} · Feine Scanlinien auf dunkler Fläche. Die
            Kontur strahlt nach innen und außen. <code>--cf-holo-light</code> und
            <code>--cf-holo-strength</code> steuern das Licht der Kartengruppe. Jede Karte gibt die
            Lichtfarbe an Beschriftungen, Zahlen, Symbole, Balken und Flächen weiter.
            Produktionsraten, Warnungen und Fokusring behalten ihre eigene Farbe.
          </dd>
          <dd v-if="key === '.card-title'">
            Abstand zur ersten Zeile {{ styles[key]?.marginBottom }} · Farbe
            <code>{{ swatchValue(styles[key]?.color) }}</code> · Licht
            <code>{{ styles[key]?.textShadow }}</code>
          </dd>
        </div>
      </dl>
      <BackToTop />
    </section>

    <section id="Interaktion" class="space-y-3">
      <h2 class="cf-heading">Interaktion</h2>
      <p class="text-sm text-muted">
        Wähle eine Kolonie und wechsle zwischen Übersicht und Flotten. Auf dem Telefon öffnet
        „Spielmenü“ die Navigation. Bewege den Zeiger über die Links oder nutze Tab und Umschalt +
        Tab für den Fokusring.
      </p>
      <div class="flex flex-col gap-3 md:flex-row">
        <ColonyNavigation v-model="colony" />
        <div class="min-w-0 flex-1 space-y-4">
          <ColonyOverview :colony="colony" />
          <p class="text-sm text-muted">
            Lucide · Ressourcen {{ styles['dl svg']?.width }} ab sm, auf dem Telefon ausgeblendet.
            <template v-if="styles['.game-warning svg']"
              >Warnung {{ styles['.game-warning svg'].width }}.</template
            >
            Menü {{ styles['nav .game-link svg']?.width }}. Die Ressourcen verwenden tabellarische
            Ziffern und native Fortschrittsbalken.
          </p>
          <div class="space-y-2">
            <h3 class="cf-label">Zustände im Spiel</h3>
            <RouterLink class="cf-link" to="/game">Zur Übersicht</RouterLink>
            <p class="text-sm text-muted">
              <code>game-link</code> markiert die aktive Seite mit einer Innenkontur. Der weiße
              Fokusring liegt außen. Bei Hover erhalten Menü und <code>game-action</code> eine
              Fläche, <code>cf-link</code> eine Unterstreichung.
            </p>
            <label class="flex flex-wrap items-center gap-3 text-sm">
              <select disabled class="game-field">
                <option>{{ colony }}</option>
              </select>
              game-field · nativ deaktiviert
            </label>
            <p class="text-sm text-muted">
              Für das Feld fehlt eine eigene Darstellung des gesperrten Zustands. Die Links haben
              keinen deaktivierten Zustand.
            </p>
          </div>
          <div class="space-y-3">
            <h3 class="cf-label">Öffentliche Aktionen</h3>
            <div class="flex flex-wrap gap-3">
              <a class="btn-primary" target="_self" href="#Farben" data-sample="button"
                >Farben ansehen</a
              >
              <a class="btn-secondary" target="_self" href="#start">Nach oben</a>
            </div>
            <p class="text-sm text-muted">
              <code>btn-primary</code> und <code>btn-secondary</code> heben sich bei Hover nur an,
              wenn Bewegung erlaubt ist. Das Alarmbanner bleibt statisch. Nur im
              Storybook-Experiment pulsiert das Licht an beiden Kartenrändern im Fünf-Sekunden-Takt.
              Bei reduzierter Bewegung leuchten sie durchgehend rot.
            </p>
          </div>
          <div class="cf-inset p-3">
            <h3 class="cf-label mb-2">Bewegung im aktuellen Browser</h3>
            <dl class="grid grid-cols-[1fr_auto] gap-2 text-sm">
              <dt>Sterne</dt>
              <dd>
                {{ styles['.stars']?.animationName }} · {{ styles['.stars']?.animationDuration }}
              </dd>
              <dt>Menülink</dt>
              <dd>{{ styles['nav .game-link']?.transitionDuration }}</dd>
              <dt>Hauptaktion</dt>
              <dd>{{ styles.button?.transitionDuration }}</dd>
            </dl>
          </div>
        </div>
      </div>
    </section>
  </main>
</template>

<style scoped>
.type-row {
  align-items: center;
  gap: var(--cf-unit);
  padding-block: var(--cf-gap);
}
@media (min-width: 48rem) {
  .type-row {
    gap: var(--cf-gap);
    grid-template-columns: minmax(0, 1fr) minmax(0, 1.25fr) repeat(3, 4rem) 5rem;
  }
}
</style>
