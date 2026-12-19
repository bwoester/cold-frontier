export const days = 365
export const startingPlanet = { initial: 72000, floor: 4500, density: 0.3, rated: 100 }
export const presets: {
  title: string
  events: number[]
  day: number
  metric: 'density' | 'total'
}[] = [
  { title: 'One mine throughout', events: [], day: 100, metric: 'density' },
  { title: 'Second mine on day 50', events: [50], day: 175, metric: 'total' },
  { title: 'Stepwise · days 50, 100', events: [50, 100], day: 100, metric: 'density' },
  { title: 'Aggressive · 10, 20, 30', events: [10, 20, 30], day: 90, metric: 'density' },
]
