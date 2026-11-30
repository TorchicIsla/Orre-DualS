<p align="center">
  <img src="docs/dual-screen/icon.png" width="128" alt="Orre DualS icon">
</p>

<h1 align="center">Orre DualS</h1>

<p align="center">
  <b>Pokémon XD: Gale of Darkness on two screens.</b><br>
  The game on the top screen, a live companion on the bottom one. Made for the AYN Thor.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/version-0.3.2-c8161c?style=flat-square" alt="version 0.3.2">
  <img src="https://img.shields.io/badge/Android-9%2B-2b2b30?style=flat-square" alt="Android 9+">
  <img src="https://img.shields.io/badge/device-AYN%20Thor-7a2cd6?style=flat-square" alt="AYN Thor">
  <img src="https://img.shields.io/badge/license-MIT-555?style=flat-square" alt="MIT license">
</p>

<p align="center">
  <img src="docs/dual-screen/home.png" width="49%" alt="Home">
  <img src="docs/dual-screen/battle.png" width="49%" alt="Battle">
</p>

Orre DualS runs Pokémon XD natively on Android: it's the game's own code, not an emulator. The second screen
becomes a companion in XD's own style. It reads everything from your game as you play: your party, where you
are, your Pokémon's hearts and the battle in front of you. You can also battle and trade from it.

> **You need your own copy of the game.** Nothing from Pokémon XD is in this app. Names, pictures, models and
> text are read from your own disc image while you play.

---

## What the bottom screen does

**Home.** Your party, where you are and what's next in the story. Live tiles for the Pokédex, Purification, the
Orre map and trades. Tips in the tip bar, and a nudge when an achievement is close.

**Battle.** Choose moves and switches by tapping. Each move shows its description, power, accuracy and how well it
works on each foe. In double battles you pick the target with the same tap. The game's own menu steps aside while
you do.

**Pokédex.** Every species, with stats, evolutions, level-up moves, TMs and where to find it. Search with the
built-in letter pad, or filter by type.

**Tips.** What's going on in the story and what's left to do where you are: Shadow Pokémon, closed item boxes,
hearts close to opening.

**Gen 3 trade.** Trade with your own Ruby, Sapphire, Emerald, FireRed or LeafGreen save, party or PC boxes, with a
clear confirm step. Your GBA save is backed up before every trade.

**Achievements.** 43 of them, from your first snag to the Orre Colosseum, unlocked as you play.

<p align="center">
  <img src="docs/dual-screen/pokedex.png" width="32%" alt="Pokédex search">
  <img src="docs/dual-screen/tips.png" width="32%" alt="Tips">
  <img src="docs/dual-screen/trade.png" width="32%" alt="Gen 3 trade">
</p>

### With your Pokémon Emerald ROM (optional)
Pick your own Emerald ROM once in the settings. It's read once and not kept. It adds:

- Pokédex entries
- Egg moves and Emerald's move tutors
- Where each Pokémon lives in Hoenn
- Ribbon descriptions
- **Emerald in the slot:** each Poké Spot gets two Hoenn guests a day, like a GBA game in a DS slot.

### Comfort
- **Controller:** Select + B goes back, and Select + L / R turns pages. Select + the D-pad moves a highlight and
  Select + A taps it.
- **Settings:** large text, a lighter companion mode that saves battery, and backup and restore for your companion
  data.
- **App icon:** four icons to choose from.
- **Reports:** a status screen with **Save a report**, for when something goes wrong.

<p align="center"><img src="docs/dual-screen/settings.png" width="60%" alt="Settings"></p>

---

## Getting started

1. **You need:**
    - A dual-screen Android handheld (made on, and for, the AYN Thor).
    - Your own Pokémon XD: Gale of Darkness disc image (USA, `GXXE01`).
2. **Download** the latest APK from [Releases](../../releases) and install it.
3. **Start it** and choose your disc image. The game plays on the top screen and the companion opens on the
   bottom one by itself.
4. **Optional:**
    - In the companion's ⚙, choose your Emerald ROM.
    - On the trade page, choose your GBA save.

On a phone with one screen, the game runs as usual, without the companion.

## Updates
Every release lists what changed in [the release notes](CHANGELOG-dual-screen.md), and the app shows them once
after you update.

## Reporting a problem
Tap the Poké Ball at the top of the bottom screen three times and press **Save a report**. That one file holds what
is needed to look into it. Attach it to an issue.

---

## Credits

Orre DualS is built on the work of others:

- **[Pokémon XD: Gale of Darkness PC Port](https://github.com/imyourhuckleberryponcho/Pokemon-XD-PC-Port)**: the
  native port this is a fork of, by the PC Port contributors (MIT License). Its own read-me is kept in
  [docs/PC-PORT-README.md](docs/PC-PORT-README.md).
- **[The Pokémon XD decompilation](https://github.com/imyourhuckleberryponcho/Pokemon-XD-Decomp)**, which the port is
  built from.
- **[Aurora](https://github.com/encounter/aurora)** and **[Borealis](https://github.com/encounter/borealis)**, which
  the port uses for graphics and the Android app.

The dual-screen companion, the Android work and the app icons are this project's own.

## License and notice

The code is under the [MIT License](LICENSE), as the PC Port's is.

Pokémon and all related names are trademarks of Nintendo, Creatures Inc. and GAME FREAK inc. Orre DualS is a fan
project. It is not affiliated with or endorsed by them, and it contains no game files, ROMs or game art. You need
your own legally obtained copy of the game.
