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
        self.s = State(ice=ops+1, energy=2*(ops+1)*HOUR)
        self.s.ice -= 1
        self.s.starts += 1
        if mode != 'D':
            self.s.energy -= 2*HOUR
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


MINUTE = HOUR//60
SIX = 6*MINUTE


class Mixed:
    """Original energy-limited waterworks. All its funding or rate changes are on six-minute boundaries."""
    def __init__(self, mode, interrupted, saved=None):
        self.mode = mode
        self.interrupted = interrupted
        self.off = (30 if interrupted else 18)*MINUTE
        self.s = State(ice=1) if saved is None else State(**json.loads(saved))
        self.events = []
        if saved is None:
            self.try_start(0)

    def sunny(self, t):
        return t < self.off and not (self.interrupted and SIX <= t < 2*SIX)

    def try_start(self, t):
        s = self.s
        if not s.ice or s.starts > s.completed:
            return
        if self.mode == 'A':
            if s.energy < 2*HOUR:
                return
            s.energy -= 2*HOUR
        elif not self.sunny(t):
            assert s.energy == 0  # these openings have no stored alternative power
            return
        s.ice -= 1
        s.starts += 1
        self.events.append((t, 'start'))

    def advance(self, end):
        s = self.s
        assert s.time <= end <= WEEK
        while s.time < min(end, self.off):
            t = min(end, (s.time//SIX+1)*SIX)
            dt = t-s.time
            sun = self.sunny(s.time)
            if self.mode == 'D':
                earned = 10*dt if sun else 0
                work = earned//2 if s.starts > s.completed else 0
                s.energy += earned-2*work
                s.water += work
                s.made += work
                s.work += work
            elif s.starts > s.completed:
                s.work += 10*dt
            if self.interrupted and t == SIX:
                bought = s.ice >= 1
                self.events.append((t, 'buy ice', bought))
                s.ice -= int(bought)
            if self.mode == 'A' and sun and t % SIX == 0:
                s.energy += HOUR
            assert s.work <= HOUR
            if s.work == HOUR:
                s.work = 0
                s.completed += 1
                if self.mode == 'A':
                    s.water += HOUR
                    s.made += HOUR
                self.events.append((t, 'complete'))
            if self.interrupted and t == 2*SIX:
                s.ice += 1
                self.events.append((t, 'delivery'))
            if self.mode == 'D' and self.interrupted and s.starts > s.completed:
                if t == SIX:
                    self.events.append((t, 'pause'))
                if t == 2*SIX:
                    self.events.append((t, 'resume'))
            self.try_start(t)
            s.time = t
        s.time = end
        events, self.events = self.events, []
        return s.observe(), events


def mixed_checks():
    for interrupted in (False, True):
        for mode in ('A', 'D'):
            start_a = (18 if interrupted else 12)*MINUTE
            off = (30 if interrupted else 18)*MINUTE
            if mode == 'A':
                rows = [(start_a, 'start'), (start_a+SIX, 'complete')]
            else:
                finish = (18 if interrupted else 12)*MINUTE
                rows = [(0, 'start'), (finish, 'complete')]
                if interrupted:
                    rows.extend([(finish, 'start'), (off, 'complete')])
            if interrupted:
                rows.extend([(SIX, 'buy ice', mode == 'A'), (2*SIX, 'delivery')])
                if mode == 'D':
                    rows.extend([(SIX, 'pause'), (2*SIX, 'resume')])
            rows.sort(key=lambda e:e[0])  # hand order at ties is stable
            dates = [e[0] for e in rows]
            for name, targets in week_targets():
                if name == 'boundary':
                    checks = {t+d for t in (0, SIX, 2*SIX, 15*MINUTE, 3*SIX, 4*SIX, off)
                              for d in (-1, 0, 1) if t+d >= 0}
                    targets = sorted(set(targets) | checks) + [WEEK]
                pool = Mixed(mode, interrupted)
                pos = 0
                for t in targets:
                    actual, events = pool.advance(t)
                    dt = min(t, off)
                    if interrupted:
                        dt -= min(SIX, max(0,t-SIX))
                    energy_in = 10*dt
                    if mode == 'A':
                        starts = int(t >= start_a)
                        worked = 10*min(SIX,max(0,t-start_a))
                        made = (worked//HOUR)*HOUR
                        energy = (energy_in//HOUR-2*starts)*HOUR
                    else:
                        starts = 1+int(interrupted and t >= 3*SIX)
                        worked = min(energy_in//2, (1+int(interrupted))*HOUR)
                        made = worked
                        energy = energy_in-2*worked
                    ice = 1+int(interrupted and t >= 2*SIX)-starts-int(interrupted and mode == 'A' and t >= SIX)
                    want = (t, ice, energy, made, worked%HOUR, starts, worked//HOUR,
                            made, 0, 0, 0, 0, UNKNOWN)
                    stop = bisect_right(dates,t)
                    assert actual == want and events == rows[pos:stop], (name, mode, interrupted, t)
                    pos = stop
                    if name == 'boundary' and t in checks:
                        assert pool.advance(t) == (actual, [])
                        pool = Mixed(mode, interrupted, json.dumps(vars(pool.s)))
                        assert pool.advance(t) == (actual, [])
                assert pos == len(rows) and actual[0] == WEEK
            print(mode, 'mixed interruption', interrupted, 'hand calendar and restore passed')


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
        mixed_checks()
