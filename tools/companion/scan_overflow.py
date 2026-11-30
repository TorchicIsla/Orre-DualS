"""Load companion/index.html headless, feed worst-case (long) strings, visit every page and a dex entry,
and list every text element whose content is wider than its box (clipped or ellipsized)."""
import json, sys
from playwright.sync_api import sync_playwright

page_path = sys.argv[1]
shot_dir = sys.argv[2] if len(sys.argv) > 2 else None

LONG_NAME = "CRAWDAUNT"  # 9 chars: longest Gen 3 names are 10 (e.g. "Masquerain"-ish); use 10-wide W's too
W10 = "MASQUERAIN"
species = []
for i in range(1, 70):
    species.append({
        "i": i, "n": i, "name": "MASQUERAIN" if i % 2 else W10, "cat": "Eyeball Pokémon", "e": "A long entry " * 12,
        "sh": 1 if i % 3 == 0 else 0, "from": 0, "t": ["Bug", "Flying"], "ab": ["Swarm", "Early Bird"] if i % 2 else ["Shield Dust", "Compound Eyes"],
        "b": [40, 20, 30, 40, 80, 55], "ev": [[i + 1, "MASQUERAIN", "Level 18"]] if i < 69 else [],
        "mv": [[1, "Double-Edge", "Normal"], [12, "Thunderpunch", "Electric"]],
        "ws": [["Cipher Peon Cyleen", "Pyrite Town Colosseum", 20]], "wp": [["Rock Poké Spot", "Oasis"]],
    })
species[0]["ws"] = [["Cipher Admin Ardos", "Citadark Isle Building", 50]]

data = {
    "dex": {"species": species},
    "memo": {"order": list(range(1, 60)), "caught": list(range(1, 30)), "seen": list(range(1, 60))},
    "party": {"in_battle": True, "party": [
        {"nickname": W10, "name": "MASQUERAIN", "species_id": 1, "level": 100, "hp": 999, "max_hp": 999, "item": "Brightpowder",
         "types": ["Bug", "Flying"], "nature": "Impish", "met": "Citadark Isle Building", "on_field": True, "slot": i + 1,
         "moves": [["Double-Edge", "Normal", 15, 15], ["Thunderpunch", "Electric", 15, 15], ["Sweet Scent", "Normal", 20, 20], ["Shadow Blitz", "Shadow", None, None]],
         "shadow": i % 2 == 1, "heart": 2, "heart_max": 5} for i in range(6)]},
    "battle": {"on": 1, "wait": 1, "ask": 1, "ours": [1], "foes": [{"row": 2, "lv": 100, "hp": 999, "max": 999, "shadow": 1, "st": 0}]},
    "gba": {"have": 1, "game": "LeafGreen", "trainer": W10[:7], "file": "Pokemon - LeafGreen Version (USA) (Rev 1).sav", "boxes": 8,
            "gp": [{"w": f"p{i}", "sp": 1, "n": "MASQUERAIN", "nick": W10, "lv": 100, "ok": 1, "why": "its held item cannot go"} for i in range(6)],
            "gb": [], "xp": [{"w": f"p{i}", "sp": 1, "n": "MASQUERAIN", "nick": W10, "lv": 100, "ok": 1} for i in range(6)], "xb": []},
    "where": {"place": "Citadark Isle Building"},
}

JS_SCAN = r"""
() => {
  const out = [];
  const vis = el => { const r = el.getBoundingClientRect(); return r.width > 0 && r.height > 0 && getComputedStyle(el).visibility !== 'hidden'; };
  for (const el of document.querySelectorAll('#stage *')) {
    if (!vis(el)) continue;
    const cs = getComputedStyle(el);
    const clips = cs.overflowX !== 'visible' || cs.textOverflow === 'ellipsis';
    if (!clips) continue;
    if (!el.textContent.trim()) continue;
    if (el.scrollWidth > el.clientWidth + 1) {
      const name = el.tagName.toLowerCase() + (el.className && typeof el.className === 'string' ? '.' + el.className.trim().split(/\s+/).join('.') : '');
      out.push({el: name, text: el.textContent.trim().slice(0, 50), over: el.scrollWidth - el.clientWidth, w: el.clientWidth, fs: cs.fontSize});
    }
  }

  const C='.val,.box,.bc,.tile,.slot,.g3r,.mini2,.bside,.frame,.sel,.g3i,.setr,.pcard,.ent,button,.tab,.hd,.lab';
  const tw=document.createTreeWalker(document.getElementById('stage'),NodeFilter.SHOW_TEXT);let n;
  while(n=tw.nextNode()){if(!n.textContent.trim())continue;const el=n.parentElement;if(!vis(el))continue;
    const box=el.closest(C);if(!box)continue;const r=document.createRange();r.selectNodeContents(n);const tr=r.getBoundingClientRect(),br=box.getBoundingClientRect();
    const sx=br.width/box.offsetWidth||1;const over=Math.round((Math.max(tr.right-br.right,br.left-tr.left,tr.bottom-br.bottom))/sx);
    if(over>1)out.push({el:'BLEED '+box.tagName.toLowerCase()+'.'+String(box.className).trim().split(/\s+/).join('.'),text:n.textContent.trim().slice(0,50),over,w:box.offsetWidth,fs:getComputedStyle(el).fontSize});}
  return out;
}
"""

with sync_playwright() as p:
    b = p.chromium.launch(executable_path="/usr/bin/google-chrome", args=["--no-sandbox"])
    pg = b.new_page(viewport={"width": 1240, "height": 1080})
    pg.goto("file://" + page_path)
    pg.wait_for_timeout(1500); pg.add_style_tag(content=":root{--f:\"DejaVu Sans\",sans-serif!important}")
    pg.evaluate("d => { XDDex(d.dex); XDMemo(d.memo); XDParty(d.party); XDWhere(d.where); XDGba(d.gba); XDBattle(d.battle); }", data)
    pg.wait_for_timeout(200)
    pages = ["ph","p0","p1","p2","p3","p4","p5","p6","p7","p8"]
    results = {}
    for i, name in enumerate(pages):
        pg.evaluate(f"show({i})")
        pg.wait_for_timeout(250)
        results[name] = pg.evaluate(JS_SCAN)
        if shot_dir: pg.screenshot(path=f"{shot_dir}/{name}.png")
    pg.evaluate("show(0)")
    for tab in ["moves", "where", "entry"]:
        pg.evaluate("entry(1)"); pg.evaluate(f"document.querySelector('[data-tab={tab}]')&&document.querySelector('[data-tab={tab}]').click()")
        pg.wait_for_timeout(250)
        results["dex-entry-" + tab] = pg.evaluate(JS_SCAN)
        if shot_dir: pg.screenshot(path=f"{shot_dir}/dex-{tab}.png")
    pg.evaluate("closeDex();show(5)")
    pg.evaluate("document.querySelector('[data-g3i]')&&document.querySelector('[data-g3i]').click()")
    pg.wait_for_timeout(250)
    results["trade-info"] = pg.evaluate(JS_SCAN)
    if shot_dir: pg.screenshot(path=f"{shot_dir}/trade-info.png")
    errs = []
    pg.on("pageerror", lambda e: errs.append(str(e)))
    b.close()

total = 0
for k, v in results.items():
    if not v: continue
    print(f"== {k}")
    for r in v:
        total += 1
        print(f"   {r['el'][:40]:40} over {r['over']:4}px  box {r['w']:4}px  {r['fs']:>5}  {r['text']}")
print("TOTAL", total)
