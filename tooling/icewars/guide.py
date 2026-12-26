"""Navigation for the small Markdown profile used by the IceWars encyclopedia."""

from collections import defaultdict
from pathlib import Path
import os
import re

from register import PRIVATE, require
from steel import example


HOME = Path("README.md")
TABLES = {Path("sources.csv"), Path("review.csv")}
KINDS = {"buildings": "building", "resources": "resource", "research": "research",
         "defences": "defence", "planet-types": "planet", "features": "feature",
         "governments": "government", "genetics": "genetic", "artifacts": "artifact",
         "ships": "ship", "mechanics": "mechanic", "scenarios": "scenario",
         "analyses": "analysis", "strategies": "strategy", "history": "history", "lore": "lore"}
# The only destinations outside the bundle. Never follow arbitrary ../ paths.
RELATED = {"../README.md", "../icewars-catalog.md", "../icewars-ship-research.md",
           "../icewars-ships.md", "../icewars-wiki.md", "../../game-design/overview.md",
           "../../game-design/icewars-references.md", "../../../tooling/README.md",
           "../../../tooling/icewars/README.md"}


def read_pages(root):
    pages = {}

    def visit(folder):
        for file in sorted(folder.iterdir()):
            path = file.relative_to(root)
            require(not file.is_symlink(), "symlink in IceWars directory")
            if file.is_dir() and path.as_posix() in KINDS:
                visit(file)
                require(path / HOME in pages and any(p.parent == path and p != path / HOME for p in pages),
                        f"{path}: missing README or empty category")
                continue
            require(file.is_file(), "unexpected directory or special file in IceWars directory")
            if path in TABLES:
                continue
            require(file.name == HOME.name or (folder != root and file.stem not in ("index", "log") and
                    re.fullmatch(r"[a-z0-9]+(?:-[a-z0-9]+)*\.md", file.name)),
                    "unexpected file in public IceWars directory")
            text = file.read_text(encoding="utf-8")
            require(not PRIVATE.search(text), "possible private material")
            pages[path] = text

    visit(root)
    require(not pages or HOME in pages, "missing IceWars README")
    return pages


def section(path, text, name, content):
    start, end = f"<!-- icewars:{name} -->", f"<!-- /icewars:{name} -->"
    before, _, rest = text.partition(start)
    _, marker, after = rest.partition(end)
    require(marker and text.count(start) == text.count(end) == 1, f"{path}: check {name} markers")
    return f"{before}{start}\n\n{content}\n\n{end}{after}"


def headings(text):
    # Plain ATX headings, using GitHub's lower-case, space-to-dash convention.
    for title in re.findall(r"^#{1,6} (.+)$", text, re.M):
        yield re.sub(r"[^\w -]", "", title.lower()).replace(" ", "-")


def relative(folder, target):
    return Path(os.path.relpath(target, folder)).as_posix()


def destinations(root, pages, path, text):
    # Only inline Markdown links in this authoring profile.
    urls = re.findall(r"\]\(([^()]*)\)", text)
    require(len(urls) == text.count("](") and not re.search(r"^\[[^^\]]+\]:", text, re.M),
            f"{path}: malformed or unsupported link")
    related = {"../" * len(path.parent.parts) + link for link in RELATED}
    for url in sorted(set(urls)):
        if re.fullmatch(r"https://[a-zA-Z0-9.-]+/[^\s]*", url):
            continue
        name, sep, fragment = url.partition("#")
        if name in related:
            external = Path(os.path.abspath(root / path.parent / name))
            require(external.resolve() == external and external.is_file(), f"{path}: missing or unsafe document")
            if sep:
                require(fragment in headings(external.read_text(encoding="utf-8")), f"{path}: bad fragment")
            continue
        target = Path(os.path.normpath(path.parent / name)) if name else path
        require(url and (not name or name == relative(path.parent, target)), f"{path}: use a direct relative link")
        if target in TABLES:
            require(not sep, f"{path}: unsupported CSV fragment")
            continue
        require(target in pages, f"{path}: unsafe or broken link")
        require(not sep or fragment in headings(pages[target]), f"{path}: broken fragment in {url}")
        yield target


def navigation(root, pages):
    """Render into memory. Neither indexes nor backlinks are evidence of a forward link."""
    if not pages:
        return {}
    result = pages.copy()
    titles, members = {}, defaultdict(list)
    for path, text in pages.items():
        if path.name == HOME.name:
            require(text.startswith("# "), f"{path}: expected a README heading")
            continue
        title = re.search(r"^title: (.+)$", text, re.M)
        require(title, f"{path}: missing title")
        titles[path] = title[1]
        require(f"\n# {title[1]}\n" in text, f"{path}: title and heading disagree")
        members[path.parent].append(path)
        result[path] = section(path, text, "links", "")

    for path, content in example(result, titles).items():
        result[path] = section(path, result[path], "calculation", content)

    def links(folder, targets):
        for target in sorted(targets, key=lambda p: (titles[p].casefold(), p)):
            yield f"[{titles[target]}]({relative(folder, target)})"

    for folder, entries in members.items():
        index = folder / HOME
        listing = "\n".join("- " + item for item in links(folder, entries))
        result[index] = section(index, pages[index], "entries", listing)

    incoming = defaultdict(set)
    for path, text in result.items():
        for target in destinations(root, result, path, text):
            if path != target:
                incoming[target].add(path)
    for path in pages:
        if path == HOME:
            continue
        if path.name == HOME.name:
            require(HOME in incoming[path], f"{path}: orphan, add a link from home")
            require(path in incoming[HOME], f"{path}: missing return to home")
            continue
        index = path.parent / HOME
        require(index in incoming[path], f"{path}: missing category link")
        category = pages[index].splitlines()[0][2:]
        footer = f"[IceWars](../README.md) › [{category}](README.md)"
        references = incoming[path] & titles.keys()
        if references:
            footer += "\n\n**Referenced by**\n\n" + "\n".join(
                "- " + item for item in links(path.parent, references))
        result[path] = section(path, result[path], "links", footer)

    return result
