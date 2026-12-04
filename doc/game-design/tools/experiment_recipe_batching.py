"""Offline model A experiment. All fixture times and funded work are exact milliseconds."""

import argparse
from bisect import bisect_right
from dataclasses import astuple, dataclass
from itertools import accumulate, product
import json
from statistics import median
from time import perf_counter

from verify_resource_model import WEEK_SECONDS, irregular_steps


WEEK = WEEK_SECONDS * 1000
MINUTE = 60_000


@dataclass
class State:
    time: int = 0
    ice: int = 168001
    energy: int = 336002
    water: int = 0
    capacity: int = 168000
    lost: int = 0
    work: int = 0
    funded: bool = False
    paused: bool = False
    blocked: bool = False
    cursor: int = 0


class Records:
    """Ordered full event and transaction lists. Drain after observation."""
    def __init__(self):
        self.audit = []
        self.ledger = []

    def start(self, t):
        self.audit.append((t, 'start'))
        self.ledger.append((t, -1, -2, 0))

    def complete(self, t, accepted):
        self.audit.append((t, 'complete', accepted, 1 - accepted))
        if accepted:
            self.ledger.append((t, 0, 0, 1))


class Pool:
    def __init__(self, individual, state, period=3600, commands=()):
        """Attach fixture inputs and state. Construction has no domain effects."""
        self.individual = individual
        self.s = state
        self.period = period
        self.commands = commands
        self.records = Records()
        self.crossings = 0
        self.prefixes = 0

    @classmethod
    def settle_founding(cls, individual, state, period=3600, commands=()):
        """First domain settlement, given founding stock and already admitted commands."""
        assert state.cursor == 0 and not state.funded and not state.work and not state.blocked
        pool = cls(individual, state, period, commands)
        if commands and commands[0][0] == state.time:
            pool.advance(state.time)  # The command boundary includes the eligible-start phase.
        else:
            pool.start()
        return pool

    def start(self):
        s = self.s
        if s.funded or s.paused:
            return
        if s.ice and s.energy >= 2:
            s.ice -= 1
            s.energy -= 2
            s.funded = True
            s.blocked = False
            self.records.start(s.time)
        elif not s.blocked:
            s.blocked = True
            self.records.audit.append((s.time, 'blocked', s.ice, s.energy))

    def finish(self):
        s = self.s
        accepted = int(s.water < s.capacity)
        s.water += accepted
        s.lost += 1 - accepted
        s.work = 0
        s.funded = False
        self.records.complete(s.time, accepted)
        self.crossings += 1

    def span(self, end, include_end):
        s = self.s
        if end == s.time:
            return
        if s.funded and not s.paused:
            if self.individual:
                while s.funded:
                    crossing = s.time + self.period - s.work
                    if crossing > end or (crossing == end and not include_end):
                        break
                    s.time = crossing
                    self.finish()
                    self.start()
                if s.funded:
                    s.work += end - s.time
            else:
                self.prefix(end, include_end)
        s.time = end

    def prefix(self, end, include_end):
        s = self.s
        self.prefixes += 1
        total = s.work + end - s.time
        budget = min(s.ice, s.energy // 2)
        # Exclude an exact right-end crossing if player actions are due first.
        count = min((total - int(not include_end)) // self.period, budget + 1)
        starts = min(count, budget)
        accepted = min(count, s.capacity - s.water)
        first = s.time + self.period - s.work
        for i in range(count):
            t = first + i * self.period
            self.records.complete(t, int(i < accepted))
            if i < starts:
                self.records.start(t)
        s.water += accepted
        s.lost += count - accepted
        s.ice -= starts
        s.energy -= 2 * starts
        s.funded = starts == count
        s.work = total - count * self.period if s.funded else 0
        if not s.funded:
            s.blocked = True
            self.records.audit.append((first + (count - 1) * self.period, 'blocked', s.ice, s.energy))

    def boundary(self, t, kind, amount):
        s = self.s
        self.span(t, include_end=False)
        if kind == 'buy':
            paid = s.ice >= amount
            self.records.audit.append((t, 'buy', paid))
            if paid:
                s.ice -= amount
                self.records.ledger.append((t, -amount, 0, 0))
        if s.work == self.period:
            self.finish()
        if kind == 'capacity':
            lost = max(0, s.water - amount)
            s.capacity = amount
            s.water -= lost
            s.lost += lost
            self.records.audit.append((t, kind, amount, lost))
            if lost:
                self.records.ledger.append((t, 0, 0, -lost))
        if kind in ('pause', 'resume'):
            s.paused = kind == 'pause'
            self.records.audit.append((t, kind))
        self.start()

    def advance(self, end):
        s = self.s
        assert end >= s.time
        while s.cursor < len(self.commands) and self.commands[s.cursor][0] <= end:
            self.boundary(*self.commands[s.cursor])
            s.cursor += 1
        self.span(end, include_end=True)

    def restore(self):
        # The fixture's period and immutable command log are supplied on reconnect.
        self.s = State(*json.loads(json.dumps(astuple(self.s))))


def week_targets():
    for width in (WEEK_SECONDS, 86400, 21600, 3600, 600, 60, 10, 1):
        yield str(width), range(width * 1000, WEEK + 1, width * 1000)
    cuts = [s * 1000 for s in accumulate(irregular_steps())]
    yield 'irregular', cuts
    extra = {0, 3599, 3600, 3601, WEEK // 2 - 1, WEEK // 2, WEEK // 2 + 1, WEEK - 1}
    yield 'boundary', sorted(set(cuts) | extra) + [WEEK]


def week_checks(spare):
    # Independent calendar: explicitly list each completion and the resulting
    # transactions. Slice the expected trace by absolute time, not by solver count.
    times = list(range(3600, WEEK + 1, 3600))
    audit = [(0, 'start')]
    ledger = [(0, -1, -2, 0)]
    for t in times:
        audit.extend([(t, 'complete', 1, 0), (t, 'start')])
        ledger.extend([(t, 0, 0, 1), (t, -1, -2, 0)])
    if not spare:
        audit[-1] = (WEEK, 'blocked', 0, 2)
        ledger.pop()
    for name, targets in week_targets():
        pools = [Pool.settle_founding(mode, State(ice=168000 + spare)) for mode in (True, False)]
        offset = 0
        for t in targets:
            done = bisect_right(times, t)
            stop = 1 + 2 * done
            exhausted = t == WEEK and not spare
            starts = 1 + done - exhausted
            expected = State(t, 168000 + spare - starts, 336002 - 2 * starts, done,
                             work=t - (times[done - 1] if done else 0), funded=not exhausted, blocked=exhausted)
            for pool in pools:
                pool.advance(t)
                assert pool.s == expected, (name, t)
                assert pool.records.audit == audit[offset:stop], (name, t, 'audit')
                assert pool.records.ledger == ledger[offset:stop], (name, t, 'ledger')
                pool.records.audit.clear()
                pool.records.ledger.clear()
                if name == 'boundary' and t in (3599, 3600, WEEK // 2):
                    pool.restore()
                    pool.advance(t)
                    assert pool.s == expected and not pool.records.audit and not pool.records.ledger
            offset = stop
        assert offset == len(audit)
        print('spare', spare, name, len(targets), 'calls;', pools[0].crossings, 'individual crossings;',
              pools[1].prefixes, 'batch evaluations')


def finite_checks():
    # Begin from a settled, prepaid checkpoint. Change which ingredient binds.
    for budget, work, step, scarce in product(range(5), (0, 4, 9), range(85), ('ice', 'energy')):
        ice = budget + int(scarce == 'energy')
        energy = 2 * budget + int(scarce == 'ice') * 2 + 1
        crossings = [12 * k - work for k in range(1, budget + 2)]
        due = [t for t in crossings if t <= step]
        starts = sum(t <= step for t in crossings[:-1])
        funded = len(due) <= budget
        expected = State(step, ice - starts, energy - 2 * starts, len(due),
                         work=work + step - 12 * len(due) if funded else 0,
                         funded=funded, blocked=not funded)
        for individual in (True, False):
            pool = Pool(individual, State(ice=ice, energy=energy, work=work, funded=True), period=12)
            pool.advance(step)
            assert pool.s == expected
            events = []
            postings = []
            for index, t in enumerate(due):
                events.append((t, 'complete', 1, 0))
                postings.append((t, 0, 0, 1))
                if index < starts:
                    events.append((t, 'start'))
                    postings.append((t, -1, -2, 0))
                else:
                    events.append((t, 'blocked', expected.ice, expected.energy))
            assert pool.records.audit == events and pool.records.ledger == postings
    print('2550 finite funding fixtures passed')


def boundary_checks():
    # Hand calendars: issued commands and expected ordered events in game minutes.
    cases = [
        ('buy at founding', 1, 2, 1, [(0, 'buy', 1)],
         [(0, 'buy', True), (0, 'blocked', 0, 2)]),
        ('buy at 6', 2, 4, 9, [(6, 'buy', 1)],
         [(0, 'start'), (6, 'buy', True), (6, 'complete', 1, 0), (6, 'blocked', 0, 2)]),
        ('buy at 7', 2, 4, 9, [(7, 'buy', 1)],
         [(0, 'start'), (6, 'complete', 1, 0), (6, 'start'), (7, 'buy', False),
          (12, 'complete', 1, 0), (12, 'blocked', 0, 0)]),
        ('capacity', 4, 8, 1, [(12, 'capacity', 0), (18, 'capacity', 2)],
         [(0, 'start'), (6, 'complete', 1, 0), (6, 'start'), (12, 'complete', 0, 1),
          (12, 'capacity', 0, 1), (12, 'start'), (18, 'complete', 0, 1),
          (18, 'capacity', 2, 0), (18, 'start'), (24, 'complete', 1, 0), (24, 'blocked', 0, 0)]),
        ('pause', 2, 4, 9, [(3, 'pause', 0), (9, 'resume', 0)],
         [(0, 'start'), (3, 'pause'), (9, 'resume'), (12, 'complete', 1, 0), (12, 'start'),
          (18, 'complete', 1, 0), (18, 'blocked', 0, 0)]),
    ]
    for name, ice, energy, cap, script, trace in cases:
        commands = [(t * MINUTE, kind, value) for t, kind, value in script]
        expected = [(t * MINUTE, *event) for t, *event in trace]
        end = 25 * MINUTE
        dates = {t for t, *_ in expected}
        cuts = sorted({end} | {t + d for t in dates for d in (-1, 0, 1) if t + d >= 0})
        for individual, targets in product((True, False), ([end], cuts)):
            opening = State(ice=ice, energy=energy, capacity=cap)
            pool = Pool.settle_founding(individual, opening, 6 * MINUTE, commands)
            ref = State(ice=ice, energy=energy, capacity=cap)
            pos = 0
            for t in targets:
                pool.advance(t)
                rows = []
                postings = []
                while pos < len(expected) and expected[pos][0] <= t:
                    row = expected[pos]
                    when, kind, *args = row
                    if ref.funded and not ref.paused:
                        ref.work += when - ref.time
                    ref.time = when
                    delta = (0, 0, 0)
                    if kind == 'start':
                        delta = (-1, -2, 0)
                        ref.funded = True
                    elif kind == 'complete':
                        assert ref.work == 6 * MINUTE
                        delta = (0, 0, args[0])
                        ref.lost += args[1]
                        ref.funded = False
                        ref.work = 0
                    elif kind == 'blocked':
                        assert args == [ref.ice, ref.energy]
                        ref.blocked = True
                    else:
                        ref.cursor += 1
                        if kind == 'buy' and args[0]:
                            delta = (-1, 0, 0)
                        elif kind == 'capacity':
                            ref.capacity, loss = args
                            ref.lost += loss
                            delta = (0, 0, -loss)
                        elif kind in ('pause', 'resume'):
                            ref.paused = kind == 'pause'
                    if any(delta):
                        postings.append((when, *delta))
                        ref.ice += delta[0]
                        ref.energy += delta[1]
                        ref.water += delta[2]
                    rows.append(row)
                    pos += 1
                if ref.funded and not ref.paused:
                    ref.work += t - ref.time
                ref.time = t
                assert (pool.s, pool.records.audit, pool.records.ledger) == (ref, rows, postings), (name, t)
                pool.records.audit.clear()
                pool.records.ledger.clear()
                pool.advance(t)
                assert pool.s == ref and not pool.records.audit and not pool.records.ledger
                saved = json.dumps(astuple(pool.s))
                pool = Pool(individual, State(*json.loads(saved)), pool.period, commands)
                assert pool.s == ref and not pool.records.audit and not pool.records.ledger
                pool.advance(t)
                assert pool.s == ref and not pool.records.audit and not pool.records.ledger
            assert pos == len(expected)
    print('five boundary scripts passed, direct and cut, including settled restores')


def timed_run(individual, targets):
    before = perf_counter()
    pool = Pool.settle_founding(individual, State())
    audits = postings = 0
    for t in targets:
        pool.advance(t)
        audits += len(pool.records.audit)
        postings += len(pool.records.ledger)
        pool.records.audit.clear()
        pool.records.ledger.clear()
    elapsed = perf_counter() - before
    assert pool.s == State(WEEK, 0, 0, 168000, funded=True)
    assert audits == postings == 336001
    return elapsed


def benchmark():
    for name, targets in week_targets():
        samples = {True: [], False: []}
        for rep in range(6):  # warmup pair, then five measured pairs, alternating order
            for individual in (rep % 2 == 0, rep % 2 != 0):
                elapsed = timed_run(individual, targets)
                if rep:
                    samples[individual].append(elapsed)
        for individual, values in samples.items():
            print(name, 'individual' if individual else 'batched',
                  'seconds', [round(v, 5) for v in values], 'median', round(median(values), 5))
    # Standalone microtimings. They do not sum to elapsed advancement time.
    for rep in range(5):
        records = Records()
        before = perf_counter()
        records.start(0)
        for t in range(3600, WEEK + 1, 3600):
            records.complete(t, 1)
            records.start(t)
        output_seconds = perf_counter() - before
        s = State(WEEK, 0, 0, 168000, funded=True)
        before = perf_counter()
        for _ in range(10000):
            s = State(*json.loads(json.dumps(astuple(s))))
        print('full output emission', round(output_seconds, 5),
              's; 10000 JSON checkpoint round trips', round(perf_counter() - before, 5), 's')

    record_costs()


def record_costs():
    """Isolate crossing times and each reporting stream on a known full week."""
    for _ in range(5):
        before = perf_counter()
        times = list(range(3600, WEEK + 1, 3600))
        calendar_seconds = perf_counter() - before
        before = perf_counter()
        audit = [(0, 'start')]
        for t in times:
            audit.append((t, 'complete', 1, 0))
            audit.append((t, 'start'))
        audit_seconds = perf_counter() - before
        before = perf_counter()
        ledger = [(0, -1, -2, 0)]
        for t in times:
            ledger.append((t, 0, 0, 1))
            ledger.append((t, -1, -2, 0))
        ledger_seconds = perf_counter() - before
        assert len(audit) == len(ledger) == 336001
        print('calendar / audit / ledger seconds', calendar_seconds, audit_seconds, ledger_seconds)
        del times, audit, ledger


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--benchmark', action='store_true')
    if parser.parse_args().benchmark:
        benchmark()
    else:
        finite_checks()
        boundary_checks()
        for spare in (0, 1):
            week_checks(spare)
