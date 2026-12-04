"""Finite support and elapsed-time fixtures for experiment 2. Standard library only."""
from dataclasses import asdict, dataclass
from fractions import Fraction as F
import json
from typing import NamedTuple

from experiment_recipe_batching import WEEK, week_targets


class Flow(NamedTuple):
    # Per hour. Waterworks uses one energy per water; power uses one water per ten energy.
    solar: int
    power: F
    water: F
    steel_energy: F
    drink: F

    @property
    def cooling(self):
        return self.power / F(10)


def layer(solar, supported_power, demand, steel, protected, water_store=True):
    """Allocate only previously supported energy; take resident water before cooling."""
    available = solar + supported_power
    ordinary_water = min(10, F(available*10, 10+steel))
    reserved = min(available, demand, 10) if protected and water_store and ordinary_water < demand else 0
    residual = min(F(1), F(available-reserved, 10-reserved+steel))
    water = reserved + (10-reserved)*residual
    accepted = water if water_store else 0
    drink = min(accepted, demand)
    power = 10*min(2, accepted-drink)
    return Flow(solar, power, water, steel*residual, drink)


def trial(solar, demand, steel, protected, prior_power=0, water_store=True):
    """Named fixture budgets only. A failed four-layer search is inconclusive."""
    layers = []
    supported = prior_power
    for _ in range(4):
        row = layer(solar, supported, demand, steel, protected, water_store)
        assert row.water + row.steel_energy <= solar + supported
        layers.append(row)
        if row.power == supported:
            return layers
        if row.power < supported:
            # No water store excludes all cooling. A reduced proposal alone cannot
            # decide whether an established loop should instead continue partially.
            if prior_power and not water_store:
                return trial(solar, demand, steel, protected, 0, water_store)
            raise ValueError('no certificate for partial continuation in this fixture')
        supported = row.power
    raise ValueError('no finite certificate within this fixture search')


def settle(solar, demand, steel, history=0, water_store=True):
    ordinary = trial(solar, demand, steel, False, history, water_store)
    if ordinary[-1].drink == demand:
        return False, ordinary
    return True, trial(solar, demand, steel, True, history, water_store)


def ordinary_continuation(solar, demand, steel, supported_power):
    """Test one proposed rate against gross claims at empty positive-capacity stores."""
    ordinary = layer(solar, supported_power, demand, steel, False)
    if ordinary.power != supported_power or ordinary.drink != demand:
        return None
    assert ordinary.cooling + ordinary.drink <= ordinary.water
    assert ordinary.water + ordinary.steel_energy <= solar + supported_power
    return ordinary


def startup_checks():
    # Static full-rate witness with zero solar or 2 solar is inward at both stores.
    # Neither balance proves these rates are reachable from empty buffers.
    for solar, demand in [(0, 0), (2, 4)]:
        assert solar+20 >= 10 and 10 >= demand+2
        _, rows = settle(solar, demand, 0)
        assert rows == [Flow(solar, 0, solar, 0, min(demand, solar))]
    assert trial(4, 2, 20, False) == [Flow(4, 0, F(4, 3), F(8, 3), F(4, 3))]
    protected, rows = settle(4, 2, 20)
    # Reserve only until ORDINARY sharing covers drinking demand; after that
    # distribute the whole supported budget in the ordinary one-to-two ratio.
    assert protected
    assert [(r.water, r.power) for r in rows] == [
        (F(18, 7), F(40, 7)), (F(68, 21), F(260, 21)), (F(344, 63), 20), (8, 20)]
    assert rows[-1] == Flow(4, 20, 8, 16, 2)
    assert all(r.drink == 2 and r.drink + r.cooling <= r.water for r in rows)
    # Same settled facts, same ordinary trial, despite a successful protected trial.
    assert settle(4, 2, 20) == (protected, rows)
    assert settle(4, 2, 20, history=20) == (False, [rows[-1]])
    # No feasible critical route through a missing store. Ordinary production spills.
    dry = settle(4, 2, 20, water_store=False)[1][-1]
    assert dry == Flow(4, 0, F(4, 3), F(8, 3), 0)
    assert dry.water - dry.drink - dry.cooling == F(4, 3)
    assert settle(4, 2, 20, history=20, water_store=False)[1][-1] == dry
    # An alternative residual policy pays exactly 2 to water and 2 to steel.
    alternative = without_plant(4, 0)
    assert alternative == Flow(4, 0, 2, 2, 2) and alternative.water-alternative.drink == 0
    # Monotone convergence need not yield finite enabling. A nonmonotone
    # simultaneous best response can even alternate (both choose the empty path).
    x = F(0)
    for k in range(1, 21):
        x = (1+x)/2
        assert x == 1-F(1, 2**k) < 1
    x = 0
    for k in range(1, 21):
        x = 1-x
        assert x == k%2
    # Residents can drink 5 here, but ordinary cooling cannot maintain full power.
    partial = layer(0, 20, 5, 20, False)
    assert (partial.drink, partial.power) == (5, F(50, 3))
    assert ordinary_continuation(0, 5, 20, 20) is None
    try:
        settle(0, 5, 20, history=20)
    except ValueError as exc:
        assert 'partial continuation' in str(exc)
    else:
        raise AssertionError('partial support was silently settled')
    print('cold, protected, established and zero-capacity certificates passed')


