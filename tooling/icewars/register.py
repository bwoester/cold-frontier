"""Public projection of the private catalog. Never copy a private row or log its values."""

import csv
from datetime import datetime
import hashlib
import io
import re
from zipfile import ZipFile


# Frozen from the 2026-12-21 atlas and working catalog, independent of sources.csv.
V1_ALIASES_SHA256 = "ace090bfe9f2c9929f39771be01497b92cec015ff34305c0234421e42509b333"


# Only these fields cross the import boundary. Keep technical failures distinct.
PUBLIC = {
    "index_title": "Rohschlüssel", "title": "Anfrage", "page": "Seite", "group": "Gruppe",
    "redirect_from": "Weiterleitung von", "original": "Original", "archive": "Archiv",
    "captured": "Archivzeit", "edited": "Bearbeitet laut Fußzeile", "revision": "Revision",
    "html_sha256": "SHA256", "text_sha256": "Text", "structure_sha256": "Struktur",
    "status": "Status",
}
FIELDS = ("source", "q_v1", *PUBLIC, "reason", "content")
POSITIVE = {"article", "redirect-target"}
EXCLUDED = {"error", "empty", "encoding-review", "redirect", "non-wiki"}
MISSING = "index-only"
WIKI = re.compile(
    r"https?://(?:(?:www\.)?icewars\.de(?::80)?/doku|doku\.icewars\.de(?::80)?)/index\.php"
    r"(?:/[a-zA-Z0-9._%'()!,:/#-]+\??|\?title=[a-zA-Z0-9._%'()!,:/-]+(?:&amp|&oldid=[0-9]+)?)"
)
LABEL = re.compile(r"""[\w !"&'(),./:?-]{1,160}""")
PRIVATE = re.compile(r"(?:drive|docs)\.google\.|googleusercontent\.|resourcekey=|file:|/workspace/|"
                     r"/(?:home|Users|tmp)/|[A-Z]:\\|://[^/\s]+@|(?:token|secret|password)=", re.I)


def require(condition, message):
    if not condition:
        raise ValueError(message)


def table(stream, columns, private=False):
    reader = csv.DictReader(stream, delimiter=";" if private else ",", strict=True)
    names = reader.fieldnames or []
    require(len(names) == len(set(names)), "duplicate column")
    if private:
        require(set(columns) <= set(names), "missing catalog columns")
    else:
        require(tuple(names) == tuple(columns), "wrong CSV header or missing aspect")
    for row in reader:
        require(None not in row and None not in row.values(), f"ragged CSV at line {reader.line_num}")
        yield row


def key(prefix, *fields):
    # NUL cannot occur in validated components. Reject collisions on every read.
    return prefix + hashlib.sha256("\0".join(fields).encode()).hexdigest()[:20]


def identity(row):
    return key("S", row["original"], row["captured"])


def content(row):
    if row["reason"]:
        return ""
    return key("C", row["group"], row["text_sha256"], row["structure_sha256"])


def valid_date(value, fmt):
    try:
        return datetime.strptime(value, fmt).strftime(fmt) == value
    except ValueError:
        return False


