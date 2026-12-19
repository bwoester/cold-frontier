import { describe, expect, it } from 'vitest'
import { mining, sample } from '../mining'
import { days, presets, startingPlanet } from '../examples'

const one = mining(startingPlanet, [])
const second = mining(startingPlanet, [50])
const steps = mining(startingPlanet, [50, 100])

describe('starting planets with illustrative capacity and reserves', () => {
  it('applies density once, then follows the reciprocal reserve law', () => {
    expect(one.at(0)).toMatchObject({ density: 30, perMine: 30, total: 30, gross: 0 })
    expect(one.at(100)).toMatchObject({ reserve: 36000, density: 7.5, total: 7.5, gross: 36000 })
    expect(one.floorDay).toBe(300)
  })

  it('preserves reserve, density and gross across both activations', () => {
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
    expect(steps.at(100).total).toBeCloseTo(14.4)
    expect(steps.at(100).gross).toBe(43200)
  })

  it('can temporarily trail one mine after expanding', () => {
    expect(second.floorDay).toBe(175)
    expect(second.at(175).total).toBe(3.75)
    expect(second.at(175).total).toBeLessThan(one.at(175).total)
    expect(second.at(200).total).toBeGreaterThan(one.at(200).total)
  })

  it('splits inside an interval and continues even through later activations', () => {
    expect(steps.floorDay).toBe(150)
    expect(steps.at(150)).toMatchObject({ reserve: 18000, density: 1.875, gross: 54000 })
    expect(steps.at(300)).toMatchObject({ reserve: 18000, total: 5.625, gross: 74250 })
    const extra = mining(startingPlanet, [200, 50, 100, 200])
    expect(extra.at(200).gross).toBe(steps.at(200).gross)
    expect(extra.at(201).gross).toBe(steps.at(200).gross + 5 * 24 * 1.875)
  })

  it('handles a fractional crossing and a mine starting exactly on the floor', () => {
    const plan = mining(startingPlanet, [51, 175.5])
    expect(plan.floorDay).toBe(175.5)
    expect(plan.at(175.5)).toMatchObject({ reserve: 18000, gross: 54000, total: 5.625 })
    expect(plan.at(176).gross).toBe(54000 + 12 * 5.625)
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

// Mining quantities only. The Java scenarios cover settlement, overflow, orders and restore.
describe('deposit-extraction.feature', () => {
  const fixture = { initial: 4, floor: 5 / 2, density: 1, rated: 16 }
  const seconds = (value: number) => value / 86400

  it('earns the first unit at 10/99 hours for the water operation', () => {
    const plan = mining({ initial: 100, floor: 20, density: 1, rated: 10 }, [])
    expect(plan.at(10 / 99 / 24).gross).toBeCloseTo(1, 10)
    expect(plan.at(seconds(425)).reserve).toBeCloseTo((100 * 36000) / 36425, 10)
  })

  it('reaches the floor at minute 9 regardless of storage', () => {
    const plan = mining(fixture, [])
    expect(plan.floorDay).toBeCloseTo(seconds(540), 12)
    expect(plan.at(seconds(1800))).toMatchObject({ reserve: 5 / 2, gross: 3 + 11 / 16 })
  })

  it('doubles capacity at second 300, crosses the floor and earns two whole ice plus a third', () => {
    const plan = mining(fixture, [seconds(300)])
    expect(plan.at(seconds(300)).gross).toBeCloseTo(1, 12)
    expect(plan.floorDay).toBeCloseTo(seconds(420), 12)
    expect(plan.at(seconds(564)).gross).toBeCloseTo(2, 12)
    expect(plan.at(seconds(660)).reserve).toBe(5 / 2)
    expect(plan.at(seconds(660)).gross).toBeCloseTo(2 + 1 / 3, 12)
  })
})
