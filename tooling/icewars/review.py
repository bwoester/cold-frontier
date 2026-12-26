"""Review cells are editorial decisions. Citations only supply evidence and navigation."""

from collections import defaultdict, Counter
import re

from guide import HOME, KINDS, navigation, read_pages
from register import PRIVATE, require, table


ASPECTS = ("mechanics", "buildings", "resources", "research", "planets", "ships",
           "combat", "society", "balancing", "narrative", "history")
CLOSED = {"done", "irrelevant"}
STATES = ("pending", "partial", "done", "irrelevant", "blocked")
REASONS = ("irrelevant_reason", "blocked_reason")
ASPECT_NAME = r"[a-z]+"


def check_aspects(aspects):
    require(aspects, "at least one review aspect is required")
    seen = set()
    for name in aspects:
        require(name not in ("content", *REASONS), f"reserved aspect name: {name!r}")
        require(isinstance(name, str) and re.fullmatch(ASPECT_NAME, name),
                f"invalid aspect name: {name!r} (expected lowercase ASCII letters)")
        require(name not in seen, f"duplicate aspect name: {name}")
        seen.add(name)


def columns(aspects):
    return ("content", *aspects, *REASONS)


def overall(row, aspects):
    values = {row[a] for a in aspects}
    if values <= CLOSED:
        return "complete"
    if "blocked" in values:
        return "blocked"
    return "pending" if values == {"pending"} else "partial"


def read_reviews(stream, aspects):
    reviews = {}
    for number, row in enumerate(table(stream, columns(aspects)), 2):
        state = row["content"]
        require(state not in reviews, f"duplicate review at row {number}")
        reviews[state] = row
    return reviews


def update(sources, previous, aspects):
    reviews = {}
    for row in sources.values():
        state = row["content"]
        if state and state not in reviews:
            reviews[state] = {"content": state, **dict.fromkeys(aspects, "pending"),
                              **dict.fromkeys(REASONS, ""), **previous.get(state, {})}
    require(previous.keys() <= reviews.keys(), "orphaned review")
    return reviews


# Narrow authoring profile, not a general YAML or Markdown parser.
ENTRY = re.compile(r"  - id: (Q[0-9]+|S[0-9a-f]{20})\n    resource: ((?:\.\./)?sources\.csv)\n"
                   rf"    x-cf-aspects: \[({ASPECT_NAME}(?:, {ASPECT_NAME})*)\]")
NOTE = re.compile(r"\[\^([^\]]+)\]: \[\1\]\(((?:\.\./)?sources\.csv)\) "
                  r"([ZL][1-9][0-9]*(?:-[1-9][0-9]*)?(?:, [ZL][1-9][0-9]*(?:-[1-9][0-9]*)?)*)")


def citations(path, text, aliases, aspects):
    nested = path.parent.name in KINDS
    register = "../sources.csv" if nested else "sources.csv"
    header = re.match(r"---\ntype: historical-([a-z]+)\ntitle: [\w][\w ()/.,'!?-]*\n"
                      r"sources:\n(.*?)\n---\n", text, re.S)
    kinds = (KINDS[path.parent.name],) if nested else ("building", "mechanic")
    require(header and header[1] in kinds, f"{path}: invalid historical frontmatter or type")
    entries = {}
    for block in re.split(r"\n(?=  - )", header[2]):
        entry = ENTRY.fullmatch(block)
        require(entry and entry[2] == register, f"{path}: invalid sources entry")
        label, _, topics = entry.groups()
        topics = topics.split(", ")
        require(label not in entries and label in aliases and aliases[label]["content"],
                f"{path}: missing, duplicate or excluded source {label}")
        require(set(topics) <= set(aspects) and len(topics) == len(set(topics)),
                f"{path}: invalid aspects for {label}")
        entries[label] = topics

    notes, used = set(), set()
    for number, line in enumerate(text[header.end():].splitlines(), 1):
        if line.startswith("[^") and "]:" in line:
            note = NOTE.fullmatch(line)
            require(note and note[2] == register and note[1] not in notes, f"{path}: invalid or duplicate locator")
            notes.add(note[1])
            for span in note[3].split(", "):
                bounds = list(map(int, span[1:].split("-")))
                require(bounds[0] <= bounds[-1], f"{path}: reversed locator")
        else:
            labels = re.findall(r"\[\^([^\]]+)\]", line)
            require(len(labels) == line.count("[^"), f"{path}: malformed footnote at body line {number}")
            used.update(labels)
    require(used == notes == entries.keys(), f"{path}: claims, footnotes and sources disagree")
    return entries


