"""Seven-day observation and restore checks for the independent experiment 3 colonies."""
from bisect import bisect_right
from dataclasses import asdict, dataclass, field
import json
from math import ceil, exp, floor, log
from time import perf_counter

from experiment_dynamics import (HOUR, MU, WEEK, Mine, growth, marginal,
                                 reference_guards, week_targets)

DAY = 24*HOUR
G = log(1.5)/24
LAST_ORDER = 4*DAY+1


@dataclass
class Workshop:
    time: int = 0
    population_anchor: float = 200
    housing: int = 400
    anchor_time: int = 0
    demand_anchor: float = 0
    crew: bool = True
    funded: bool = True
    work: int = 0
    goods: int = 0
    trace: list = field(default_factory=lambda: [[0, 'paid one package']])

    def residents(self, target):
        n, need = growth(self.population_anchor, self.housing, G, (target-self.anchor_time)/HOUR)
        return n, self.demand_anchor+need

    def advance(self, target):
        assert self.time <= target
        while self.time < target:
            # Scheduled housing and orders; 72h is the upward five-worker root.
            # Restoring H at 48h gives initial odds 2/3, multiplied by 3/2 at 72h.
            dates = (DAY, 2*DAY, 3*DAY, 4*DAY, LAST_ORDER)
            pos = bisect_right(dates, self.time)
            stop = min(target, dates[pos]) if pos < len(dates) else target
            if self.crew and self.funded:
                stop = min(stop, self.time+2*DAY-self.work)
                self.work += stop-self.time
            self.time = stop
            if stop in (4*DAY, LAST_ORDER):
                success = self.goods >= 1
                self.trace.append([stop, 'spent' if success else 'denied'])
                self.goods -= int(success)
            if self.funded and self.work == 2*DAY:
                self.goods += 1
                self.funded = False
                self.work = 0
                self.trace.append([stop, 'completed'])
            if stop in (DAY, 2*DAY):
                n, self.demand_anchor = self.residents(stop)
                self.housing = 160 if stop == DAY else 400
                self.population_anchor = min(n, self.housing)
                self.anchor_time = stop
                self.trace.append([stop, 'housing '+str(self.housing)])
                if stop == DAY:
                    self.crew = False
                    self.trace.append([stop, 'release three'])
            if stop == 3*DAY:
                self.crew = True
                self.trace.append([stop, 'staff three'])


TRACE = [[0, 'paid one package'], [DAY, 'housing 160'], [DAY, 'release three'],
         [2*DAY, 'housing 400'], [3*DAY, 'staff three'], [4*DAY, 'denied'],
         [4*DAY, 'completed'], [LAST_ORDER, 'spent']]


def workshop_reference(t):
    # Logistic odds and a primitive of N/50, assembled from the hand calendar.
    h = t/HOUR
    a = min(24, h)
    b = min(24, max(0, h-24))
    c = max(0, h-48)
    demand = 8/G*(log((1.5**(a/24)+1)/2) + log((1.5**(c/24)+1.5)/2.5)) + 3.2*b
    if h < 24:
        n = 400/(1+1.5**(-h/24))
    else:
        n = 400/(1+1.5*1.5**(-c/24))
    return n, demand


def mine_oracle(t, dry, release):
    # Integrating factor for the population and independent gross-balance identities.
    k = .1 if t < release else .05
    d = 100*exp(-.1*min(t, release)-.05*max(0,t-release))
    if t < dry:
        n = 350
    else:
        start, n0 = (dry, 350) if t < release else (release, 300)
        u = t-start
        d0 = 100*exp(-.1*start)
        n = 100+exp(-MU*u)*(n0-100+50*MU*k*d0*(exp((MU-k)*u)-1)/(MU-k))
    stock = max(0, 100-d-5*t) if t < dry else 0
    served = 100-d+2*t-stock
    return d, n, stock, served+(350-n)/(50*MU), served


def schedules(roots):
    edges = {DAY, 2*DAY, 3*DAY, 4*DAY, LAST_ORDER, 5*HOUR, 15*HOUR, 20*HOUR}
    for hours in (*roots, 10*log(2), 24+24*log(1.8)/log(3)):
        edges.update((floor(hours*HOUR), ceil(hours*HOUR)))
    checks = {t+d for t in edges for d in (-1, 0, 1)} | {0, WEEK}
    for name, targets in week_targets():
        if name == 'boundary':
            targets = sorted(set(targets) | checks) + [WEEK]
        yield name, targets, checks if name == 'boundary' else set()


def check_weeks():
    mine = Mine.locate()
    roots = reference_guards()
    assert max(abs(x-y) for x,y in zip((mine.dry, mine.release), roots)) < 1e-12
    # Compare caller dates as integers; accrue at the real root within each bracket.
    dates = [ceil(h*HOUR) for h in (mine.dry, mine.release)]
    assert dates == [ceil(h*HOUR) for h in roots]
    for name, targets, checkpoints in schedules(roots):
        workshop = Workshop()
        phase = 0
        worst = 0.
        elapsed = perf_counter()
        for ms in targets:
            while phase < 2 and ms >= dates[phase]:
                phase += 1
            h = ms/HOUR
            assert phase == int(h>=roots[0])+int(h>=roots[1]), (name, ms, 'mine event')
            state = mine.observe(h, phase)
            ref = mine_oracle(h, *roots)
            err = max(abs(a-b) for a,b in zip(state, ref))
            assert err < 1e-10, (name, ms, 'mine', state, ref)
            assert abs(100-state.deposit+2*h-state.drunk-state.stock) < 1e-10
            assert state.requested+1e-10 >= state.drunk and state.residents >= 100
            workshop.advance(ms)
            pop, need = workshop.residents(ms)
            n_ref, need_ref = workshop_reference(ms)
            err = max(err, abs(pop-n_ref), abs(need-need_ref))
            assert err < 1e-10 and 8*h >= need, (name, ms, 'workshop', pop, need)
            worst = max(worst, err)
            assert workshop.crew == (ms < DAY or ms >= 3*DAY), (name, ms, 'crew')
            assert workshop.funded == (ms < 4*DAY)
            work = min(ms, DAY)+max(0, ms-3*DAY) if ms < 4*DAY else 0
            assert workshop.work == work and workshop.goods == int(ms == 4*DAY), (name, ms)
            # Static marginal-boundary alternatives have no hidden time state.
            for limited in (False, True):
                n, drink, industrial = marginal(h, limited)
                assert 100 <= n <= 150 and industrial >= -1e-12
                assert abs(drink+industrial-(2*min(h,24)+3*max(0,h-24))) < 1e-10
            if ms in checkpoints:
                snap = json.dumps([phase, asdict(workshop)])
                workshop.advance(ms)
                assert snap == json.dumps([phase, asdict(workshop)])
                phase, saved = json.loads(snap)
                workshop = Workshop(**saved)
                workshop.advance(ms)
                assert snap == json.dumps([phase, asdict(workshop)])
                assert workshop.trace == [row for row in TRACE if row[0] <= ms]
                assert mine.observe(h, phase) == state
        assert workshop.trace == TRACE and workshop.time == WEEK and phase == 2
        print(name, len(targets), 'calls; max absolute prefix error', worst,
              'verification seconds', round(perf_counter()-elapsed, 4))


if __name__ == '__main__':
    check_weeks()
