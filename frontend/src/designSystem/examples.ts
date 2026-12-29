// Catalogue of uses and production classes. All measurements come from the canvas.
export const palettes = {
  'Spiel · frontier.css und Basis': [
    ['bg-slate-900', 'Seitenbasis', 'bg-slate-900'],
    ['--cf-night', 'Grundfläche', 'bg-night'],
    ['--cf-text', 'Text', 'bg-(--cf-text)'],
    ['--cf-muted', 'Kontext', 'bg-muted'],
    ['--cf-ice', 'Akzent & Fokus', 'bg-ice'],
    ['--cf-warning', 'Knappheit', 'bg-warning'],
    ['--cf-line', 'Kontur', 'bg-line'],
    ['--cf-highlight', 'Aktive Zeile', 'bg-(--cf-highlight)'],
  ],
  'Öffentlicher Bereich · theme.css': [
    ['bg-darkest', 'Ungenutzt', 'bg-darkest'],
    ['bg-darker', 'Fußzeile', 'bg-darker'],
    ['bg-dark', 'Kartenbasis', 'bg-dark'],
    ['text-blue-200', 'Fließtext', 'bg-blue-200'],
    ['text-light', 'Überschrift', 'bg-light'],
    ['bg-primary', 'Hauptaktion', 'bg-primary'],
    ['bg-primary-dark', 'Ungenutzt', 'bg-primary-dark'],
    ['text-secondary', 'Häkchen', 'bg-secondary'],
  ],
} as const

export const pairs = [
  ['Wasservorrat', 'text-(--cf-text) bg-night'],
  ['Lagerkapazität', 'text-muted bg-night'],
  ['Zur Übersicht', 'text-ice bg-night'],
  ['−60/h', 'text-warning bg-night'],
  ['Register', 'text-slate-100 bg-primary'],
  ['Frontier', 'text-primary bg-dark'],
  ['Features', 'text-light bg-dark'],
  ['Startseite', 'text-blue-200 bg-slate-900'],
] as const

export const typography = {
  'Spiel und gemeinsame Rollen': [
    ['Kolonietitel', 'Frosthafen', null, 'header.cf-panel h1'],
    ['Bereich & Gebäude', 'Eisenmine', 'cf-heading'],
    ['Uhr', '03:17:04', 'text-2xl tabular-nums'],
    ['Flottensumme', '12 Schiffe', null, '.holo-card dd'],
    ['Kartentext', 'Zufluss 40/h', 'cf-panel'],
    ['Lagermenge', '4.820', 'font-bold tabular-nums'],
    ['Link', 'Zur Übersicht', 'cf-link'],
    ['Versorgungswarnung', 'Versorgung prüfen', null, '.game-warning summary span'],
    ['Wortmarke', 'Cold Frontier', null, 'aside header > div'],
    ['Menüeintrag', 'Schiffbau', 'game-link'],
    ['Aktiver Bauauftrag', 'Eisförderanlage', null, '.holo-card strong'],
    ['Bauauftrag in Warteschlange', 'Wohnkomplex', null, '.holo-card progress + div'],
    ['Karten- & Ressourcenlabel', 'Wasservorrat', 'cf-label'],
    ['Kapazität', '/ 1.200', 'text-xs text-muted'],
    ['Verlustrate', '−60/h', 'text-xs text-warning'],
  ],
  'Öffentlicher Bereich': [
    [
      'Startseite',
      'Orbit',
      'text-5xl md:text-6xl font-extrabold leading-tight bg-gradient-to-r from-light to-primary bg-clip-text text-transparent',
    ],
    ['Aufruf', 'Planet', 'text-5xl text-light'],
    ['Anmeldung', 'Login', 'text-4xl font-bold text-light'],
    ['Abschnitt', 'Features', 'text-4xl text-light'],
    ['Spielvorschau', 'Gameplay', 'text-3xl text-light'],
    ['Öffentliche Wortmarke', 'COLD', 'text-3xl font-bold text-light'],
    ['Merkmal', 'Economy', 'text-2xl text-light'],
    ['Fußzeilenlogo', 'COLD', 'text-2xl font-bold text-light'],
    ['Fußzeilentitel', 'Community', 'text-lg text-light'],
    ['Einleitung', 'Start your colony', 'text-lg text-blue-200 leading-relaxed'],
    ['Zitat', 'A cold morning.', 'text-lg italic text-blue-100 leading-relaxed'],
    ['Fußzeilenlink', 'Features', 'text-blue-200'],
    ['Anbieter', 'Continue', 'font-semibold'],
    ['Öffentliche Aktion', 'Register', 'font-medium text-slate-100'],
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
  ['gap-2', 'w-2', 'Ressourcen'],
  ['gap-2.5', 'w-2.5', 'Menüsymbol → Text'],
  ['--cf-gap', 'w-(--cf-gap)', 'HoloCard · gap-3'],
  ['--cf-pad', 'w-(--cf-pad)', 'Gebäudekarte · p-4'],
  ['p-5', 'w-5', 'Spielfläche ab lg'],
  ['p-6', 'w-6', 'Anmeldung'],
  ['p-8', 'w-8', 'Anmeldung ab sm'],
  ['p-12', 'w-12', 'Anmeldung ab lg'],
  ['py-24', 'w-24', 'Startseite'],
] as const
