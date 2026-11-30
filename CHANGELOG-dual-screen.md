# Pokémon XD Dual Screen: release notes

The version is in `DS_VERSION`. Each push to `dual-screen` builds that version; its section below becomes the release
notes on GitHub. Raise the version for a new release; a rebuild of the same version replaces that release's APK.

## v1.0.0

The first versioned release (after test build 31).

### New
- **TIPS page.** Tap the tip bar on Home. Shows your story chapter, a NEXT line with the place and trainer (read from
  your disc), a jump to the map, a story progress bar, and tips for the area you're in (Shadow Pokémon left to snag,
  item boxes still closed). A NO SPOILERS switch hides who you'll face next.
- **Pokédex entries from your Emerald ROM.** ⚙ → CHOOSE ROM. The ROM is read once for the entry text, category, height
  and weight of all 386 Pokémon; nothing is kept or shipped. ENTRY opens first when there is one.
- **GBA box trades.** Pokémon in the GBA save's PC boxes can be traded both ways, not just the party.
- **Box grid in the Gen 3 trade.** Boxes show as a 6×5 grid like the game's PC, with what you picked below it.
- **Move descriptions in battle.** FIGHT shows each move's description, power and accuracy.
- **Controller shortcuts.** Hold Select and press B to go back, L / R for the previous / next page. The game doesn't
  see those presses.
- **Hide the top-screen battle menu.** While the battle page is open, the game's FIGHT / POKéMON menu isn't drawn
  (it still works with the controller). It comes back whenever a choice is handed to the top screen. ⚙ to turn off.

### Changed
- **Home fills the screen.** Bigger party cards with level; the page slides up only while an achievement pop-up shows.
- **Purification fills the screen.**
- **Widescreen menus.** Full-screen menus like the summary stretch their backdrop to the screen edges, so the field no
  longer shows at the sides.
- **Rounded squares instead of circles** for faces, Purify Chamber slots and the Pokédex mosaic.
- **No web font.** The page uses only the game's fonts from your disc; nothing is loaded from the internet.

### Fixed
- **Battle sim / battle mode:** your side and team were blank. The battle page now reads your team from the battle.
- **Double battles:** the Pokémon choosing a move is matched by its place in the team, not its nickname (two of the
  same species no longer mix up).
- **Status moves** no longer show "NORMAL DAMAGE".
- **Text cut off in boxes** (ability, FOUND, names): too-long text now shrinks or wraps instead.
- **Heart gauges:** show the real amount (a part-filled last bar, "96% closed"). The Purify Chamber and PC gauges were
  always shown full.
- **Snag and purify counts** come from each Shadow Pokémon's own record (a normally caught Pokémon of the same species
  no longer counts as snagged).
- **First launch:** achievements you'd already earned unlock quietly instead of a "8 achievements unlocked" pop-up.
- **Empty level-up move lists** (e.g. Ledyba): the Pokédex data is rebuilt if it was read before the game's move tables
  were ready.
- **3D models:** the idle animation lines up with the still pose (no jump in size when it starts). Applies to models
  made from this version on.
