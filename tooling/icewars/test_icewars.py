"""Public fixtures. No historic text, downloads or installed packages required."""

from contextlib import redirect_stdout
import csv
from io import StringIO
from pathlib import Path
import re
import tempfile
import unittest
from unittest.mock import patch
from zipfile import ZipFile

from guide import navigation, read_pages
from icewars import ROOT, run
from steel import COMPARISON, SCENARIO
from register import alias_digest, key
from review import ASPECTS, overall


def normalize_space(text):
    return " ".join(text.split())


def capture(n, title="Example", status="article", **changes):
    timestamp = f"2001010100{n:02d}00"
    url = f"http://doku.icewars.de/index.php/{title}"
    positive = status in ("article", "redirect-target")
    missing = status == "index-only"
    row = {
        "Quelle": f"Q{n:04d}", "Anfrage": title, "Rohschlüssel": title,
        "Seite": "" if missing else title, "Gruppe": title if positive else "",
        "Status": status, "Archivzeit": timestamp, "Revision": "",
        "Bearbeitet laut Fußzeile": "", "Weiterleitung von": "", "Original": url,
        "Archiv": f"https://web.archive.org/web/{timestamp}id_/{url}",
        "SHA256": "" if missing else f"{n:064x}",
        "Text": "" if missing else "a"*64, "Struktur": "" if missing else "b"*64,
        "Vorbehalt": "", "Datei": "SYNTHETIC_PRIVATE_PATH", "Leseprobe": "SYNTHETIC_PRIVATE_TEXT",
    }
    return row | changes


CLAIM = """---
type: historical-mechanic
title: Example
sources:
  - id: Q0001
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
---
# Example

The two statements conflict. The outcome remains unknown.[^Q0001]

<!-- icewars:links -->
<!-- /icewars:links -->

[^Q0001]: [Q0001](../sources.csv) Z2-5, L7
"""


