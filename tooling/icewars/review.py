"""Review cells are editorial decisions. Citations only supply evidence and navigation."""

from collections import defaultdict, Counter
import re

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
ENTRY = re.compile(r"  - id: (Q[0-9]+|S[0-9a-f]{20})\n    resource: sources\.csv\n"
                   rf"    x-cf-aspects: \[({ASPECT_NAME}(?:, {ASPECT_NAME})*)\]")
NOTE = re.compile(r"\[\^([^\]]+)\]: \[\1\]\(sources\.csv\) "
                  r"([ZL][1-9][0-9]*(?:-[1-9][0-9]*)?(?:, [ZL][1-9][0-9]*(?:-[1-9][0-9]*)?)*)")


def citations(path, aliases, aspects):
    text = path.read_text(encoding="utf-8")
    require(not PRIVATE.search(text), "possible private material")
    header = re.match(r"---\ntype: historical-(?:building|mechanic)\ntitle: [\w][\w ()/.,'!?-]*\n"
                      r"sources:\n(.*?)\n---\n", text, re.S)
    require(header, f"{path.name}: invalid historical frontmatter")
    entries = {}
    for block in re.split(r"\n(?=  - )", header[1]):
        entry = ENTRY.fullmatch(block)
        require(entry, f"{path.name}: invalid sources entry")
        label, topics = entry.groups()
        topics = topics.split(", ")
        require(label not in entries and label in aliases and aliases[label]["content"],
                f"{path.name}: missing, duplicate or excluded source {label}")
        require(set(topics) <= set(aspects) and len(topics) == len(set(topics)),
                f"{path.name}: invalid aspects for {label}")
        entries[label] = topics

    notes, used = set(), set()
    for number, line in enumerate(text[header.end():].splitlines(), 1):
        if line.startswith("[^") and "]:" in line:
            note = NOTE.fullmatch(line)
            require(note and note[1] not in notes, f"{path.name}: invalid or duplicate locator")
            notes.add(note[1])
            for span in note[2].split(", "):
                bounds = list(map(int, span[1:].split("-")))
                require(bounds[0] <= bounds[-1], f"{path.name}: reversed locator")
        else:
            labels = re.findall(r"\[\^([^\]]+)\]", line)
            require(len(labels) == line.count("[^"), f"{path.name}: malformed footnote at body line {number}")
            used.update(labels)
    require(used == notes == entries.keys(), f"{path.name}: claims, footnotes and sources disagree")
    return entries


def evidence(root, sources, aspects):
    aliases = dict(sources)
    aliases.update((r["q_v1"], r) for r in sources.values() if r["q_v1"])
    links = defaultdict(set)
    supported = defaultdict(set)
    for path in sorted(root.iterdir()):
        require(path.name not in ("index.md", "log.md") and not path.is_symlink() and path.is_file() and
                (path.suffix == ".md" or path.name in ("review.csv", "sources.csv")),
                "unexpected file in public IceWars directory")
        if path.suffix != ".md":
            continue
        if path.name == "README.md":
            require(not PRIVATE.search(path.read_text(encoding="utf-8")), "possible private material")
            continue
        for label, topics in citations(path, aliases, aspects).items():
            row = aliases[label]
            links[row["source"]].add(path.name)
            supported[row["content"]].update(topics)
    return links, supported


def validate(root, sources, reviews, aspects):
    expected = {r["content"] for r in sources.values() if r["content"]}
    require(expected == reviews.keys(), "missing or orphaned review")
    links, supported = evidence(root, sources, aspects)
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
