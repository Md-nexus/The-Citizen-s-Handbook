#!/usr/bin/env python3
"""Check that relative links in the repository's Markdown files point at files that exist."""
import pathlib
import re
import sys
import urllib.parse

ROOT = pathlib.Path(__file__).resolve().parents[2]
LINK = re.compile(r"(?<!\!)\[[^\]]*\]\(([^)\s]+)(?:\s+\"[^\"]*\")?\)")
SKIP_DIRS = {".git", "node_modules"}

problems = []
for md in sorted(ROOT.rglob("*.md")):
    if SKIP_DIRS & set(md.relative_to(ROOT).parts):
        continue
    in_fence = False
    for lineno, line in enumerate(md.read_text(encoding="utf-8").splitlines(), 1):
        if line.lstrip().startswith("```"):
            in_fence = not in_fence
            continue
        if in_fence:
            continue
        for target in LINK.findall(line):
            if re.match(r"^(https?:|mailto:|#)", target):
                continue
            path = urllib.parse.unquote(target.split("#", 1)[0])
            if not path:
                continue
            resolved = (md.parent / path).resolve()
            if not resolved.exists():
                problems.append(f"{md.relative_to(ROOT)}:{lineno}: broken link -> {target}")

if problems:
    print("\n".join(problems))
    sys.exit(1)
print("All relative Markdown links resolve.")
