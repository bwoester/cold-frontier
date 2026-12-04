"""Independent adaptive RK4 check of the smooth regimes in the experiment 3 mine."""
from dataclasses import asdict, dataclass, field
import json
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


@dataclass
class Integrator:
    tolerance: float
    t: float = 0.
    h: float = 1.
    phase: int = 0
    y: tuple = (100., 350., 0., 0., 0.)
    events: list = field(default_factory=list)
    accepted: int = 0
    rejected: int = 0
    probes: int = 0

    def advance(self, end):
        assert end >= self.t
        while self.t < end:
            h = min(self.h, end-self.t)
            coarse = rk4(self.y, h, self.phase)
            fine = double_step(self.y, h, self.phase)
            error = max(abs(a-b)/(15*(1+abs(b))) for a,b in zip(coarse, fine))
            factor = 2 if not error else min(2, max(.2, .9*(self.tolerance/error)**.2))
            self.h = h*factor
            if error > self.tolerance:
                self.rejected += 1
                continue
            self.accepted += 1
            # Stock rises initially, then has one downward crossing. Population
            # subsequently decreases. Each accepted step can locate the first guard.
            index, level = (2, 0) if self.phase == 0 else (1, 300)
            if self.phase < 2 and fine[index] <= level:
                lo, hi = 0., h
                while hi-lo > 1e-12:
                    mid = (lo+hi)/2
                    self.probes += 1
                    if double_step(self.y, mid, self.phase)[index] > level:
                        lo = mid
                    else:
                        hi = mid
                dt = (lo+hi)/2
                self.y = list(double_step(self.y, dt, self.phase))
                self.y[index] = level
                self.t += dt
                self.events.append(self.t)
                self.phase += 1
            else:
                self.t += h
                self.y = fine


def solution(tolerance):
    solver = Integrator(tolerance)
    solver.advance(168)
    return solver.y, solver.events, solver.accepted, solver.rejected, solver.probes


def partition_checks(tolerance):
    from experiment_dynamics import HOUR
    from experiment_dynamics_week import mine_oracle, schedules
    roots = reference_guards()
    for name, targets, checkpoints in schedules(roots):
        solver = Integrator(tolerance)
        maxima = [0.]*5
        for ms in targets:
            t = ms/HOUR
            solver.advance(t)
            assert solver.phase == sum(t >= g for g in roots), (name, ms, solver.events)
            ref = mine_oracle(t, *roots)
            for i, (actual, expected) in enumerate(zip(solver.y, ref)):
                error = abs(actual-expected)
                assert error <= 1e-10*(1+abs(expected)), (name, ms, i, actual, expected)
                maxima[i] = max(maxima[i], error)
            if ms in checkpoints:
                saved = json.dumps(asdict(solver))
                solver.advance(t)
                assert json.dumps(asdict(solver)) == saved
                uninterrupted = solver
                solver = Integrator(**json.loads(saved))
                uninterrupted.advance(168)
                replay = Integrator(**json.loads(saved))
                replay.advance(168)
                assert json.dumps(asdict(uninterrupted)) == json.dumps(asdict(replay))
                solver.advance(t)
                assert json.dumps(asdict(solver)) == saved
        guard_error = max(abs(a-b) for a,b in zip(solver.events, roots))
        assert guard_error < 1e-8
        print(name, 'prefix maxima', maxima, 'guard h', guard_error,
              'accepted steps', solver.accepted)


def convergence():
    mine = Mine.locate()
    reference = mine.observe(168, 2)
    roots = reference_guards()
    previous = float('inf')
    for tol in (1e-5, 1e-7, 1e-9, 1e-11, 1e-12, 1e-13):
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
    import argparse
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--partitions', action='store_true')
    parser.add_argument('--check-tolerance', type=float, default=1e-13)
    parser.add_argument('--benchmark', action='store_true')
    args = parser.parse_args()
    if args.check_tolerance <= 0:
        parser.error('step tolerance must be positive')
    convergence()
    if args.partitions:
        partition_checks(args.check_tolerance)
    if args.benchmark:
        samples = {'analytic': [], 'adaptive': []}
        for rep in range(6):
            order = ('analytic', 'adaptive') if rep%2 == 0 else ('adaptive', 'analytic')
            for method in order:
                start = perf_counter()
                for _ in range(4):
                    if method == 'analytic':
                        mine = Mine.locate()
                        state = mine.observe(168, 2)
                    else:
                        state = solution(1e-13)[0]
                ms = (perf_counter()-start)*250
                assert abs(state[1]-103.748976543) < 1e-6
                if rep:
                    samples[method].append(ms)
        for method, values in samples.items():
            print(method, 'ms/week, 4 paths/sample', values, 'median', median(values))
