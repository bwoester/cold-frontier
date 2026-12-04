"""Final #95 comparison. Only the two constant-rate portfolios have timed implementations."""
from bisect import bisect_right
from dataclasses import dataclass
import json
from statistics import median
from time import perf_counter

from experiment_recipe_batching import WEEK, week_targets

HOUR = 3_600_000  # ms. Also the integer scale per unit of water, power and work.
CLAIM = HOUR // 4
CARGO = 900
UNKNOWN, NONE, HALF, FULL = -1, 0, 1, 2  # coverage in halves, or no prior claim


@dataclass
class State:
    time: int = 0
    ice: int = 0
    energy: int = 0
    water: int = 0
    work: int = 0
    starts: int = 0
    completed: int = 0
    made: int = 0
    drunk: int = 0
    unmet: int = 0
    lost: int = 0
    shipped: int = 0
    coverage: int = UNKNOWN

    def observe(self):
        return (self.time, self.ice, self.energy, self.water, self.work, self.starts,
                self.completed, self.made, self.drunk, self.unmet, self.lost,
                self.shipped, self.coverage)


class Waterworks:
    """One already eligible, pooled recipe with enough stock to fund every start."""
    def __init__(self, mode, rate, saved=None):
        self.mode = mode
        self.rate = rate
        self.events = []
        self.evaluations = 0
        if saved is not None:
            self.s = State(**json.loads(saved))
            return
        assert rate in (2, 1000) and mode in ('individual A', 'batched A', 'D')
        ops = 168*rate
        self.s = State(ice=ops, energy=(2*ops if mode != 'D' else 2*(ops+1))*HOUR, starts=1)
        if mode == 'D':
            self.cover(0, HALF if rate == 2 else FULL)

    def cover(self, time, level):
        if self.s.coverage != level:
            self.s.coverage = level
            self.events.append((time, 'coverage', level))

    def credit(self, amount):
        s = self.s
        s.made += amount
        excess = max(0, s.water+amount-CARGO*HOUR)
        s.water += amount-excess
        s.lost += excess

    def shipment(self, end):
        s = self.s
        success = s.water >= CARGO*HOUR
        self.events.append((end, 'ship', success))
        if success:
            s.water -= CARGO*HOUR
            s.shipped += CARGO*HOUR

    def span(self, end):
        s = self.s
        dt = end-s.time
        amount = self.rate*dt
        n, s.work = divmod(s.work+amount, HOUR)
        # Proven opening budget. Every completion funds exactly one next unit.
        s.ice -= n
        s.starts += n
        s.completed += n
        ship = self.rate == 1000 and end % HOUR == 0
        if self.mode == 'D':
            s.energy -= 2*amount
            served = min(4*dt, s.water+amount)
            s.drunk += served
            s.unmet += 4*dt-served
            s.made += served
            self.credit(amount-served)
            if ship:
                self.shipment(end)
        else:
            s.energy -= 2*n*HOUR
            # An order cannot spend a completion exactly at its effective time.
            due = int(n > 0 and s.work == 0 and ship)
            self.credit((n-due)*HOUR)
            if ship:
                self.shipment(end)
                self.credit(due*HOUR)
            if end % CLAIM == 0:
                served = min(s.water, HOUR)
                s.water -= served
                s.drunk += served
                s.unmet += HOUR-served
                self.cover(end, FULL if served else NONE)
        s.time = end
        self.evaluations += 1

    def advance(self, end):
        s = self.s
        assert s.time <= end <= WEEK
        while s.time < end:
            stop = end
            if self.mode != 'D':
                stop = min(stop, (s.time//CLAIM+1)*CLAIM)
                if self.mode == 'individual A':
                    stop = min(stop, s.time+(HOUR-s.work)//self.rate)
            elif self.rate == 1000:
                stop = min(stop, (s.time//HOUR+1)*HOUR)
            self.span(stop)
        return self.read()

    def read(self):
        events, self.events = self.events, []
        return self.s.observe(), events


def expected(mode, rate, t):
    """Absolute-time accounting: count crossings, claims and ships on separate calendars."""
    whole, work = divmod(rate*t, HOUR)
    hours, within = divmod(t, HOUR)
    if mode == 'D':
        made = rate*t
        served = min(4,rate)*t
        missed = 4*t-served
        water = min(CARGO*HOUR, max(0,rate-4)*within)
        level = HALF if rate == 2 else FULL
        power = 2*((168*rate+1)*HOUR-made)
    else:
        made = whole*HOUR
        claims = t//CLAIM
        served = min(claims, whole)*HOUR
        missed = claims*HOUR-served
        water = min(CARGO, max(0, rate*within//HOUR-within//CLAIM))*HOUR
        level = UNKNOWN if not claims else NONE if rate == 2 and claims%2 else FULL
        power = 2*(168*rate-whole)*HOUR
    shipped = hours*CARGO*HOUR if rate == 1000 else 0
    loss = made-served-water-shipped
    return (t, 168*rate-whole, power, water, work, whole+1, whole, made, served,
            missed, loss, shipped, level)


def calendar(mode, rate):
    if mode == 'D':
        rows = [(0, 'coverage', HALF if rate == 2 else FULL)]
    elif rate == 2:
        rows = [(k*CLAIM, 'coverage', NONE if k%2 else FULL) for k in range(1,673)]
    else:
        rows = [(CLAIM, 'coverage', FULL)]
    if rate == 1000:
        rows.extend((h*HOUR, 'ship', True) for h in range(1,169))
    return rows


def checks():
    for rate in (2, 1000):
        for mode in ('individual A', 'batched A', 'D'):
            rows = calendar(mode, rate)
            dates = [event[0] for event in rows]
            for name, targets in week_targets():
                if name == 'boundary':
                    edges = (0, CLAIM, HOUR//2, 903*3600, 904*3600, CARGO*HOUR//996, HOUR, WEEK)
                    restore = {e+d for e in edges for d in (-1,0,1) if 0 <= e+d <= WEEK}
                    targets = sorted(set(targets) | restore) + [WEEK]
                pool = Waterworks(mode, rate)
                pos = 0
                for t in targets:
                    state, events = pool.advance(t)
                    stop = bisect_right(dates,t)
                    assert state == expected(mode, rate, t), (mode, rate, name, t, state)
                    assert events == rows[pos:stop], (mode, rate, name, t, events)
                    pos = stop
                    if name == 'boundary' and t in restore:
                        assert pool.advance(t) == (state, [])
                        pool = Waterworks(mode, rate, json.dumps(vars(pool.s)))
                        assert pool.advance(t) == (state, [])
                assert pos == len(rows) and state[0] == WEEK
            print(mode, rate, 'ten schedules and restore passed')


def timed(mode, rate, targets):
    begin = perf_counter()
    pool = Waterworks(mode, rate)
    count = 0
    for t in targets:
        state, events = pool.advance(t)
        count += len(events)
    elapsed = (perf_counter()-begin)*1000
    assert state == expected(mode, rate, WEEK) and count == len(calendar(mode, rate))
    return elapsed, pool.evaluations


def benchmark():
    modes = ('individual A', 'batched A', 'D')
    for rate in (2, 1000):
        for width in (168*HOUR, HOUR, 60_000, 1000):
            targets = range(width, WEEK+1, width)
            samples = {m:[] for m in modes}
            counts = {}
            for rep in range(6):
                for m in modes[rep%3:]+modes[:rep%3]:
                    elapsed, counts[m] = timed(m, rate, targets)
                    if rep:
                        samples[m].append(elapsed)
            for m, values in samples.items():
                print(rate, width//1000, m, counts[m],
                      *(round(v,3) for v in values), 'median', round(median(values),3))

    values = []
    pool = Waterworks('batched A', 1000)
    for rep in range(6):
        begin = perf_counter()
        for _ in range(WEEK//1000):
            pool.read()
        if rep:
            values.append((perf_counter()-begin)*1000)
    print('604800 unchanged snapshots (ms)', *(round(v,3) for v in values))


if __name__ == '__main__':
    import sys
    if '--benchmark' in sys.argv:
        benchmark()
    else:
        checks()
