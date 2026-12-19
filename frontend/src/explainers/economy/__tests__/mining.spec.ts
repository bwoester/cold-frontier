import { describe, expect, it } from 'vitest'
import { mining, sample } from '../mining'
import { days, presets, startingPlanet } from '../examples'

const one = mining(startingPlanet, [])
const second = mining(startingPlanet, [50])
const steps = mining(startingPlanet, presets[2]!.events)

describe('what changes when a player adds ice mines', () => {
  it('starts identical planets at 30% density and applies it once', () => {
    expect(one.at(0)).toMatchObject({ density: 30, perMine: 30, total: 30, gross: 0 })
    expect(steps.at(49)).toEqual(one.at(49))
  })

  it('raises total output without an instant loss of density or work', () => {
    for (const [day, prior] of [
      [50, one],
      [100, second],
    ] as const) {
      const before = prior.at(day)
      expect(steps.at(day, true)).toEqual(before)
      expect(steps.at(day)).toEqual({
        ...before,
        count: before.count + 1,
        total: before.perMine * (before.count + 1),
      })
    }
  })

  it('ties density to ice removed, regardless of how many mines did the work', () => {
    // One mine for 50 days, then two for 25 days, equals one for 100 days.
    expect(second.at(75).gross).toBeCloseTo(one.at(100).gross)
    expect(second.at(75).density).toBeCloseTo(one.at(100).density)
    expect(one.at(100).density).toBeLessThan(one.at(75).density)
  })

  it('depletes the shared deposit faster and reduces later yield per mine', () => {
    for (const [slower, faster] of [
      [one, second],
      [second, steps],
    ] as const) {
      expect(faster.at(120).gross).toBeGreaterThan(slower.at(120).gross)
      expect(faster.at(120).density).toBeLessThan(slower.at(120).density)
      expect(faster.at(120).perMine).toBeLessThan(slower.at(120).perMine)
      expect(faster.floorDay).toBeLessThan(slower.floorDay)
    }
  })

  it('distinguishes ice extracted so far from the hourly rate in the stepwise example', () => {
    expect(steps.at(150).gross).toBeGreaterThan(one.at(150).gross)
    expect(steps.at(150).total).toBeLessThan(one.at(150).total)
    expect(steps.at(210).total).toBeGreaterThan(one.at(210).total)
  })

  it('delaying the second mine preserves density and yield for longer', () => {
    const delayed = mining(startingPlanet, [80, 100])
    expect(delayed.at(100).count).toBe(steps.at(100).count)
    expect(delayed.at(100).density).toBeGreaterThan(steps.at(100).density)
    expect(delayed.at(100).perMine).toBeGreaterThan(steps.at(100).perMine)
  })

  it('keeps producing at a steady positive rate once the reserve stops shrinking', () => {
    const floor = steps.at(steps.floorDay)
    expect(floor.reserve).toBe(startingPlanet.floor)
    expect(floor.gross).toBe(startingPlanet.initial - startingPlanet.floor)
    expect(floor.perMine).toBeGreaterThan(0)
    const later = steps.at(steps.floorDay + 10)
    expect(later.reserve).toBe(floor.reserve)
    expect(later.density).toBe(floor.density)
    expect(later.gross).toBeCloseTo(floor.gross + 10 * 24 * floor.total)
  })

  it('adds mines at and after the floor without draining the reserve', () => {
    const day = second.floorDay
    const plan = mining(startingPlanet, [day + 1, 50, day, day + 1])
    expect(plan.at(day).gross).toBeCloseTo(second.at(day).gross)
    expect(plan.at(day + 2).reserve).toBe(startingPlanet.floor)
    expect(plan.at(day + 2).total).toBeCloseTo(5 * second.at(day).perMine)
  })

  it.each(presets)('keeps $title independent of chart resolution', ({ events }) => {
    const plan = mining(startingPlanet, events)
    const coarse = sample(plan, days, 1)
    const fine = sample(plan, days, 730)
    expect(fine).toEqual(expect.arrayContaining(coarse))
    expect(coarse.at(-1)).toEqual(plan.at(days))
    expect(coarse).toContainEqual(plan.at(plan.floorDay))
    for (const day of events) expect(coarse.filter((p) => p.day === day)).toHaveLength(2)
  })
})