HOUR = 3600000  # ms
SCALE = 3*HOUR  # integer stock/accounting units per native unit


@dataclass
class Account:
    time: int = 0
    stock: int = SCALE
    solar: int = 0
    power: int = 0
    made: int = 0
    steel_energy: int = 0
    drunk: int = 0
    cooling: int = 0
    exported: int = 0
    prior_power: int = 0
    event: int = 0
    protected: bool = False
    last_release: int | None = None  # effective ms, selected cold-start fixture


def without_plant(solar, stock):
    """Plant ineligible. Protect the current shortfall, then give residual energy to steel."""
    ordinary = min(10, F(solar, 3))
    water = min(2, solar) if stock == 0 and ordinary < 2 else ordinary
    return Flow(solar, 0, water, solar-water, 2 if stock else min(2, water))


class Path:
    """Fixture-specific constant-rate segments, split at exact effective times."""
    def __init__(self, case, continuation, saved=None):
        self.case = case
        self.continuation = continuation
        if saved is not None:
            state, rates = json.loads(saved)
            self.s = Account(**state)
            self.set_rate(Flow(*(F(v, 3) for v in rates)))
            return
        self.s = Account()
        if case == 'cold startup':
            self.s.stock = 0
            self.start_from_seed(4)
        elif case == 'seed removal':
            # Stock can fund full cooling. The resulting net water rate is positive.
            self.set_rate(layer(4, 20, 2, 20, False))
        else:
            self.s.stock = 2*SCALE//3
            self.set_rate(without_plant(4, self.s.stock))

    def checkpoint(self):
        return json.dumps([asdict(self.s), self.units[:5]])

    def set_rate(self, flow):
        self.rate = flow
        rates = (*flow, flow.cooling)
        self.units = tuple(int(3*v) for v in rates)
        assert all(u == 3*v for u, v in zip(self.units, rates))

    def start_from_seed(self, solar):
        # Cold facts only: first seek ordinary support, then a finite protected witness.
        needs_protection, witness = settle(solar, 2, 20)
        flow = witness[-1]
        if needs_protection:
            ordinary = ordinary_continuation(solar, 2, 20, flow.power)
            if ordinary is not None:
                # The certificate justifies the rate. Only advance() changes the accounts.
                self.s.last_release = self.s.time
                needs_protection = False
                flow = ordinary
        self.s.protected = needs_protection
        self.set_rate(flow)

    def cold_boundary(self):
        s = self.s
        s.event += 1
        if s.event in (1, 2):
            s.exported += s.stock
            s.stock = 0
        if s.event == 1:  # solar disconnects; both stores are empty
            flow = ordinary_continuation(0, 2, 20, self.rate.power)
            assert flow is not None  # independent analytic expectation for this fixture
            self.set_rate(flow)
        elif s.event == 2:  # waterworks loses eligibility; no cooling water remains
            self.set_rate(Flow(0, 0, 0, 0, 0))
            s.protected = True
        else:
            # Waterworks returns at hour 3. Only independent solar at hours 4 and 5
            # can now seed work. Former elapsed operation confers no entitlement.
            self.start_from_seed({3: 0, 4: 2, 5: 4}[s.event])

    def advance(self, end):
        s = self.s
        assert end >= s.time
        while s.time < end:
            stop = end
            if self.case == 'cold startup' and s.event < 5:
                stop = min(end, (s.event + 1)*HOUR)
            elif self.case == 'seed removal' and not s.event:
                stop = min(end, HOUR)
            elif self.case == 'stock' and s.event == 0:
                deficit = self.units[4] - self.units[2]
                duration, remainder = divmod(s.stock, deficit)
                assert remainder == 0
                stop = min(end, s.time+duration)
            elif self.case == 'stock' and s.event == 1:
                stop = min(end, 2*HOUR)
            dt = stop-s.time
            solar, power, water, steel, drink, cooling = self.units
            s.solar += solar*dt
            s.power += power*dt
            s.made += water*dt
            s.steel_energy += steel*dt
            s.drunk += drink*dt
            s.cooling += cooling*dt
            s.stock += (water-drink-cooling)*dt
            assert s.stock >= 0
            s.prior_power = int(self.rate.power)  # actual positive elapsed interval
            s.time = stop
            if self.case == 'cold startup' and s.event < 5 and stop == (s.event + 1)*HOUR:
                self.cold_boundary()
            elif self.case == 'seed removal' and not s.event and stop == HOUR:
                s.exported = s.stock  # authorized draw empties the buffer as solar disconnects
                s.stock = 0
                prior = s.prior_power if self.continuation else 0
                s.protected, rows = settle(0, 2, 20, prior)
                self.set_rate(rows[-1])
                s.event = 1
            elif self.case == 'stock' and s.event == 0 and s.stock == 0:
                s.event = 1
                s.protected = True
                self.set_rate(without_plant(4, s.stock))
            elif self.case == 'stock' and s.event == 1 and stop == 2*HOUR:
                s.event = 2
                s.protected = False
                self.set_rate(without_plant(6, s.stock))


