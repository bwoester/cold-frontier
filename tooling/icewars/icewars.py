"""Offline IceWars register and review workflow."""

import argparse
import csv
from pathlib import Path
import tempfile
from zipfile import BadZipFile

from register import FIELDS, import_register, index, require, table
from review import ASPECTS, check_aspects, columns, read_reviews, report, update, validate


ROOT = Path(__file__).resolve().parents[2] / "doc/sources/icewars"


def write_table(path, fields, rows):
    with path.open("w", encoding="utf-8", newline="") as stream:
        writer = csv.DictWriter(stream, fieldnames=fields, lineterminator="\n")
        writer.writeheader()
        writer.writerows(rows[key] for key in sorted(rows))


def publish(root, sources, reviews, aspects):
    # Stage both before touching either. One editor at a time, no crash guarantee.
    first, second = root / "sources.csv", root / "review.csv"
    with tempfile.TemporaryDirectory(dir=root) as tmp:
        stage = Path(tmp)
        write_table(stage / first.name, FIELDS, sources)
        write_table(stage / second.name, columns(aspects), reviews)
        backup = stage / "previous"
        if first.exists():
            backup.write_bytes(first.read_bytes())
        (stage / first.name).replace(first)
        try:
            (stage / second.name).replace(second)
        except OSError:
            if backup.exists():
                backup.replace(first)
            else:
                first.unlink()
            raise


def run(root, command, catalog=None, captures=False, aspects=ASPECTS):
    check_aspects(aspects)
    first, second = root / "sources.csv", root / "review.csv"
    require(root.resolve() == root.absolute() and not first.is_symlink() and not second.is_symlink(),
            "symlinked register or directory")
    if command == "init-v1":
        require(not first.exists() and not second.exists(), "refusing to overwrite existing files")
        sources, reviews = {}, {}
    else:
        old_aspects = aspects[:-1] if command == "extend" else aspects
        with first.open(encoding="utf-8", newline="") as stream:
            sources = index(table(stream, FIELDS))
        with second.open(encoding="utf-8", newline="") as stream:
            reviews = read_reviews(stream, old_aspects)
        links = validate(root, sources, reviews, old_aspects, generate=command == "generate")
        if command == "report":
            report(sources, reviews, aspects, links, captures)
            return
        if command in ("validate", "generate"):
            print(f"Valid: {len(sources)} sources, {len(reviews)} states, {len(links)} cited captures")
            return

    if command != "extend":
        sources = import_register(catalog, sources)
    merged = update(sources, reviews, aspects)
    validate(root, sources, merged, aspects)
    publish(root, sources, merged, aspects)
    print(f"{len(sources)} sources, {len(merged)} states ({len(merged) - len(reviews)} new)")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    commands = parser.add_subparsers(dest="command", required=True)
    for name in ("init-v1", "import"):
        commands.add_parser(name).add_argument("catalog", type=Path)
    commands.add_parser("extend", help="add the last configured aspect to review.csv")
    commands.add_parser("generate", help="refresh encyclopedia navigation and steel calculations")
    commands.add_parser("validate")
    commands.add_parser("report").add_argument("--captures", action="store_true")
    args = parser.parse_args()
    try:
        run(ROOT, **vars(args))
    except OSError as error:
        parser.error(error.strerror or "I/O failure")
    except (UnicodeError, BadZipFile, csv.Error):
        parser.error("invalid UTF-8, ZIP or CSV")
    except ValueError as error:
        parser.error(str(error))


if __name__ == "__main__":
    main()