class Pilot(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.zip = Path(temp.name) / "input.zip"
        self.initial = capture(1)
        self.bootstrap("public", [self.initial])

    def bootstrap(self, directory, rows):
        # Pin the synthetic v1 identities from the initial fixture only.
        aliases = {r["Quelle"]: key("S", r["Original"], r["Archivzeit"]) for r in rows}
        pin = patch("register.V1_ALIASES_SHA256", alias_digest(aliases))
        pin.start()
        self.addCleanup(pin.stop)
        self.root = self.zip.parent / directory
        self.root.mkdir()
        self.execute("init-v1", rows)

    def write_claim(self, text):
        # Prepare navigation once, independently of any deliberate errors in the claim.
        note = self.root / "mechanics" / "same.md"
        if not note.exists():
            self.add_entry("mechanics", "mechanic")
            self.execute("generate")
        note.write_text(text.replace("<!-- icewars:links -->\n",
                                    "<!-- icewars:links -->\n\n[IceWars](../README.md) › [Mechanics](README.md)\n\n"))

    def execute(self, command, inputs=None, **args):
        if inputs is not None:
            stream = StringIO()
            writer = csv.DictWriter(stream, fieldnames=inputs[0], delimiter=";")
            writer.writeheader()
            writer.writerows(inputs)
            with ZipFile(self.zip, "w") as archive:
                archive.writestr("daten/Quellen.csv", stream.getvalue().encode("utf-8-sig"))
                archive.writestr("private.txt", "SYNTHETIC_PRIVATE_FILE")
        result = StringIO()
        with redirect_stdout(result):
            run(self.root, command, self.zip, **args)
        return result.getvalue()

    def rows(self, file="review.csv"):
        with (self.root / file).open(encoding="utf-8", newline="") as stream:
            return list(csv.DictReader(stream))

    def edit(self, **changes):
        rows = self.rows()
        rows[0].update(changes)
        with (self.root / "review.csv").open("w", encoding="utf-8", newline="") as stream:
            writer = csv.DictWriter(stream, fieldnames=rows[0], lineterminator="\n")
            writer.writeheader()
            writer.writerows(rows)

    def snapshot(self):
        return {p.relative_to(self.root): p.read_bytes() for p in self.root.rglob("*") if p.is_file()}

    def test_import_idempotent_and_private_fields_do_not_escape(self):
        before = self.snapshot()
        self.execute("import", [self.initial])
        self.assertEqual(self.snapshot(), before)
        self.assertNotIn("SYNTHETIC_PRIVATE", str(before) + self.execute("report", captures=True))
        self.assertEqual(self.rows("sources.csv")[0]["revision"], "")
        with self.assertRaises(ValueError):
            self.execute("init-v1", [self.initial])

    def test_alias_shared_state_and_frozen_crosswalk_despite_reordering(self):
        self.write_claim(CLAIM)
        self.edit(mechanics="done")
        old = self.rows("sources.csv")[0]
        alias = capture(2, "Andere", "redirect-target", Seite="Example", Gruppe="Example",
                        **{"Weiterleitung von": "Andere", "Quelle": "Q0001"})
        inputs = [alias, self.initial | {"Quelle": "Q0002"}, capture(3, Revision="7")]
        self.execute("import", inputs)
        sources = self.rows("sources.csv")
        self.assertIn(old, sources)
        self.assertEqual(sum(bool(r["q_v1"]) for r in sources), 1)
        self.assertEqual(len(sources), 3)
        self.assertEqual(len(self.rows()), 1)
        self.assertEqual(self.rows()[0]["mechanics"], "done")
        before = self.snapshot()
        self.execute("import", inputs[::-1])
        self.assertEqual(self.snapshot(), before)
        self.write_claim(CLAIM.replace("Q0001", old["source"]))
        self.execute("validate")

    def test_swapped_or_dropped_v1_aliases_block_validation_and_import(self):
        inputs = [self.initial, capture(2, "Other")]
        self.bootstrap("two-articles", inputs)
        self.write_claim(CLAIM)
        path = self.root / "sources.csv"
        original = path.read_bytes()
        swapped = original.replace(b"Q0001", b"TEMP").replace(b"Q0002", b"Q0001").replace(b"TEMP", b"Q0002")
        # Dropping the uncited alias must fail independently of Markdown checks.
        for data in (swapped, original.replace(b"Q0002", b"")):
            path.write_bytes(data)
            before = self.snapshot()
            for command in ("validate", "report", "import"):
                with self.subTest(command=command, swapped=data == swapped):
                    with self.assertRaisesRegex(ValueError, "frozen v1 alias mapping"):
                        self.execute(command, inputs)
                    self.assertEqual(self.snapshot(), before)

    def test_init_rejects_wrong_v1_catalog_without_creating_tables(self):
        self.root = self.zip.parent / "wrong-catalog"
        self.root.mkdir()
        with self.assertRaisesRegex(ValueError, "frozen v1 alias mapping"):
            self.execute("init-v1", [self.initial | {"Quelle": "Q0002"}])
        self.assertEqual(self.snapshot(), {})

    def test_new_text_structure_or_group_never_inherits_completion(self):
        self.edit(**dict.fromkeys(ASPECTS, "irrelevant"), irrelevant_reason="Unrelated to play")
        old = self.rows()[0]
        inputs = [self.initial, capture(2, Text="c"*64), capture(3, Struktur="d"*64),
                  capture(1, "Other", Quelle="Q0004")]
        self.execute("import", inputs)
        self.assertEqual(len(self.rows()), 4)
        self.assertIn(old, self.rows())
        for row in self.rows():
            self.assertEqual(overall(row, ASPECTS), "complete" if row == old else "pending")
        self.assertIn("Groups=2 Content states (n=4) complete=1 partial=0 pending=3 blocked=0",
                      self.execute("report").splitlines())

    def test_extend_reopens_all_irrelevant_and_preserves_every_existing_cell(self):
        self.edit(**dict.fromkeys(ASPECTS, "irrelevant"), irrelevant_reason="Pure decoration")
        original = self.rows()[0]
        extended = (*ASPECTS, "trade")
        with self.assertRaises(ValueError):
            self.execute("import", [self.initial], aspects=extended)
        self.execute("extend", aspects=extended)
        self.assertEqual(self.rows()[0], original | {"trade": "pending"})
        self.assertEqual(overall(self.rows()[0], extended), "partial")
        self.execute("import", [self.initial], aspects=extended)
        with self.assertRaises(ValueError):
            self.execute("extend", aspects=extended)

    def test_invalid_aspect_names_never_rewrite_either_table(self):
        before = self.snapshot()
        for error, names in [
            ("duplicate", ["mechanics"]),
            ("reserved", ["content", "irrelevant_reason", "blocked_reason"]),
            ("invalid", ["", "Trade", "trade2", "trade routes", "trade-routes", "ä", None]),
        ]:
            for name in names:
                with self.subTest(name=name):
                    with self.assertRaisesRegex(ValueError, error + " aspect name"):
                        self.execute("extend", aspects=(*ASPECTS, name))
                    self.assertEqual(self.snapshot(), before)

    def test_extend_preserves_decisions_and_reasons_and_accepts_new_citations(self):
        self.write_claim(CLAIM)
        self.edit(mechanics="done", combat="blocked", blocked_reason="Missing chart",
                  narrative="irrelevant", irrelevant_reason="Only numeric rules")
        self.execute("import", [self.initial, capture(2, Text="c" * 64)])
        sources = (self.root / "sources.csv").read_bytes()
        previous = self.rows()
        extended = (*ASPECTS, "trade")
        self.execute("extend", aspects=extended)
        self.assertEqual((self.root / "sources.csv").read_bytes(), sources)
        self.assertEqual(self.rows(), [row | {"trade": "pending"} for row in previous])
        self.write_claim(CLAIM.replace("[mechanics]", "[mechanics, trade]"))
        self.execute("validate", aspects=extended)

    def test_exclusions_and_recovery(self):
        inputs = [self.initial, capture(2, status="index-only"), capture(3, status="error"),
                  capture(4, Vorbehalt="sachfremd", Text="e" * 64)]
        self.execute("import", inputs)
        self.assertEqual(len(self.rows()), 1)
        self.assertEqual({r["reason"] for r in self.rows("sources.csv")}, {"", "error", "missing", "unrelated"})
        report = self.execute("report", captures=True)
        self.assertIn("Index entries=4 HTML=3/4 technical positives=2/4 technical exclusions=1/4 "
                      "missing=1/4 unrelated=1/2 reviewable=1/4", report.splitlines())
        inputs[1] = capture(2, Text="c"*64)
        self.execute("import", inputs)
        self.assertEqual(len(self.rows()), 2)

    def test_conflict_cited_is_still_pending_until_review_and_backlinks_are_derived(self):
        self.write_claim(CLAIM)
        self.assertIn("Groups=1 Content states (n=1) complete=0 partial=0 pending=1 blocked=0",
                      self.execute("report").splitlines())
        self.edit(mechanics="done", combat="blocked", blocked_reason="Missing chart")
        self.execute("import", [self.initial, capture(2, Text="c"*64)])
        details = self.execute("report", captures=True)
        self.assertIn("Groups=1 Content states (n=2) complete=0 partial=0 pending=1 blocked=1",
                      details.splitlines())
        self.assertIn("Missing chart", details)
        self.assertIn("mechanics/same.md\tmechanics/same.md", details)
        self.assertIn("\t\tmechanics/same.md\thttps:", details)
        self.assertIn("combat=blocked", details)
        self.write_claim(CLAIM.replace("[mechanics]", "[combat]"))
        with self.assertRaisesRegex(ValueError, "no evidence"):
            self.execute("validate")

    def test_bad_reviews_or_missing_columns_are_never_repaired_by_import(self):
        file = self.root / "review.csv"
        original = file.read_text()
        for change in (dict(mechanics="closed"), dict(ships="done"), dict(research="irrelevant"),
                       dict(history="blocked"), dict(history="blocked", blocked_reason="=FORMULA()")):
            file.write_text(original)
            self.edit(**change)
            with self.assertRaises(ValueError):
                self.execute("import", [self.initial])
        for bad in [original.replace("ships,", ""), original + original.splitlines(True)[1],
                    original.splitlines(True)[0], original.replace("mechanics", "buildings")]:
            file.write_text(bad)
            with self.assertRaises(ValueError):
                self.execute("import", [self.initial])
            self.assertEqual(file.read_text(), bad)

    def test_broken_evidence(self):
        for old, new in [("Q0001", "Q0099"), ("sources.csv", "missing.csv"), ("Z2-5", "Z5-2"),
                         ("Z2-5", "Z0"), ("[^Q0001]:", "[^X]:"), (".[^Q0001]", "."),
                         ("Q0001", "Q0002"), ("mechanics", "fantasy"), ("Z2-5, L7", "")]:
            with self.subTest(new=new), self.assertRaises(ValueError):
                self.write_claim(CLAIM.replace(old, new))
                self.execute("validate")

    def test_excluded_source_cannot_be_cited(self):
        self.execute("import", [self.initial, capture(2, status="empty")])
        source = next(r["source"] for r in self.rows("sources.csv") if r["reason"])
        self.write_claim(CLAIM.replace("Q0001", source))
        with self.assertRaisesRegex(ValueError, "excluded source"):
            self.execute("validate")

    def test_ambiguous_missing_or_malformed_inputs_preserve_pair(self):
        before = self.snapshot()
        for inputs in [[capture(2)], [self.initial, self.initial], [self.initial, capture(2, Quelle="Q0001")],
                       [self.initial, self.initial | {"Quelle": "Q0002"}],
                       [self.initial | {"Text": "c"*64}], [self.initial | {"Gruppe": "Changed"}],
                       [capture(1, status="index-only")], [self.initial | {"Revision": "0"}],
                       [self.initial | {"Vorbehalt": "unchecked"}],
                       [self.initial | {"Archiv": "https://example.invalid/private"}],
                       [capture(1, status="redirect-target")],
                       [self.initial, capture(2, Vorbehalt="sachfremd")],
                       [self.initial | {"Seite": "https://example.invalid/private"}],
                       [self.initial | {"Anfrage": "=formula()"}],
                       [self.initial | {"SHA256": "secret"}], [{"Quelle": "Q0001"}]]:
            with self.subTest(keys=inputs[0].keys()), self.assertRaises(ValueError):
                self.execute("import", inputs)
            self.assertEqual(before, self.snapshot())
        self.zip.unlink()
        with self.assertRaises(FileNotFoundError):
            self.execute("import")
        self.assertEqual(before, self.snapshot())

    def test_failed_second_replace_restores_pair(self):
        before = self.snapshot()
        replace = Path.replace

        def fail_second(path, dest):
            if dest.name == "review.csv":
                raise OSError("injected failure")
            return replace(path, dest)

        with patch.object(Path, "replace", fail_second), self.assertRaises(OSError):
            self.execute("import", [self.initial, capture(2, Text="c"*64)])
        self.assertEqual(before, self.snapshot())
        self.execute("import", [self.initial, capture(2, Text="c"*64)])

    def test_public_directory_boundary(self):
        (self.root / "private.html").write_text("SYNTHETIC_PRIVATE_FILE")
        with self.assertRaises(ValueError):
            self.execute("validate")


    def add_entry(self, folder="buildings", kind="building", title="Example"):
        category = self.root / folder
        category.mkdir()
        (category / "README.md").write_text(
            f"# {folder.title()}\n\nOur introduction.\n\n"
            "<!-- icewars:entries -->\n<!-- /icewars:entries -->\n\n"
            "Our highlight. [Home](../README.md)\n")
        home = self.root / "README.md"
        if not home.exists():
            home.write_text("# Home\n")
        with home.open("a") as stream:
            stream.write(f"\n[{folder}]({folder}/README.md)\n")
        entry = category / "same.md"
        entry.write_text(CLAIM.replace("mechanic\n", kind + "\n").replace("Example", title))
        return entry

    def test_categories_have_path_aware_references_and_repeatable_indexes(self):
        self.write_claim(CLAIM + "\n[Read](../buildings/same.md#example)\n")
        first = self.add_entry()
        second = self.add_entry("resources", "resource", "Fuel")
        second.write_text(second.read_text() + "\n[Again](../buildings/same.md)\n")
        index = first.with_name("README.md")
        with self.assertRaisesRegex(ValueError, "stale"):
            self.execute("validate")
        self.execute("generate")
        self.assertIn("[Example](same.md)", index.read_text())
        self.assertIn("Our introduction.", index.read_text())
        self.assertIn("Our highlight.", index.read_text())
        self.assertIn("[Fuel](../resources/same.md)", first.read_text())
        self.assertIn("[Example](../mechanics/same.md)", first.read_text())
        self.assertNotIn("Referenced by", second.read_text())
        self.assertIn("buildings/same.md,mechanics/same.md,resources/same.md", self.execute("report"))
        before = self.snapshot()
        self.execute("generate")
        self.assertEqual(before, self.snapshot())
        second.write_text(second.read_text().replace("[Again](../buildings/same.md)", ""))
        with self.assertRaisesRegex(ValueError, "stale"):
            self.execute("validate")
        self.execute("generate")
        self.assertNotIn("Fuel", first.read_text())

    def test_new_categories_require_matching_types_and_no_loose_articles(self):
        for folder, kind in (("ships", "ship"), ("strategies", "strategy"),
                             ("history", "history"), ("lore", "lore"),
                             ("defences", "defence"), ("planet-types", "planet"),
                             ("features", "feature"), ("governments", "government"),
                             ("genetics", "genetic"), ("artifacts", "artifact")):
            with self.subTest(folder=folder):
                entry = self.add_entry(folder, kind)
                self.execute("generate")
                text = entry.read_text()
                self.assertIn(f"[IceWars](../README.md) › [{folder.title()}](README.md)", text)
                entry.write_text(text.replace("historical-" + kind, "historical-mechanic"))
                with self.assertRaisesRegex(ValueError, "type"):
                    self.execute("generate")
                entry.write_text(text)
        (self.root / "loose.md").write_text(CLAIM)
        with self.assertRaisesRegex(ValueError, "unexpected file"):
            self.execute("generate")

    def test_claim_requires_exact_register_locator_and_aspect(self):
        entry = self.add_entry()
        self.edit(mechanics="done")
        self.execute("generate")
        valid = entry.read_text()
        for old, new in [("resource: ../", "resource: "), ("(../sources.csv)", "(sources.csv)"),
                         ("Q0001", "Q0099"), ("Z2-5", "Z5-2"), ("[mechanics]", "[combat]"),
                         ("historical-building", "historical-research"),
                         ("historical-building", "historical-draft")]:
            with self.subTest(old=old), self.assertRaises(ValueError):
                entry.write_text(valid.replace(old, new))
                self.execute("generate")

    def test_unreachable_entries_missing_indexes_and_broken_navigation(self):
        self.write_claim(CLAIM)
        entry = self.add_entry()
        self.execute("generate")
        valid = entry.read_text()
        for url in ("absent.md", "#none", "../mechanics/same.md#none", "../hidden.csv",
                    "/example.md", "../../private.md", "sub/../same.md", "%2e%2e/example.md"):
            with self.subTest(url=url), self.assertRaises(ValueError):
                entry.write_text(valid + f"\n[Broken]({url})\n")
                self.execute("generate")
        entry.write_text(valid)
        home = self.root / "README.md"
        original = home.read_text()
        for target in ("buildings/README.md", "mechanics/README.md"):
            home.write_text(original.replace(target, "README.md"))
            with self.assertRaisesRegex(ValueError, "orphan"):
                self.execute("generate")
        home.write_text(original)
        index = entry.with_name("README.md")
        index.write_text(index.read_text().replace("../README.md", "README.md"))
        with self.assertRaisesRegex(ValueError, "return to home"):
            self.execute("generate")
        index.unlink()
        with self.assertRaisesRegex(ValueError, "missing README"):
            self.execute("generate")

    def test_nested_public_boundary_before_any_rewrite(self):
        entry = self.add_entry()
        index = entry.with_name("README.md")
        original = index.read_bytes()
        for name in ("sources.csv", "index.md", "log.md", "private.html", ".hidden.md"):
            extra = entry.with_name(name)
            extra.write_text(CLAIM)
            with self.assertRaises(ValueError):
                self.execute("generate")
            extra.unlink()
        for link in (entry.with_name("copy.md"), self.root / "resources"):
            link.symlink_to(entry if link.suffix else entry.parent)
            with self.assertRaisesRegex(ValueError, "symlink"):
                self.execute("generate")
            link.unlink()
        entry.write_text(entry.read_text() + "\nfile:///synthetic\n")
        with self.assertRaisesRegex(ValueError, "private"):
            self.execute("generate")
        self.assertEqual(original, index.read_bytes())

    def test_steel_chain_links_each_consumer_to_energy_and_back_once(self):
        pages = read_pages(ROOT)
        buildings = ("kleine-eisenmine", "grosse-eisenmine", "kleines-stahlwerk", "grosses-stahlwerk")
        energy = Path("resources/energie.md")
        for name in buildings:
            path = Path("buildings", name + ".md")
            authored = pages[path].partition("<!-- icewars:links -->")[0]
            with self.subTest(building=name):
                self.assertIn("](../resources/eisen.md)", authored)
                self.assertIn("](../resources/stahl.md)", authored)
                operation = authored.partition("**Per hour**")[2]
                self.assertIn("](../resources/energie.md)", operation)

        generated = navigation(ROOT, pages)[energy]
        backlinks = generated.partition("<!-- icewars:links -->")[2].partition("<!-- /icewars:links -->")[0]
        for name in buildings:
            self.assertEqual(backlinks.count(f"](../buildings/{name}.md)"), 1, name)
        self.assertEqual(backlinks.count("](stahl.md)"), 1)

        # A second link to a section of the same page must not add another backlink.
        mine = Path("buildings/kleine-eisenmine.md")
        pages[mine] += "\n[Again](../resources/energie.md#energie)\n"
        self.assertEqual(navigation(ROOT, pages)[energy], generated)

    def test_water_producers_keep_both_bills_and_link_inputs_and_output(self):
        pages = navigation(ROOT, read_pages(ROOT))
        conversion = pages[Path("mechanics/conversion.md")].partition("<!-- icewars:links -->")[0]
        for name, article, lower, higher in (("tauchsieder-mkiv", "Q3423", 10, 20),
                                             ("wasserwerk", "Q4008", 40, 80)):
            with self.subTest(producer=name):
                self.assertIn(f"](../buildings/{name}.md)", conversion)
                authored = pages[Path("buildings", name + ".md")].partition("<!-- icewars:links -->")[0]
                individual, separator, lists = authored.partition("**Production lists.**")
                self.assertTrue(separator)
                self.assertIn(f"and **{lower} [Energie](../resources/energie.md)**", normalize_space(individual))
                self.assertIn(f"[^{article}]", individual)
                self.assertIn(f"the tables give **{higher} Energie**", normalize_space(lists))
                self.assertIn("[^Q2508][^Q3882]", lists)
                for resource in ("eis", "wasser"):
                    self.assertIn(f"](../resources/{resource}.md)", individual)
                self.assertIn("](../scenarios/cold-start.md)", authored)
        self.assertIn("Energie leaves **19,800 or 19,600**", normalize_space(pages[Path("scenarios/cold-start.md")]))

    def test_rolling_mill_distinguishes_research_from_output_after_regeneration(self):
        pages = read_pages(ROOT)
        mill = Path("buildings/walzwerk.md")
        authored = pages[mill].partition("<!-- icewars:links -->")[0]
        research = "[VV4A research](../research/vv4a.md)"
        self.assertIn(research, authored)
        self.assertIn("[VV4A](../resources/vv4a.md)", authored)

        def references(generated, folder):
            section = generated[Path(folder, "vv4a.md")].partition("<!-- icewars:links -->")[2]
            return section.count("](../buildings/walzwerk.md)")

        generated = navigation(ROOT, pages)
        for folder in ("research", "resources"):
            self.assertEqual(references(generated, folder), 1)
        # A stale return link must not mask a missing prerequisite link.
        pages[mill] = pages[mill].replace(research, "VV4A research")
        regenerated = navigation(ROOT, pages)
        self.assertEqual(references(regenerated, "research"), 0)
        self.assertEqual(references(regenerated, "resources"), 1)

    def test_steel_example_tracks_the_canonical_flows(self):
        # Pin the reviewed results independently of the generator, not another input table.
        pages = read_pages(ROOT)
        generated = navigation(ROOT, pages)
        self.assertEqual(generated[SCENARIO], pages[SCENARIO])
        self.assertEqual(generated[COMPARISON], pages[COMPARISON])
        for result in ("supply 2 × 20 = **40 Eisen**", "to make **20 Stahl**", "= **22 Energie**"):
            self.assertIn(result, pages[SCENARIO])
        self.assertIn("Match **80 Stahl/h**", pages[COMPARISON])
        self.assertIn("That costs 4 × 22 = **88 Energie/h** against **90 Energie/h**", pages[COMPARISON])
        mine = Path("buildings/grosse-eisenmine.md")
        pages[mine] = pages[mine].replace("for 5 Energie.", "for 6 Energie.")
        self.assertIn("against **92 Energie/h**", navigation(ROOT, pages)[COMPARISON])
        pages[mine] = pages[mine].replace("80 Eisen for", "79 Eisen for")
        with self.assertRaisesRegex(ValueError, "no longer balances"):
            navigation(ROOT, pages)

    def test_steel_balances_keep_their_operands_and_source_rows(self):
        pages = navigation(ROOT, read_pages(ROOT))
        for path, locator, calculation in (
            (SCENARIO, "Z2-4, Z25-27, Z29, Z34-35", "2 × 1 + 20 = **22 Energie**"),
            (COMPARISON, "Z2-4, Z25-27, Z34-35", "2 × 5 + 80 = **90 Energie**"),
        ):
            with self.subTest(page=path):
                body = pages[path].partition("<!-- icewars:links -->")[0]
                intro, _, steps = body.partition("<!-- icewars:calculation -->")
                self.assertRegex(normalize_space(intro), r"revision 11338\)?\.(?: |$)")
                self.assertIn(f"Extraction and conversion together cost {calculation}.",
                              steps.partition("<!-- /icewars:calculation -->")[0])
                self.assertIn(f"[^Q3882]: [Q3882](../sources.csv) {locator}", pages[path].splitlines())
        works = pages[Path("buildings/grosses-stahlwerk.md")]
        self.assertIn("[^Q3882]: [Q3882](../sources.csv) Z25-27, Z34-35", works.splitlines())
        balance = pages[SCENARIO].split("<!-- /icewars:calculation -->")[1].partition("## ")[0]
        self.assertIn("net change in iron stock is zero", normalize_space(balance))

    def test_rolling_example_distinguishes_steel_draw_from_final_output(self):
        pages = navigation(ROOT, read_pages(ROOT))
        body = pages[SCENARIO].partition("<!-- icewars:links -->")[0]
        full = normalize_space(body.partition("## How much iron")[2].partition("## ")[0])
        self.assertIn("[VV4A-Walzwerk](../buildings/walzwerk.md)", full)
        self.assertIn("Start with 80 iron, 40 steel, no VV4A and 64 energy", full)
        self.assertIn("Four mines deliver 4 × 20 = 80 iron for 4 × 1 = 4 energy.", full)
        self.assertIn("Two works take 2 × 40 = 80 iron and deliver 2 × 20 = 40 steel for 2 × 20 = 40 energy.", full)
        self.assertIn("The mill takes 40 steel and delivers 20 VV4A for 20 energy.", full)
        self.assertIn("**Closing stocks** are 80 iron, 40 steel, 20 VV4A and zero energy", full)
        self.assertIn("The bill is 4 + 40 + 20 = **64 energy**", full)
        self.assertIn("At half, 40 iron makes 20 steel, which makes 10 VV4A. Iron rises by 40, steel stays level", full)
        self.assertIn("power use is 4 + 20 + 10 = 34 energy", full)
        limited = normalize_space(body.partition("## What if the steel runs out?")[2].partition("## ")[0])
        self.assertIn("The steel stock goes from 20 to 20 + 20 − 40 = 0. ", limited)
        self.assertIn("The three stages spend 2 + 20 + 20 = 42 energy.", limited)
        self.assertIn("would cost the same 2 + 20 + 10 = 32 energy/h", limited)

class ObjectEvidence(unittest.TestCase):
    """Independently reviewed values on the owning pages, even after regenerating links."""

    @classmethod
    def setUpClass(cls):
        cls.pages = navigation(ROOT, read_pages(ROOT))

    def authored(self, entry):
        return self.pages[Path(entry + ".md")].partition("<!-- icewars:links -->")[0]

    def assert_link(self, source, target, label=""):
        def relative(start, end):
            folder, name = end.split("/")
            return (name if start.startswith(folder + "/") else "../" + end) + ".md"

        link = f"]({relative(source, target)})"
        self.assertIn(f"[{label}" + link if label else link, self.authored(source))
        generated = self.pages[Path(target + ".md")].partition("<!-- icewars:links -->")[2]
        backlinks = generated.partition("<!-- /icewars:links -->")[0]
        self.assertEqual(backlinks.count(f"]({relative(target, source)})"), 1, source)

    def test_research_names_and_building_prerequisites(self):
        for building, slug, name in (
            ("kleiner-eisenminenkomplex", "das-loch-die-pfadfinder",
             "Das Loch, die Pfadfinder und eine neunschwänzige Lederpeitsche mit Stahlkugeln an den Spitzen"),
            ("siedlungskomplex", "irgendwer-sollte-mal-wieder-aufraeumen",
             "Irgendwer sollte mal wieder aufräumen. Ach, ich zieh einfach um. Wohin blos?"),
            ("eisschmelzanlage-alphaeins", "werbung-fuer-quellgesundes-wasser",
             "Werbung für quellgesundes Wasser aus quellgesundem Methaneis"),
            ("wasserwerk", "vv4a", "VV4A research"),
            ("kleiner-stahlkomplex", "groesse-macht-doch-was-aus", "Größe macht doch was aus"),
        ):
            with self.subTest(building=building):
                target = "research/" + slug
                self.assertIn("\n# " + name + "\n", self.authored(target))
                self.assert_link("buildings/" + building, target, name)
        self.assert_link("buildings/icecrusher-v3b", "research/crush-the-ice-baby",
                         r"Crush the Ice, Baby \*hust\*")
        self.assertIn("`Crush the Ice, Baby *hust*`", self.authored("research/crush-the-ice-baby"))
        self.assert_link("buildings/kraftwerk-fernwaermekomplex", "research/heisser-oehm-hust-rauch")
        mine = "buildings/kleiner-eisenminenkomplex"
        self.assert_link(mine, "buildings/ein-berg", "Ein Berg")
        self.assertNotIn("ein-loch.md", self.authored(mine))
        self.assertNotIn("resources/vv4a.md", self.authored("buildings/wasserwerk"))

    def test_construction_hours_and_revision_difference(self):
        for hours, buildings in (
            (1, ("solarplatten",)),
            (3, ("kleine-chemiefabrik", "kraftwerk-solar", "walzwerk")),
            (4, ("design-eiscrusher", "tauchsieder-mkiv")),
            (6, ("kraftwerk-verbrennung",)),
            (8, ("grosse-chemiefabrik", "glace", "grosses-vv4a-walzwerk", "wasserwerk")),
            (10, ("kleiner-eisenminenkomplex", "kraftwerk-brennstoffzellen", "kleiner-stahlkomplex")),
            (12, ("icecrusher-v3b", "kraftwerk-atom", "kraftwerk-fusionsreaktor", "eisschmelzanlage-alphaeins")),
            (15, ("fernwaermekraftwerk",)),
            (24, ("kraftwerk-solar-orbital",)),
            (48, ("kraftwerk-fernwaermekomplex",)),
        ):
            for building in buildings:
                with self.subTest(building=building):
                    body = self.authored("buildings/" + building)
                    self.assertIn(f"**Construction** · {hours} h.", normalize_space(body))
        complex_page = self.authored("buildings/kleiner-chemischer-fabrikkomplex")
        self.assertIn("**Construction** · 8 h in revision 9425, 10 h in 11338 and 11652. ",
                      normalize_space(complex_page))
        self.assertIn("dash", self.authored("buildings/tauchsieder-mkiv"))

    def test_plant_inputs_and_joint_outputs(self):
        for plant, requirement, resource, target in (
            ("verbrennung", "At the listed rate, 60", "Chemie", "chemische-elemente"),
            ("atom", "At the listed rate, 20", "Chemie", "chemische-elemente"),
            ("atom", "and 5", "Wasser", "wasser"),
            ("brennstoffzellen", "per hour for 150", "Chemie", "chemische-elemente"),
            ("fernwaermekomplex", "plus 200", "Chemie", "chemische-elemente"),
            ("fernwaermekomplex", "for 500", "Wasser", "wasser"),
        ):
            with self.subTest(plant=plant):
                entry = "buildings/kraftwerk-" + plant
                self.assert_link(entry, "resources/" + target, resource)
                body = normalize_space(self.authored(entry))
                self.assertIn(f"{requirement} [{resource}](../resources/{target}.md)", body)
        cell = self.authored("buildings/kraftwerk-brennstoffzellen")
        self.assertIn("a joint output of 950 [Energie](../resources/energie.md) and "
                      "5 [Wasser](../resources/wasser.md) per hour", normalize_space(cell))
        orbital = self.authored("buildings/kraftwerk-solar-orbital")
        self.assertIn("The expense column has a dash.", orbital)
        self.assertIn("The building article explicitly excludes running costs.", orbital)
        self.assertIn("[^Q2289]: [Q2289](../sources.csv) Z60-61", self.pages[Path("genetics/sonnen.md")].splitlines())

    def assert_lunar_operation(self, authored):
        def passage(heading):
            for paragraph in re.split(r"\n\s*\n", authored):
                text = normalize_space(paragraph)
                if text.startswith(f"**{heading}.**"):
                    return text.replace("**", "")
            self.fail(f"Missing lunar passage: {heading}")

        self.assertIn("Up to ten mines fit on a moon.", passage("Access"))
        self.assertIn(
            "At 100% [iron](../resources/eisen.md) and [chemicals](../resources/chemische-elemente.md), "
            "30% [ice](../resources/eis.md) and no genetic or government adjustment, "
            "one mine supplies 40 Eisen, 40 Chemie and 23 Eis together per hour "
            "for 20 [Energie](../resources/energie.md)/h.",
            passage("What to budget"))

    def test_lunar_products_share_one_hourly_charge(self):
        mine = "buildings/mondbergwerk"
        self.assert_lunar_operation(self.authored(mine))
        for label, slug in (("iron", "eisen"), ("chemicals", "chemische-elemente"), ("ice", "eis"),
                            ("Energie", "energie")):
            self.assert_link(mine, "resources/" + slug, label)
        self.assert_link(mine, "research/extraterrestrischer-bergbau", "extraterrestrischer Bergbau")
        for page in (mine, "research/extraterrestrischer-bergbau"):
            self.assertIn("[^Q4113]: [Q4113](../sources.csv) Z2, Z13, Z34-35",
                          self.pages[Path(page + ".md")].splitlines())

    def test_lunar_operation_rejects_changed_amounts_and_reference_conditions(self):
        authored = self.authored("buildings/mondbergwerk")
        for original, replacement in (
            (r"40\s+Eisen", "140 Eisen"),
            (r"40\s+Eisen", "−40 Eisen"),
            (r"40\s+Eisen", "-40 Eisen"),
            (r"40\s+Eisen", "− 40 Eisen"),
            (r"100%\s+\[iron\]", "1100% [iron]"),
            (r"30%\s+\[ice\]", "20% [ice]"),
            (r"Up\s+to\s+ten\s+mines", "Up to twenty mines"),
        ):
            with self.subTest(replacement=replacement):
                changed, count = re.subn(original, replacement, authored)
                self.assertEqual(count, 1)
                with self.assertRaises(AssertionError):
                    self.assert_lunar_operation(changed)

    def test_lunar_operation_allows_whitespace_changes(self):
        authored = self.authored("buildings/mondbergwerk")
        reflowed = re.sub(r"40\s+Eisen", "40\n  Eisen", authored.replace(" ", "   "))
        self.assertNotEqual(reflowed, authored)
        self.assert_lunar_operation(reflowed)

    def test_second_payment_and_delivered_power(self):
        body = self.authored("scenarios/cold-start")
        restart = normalize_space(body.partition("## When could the plant")[2].partition("## ")[0])
        self.assertIn("At minute 45 the colony has 50 energy and no chemicals", restart)
        self.assertIn("Spend 4 energy on the producers alone", restart)
        self.assertIn("At minute 60 it has **46 energy and 15 chemicals**", restart)
        interval = re.search(
            r"Run both sides from (\d+) to (\d+)\. After paying (\d+) energy and (\d+) chemicals "
            r"and receiving (\d+) energy and (\d+) chemicals,", restart)
        self.assertIsNotNone(interval)
        start, end, *amounts = map(int, interval.groups())
        self.assertEqual((start, end), (60, 75))
        # Q4113. Three small factories, one small iron mine and one combustion plant.
        hourly = [3 * 5 + 1, 60, 200, 3 * 20]
        self.assertEqual([60 * amount for amount in amounts], [(end - start) * rate for rate in hourly])
        self.assertIn("it has **92 energy and 15 chemicals**", restart)
        self.assertIn("This path requires permission to resume work", restart)
        load = normalize_space(body.partition("## How much power reaches the mill?")[2].partition("## ")[0])
        self.assertIn("Use revision 11338 at the same baseline.", load)
        self.assertIn("Four panels leave 4 × 20 − 64 = **16 energy**", load)
        self.assertIn("One combustion plant with three small factories leaves 200 − 15 − 64 = **121 energy**", load)
        self.assertIn("the balance is 400 − 5 − 1 − 20 − 64 = **310 energy**", load)
        self.assertIn("One fuel cell with eight small factories leaves "
                      "950 − 40 − 64 = **846 energy**, 10 chemicals and 5 water.", load)

    def test_charges_and_yards_keep_unknowns_distinct(self):
        self.assert_link("buildings/massdriver", "resources/energie", "Energie")
        driver = self.authored("buildings/massdriver")
        self.assertIn("| [Energie](../resources/energie.md) per 1,000 |", normalize_space(driver))
        for yard, ships in (
            ("grosse-werft", ("big-daddy", "kronk", "mule", "kamel-z-98")),
            ("dn-werft", ("artefaktsammelbasis-beta", "flughund", "gargoil",
                          "kampfbasis-gamma", "seepferdchen", "zeus")),
        ):
            for ship in ships:
                with self.subTest(ship=ship):
                    self.assert_link("ships/" + ship, "buildings/" + yard)
        for ship in ("manta", "kampfbasis-beta"):
            self.assertNotIn("-werft.md", self.authored("ships/" + ship))
        flight, _, cards = self.authored("ships/kamel-z-98").partition("**Construction · Kamel · Q2272**")
        early, _, late = cards.partition("**Construction · Kamel z-98 · Q4723**")
        self.assertIn("[Energie](../resources/energie.md)) 20 / blank.", normalize_space(flight))
        self.assertIn("Grosse Orbitale", early)
        self.assertIn("- [Eisen](../resources/eisen.md) / [Eis](../resources/eis.md) · 0 / 0",
                      [normalize_space(line) for line in early.splitlines()])
        self.assertIn("[Große Werften](../buildings/grosse-werft.md)", late)
        self.assertIn("Eisen / Eis · - / -", late)

    def test_leisure_rows_keep_gates_and_hourly_inputs(self):
        for building, gate in (
            ("park", "staedtebau"),
            ("waffelstand", "waffeln"),
            ("teenie-disko", "fragen-an-dr-sommer"),
            ("pizzadienst", "pizzadienst"),
            ("schoenheitssalon", "wieso-haben-alle-einen-partner"),
            ("destillerie", "wieso-ist-der-alk-schon-wieder-alle"),
            ("nebelmaschine", "die-nebelmaschine"),
            ("blumenrabatte", "blumen-sind-boese"),
        ):
            with self.subTest(building=building):
                entry = "buildings/" + building
                self.assert_link(entry, "research/" + gate)
                self.assert_link(entry, "resources/energie")
        self.assert_link("research/pizzadienst", "buildings/pizzadienst")
        waffle = self.authored("buildings/waffelstand")
        self.assertIn("Hourly costs are 5 [Chemie](../resources/chemische-elemente.md), "
                      "2 [Wasser](../resources/wasser.md) and 5 [Energie]", normalize_space(waffle))
        for building, amount in (("schoenheitssalon", 115), ("destillerie", 135)):
            body = self.authored("buildings/" + building)
            self.assertIn(f"Hourly cost per building is {amount} [Chemie]", normalize_space(body))

    def test_ship_bills_survive_alongside_flight_and_availability(self):
        for ship, detail in (
            ("mule", "**Construction** · 28 h, 250 people."),
            ("eraser", "**Construction** · 4 h, 25 people."),
            ("silent-sorrow", "**Construction** · 19 h, 65 people."),
            ("x12", "bill moves from 4,645 to 4,565. "),
            ("pflaumenmus", "*nix*"),
            ("stormbringer", "disagree on Chemie, 100 versus 1,000. "),
            ("atombomber", "explicit zeros"),
            ("nepomuk", ", 3,250 [VV4A]"),
            ("nova", "to dashes"),
            ("sirius-xpi", "denies player construction"),
            ("tag-vario-kreuzer", "admin ship"),
        ):
            with self.subTest(ship=ship):
                entry = "ships/" + ship
                self.assertIn(detail, normalize_space(self.authored(entry)))
                for resource in ("eisen", "stahl", "vv4a", "chemische-elemente", "energie", "credits", "eis", "wasser"):
                    self.assert_link(entry, "resources/" + resource)
        sirius = normalize_space(self.authored("ships/sirius-xpi"))
        self.assertIn(", 12,300 [Chemie]", sirius)
        self.assertIn("separate consumption figures of 35 Chemie and 45 Energie.", sirius)

    def test_distinct_phenomena_and_local_command_evidence(self):
        self.assertNotIn("scanner damage", self.authored("features/elektrosturm"))
        self.assertIn("scanner damage", self.authored("features/ionensturm"))
        self.assert_link("features/elektrosturm", "mechanics/base-deployment")
        self.assert_link("buildings/galaxiescanner", "buildings/orbitaler-galaxienscanner")
        self.assert_link("buildings/galaxiescanner", "genetics/meister-der-neugier")
        self.assertIn("[^Q2714]", self.authored("features/stargate"))