def elapsed_checks():
    for case, continuation in [('stock', False), ('seed removal', False), ('seed removal', True)]:
        for name, targets in week_targets():
            if name == 'boundary':
                targets = sorted(set(targets) | {h*HOUR+d for h in (1, 2) for d in (-1, 0, 1)})
            path = Path(case, continuation)
            for t in targets:
                path.advance(t)
                s = path.s
                a = min(t, HOUR)
                b = t-a
                if case == 'stock':
                    c = max(0, t-2*HOUR)
                    # Integrals from the independent hand calendar; scaled stock units.
                    expected = (12*t+6*c, 0, 4*a+6*b, 8*a+6*b+6*c, 6*t, 0, 0)
                    opening = 2*SCALE//3
                    assert s.event == int(t>=HOUR)+int(t>=2*HOUR)
                    assert s.protected == (HOUR<=t<2*HOUR)
                else:
                    running = b if continuation else 0
                    expected = (12*a, 60*(a+running), 24*a+20*running, 48*a+40*running,
                                6*(a+running), 6*(a+running), 5*SCALE if t>=HOUR else 0)
                    opening = SCALE
                    assert s.prior_power == (20 if t and (t <= HOUR or continuation) else 0)
                    assert s.event == int(t>=HOUR)
                    assert s.protected == (t>=HOUR and not continuation)
                assert (s.solar, s.power, s.made, s.steel_energy, s.drunk, s.cooling, s.exported) == expected
                assert s.solar+s.power == s.made+s.steel_energy
                assert s.stock == opening+s.made-s.drunk-s.cooling-s.exported
                if name == 'boundary' and t in (0, HOUR-1, HOUR, HOUR+1, 2*HOUR, WEEK):
                    snap = path.checkpoint()
                    path.advance(t)
                    assert path.checkpoint() == snap
                    path = Path(case, continuation, snap)
                    path.advance(t)
                    assert path.checkpoint() == snap
        print(case, 'continue:', continuation, 'all ten seven-day schedules matched')


def cold_elapsed_checks():
    # Hand calendar in thirds of a native unit per hour. All accounts start at zero.
    boundaries = [h*HOUR for h in range(6)]
    off = (0, 0, 0, 0, 0, 0)
    full_power = (12, 60, 24, 48, 6, 6)
    right_rates = [full_power, (0, 60, 20, 40, 6, 6), off, off, (6, 0, 6, 0, 6, 0), full_power]
    for name, targets in week_targets():
        if name == 'boundary':
            targets = sorted(set(targets) | {h+d for h in boundaries for d in (-1, 0, 1)
                                            if h+d >= 0})
        path = Path('cold startup', True)
        for t in targets:
            path.advance(t)
            s = path.s
            full = min(t, HOUR) + max(0, t-5*HOUR)
            no_solar = min(HOUR, max(0, t-HOUR))
            weak_seed = min(HOUR, max(0, t-4*HOUR))
            gross = (12*full + 6*weak_seed, 60*(full+no_solar),
                     24*full + 20*no_solar + 6*weak_seed, 48*full + 40*no_solar,
                     6*(full+no_solar+weak_seed), 6*(full+no_solar))
            assert (s.solar, s.power, s.made, s.steel_energy, s.drunk, s.cooling) == gross
            assert s.solar+s.power == s.made+s.steel_energy
            assert s.exported == 12*HOUR*(t >= HOUR) + 8*HOUR*(t >= 2*HOUR)
            assert s.stock == s.made-s.drunk-s.cooling-s.exported >= 0
            assert s.event == min(t//HOUR, 5)
            assert path.units == right_rates[s.event]
            assert s.protected == (2*HOUR <= t < 5*HOUR)
            assert s.last_release == (5*HOUR if t >= 5*HOUR else 0)
            assert s.prior_power == (20 if 0 < t <= 2*HOUR or t > 5*HOUR else 0)
            if name == 'boundary' and any(abs(t-h) <= 1 for h in boundaries):
                snap = path.checkpoint()
                path.advance(t)
                assert path.checkpoint() == snap
                path = Path('cold startup', True, snap)
                path.advance(t)
                assert path.checkpoint() == snap
        assert t == WEEK
    print('certified cold opening, release, collapse and restart: all ten schedules matched')


if __name__ == '__main__':
    startup_checks()
    elapsed_checks()
    cold_elapsed_checks()
    import sys
    if sys.argv[1:] == ['--benchmark']:
        from timeit import repeat
        for label, args in [('cold', (4, 2, 20)), ('running', (4, 2, 20, 20))]:
            samples = repeat(lambda: settle(*args), repeat=6, number=500)[1:]
            print('samples', 3, label, *(round(v*2000, 2) for v in samples))
