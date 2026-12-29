import {
  ArrowLeftRight,
  ChartColumn,
  Crosshair,
  Factory,
  FlaskConical,
  House,
  Mail,
  Orbit,
  Rocket,
  Send,
  Shield,
  User,
  Users,
} from '@lucide/vue'

export const colonies = ['Frosthafen', 'Ignis Prime', 'Verdant Echo'] as const

export const navigationGroups = [
  {
    label: 'Kolonie',
    links: [
      { path: '/game', name: 'game-dashboard', label: 'Übersicht', icon: House },
      { path: '/game/buildings', name: 'buildings', label: 'Gebäude', icon: Factory },
      { path: '/game/research', name: 'research', label: 'Forschung', icon: FlaskConical },
      { path: '/game/trade', name: 'trade', label: 'Handel', icon: ArrowLeftRight },
      { path: '/game/economy', name: 'economy', label: 'Wirtschaft', icon: ChartColumn },
    ],
  },
  {
    label: 'Militär',
    links: [
      { path: '/game/shipyard', name: 'shipyard', label: 'Schiffbau', icon: Rocket },
      { path: '/game/defense', name: 'defense', label: 'Verteidigung', icon: Shield },
      { path: '/game/fleet', name: 'fleet', label: 'Flotten', icon: Send },
      { path: '/game/simulator', name: 'simulator', label: 'Simulator', icon: Crosshair },
    ],
  },
  {
    label: 'Kommunikation',
    links: [
      { path: '/game/universe', name: 'universe', label: 'Universum', icon: Orbit },
      { path: '/game/messages', name: 'messages', label: 'Nachrichten', icon: Mail },
      { path: '/game/profile', name: 'profile', label: 'Profil', icon: User },
      { path: '/game/alliance', name: 'alliance', label: 'Allianzen', icon: Users },
    ],
  },
]

export const gamePages = navigationGroups.flatMap(({ links }) =>
  links.map(({ path, name, label }) => ({ path, name, meta: { title: label } })),
)