def evidence(pages, sources, aspects):
    aliases = dict(sources)
    aliases.update((r["q_v1"], r) for r in sources.values() if r["q_v1"])
    links = defaultdict(set)
    supported = defaultdict(set)
    for path, text in pages.items():
        if path.name == HOME.name:
            continue
        for label, topics in citations(path, text, aliases, aspects).items():
            row = aliases[label]
            links[row["source"]].add(path.as_posix())
            supported[row["content"]].update(topics)
    return links, supported


def validate(root, sources, reviews, aspects, *, generate=False):
    expected = {r["content"] for r in sources.values() if r["content"]}
    require(expected == reviews.keys(), "missing or orphaned review")
    pages = read_pages(root)
    rendered = navigation(root, pages)
    links, supported = evidence(rendered, sources, aspects)
    for state, row in reviews.items():
        for aspect in aspects:
            status = row[aspect]
            require(status in STATES, f"{state}: invalid {aspect}")
            if status == "done":
                require(aspect in supported[state], f"{state}: no evidence for {aspect}")
        for field in REASONS:
            reason = row[field]
            status = field.removesuffix("_reason")
            needed = any(row[a] == status for a in aspects)
            require(bool(reason.strip()) == needed and len(reason) <= 240 and reason.isprintable()
                    and not PRIVATE.search(reason) and not reason.lstrip().startswith(("=", "+", "-", "@")),
                    f"{state}: invalid or missing {field}")
    for path, text in rendered.items():
        if text != pages[path]:
            require(generate, f"{path}: stale generated section, run icewars.py generate")
            (root / path).write_text(text, encoding="utf-8", newline="\n")
    return links


def report(sources, reviews, aspects, links, captures=False):
    groups, related = defaultdict(set), defaultdict(set)
    for source, row in sources.items():
        if row["content"]:
            groups[row["group"]].add(row["content"])
            related[row["group"]].update(links.get(source, ()))

    def counts(values, keys):
        totals = Counter(values)
        return " ".join(f"{key}={totals[key]}" for key in keys)

    def progress(states):
        return counts((overall(reviews[s], aspects) for s in states),
                      ("complete", "partial", "pending", "blocked"))

    total = len(sources)
    positive = sum(bool(r["group"]) for r in sources.values())
    usable = sum(bool(r["content"]) for r in sources.values())
    missing = sum(r["reason"] == "missing" for r in sources.values())
    print(f"Index entries={total} HTML={total-missing}/{total} technical positives={positive}/{total}"
          f" technical exclusions={total-missing-positive}/{total} missing={missing}/{total}"
          f" unrelated={positive-usable}/{positive} reviewable={usable}/{total}")
    print(f"Technical status (n={total})", counts((r["status"] for r in sources.values()),
                                                 sorted({r["status"] for r in sources.values()})))
    print(f"Groups={len(groups)} Content states (n={len(reviews)})", progress(reviews))
    print("Open states (including partial and blocked)=%d/%d" %
          (sum(overall(r, aspects) != "complete" for r in reviews.values()), len(reviews)))
    print(f"By aspect (each n={len(reviews)})")
    for aspect in aspects:
        print(aspect, counts((r[aspect] for r in reviews.values()), STATES))
    print("By group (content states)")
    for group, states in sorted(groups.items()):
        print(f"{group} (n={len(states)})", progress(states))

    print("Capture detail" if captures else "Cited captures (use --captures for all entries)")
    print("source\tq_v1\ttitle\tgroup\tcaptured\trevision\tcontent\tstatus/reason\topen"
          "\tblocker\tcited_by\tgroup_documents\tarchive")
    def by_group(item):
        source, row = item
        return row["group"], row["captured"], source

    for source, row in sorted(sources.items(), key=by_group):
        if not captures and source not in links:
            continue
        state = row["content"]
        fields = [source, row["q_v1"], row["title"], row["group"], row["captured"], row["revision"], state]
        if state:
            review = reviews[state]
            fields += [overall(review, aspects),
                       ",".join(f"{a}={review[a]}" for a in aspects if review[a] not in CLOSED),
                       review["blocked_reason"], ",".join(sorted(links.get(source, ()))),
                       ",".join(sorted(related[row["group"]]))]
        else:
            fields += [row["reason"], "", "", "", ""]
        print("\t".join(fields + [row["archive"]]))
