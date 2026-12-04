"""Experiment 3. Hours and native quantities in formulas, integer ms for caller times."""
from dataclasses import dataclass
from decimal import Decimal as D, localcontext
from math import exp, expm1, log, log1p
from typing import NamedTuple

from experiment_recipe_batching import WEEK, week_targets

HOUR = 3_600_000
MU = log(2)/24


def growth(n, housing, g, hours):
    """Population and integral of N/50 for a supported interval, 0 <= n <= H."""
    if not n or not g or n == housing:
        return n, n*hours/50
    rise = expm1(g*hours)
    return (n*(1+rise)/(1+n*rise/housing),
            housing*log1p(n*rise/housing)/(50*g))


def marginal(t, limited):
    # A continuously eligible industrial sink uses leftover water. Stock stays empty.
    u = max(0, t-24)
    if limited:
        n = 150-50*exp(-MU*u)
        demand = 3*u + expm1(-MU*u)/MU
    else:
        g = log(3)/24
        stop = log(1.8)/g
        n, demand = growth(100, 400, g, min(u, stop))
        if u >= stop:
            n, demand = 150, demand+3*(u-stop)
    drink = 2*min(t, 24)+demand
    return n, drink, 2*min(t, 24)+3*u-drink


def isolated_checks():
    n, drink = growth(100, 400, log(3)/24, 24)
    assert abs(n-200) < 1e-12 and abs(drink-192*log(1.5)/log(3)) < 1e-12
    assert growth(0, 400, 1, 24) == (0, 0) and growth(100, 400, 0, 24) == (100, 48)
    for t, n in [(0, 200), (24, 150), (168, 100.78125)]:
        fixed = shortage(Water(0,200,0,0,0), .1, t)
        assert fixed.residents == n and fixed.drunk == 2*t
        assert abs(fixed.requested-(2*t + 2*(1-2**(-t/24))/MU)) < 1e-12
    assert marginal(24, True) == marginal(24, False) == (100, 48, 0)
    assert marginal(168, False)[0] == 150 and marginal(168, True)[0] == 149.21875
    # Compare remaining amounts with identical original deposit and initial 10/h.
    for t, stepped, finite in [(0, 100, 100), (5, 50, 56.25), (10, 25, 25),
                               (15, 0, 6.25), (20, 0, 0), (168, 0, 0)]:
        assert max(0, 100-10*min(t, 5)-5*max(0, t-5)) == stepped
        assert max(0, 10-t/2)**2 == finite
        assert 100*exp(-t/10) > 0
    # A earns a whole unit every 30 minutes, with a claim each 15 minutes.
    # D supplies a steady 2/h against the same fixed demand of 4/h.
    served = 0
    for claim in range(1, 4*168+1):
        served += int(claim%2 == 0)
        fluid = claim/2
        assert served == int(fluid)
        assert fluid-served == (0.5 if claim%2 else 0)
    assert served == 336
    print('isolated population, coverage, deposit and fixed-demand checks passed')


def root(f, left, right, iterations):
    """Bracket a decreasing sign change. Never apply to the trivial opening root."""
    assert f(left) > 0 and f(right) < 0
    for _ in range(iterations):
        mid = (left+right)/2
        if mid in (left, right):
            break
        if f(mid) > 0:
            left = mid
        else:
            right = mid
    return left, right


def decay_integral(k, u):
    return -expm1(-k*u)/k


class Water(NamedTuple):
    deposit: float
    residents: float
    stock: float
    requested: float
    drunk: float


def shortage(start, k, u):
    # E = k*D; 2/h independent supply, N' = -mu*(N-100-50*k*D).
    d, n, _, request, drunk = start
    weight = 50*MU*k*d/(MU-k)
    pop = 100+(n-100-weight)*exp(-MU*u)+weight*exp(-k*u)
    need = (100*u+(n-100-weight)*decay_integral(MU,u)+weight*decay_integral(k,u))/50
    served = 2*u-d*expm1(-k*u)
    return Water(d*exp(-k*u), pop, 0, request+need, drunk+served)


def reservoir(t):
    d = 100*exp(-t/10)
    return Water(d, 350, -100*expm1(-t/10)-5*t, 7*t, 7*t)


def reference_guards():
    # Separate 60-digit expressions. Bound each crossing strictly inside a millisecond.
    with localcontext() as ctx:
        ctx.prec = 60
        mu = D(2).ln()/24
        k = D('0.1')
        first = root(lambda t: 100*(1-(-k*t).exp())-5*t, D(10), D(20), 150)
        a = sum(first)/2
        def residents(t, onset):
            u = t-onset
            return (100+250*(-mu*u).exp() + 50*mu*k*100*(-k*onset).exp()*
                    ((-k*u).exp()-(-mu*u).exp())/(mu-k))
        second = root(lambda t: residents(t, a)-300, D(20), D(48), 150)
        for bracket, residual in [(first, lambda t: 100*(1-(-k*t).exp())-5*t),
                                  (second, lambda t: residents(t, a)-300)]:
            tick = int(bracket[0]*HOUR)
            assert tick == int(bracket[1]*HOUR)
            assert residual(D(tick)/HOUR) > 0 > residual(D(tick+1)/HOUR)
        # Later shortage onset increases N after onset (the initial deficit is
        # positive). Both uncertainty endpoints give the same grid classification.
        tick = int(second[0]*HOUR)
        for onset in first:
            assert residents(D(tick)/HOUR, onset) > 300 > residents(D(tick+1)/HOUR, onset)
        return float(a), float(sum(second)/2)


@dataclass(frozen=True)
class Mine:
    dry: float
    release: float
    dry_state: Water
    release_state: Water

    @classmethod
    def locate(cls):
        a = sum(root(lambda t: reservoir(t).stock, 10., 20., 60))/2
        dry = reservoir(a)._replace(stock=0)
        b = sum(root(lambda t: shortage(dry, .1, t-a).residents-300, 20., 48., 60))/2
        return cls(a, b, dry, shortage(dry, .1, b-a)._replace(residents=300))

    def observe(self, t, phase):
        if phase == 0:
            return reservoir(t)
        if phase == 1:
            return shortage(self.dry_state, .1, t-self.dry)
        return shortage(self.release_state, .05, t-self.release)


if __name__ == '__main__':
    isolated_checks()
    mine = Mine.locate()
    reference = reference_guards()
    assert max(abs(x-y) for x,y in zip((mine.dry, mine.release), reference)) < 1e-12
    print('shortage and crew release (h)', reference, 'week', mine.observe(168, 2))
