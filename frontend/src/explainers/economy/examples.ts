export const days = 365
export const startingPlanet = { initial: 72000, floor: 18000, density: 0.3, rated: 100 }
export const presets = [
  { title: 'One mine throughout', events: [], day: 100 },
  { title: 'Second mine on day 50', events: [50], day: 175 },
  { title: 'Stepwise · days 50, 100', events: [50, 100], day: 100 },
  { title: 'Aggressive · 10, 20, 30', events: [10, 20, 30], day: 90 },
]
