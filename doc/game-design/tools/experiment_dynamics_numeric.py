"""Independent adaptive RK4 check of the smooth regimes in the experiment 3 mine."""
from math import log
from statistics import median
from time import perf_counter

from experiment_dynamics import Mine, reference_guards


def rhs(y, phase):
    deposit, n, _, _, _ = y
    extracted = (10 if phase < 2 else 5)*deposit/100
    requested = n/50
    served = 2+extracted if phase else requested
    mortality = -log(2)/24*n*(1-served/requested) if phase else 0
    return (-extracted, mortality, 2+extracted-served, requested, served)


def shifted(y, h, slope):
    return tuple(v+h*dv for v,dv in zip(y, slope))


def rk4(y, h, phase):
    a = rhs(y, phase)
    b = rhs(shifted(y, h/2, a), phase)
    c = rhs(shifted(y, h/2, b), phase)
    d = rhs(shifted(y, h, c), phase)
    return tuple(v+h*(i+2*j+2*k+l)/6 for v,i,j,k,l in zip(y,a,b,c,d))


def double_step(y, h, phase):
    return rk4(rk4(y, h/2, phase), h/2, phase)


def solution(tolerance):
    t, h, phase = 0., 1., 0
    y = (100., 350., 0., 0., 0.)
    events = []
    accepted = rejected = probes = 0
    while t < 168:
        h = min(h, 168-t)
        coarse = rk4(y, h, phase)
        fine = double_step(y, h, phase)
        error = max(abs(a-b)/(15*(1+abs(b))) for a,b in zip(coarse, fine))
        factor = 2 if not error else min(2, max(.2, .9*(tolerance/error)**.2))
        if error > tolerance:
            rejected += 1
            h *= factor
            continue
        accepted += 1
        # The opening stock is zero with inward flow. On this fixture stock has
        # only one subsequent downward crossing; population then decreases strictly.
        index, level = (2, 0) if phase == 0 else (1, 300)
        if phase < 2 and fine[index] <= level:
            lo, hi = 0., h
            while hi-lo > 1e-12:
                mid = (lo+hi)/2
                probes += 1
                if double_step(y, mid, phase)[index] > level:
                    lo = mid
                else:
                    hi = mid
            dt = (lo+hi)/2
            y = list(double_step(y, dt, phase))
            y[index] = level
            t += dt
            events.append(t)
            phase += 1
        else:
            t += h
            y = fine
        h *= factor
    return y, events, accepted, rejected, probes


def convergence():
    mine = Mine.locate()
    reference = mine.observe(168, 2)
    roots = reference_guards()
    previous = float('inf')
    for tol in (1e-5, 1e-7, 1e-9, 1e-11):
        state, events, accepted, rejected, probes = solution(tol)
        assert len(events) == 2 and events == sorted(events)
        errors = [abs(a-b) for a,b in zip(state, reference)]
        time_error = max(abs(a-b) for a,b in zip(events, roots))
        assert max(errors) < previous
        previous = max(errors)
        print(tol, 'endpoint absolute errors [D,N,S,demand,served]', errors,
              'max guard error h', time_error, 'steps, rejects, root probes', accepted, rejected, probes)
    assert previous < 1e-7 and time_error < 1e-8
    # Fixed environment deterministic replay, with independently located guards.
    assert solution(tol) == (state, events, accepted, rejected, probes)


if __name__ == '__main__':
    import sys
    convergence()
    if sys.argv[1:] == ['--benchmark']:
        samples = []
        for rep in range(6):
            start = perf_counter()
            for _ in range(4):
                solution(1e-9)
            if rep:
                samples.append((perf_counter()-start)*250)
        print('ms/week, 4 paths/sample', samples, 'median', median(samples))
