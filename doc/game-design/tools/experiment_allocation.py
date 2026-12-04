"""Experiment 2: fixed external budgets. Each row is an eligible recipe pool."""
from fractions import Fraction as F
from itertools import permutations, product
from time import perf_counter_ns


def draw(rows, fractions):
    return tuple(sum(a * x for a, x in zip(column, fractions)) for column in zip(*rows))


def allocate(method, requests, budget, active_counts=None):
    """Return fractions in stable key order and number of allocation rounds."""
    rows = [requests[key] for key in sorted(requests)]
    fractions = [F(0)] * len(rows)
    left = list(budget)
    if method == 'shares':
        limits = [min(1, F(b, total)) if total else 1
                  for b, total in zip(budget, map(sum, zip(*rows)))]
        fractions = [min((s for s, a in zip(limits, row) if a), default=1) for row in rows]
        return tuple(fractions), 1
    if method == 'priority':
        for i, row in enumerate(rows):
            x = min([1] + [F(b, a) for b, a in zip(left, row) if a])
            fractions[i] = x
            left = [b - a*x for b, a in zip(left, row)]
        return tuple(fractions), len(rows)
    assert method == 'joint'
    active = list(range(len(rows)))
    rounds = 0
    while active:
        rounds += 1
        if active_counts is not None:
            active_counts.append(len(active))
        slope = tuple(map(sum, zip(*(rows[i] for i in active))))
        step = min([1 - fractions[active[0]]] +
                   [F(b, a) for b, a in zip(left, slope) if a])
        left = [b - a*step for b, a in zip(left, slope)]
        for i in active:
            fractions[i] += step
        active = [i for i in active if fractions[i] < 1 and
                  all(b > 0 for b, a in zip(left, rows[i]) if a)]
    return tuple(fractions), rounds


METHODS = ('shares', 'joint', 'priority')
ONE = [(10,), (20,), (30,)]
TWO = [(20, 10), (20, 20), (20, 0)]


def check(rows, budget, expected):
    # Independent exhaustive integer inequalities. Lexicographic work in ID order
    # is the strict priority objective; sorted fractions score joint max-min.
    feasible = [p for p in product(range(7), repeat=len(rows))
                if all(sum(row[r]*v for row, v in zip(rows, p)) <= 6*b
                       for r, b in enumerate(budget))]
    fair = max(sorted(p) for p in feasible)
    winners = [p for p in feasible if sorted(p) == fair]
    assert winners == [expected[1]] and max(feasible) == expected[2]
    print('sixth-grid feasible points:', len(feasible))
    for method, point in zip(METHODS, expected):
        for order in permutations(range(len(rows))):
            xs, rounds = allocate(method, {i: rows[i] for i in order}, budget)
            assert xs == tuple(F(v, 6) for v in point)
        used = draw(rows, xs)
        assert all(0 <= u <= b for u, b in zip(used, budget))
        print(method, 'fractions, used, idle pools, rounds:', xs, used, xs.count(0), rounds)


def checks():
    check(ONE, (30,), [(3, 3, 3), (3, 3, 3), (6, 6, 0)])
    check(TWO, (30, 10), [(2, 2, 3), (2, 2, 5), (6, 0, 3)])
    # Simultaneous tight resources freeze both consumers; absent supply blocks
    # only its users. Compare exact vertices and both objectives on the same grid.
    check([(1, 0), (0, 1)], (0, 1), [(0, 6), (0, 6), (0, 6)])
    check([(2, 0), (0, 2)], (1, 1), [(3, 3), (3, 3), (3, 3)])
    # Four budgets, five eligible recipes. The first two constraints bind together.
    rows = [(6, 0, 6, 0), (0, 6, 0, 6), (0, 0, 6, 6), (0, 0, 0, 6), (0, 0, 0, 0)]
    budget = (1, 1, 4, 9)
    check(rows, budget, [(1, 1, 2, 3, 6), (1, 1, 3, 5, 6), (1, 1, 3, 5, 6)])
    active_counts = []
    _, rounds = allocate('joint', dict(enumerate(rows)), budget, active_counts)
    assert rounds == 4 and active_counts == [5, 3, 2, 1]
    # ID policy changes the winner when precedence changes, never on registration order.
    xs, _ = allocate('priority', dict(enumerate(reversed(TWO))), (30, 10))
    assert xs == (1, F(1, 2), 0)
    # Acyclic fork: supplier commits 6/h independent of consumers, each needs 6/h.
    # Topological propagation is valid; giving each sibling a private 6/h is not.
    assert allocate('joint', {0:(6,), 1:(6,)}, (6,))[0] == (F(1, 2),)*2
    # Disjoint budgets factor, even if a common slack energy row (max draw 12) is included.
    full = allocate('joint', {0:(6, 0, 5), 1:(0, 6, 7)}, (3, 6, 12))[0]
    split = tuple(allocate('joint', {0:(6,)}, (b,))[0][0] for b in (3, 6))
    assert full == split == (F(1, 2), 1)
    # Eligibility fixed before allocation: one fully staffed, paid 10/h contributor
    # joins one of 20/h in the SAME recipe; a 50/h unpaid contributor adds nothing.
    capacity = sum(rate for rate, crew, paid in [(10, True, True), (20, True, True),
                   (50, True, False), (10, False, True)] if crew and paid)
    assert allocate('joint', {0:(capacity,), 1:(30,)}, (30,))[0] == (F(1, 2),)*2


def benchmark():
    for n in (3, 25, 75, 125):
        requests = {i:TWO[i % 3] for i in range(n)}
        budget = (10*n, 10*n//3)
        samples = {m:[] for m in METHODS}
        for rep in range(6):
            for m in METHODS[rep % 3:] + METHODS[:rep % 3]:
                start = perf_counter_ns()
                for _ in range(20):
                    xs, _ = allocate(m, requests, budget)
                us = (perf_counter_ns()-start)/20000
                if rep:
                    samples[m].append(us)
                assert all(u <= b for u, b in zip(draw(list(requests.values()), xs), budget))
        for m, values in samples.items():
            print('samples', n, m, *(round(v, 2) for v in values))


if __name__ == '__main__':
    import sys
    checks()
    if sys.argv[1:] == ['--benchmark']:
        benchmark()
