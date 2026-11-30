"""Writes the version, the build number and this version's release notes into the companion page (CI, before packing).
   Usage: stamp_page.py <page> <DS_VERSION file> <CHANGELOG-dual-screen.md> <build number>"""
import json
import re
import sys

page, verfile, changelog, build = sys.argv[1:5]
ver = open(verfile, encoding="utf-8").read().strip()
notes, on = [], False
for line in open(changelog, encoding="utf-8").read().splitlines():
    if line.startswith("## v"):
        if on:
            break
        on = line.strip() == "## v" + ver
        continue
    if on:
        notes.append(line)
text = "\n".join(notes).strip()
s = open(page, encoding="utf-8").read()
s, n1 = re.subn(r"^const VER='[^']*',BLD='[^']*';", "const VER='%s',BLD='%s';" % (ver, build), s, count=1, flags=re.M)
js = json.dumps(text, ensure_ascii=False).replace("</", "<\\/") if text else "null"
s, n2 = re.subn(r"^const NOTES=null;", lambda m: "const NOTES=" + js + ";", s, count=1, flags=re.M)
if n1 != 1 or n2 != 1:
    sys.exit("stamp_page: the page's VER or NOTES line was not found")
open(page, "w", encoding="utf-8").write(s)
print("companion page: v%s build %s, %d lines of notes" % (ver, build, len(notes)))
