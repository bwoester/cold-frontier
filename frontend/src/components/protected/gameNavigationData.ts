// Mock data for planets
export const planets = [
  { id: 1, name: 'Borealis VI', type: 'Ice Planet' },
  { id: 2, name: 'Ignis Prime', type: 'Volcanic Moon' },
  { id: 3, name: 'Verdant Echo', type: 'Forest World' },
]

// Navigation links grouped by category with alternating alignment
export const navigationGroups = [
  {
    title: 'OPERATIONS',
    icon: '🔧',
    alignment: 'left',
    links: [
      { icon: '🪐', text: 'Overview', route: '/game', description: 'Planet status dashboard' },
      {
        icon: '🏗️',
        text: 'Buildings',
        route: '/game/buildings',
        description: 'Construct and upgrade planetary facilities',
      },
      {
        icon: '🔬',
        text: 'Research',
        route: '/game/research',
        description: 'Develop new technologies',
      },
      {
        icon: '💱',
        text: 'Trade',
        route: '/game/trade',
        description: 'Trade resources with other players',
      },
      {
        icon: '📊',
        text: 'Economy',
        route: '/game/economy',
        description: 'Economic overview and forecasts',
      },
    ],
  },
  {
    title: 'MILITARY',
    icon: '⚔️',
    alignment: 'right',
    links: [
      {
        icon: '🚀',
        text: 'Shipyard',
        route: '/game/shipyard',
        description: 'Build and manage your fleet',
      },
      {
        icon: '🛡️',
        text: 'Defense',
        route: '/game/defense',
        description: 'Construct planetary defenses',
      },
      {
        icon: '⚔️',
        text: 'Fleet',
        route: '/game/fleet',
        description: 'Fleet management and deployment',
      },
      { icon: '🎲', text: 'Simulator', route: '/game/simulator', description: 'Battle simulator' },
    ],
  },
  {
    title: 'INTELLIGENCE',
    icon: '🌌',
    alignment: 'left',
    links: [
      {
        icon: '🌌',
        text: 'Universe',
        route: '/game/universe',
        description: 'Explore the galactic map',
      },
      {
        icon: '✉️',
        text: 'Messages',
        route: '/game/messages',
        description: 'Communication center',
      },
      {
        icon: '👤',
        text: 'Profile',
        route: '/game/profile',
        description: 'Commander profile and settings',
      },
      { icon: '🤝', text: 'Alliance', route: '/game/alliance', description: 'Alliance management' },
    ],
  },
] as const
