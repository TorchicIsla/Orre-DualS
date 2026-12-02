<p align="center">
  <img src="docs/dual-screen/icon.png" width="128" alt="ORRE DS icon">
</p>

<h1 align="center">ORRE - DS</h1>

<p align="center">
  <b>Pokémon XD: Gale of Darkness, on two screens!</b><br>
  The game on the top screen, a live companion on the bottom. Made for the AYN Thor.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/version-0.4.3-c8161c?style=flat-square" alt="version 0.4.3">
  <img src="https://img.shields.io/badge/Android-9%2B-2b2b30?style=flat-square" alt="Android 9+">
  <img src="https://img.shields.io/badge/device-AYN%20Thor-7a2cd6?style=flat-square" alt="AYN Thor">
  <img src="https://img.shields.io/badge/license-MIT-555?style=flat-square" alt="MIT license">
</p>

<p align="center">
  <img src="docs/dual-screen/home.png" width="49%" alt="Home">
  <img src="docs/dual-screen/battle.png" width="49%" alt="Battle">
</p>

ORRE DS runs Pokémon XD natively on Android: it's the game's own code, not an emulator. The second screen
becomes a companion in XD's own style. It reads everything from your game as you play: your party, where you
are, your Pokémon's hearts and the battle in front of you. You can also battle and trade from it.

> **You need your own copy of the game.** Nothing from Pokémon XD is in this app. Names, pictures, models and
> text are read from your own disc image while you play.

---

## What the bottom screen does

**-Home:** 
Your party, where you are and what's next in the story.

Live updates read off your current save file for the new Pokédex, Purification Viewer, and more!

**-Battle:**
Choose moves and party members by tapping its applicable tile on the bottom screen!

Each move shows its description, power, accuracy and its effectiveness on your current opponent, of course with double battle integration. The game's normal view is hidden so more battle real-estate is included.

**-Pokédex:** Every species, now with stats & species information!

Evolution, Move sets, and even locations. Make sure to use the Search function, with the
a built-in letter pad, or filter by type/generation. I wonder; what happens when you link a GBA game?

**-Tips:**
What's going on in the story and what's left to do?

Updated Live from your save file based on where you're located: Shadow Pokémon, closed item boxes,
hearts close to opening. No more off screen guides for you!

**-Gen 3 trade:** 
Trade with your own Ruby, Sapphire, Emerald, FireRed or LeafGreen save!

Brought in-game from the outer launcher, you can now select from your party or (new to this port) PC boxes, with a
clear confirm step before you do. 

Your GBA save is backed up before every trade alongside a "Copy to GBA" button.
Save in XD then copy your GBA save back home for as accurate of an experience as you can get!

**Achievements.** 43 of them, from your first snag to the Orre Colosseum, unlocked as you play!

<p align="center">
  <img src="docs/dual-screen/pokedex.png" width="32%" alt="Pokédex search">
  <img src="docs/dual-screen/tips.png" width="32%" alt="Tips">
  <img src="docs/dual-screen/trade.png" width="32%" alt="Gen 3 trade">
</p>

### With your GBA ROM (optional)
Pick your own GBA ROM (Emerald supported, Rest in future update) once in the settings. It's read once and not kept.

It adds:
- Pokédex entries
- Egg moves and Emerald's move tutors
- Where each Pokémon lives in Hoenn
- Ribbon descriptions
- And new features such as,

**Poké Spot Expansion:**
Utilizing you GBA ROM as mentioned above, each Poké Spot gets two new visitors a day, like a GBA game in a DS slot!

Travel to various Poké Spots to discover new friends along your way, including but not limited to;
-**Starters for each game***
-**Johto Pokemon who missed the original GBA games**
-**Fossils up to Gen 3***

**And More!**
From rewards for completing achievements to some modern "Classroom Rumors", What new friends (or foes) could await?!

### Attuned for Comfort..
- **Controller support for your companion:** 
  Holding Select + A Button allows you to navigate the companion down below, without having to rely on the touch screen!
  
  *Select + the D-pad moves a highlight
  *Select + A confirms your selection.
  *Select + B goes back
  *Select + L / R turns pages

### Settings 

  Options range from; 
  Larger text, a lighter companion mode that saves battery, an app icon selection, and a backup and restore option for your companion
  data.
  
  ### Bigger settings include;
  
- **Animation Default Settings:**
  Choose the beginning state for animations on summary to save battery
  
- **Batch Download:**
 Download all idle animations at once instead of the companions default one at a time.

 One at a time is done every 30 frames or so while the player is out of menus, standing still/low activity, and not in battle.
 This will take the game about 20-30 minutes; although personal tests have been as fast as 10 minutes when left idle outside the professors lab.
  
- **Reports:**
- A status screen with **Save a report**, for when something goes wrong.

<p align="center"><img src="docs/dual-screen/settings.png" width="60%" alt="Settings"></p>

---

## Getting started

1. **You need:**
    - A dual-screen Android handheld (made on, and for, the AYN Thor).
    - Your own Pokémon XD: Gale of Darkness disc image (USA, `GXXE01`).
      
2. **Download** the latest APK from [Releases](../../releases) and install it.
   
4. **Start it** and choose your disc image. The game plays on the top screen and the companion opens on the
   bottom one by itself.
   
6. **Optional:**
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

ORRE DS is built on the work of others:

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

Pokémon and all related names are trademarks of Nintendo, Creatures Inc. and GAME FREAK inc. ORRE DS is a fan
project. It is not affiliated with or endorsed by them, and it contains no game files, ROMs or game art. You need
your own legally obtained copy of the game.