def check_row(row, where):
    def check(ok, field):
        require(ok, f"{where}: invalid {field}")

    status = row["status"]
    check(status in POSITIVE | EXCLUDED | {MISSING}, "status")
    check(row["reason"] in ("", "unrelated") if status in POSITIVE else
          row["reason"] == ("missing" if status == MISSING else status), "exclusion")
    check(re.fullmatch(r"""[\w !"&'(),./:?%�-]{1,160}""", row["index_title"])
          and not row["index_title"].lstrip().startswith(("-", "/")) and "//" not in row["index_title"]
          and not PRIVATE.search(row["index_title"]), "index title")
    for name in ("title", "page", "group", "redirect_from"):
        value = row[name]
        if value:
            check(LABEL.fullmatch(value) and value == value.strip() and
                  not value.startswith(("-", "/")) and "//" not in value and not PRIVATE.search(value), name)
    check(row["title"] and bool(row["page"]) == (status != MISSING), "title/page")
    if status in POSITIVE:
        redirected = status == "redirect-target"
        check(row["redirect_from"] == (row["title"] if redirected else ""), "redirect")
        check(row["group"] == row["page" if redirected else "title"], "resolved group")
    else:
        check(not row["group"], "excluded group")
    check(WIKI.fullmatch(row["original"]) and not PRIVATE.search(row["original"]), "wiki URL")
    check(valid_date(row["captured"], "%Y%m%d%H%M%S"), "capture")
    check(row["archive"] == f'https://web.archive.org/web/{row["captured"]}id_/{row["original"]}',
          "archive URL")
    if status == MISSING:
        check(not any(row[k] for k in ("revision", "edited", "redirect_from")), "missing file metadata")
    check(not row["edited"] or valid_date(row["edited"], "%Y-%m-%d %H:%M"), "footer")
    check(re.fullmatch(r"(?:[1-9][0-9]*)?", row["revision"]), "revision")
    for field in ("html_sha256", "text_sha256", "structure_sha256"):
        expected = status != MISSING and (field == "html_sha256" or status != "non-wiki")
        check(re.fullmatch("[0-9a-f]{64}" if expected else "", row[field]), field)
    check(row["source"] == identity(row) and row["content"] == content(row), "identity")
    check(not row["q_v1"] or re.fullmatch("Q[0-9]+", row["q_v1"]), "v1 alias")


def alias_digest(aliases):
    pairs = "".join(f"{alias}\t{source}\n" for alias, source in sorted(aliases.items()))
    return hashlib.sha256(pairs.encode("utf-8")).hexdigest()


def index(rows):
    sources, aliases, states, scope = {}, {}, {}, {}
    for number, row in enumerate(rows, 2):
        check_row(row, f"sources row {number}")
        source, alias, state = row["source"], row["q_v1"], row["content"]
        require(source not in sources, f"duplicate capture {source}")
        sources[source] = row
        if alias:
            require(alias not in aliases, f"duplicate alias {alias}")
            aliases[alias] = source
        triple = (row["group"], row["text_sha256"], row["structure_sha256"])
        if row["group"]:
            require(scope.setdefault(triple, row["reason"]) == row["reason"],
                    f"conflicting eligibility for {source}")
        if state:
            require(states.setdefault(state, triple) == triple, f"collision {state}")
    require(sources and states, "empty register or no reviewable states")
    require(alias_digest(aliases) == V1_ALIASES_SHA256,
            "frozen v1 alias mapping changed: check q_v1 and source against the original v1 catalog")
    return sources


def project(stream, previous):
    rows = table(stream, (*PUBLIC.values(), "Quelle", "Vorbehalt"), private=True)
    seen = set()
    for number, raw in enumerate(rows, 2):
        alias = raw["Quelle"]
        require(re.fullmatch("Q[0-9]+", alias) and alias not in seen, f"bad catalog key at {number}")
        seen.add(alias)
        row = {field: raw[name] for field, name in PUBLIC.items()}
        status = row["status"]
        caveat = raw["Vorbehalt"]
        require(caveat == "" or (caveat == "sachfremd" and status in POSITIVE),
                f"unknown caveat at {number}")
        if status in POSITIVE:
            row["reason"] = "unrelated" if caveat else ""
        else:
            row["reason"] = "missing" if status == MISSING else status
        source = row["source"] = identity(row)
        row["content"] = content(row)
        # Later catalogs may renumber every Q. Only the initial v1 snapshot assigns aliases.
        old = previous.get(source)
        row["q_v1"] = (old["q_v1"] if old else "") if previous else alias
        recovered = (old and old["status"] == MISSING and status != MISSING
                     and old["index_title"] == row["index_title"])
        if old and row != old and not recovered:
            changes = ", ".join(field for field in FIELDS if old[field] != row[field])
            raise ValueError(f"{source}: changed association or metadata ({changes}), reconcile manually")
        yield row


def import_register(path, previous):
    with ZipFile(path) as archive:
        member = "daten/Quellen.csv"
        require(archive.namelist().count(member) == 1, "expected one catalog source table")
        with archive.open(member) as data, io.TextIOWrapper(data, "utf-8-sig", newline="") as stream:
            sources = index(project(stream, previous))
    missing = previous.keys() - sources.keys()
    require(not missing, f"{len(missing)} removed captures: {', '.join(sorted(missing)[:5])}")
    return sources
