"""Reproduce the isolated reference calculations in doc/resource-model-study.md."""

from decimal import Decimal, localcontext
from fractions import Fraction
from itertools import product, repeat
import math


WEEK_SECONDS = 7 * 24 * 3600


def irregular_steps():
    remaining = WEEK_SECONDS
    seed = 95
    while remaining:
        seed = (1664525 * seed + 1013904223) % 2**32
        seconds = min(remaining, 1 + seed % 3600)
        yield seconds
        remaining -= seconds


def check_partition(label, steps, expected_calls, deposit_reference):
    elapsed = completions = remainder = calls = 0
    deposit = 100.0
    for seconds in steps:
        earned, remainder = divmod(remainder + 5 * seconds, 18)
        completions += earned
        elapsed += seconds
        calls += 1
        assert (completions, remainder) == divmod(5 * elapsed, 18), (label, elapsed)
        deposit *= math.exp(-seconds / 36000)

    assert (calls, elapsed, completions, remainder) == (expected_calls, WEEK_SECONDS, 168000, 0)
    error = abs(Decimal.from_float(deposit) - deposit_reference)
    assert error <= Decimal("1e-10") * (1 + deposit_reference), (label, error)
    print(f"{label:>9}  {calls:6} calls  {completions} complete  carry {remainder}/18  deposit {deposit:.15e}")


def check_funding():
    cases = 0
    for budget, progress, step in product(range(5), (0, Fraction(1, 3), Fraction(3, 4)), range(85)):
        potential = Fraction(step, 12)
        work = min(potential, 1 - progress + budget)
        completed = math.floor(progress + work)
        starts = min(completed, budget)

        # The opening unit was already funded. List each possible crossing time
        # on the potential-work axis, including one last completion without a start.
        crossings = [k - progress for k in range(1, budget + 2)]
        assert completed == sum(t <= potential for t in crossings)
        assert starts == sum(t <= potential for t in crossings[:-1])
        cases += 1
    assert cases == 1275
    print(f"{cases} finite funding cases agree")


def check_allocation():
    feasible = [
        (steel, chemicals, mine)
        for steel, chemicals, mine in product(range(7), repeat=3)
        if 20 * (steel + chemicals + mine) <= 180 and 10 * steel + 20 * chemicals <= 60
    ]
    best_score = max(sorted(point) for point in feasible)
    winners = [point for point in feasible if sorted(point) == best_score]
    assert len(feasible) == 102 and winners == [(2, 2, 5)]
    print(f"{len(feasible)} of 343 allocations feasible, unique optimum {winners[0]}/6")


def downstream_stock(hours):
    return 100 * (1 - (-hours / 10).exp()) - 5 * hours


def check_depletion_root():
    # Exclude the root at opening. Stock is strictly decreasing after 10 h.
    lower, upper = Decimal(10), Decimal(20)
    assert downstream_stock(lower) > 0 > downstream_stock(upper)
    for _ in range(120):
        midpoint = (lower + upper) / 2
        if downstream_stock(midpoint) > 0:
            lower = midpoint
        else:
            upper = midpoint
    assert downstream_stock(lower) >= 0 >= downstream_stock(upper)
    assert upper - lower < Decimal("1e-34")
    assert f"{lower:.13f}" == f"{upper:.13f}" == "15.9362426004004"
    print(f"first positive shortage root {midpoint:.13f} h")


if __name__ == "__main__":
    with localcontext() as context:
        context.prec = 60
        reference = 100 * Decimal("-16.8").exp()
        for width in (604800, 86400, 21600, 3600, 600, 60, 10, 1):
            count, tail = divmod(WEEK_SECONDS, width)
            assert tail == 0
            check_partition(f"{width} s", repeat(width, count), count, reference)
        check_partition("seed 95", irregular_steps(), 353, reference)
        check_funding()
        check_allocation()
        check_depletion_root()
