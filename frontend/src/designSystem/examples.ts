// Catalogue of uses and production classes. All measurements come from the canvas.
export const palettes = {
  'Grundflächen und Text': [
    ['--cf-surface', 'Seitenbasis', 'bg-surface'],
    ['--cf-night', 'Felder, Fußzeile', 'bg-night'],
    ['--cf-text', 'Text', 'bg-foreground'],
    ['--cf-muted', 'Kontext', 'bg-muted'],
    ['--cf-ice', 'Eisblau', 'bg-ice'],
    ['--cf-accent', 'Lokaler Akzent', 'bg-accent'],
    ['--cf-line', 'Kontur', 'bg-line'],
    ['--cf-highlight', 'Lichtreflex', 'bg-(--cf-highlight)'],
    ['--cf-brand', 'Wortmarke, Autor', 'bg-brand'],
  ],
  'Interaktion und Status': [
    ['--cf-action', 'Hauptaktion', 'bg-action'],
    ['--cf-interactive', 'Link, Aktion', 'bg-interactive'],
    ['--cf-selection', 'Aktive Seite', 'bg-selection'],
    ['--cf-focus', 'Tastaturfokus', 'bg-(--cf-focus)'],
    ['--cf-gain', 'Zuwachs', 'bg-gain'],
    ['--cf-warning', 'Defizit, Knappheit', 'bg-warning'],
    ['--cf-attack', 'Eigene Kolonie unter Angriff', 'bg-attack'],
  ],
} as const

export const pairs = [
  ['Wasservorrat', 'text-foreground bg-night'],
  ['Lagerkapazität', 'text-muted bg-night'],
  ['Ressourcenlabel', 'text-accent bg-night'],
  ['Zur Übersicht', 'text-interactive bg-night'],
  ['−60/h', 'text-warning bg-night'],
  ['Register', 'btn-primary'],
  ['Frontier', 'text-brand bg-surface'],
  ['Features', 'text-muted bg-surface'],
] as const

export const typography = {
  'Empfohlen · gemeinsame Rollen': [
    ['Kolonietitel', 'Frosthafen', 'cf-title', '.holo-card header h1'],
    ['Bereich & Gebäude', 'Eisenmine', 'cf-heading'],
    ['Kartentext', 'Zufluss 40/h', 'cf-body'],
    ['Kompakte Zeile', 'In Warteschlange', 'cf-compact'],
    ['Ressourcenlabel', 'Wasservorrat', 'cf-label'],
    ['HoloCard-Titel', '« Bauaufträge »', null, '.holo-card .card-title'],
    ['Lagermenge', '4.820', 'cf-quantity'],
    ['Kapazität', '/ 1.200', 'cf-figure text-muted'],
    ['Gewinnrate', '+120/h', null, 'dl[aria-label=Ressourcen] .text-accent.cf-figure'],
    ['Verlustrate', '−60/h', null, 'dl[aria-label=Ressourcen] .text-warning.cf-figure'],
    ['Link', 'Zur Übersicht', 'cf-link'],
  ],
  'Spiel · lokale Ausprägungen und Bedienelemente': [
    ['Uhr', '03:17:04', 'text-2xl tabular-nums'],
    ['Flottensumme', '12 Schiffe', null, '.holo-card:has(> .card-title) dd'],
    ['Versorgungswarnung', 'Versorgung prüfen', null, '.game-warning summary span:last-child'],
    ['Wortmarke', 'Cold Frontier', null, 'aside header > div'],
    ['Menüeintrag', 'Schiffbau', 'game-link'],
    ['Aktiver Bauauftrag', 'Eisförderanlage', null, '.holo-card:has(> .card-title) strong'],
    ['Bauzeit', '01:42:08', null, '.holo-card:has(> .card-title) strong + span'],
    ['Bauauftrag in Warteschlange', 'Wohnkomplex', null, '.holo-card progress + div'],
  ],
  'Öffentlicher Bereich · Bestand, keine zusätzliche Schriftskala': [
    [
      'Startseite',
      'Orbit',
      'text-5xl md:text-6xl font-extrabold leading-tight bg-gradient-to-r from-foreground to-brand bg-clip-text text-transparent',
    ],
    ['Aufruf', 'Planet', 'text-5xl text-foreground'],
    ['Anmeldung', 'Login', 'text-4xl font-bold text-foreground'],
    ['Abschnitt', 'Features', 'text-4xl text-foreground'],
    ['Spielvorschau', 'Gameplay', 'text-3xl text-foreground'],
    ['Öffentliche Wortmarke', 'COLD', 'text-3xl font-bold text-foreground'],
    ['Merkmal', 'Economy', 'text-2xl text-foreground'],
    ['Fußzeilenlogo', 'COLD', 'text-2xl font-bold text-foreground'],
    ['Fußzeilentitel', 'Community', 'text-lg text-foreground'],
    ['Einleitung', 'Start your colony', 'text-lg text-muted leading-relaxed'],
    ['Zitat', 'A cold morning.', 'text-lg italic text-blue-100 leading-relaxed'],
    ['Fußzeilenlink', 'Features', 'text-muted'],
    ['Anbieter', 'Continue', 'font-semibold'],
    ['Öffentliche Aktion', 'Register', null, '.btn-primary'],
  ],
} as const

export const buildingRoles = {
  '.entry .monogram': 'Monogramm',
  '.entry h2': 'Gebäudetitel',
  '.entry dt': 'Bezeichnung',
  '.entry dd': 'Menge',
  '.entry .lore': 'Geschichte',
}

export const spacing = [
  ['--cf-unit', 'w-(--cf-unit)', 'Grundschritt'],
  ['--cf-tight', 'w-tight', 'Symbol und Text · gap-tight'],
  ['--cf-gap', 'w-panel', 'Gruppen · gap-panel'],
  ['--cf-pad', 'w-inset', 'Innenabstand · p-inset, gap-inset'],
  ['p-5', 'w-5', 'Spielfläche ab lg'],
  ['p-6', 'w-6', 'Anmeldung'],
  ['p-8', 'w-8', 'Anmeldung ab sm'],
  ['p-12', 'w-12', 'Anmeldung ab lg'],
  ['py-24', 'w-24', 'Startseite'],
] as const
