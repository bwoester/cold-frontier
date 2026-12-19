export interface Deposit {
  initial: number
  floor: number
  density: number
  rated: number
}

// Each entry adds one fully supplied mine. Equal days activate together.
export function mining({ initial, floor, density, rated }: Deposit, additions: number[]) {
  const events = [...additions].sort((a, b) => a - b)
  const dailyYield = 24 * rated * density
  // Teaching model: half the reserve means half the starting yield, down to the floor.
  // Proportional depletion gives exponential decay in the combined operating time.
  const decay = dailyYield / initial
  const toFloor = Math.log(initial / floor) / decay
  let floorDay = toFloor
  let starts = 0
  for (const [index, day] of events.entries()) {
    if (day >= floorDay) break
    // At time t, n active mines have worked n × t minus their start days.
    starts += day
    floorDay = (toFloor + starts) / (index + 2)
  }

  function at(day: number, before = false) {
    // Each mine contributes its operating time, including time after the floor.
    let mineDays = day
    let count = 1
    for (const start of events) {
      if (start > day || (before && start === day)) break
      mineDays += day - start
      count++
    }
    const atFloor = day >= floorDay
    const reserve = atFloor ? floor : initial * Math.exp(-decay * mineDays)
    const fraction = density * (reserve / initial)
    const perMine = rated * fraction
    const gross = initial - reserve + Math.max(0, mineDays - toFloor) * 24 * perMine
    return {
      day,
      count,
      reserve,
      density: fraction * 100,
      perMine,
      total: count * perMine,
      gross,
      atFloor,
    }
  }

  return { at, events, floorDay }
}

export type Operation = ReturnType<typeof mining>

// Draw both sides of vertical steps and the exact bend at the floor, even on a coarse grid.
export function sample(plan: Operation, end: number, intervals: number) {
  const days = new Set(Array.from({ length: intervals + 1 }, (_, i) => (end * i) / intervals))
  if (plan.floorDay <= end) days.add(plan.floorDay)
  for (const day of plan.events) if (day <= end) days.add(day)
  return [...days]
    .sort((a, b) => a - b)
    .flatMap((day) =>
      plan.events.includes(day) ? [plan.at(day, true), plan.at(day)] : [plan.at(day)],
    )
}
