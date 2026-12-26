"""The worked example uses the four published hourly flows for revision 11338."""

from pathlib import Path
import re

from register import require


SCENARIO = Path("scenarios/iron-and-steel.md")
COMPARISON = Path("analyses/steel-at-scale.md")


def example(pages, titles):
    if SCENARIO not in pages and COMPARISON not in pages:
        return {}
    require(SCENARIO in pages and COMPARISON in pages, "missing steel example or comparison")

    def building(name, pattern):
        path = Path("buildings", name + ".md")
        require(path in pages, f"missing {path}")
        text = pages[path]
        lines = [line for line in text.splitlines() if line.startswith("**Per hour**")]
        match = len(lines) == 1 and re.fullmatch(r"\*\*Per hour\*\* " + pattern + r"\.\[\^Q3882\]", lines[0])
        require(match, f"{path}: expected one baseline flow citing Q3882")
        return f"[{titles[path]}](../{path.as_posix()})", *map(int, match.groups())

    def chain(mine, works):
        mine_link, iron, power = building(mine, r"([1-9]\d*) Eisen for ([1-9]\d*) Energie")
        works_link, steel, draw, conversion = building(works, r"([1-9]\d*) Stahl for ([1-9]\d*) Eisen and ([1-9]\d*) Energie")
        count, leftover = divmod(draw, iron)
        require(not leftover, f"{works}: mine supply no longer balances")
        total = count * power + conversion
        steps = (f"1. {count} × {mine_link} supply {count} × {iron} = **{draw} Eisen**.\n"
                 f"2. One {works_link} uses all {draw} Eisen to make **{steel} Stahl**.\n"
                 f"3. Extraction and conversion together cost {count} × {power} + {conversion} "
                 f"= **{total} Energie**.")
        return steps, steel, total

    small, output, cost = chain("kleine-eisenmine", "kleines-stahlwerk")
    large, target, bill = chain("grosse-eisenmine", "grosses-stahlwerk")
    copies, remainder = divmod(target, output)
    require(not remainder, "steel outputs no longer comparable in whole chains")
    require(bill > copies * cost, "revisit the direction of the steel comparison")
    return {
        SCENARIO: small,
        COMPARISON: (
            f"{large}\n\n"
            f"Match **{target} Stahl/h** with {copies} × {output} Stahl/h from the "
            f"[small chain](../{SCENARIO.as_posix()}).\nThat costs {copies} × {cost} = **{copies * cost} Energie/h** "
            f"against **{bill} Energie/h** for the large chain.\nThe small chains save "
            f"**{bill - copies * cost} Energie/h**."
        ),
    }
