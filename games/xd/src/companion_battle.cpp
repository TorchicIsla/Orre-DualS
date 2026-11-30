// The dual-screen companion's battle page: battle.js (who is out on each side, whether the game is waiting for your
// command) and taps on the bottom screen turned into the game's own battle choices.
//
// How a tap becomes a choice: while the game's battle command menu (menu 0x3A) waits, the companion moves its cursor to
// FIGHT (or POKéMON, BAG, RUN/CALL) and confirms it, as pressing A would. The battle then asks the port's hook
// PortXD_FightMenuCommand (decomp: fightMenu.cpp) what to do; for a move or a switch the companion answers with the
// same action the game's own move or Pokémon menu would make, after the same checks (PP, disabled moves, fainted or
// already out). Anything else, or anything that doesn't check out, falls back to the game's own menus on the top screen.
// Not in online battles.

#include <cstdint>
#include <cstdio>
#include <cstring>
#include <filesystem>
#include <fstream>
#include <string>

#include <game/shared/menu_work.h>

extern "C" {
uint8_t fightIsFight(void);
void* fightFloorGetGcHeroFightTrainerPtr(void* floor);
uint16_t fightFloorGetFightTrainerFightOutPokemonPtrAry(void* floor, void* trainer, void** ary, uint8_t ally, uint8_t fightOut);
void* fightOutPokemonGetPokemonPtr(void* fop);
void* fightOutPokemonGetNicknamePtr(void* fop);
uint8_t fightOutPokemonCheckFightOut(void* fop);
uint8_t fightFloorIsNowEncountTuusinTaisen(void* floor);
uint8_t fightKind_CheckFightKind(int32_t kind);
int32_t windowGetActiveID(void);
tagWINDOW_WORK* windowSearchID(int32_t id);
int32_t menuSetCursor(int32_t id, int8_t cursor);
uint8_t fightOutPokemonCheckFightActionWazaSelect(void* fop, int32_t flag);
uint8_t fightOutPokemonCheckCanOutOkWazaBanme(void* fop, uint16_t sel, int32_t flag, uint16_t* other);
uintptr_t pokemonGetStatus(void* p, int32_t a, int32_t what, uint16_t index);
void* fightSeqSelectDefensePokemonPtr(void* fop, uint16_t waza, uint32_t type, void* (*select)(void*, uint16_t, uint32_t), uint8_t random,
                                      uint8_t special, int8_t rangeOverride);
void* fightTargetGetPtr(int32_t kind, void* p, uint16_t id);
uint16_t fightTargetGetTragetPtrToRelativeHostSideFightTargetId(void* target, uint16_t id);
void fightOutPokemonCreateFightActionAttackWaza(void* fop, int32_t a, int32_t b, int32_t c, void* data, uint32_t waza, uint16_t target, int8_t sel,
                                                int32_t d);
void fightOutPokemonCreateFightAction(void* fop, int32_t a, int32_t b, int32_t c, void* data, int32_t arg);
uintptr_t fightTrainerGetStatus(void* trainer, int32_t a, int32_t what, uint16_t index);
uint8_t fightPokemonCheckValid(void* fightPokemon);
void* fightTrainerGetFightPokemonPtrToFightOutPokemonPtr(void* trainer, void* fightPokemon);
void menuFightCloseTop(int32_t wait);
uint16_t pokemonBiosGetPokemonDataId(void* pokemon);
uint8_t pokemonBiosGetLevel(void* pokemon);
uint32_t pokemonGetJoutaiDataId(void* pokemon);
uint8_t pokemonIsDarkPokemon(void* pokemon);
uint32_t pokemon_GetHp(void* pokemon);
uint32_t pokemon_GetMaxHp(void* pokemon);
void* fightPokemon_GetPokemonBuffPtr(void* fightPokemon);
extern uint32_t* waza_data_number;
extern uint8_t fight_action_data_turn[];
extern uint8_t fight_action_data_waza[];
extern int32_t (*PortXD_FightMenuCommand)(void* trainer, void* outPokemon, uint16_t id, int32_t top);
}

namespace {

namespace fs = std::filesystem;
constexpr int32_t kTopMenu = 0x3A;

struct Pending {
  char kind = 0; // 'm' move, 's' switch, 't' just pick a top option (bag, run/call)
  int sel = -1;  // move slot 0-3 / party slot 0-5 / top value
  int target = 0;
  int row = 0;   // the Pokemon that should act (its species row)
  long nonce = 0;
  int phase = 0, cursor = 0, frames = 0;
  int want = -1; // the top menu value to reach
};
Pending sPend;
std::string sResult;
int32_t (*sPrevHook)(void*, void*, uint16_t, int32_t) = nullptr;
bool sHooked = false;
int sTargetPick = 0;

std::string Esc(const std::string& s) {
  std::string o = "\"";
  for (unsigned char c : s) {
    if (c == '"' || c == '\\') o += '\\', o += static_cast<char>(c);
    else if (c >= 0x20) o += static_cast<char>(c);
  }
  return o + "\"";
}

void Done(bool ok, const std::string& msg) {
  sResult = "{\"n\":" + std::to_string(sPend.nonce) + ",\"ok\":" + (ok ? "1" : "0") + ",\"msg\":" + Esc(msg) + "}";
  std::fprintf(stderr, "[companion battle] %s: %s\n", ok ? "done" : "left to the game", msg.c_str());
  sPend = Pending{};
}

bool SameName(const uint16_t* a, const uint16_t* b) {
  if (a == nullptr || b == nullptr) return false;
  for (int i = 0; i < 11; i++) {
    if (a[i] != b[i]) return false;
    if (a[i] == 0) return true;
  }
  return true;
}

uint16_t RowOf(void* fop) {
  void* p = fop != nullptr ? fightOutPokemonGetPokemonPtr(fop) : nullptr;
  return p != nullptr ? pokemonBiosGetPokemonDataId(p) : 0;
}

void* PickTarget(void* p, uint16_t, uint32_t id) {
  void* t = fightTargetGetPtr(sTargetPick == 1 ? 0x10 : 0xF, p, static_cast<uint16_t>(id));
  if (t == nullptr || !fightOutPokemonCheckFightOut(t)) t = fightTargetGetPtr(sTargetPick == 1 ? 0xF : 0x10, p, static_cast<uint16_t>(id));
  return t != nullptr && fightOutPokemonCheckFightOut(t) ? t : nullptr;
}

/* the battle asks what the chosen top option does: answer for the companion's move or switch */
int32_t Hook(void* trainer, void* p, uint16_t id, int32_t top) {
  if (sPrevHook != nullptr) {
    const int32_t r = sPrevHook(trainer, p, id, top);
    if (r >= 0) return r;
  }
  if (sPend.kind == 0 || sPend.phase < 2) return -1;
  if (sPend.row != 0 && RowOf(p) != sPend.row) return -1; // another Pokemon is asking (double battle): the game asks it
  if (sPend.kind == 'm' && top == 0) {
    const int sel = sPend.sel;
    if (fightOutPokemonCheckFightActionWazaSelect(p, 1) != 0) return Done(false, "This Pokemon can't choose a move now."), -1;
    uint16_t other = 0;
    if (fightOutPokemonCheckCanOutOkWazaBanme(p, static_cast<uint16_t>(sel), 1, &other) != 0) return Done(false, "That move can't be used now."), -1;
    void* poke = fightOutPokemonGetPokemonPtr(p);
    const uint16_t waza = static_cast<uint16_t>(pokemonGetStatus(poke, 0, 0x7F, static_cast<uint16_t>(sel)));
    if (waza == 0 || waza_data_number == nullptr || waza >= *waza_data_number || waza == 0x176) return Done(false, "That move can't be used."), -1;
    if (fightKind_CheckFightKind(0xA) || fightKind_CheckFightKind(0x11)) return Done(false, "In this battle the move is picked on the top screen."), -1;
    sTargetPick = sPend.target;
    void* target = fightSeqSelectDefensePokemonPtr(p, waza, id, &PickTarget, 1, 0, -1);
    if (target == nullptr) return Done(false, "No target for that move."), -1;
    const uint16_t rel = fightTargetGetTragetPtrToRelativeHostSideFightTargetId(target, id);
    fightOutPokemonCreateFightActionAttackWaza(p, 0, 0x13, 0, fight_action_data_waza, waza, rel, static_cast<int8_t>(sel), 0);
    Done(true, "Move chosen.");
    return 0;
  }
  if (sPend.kind == 's' && top == 2) {
    const int slot = sPend.sel;
    void* fp = reinterpret_cast<void*>(fightTrainerGetStatus(trainer, 0, 0x45, static_cast<uint16_t>(slot)));
    if (fp == nullptr || !fightPokemonCheckValid(fp)) return Done(false, "That Pokemon can't come out."), -1;
    if (static_cast<bool>(pokemonGetStatus(fp, 0, 0xD2, 0))) return Done(false, "That Pokemon can't battle."), -1;
    if (fightTrainerGetFightPokemonPtrToFightOutPokemonPtr(trainer, fp) != nullptr) return Done(false, "That Pokemon is already out."), -1;
    void* buff = fightPokemon_GetPokemonBuffPtr(fp);
    if (buff != nullptr && (pokemon_GetHp(buff) & 0xFFFF) == 0) return Done(false, "That Pokemon has fainted."), -1;
    const int32_t change = static_cast<int32_t>(pokemonGetStatus(fp, 0, 0xCE, 0));
    fightOutPokemonCreateFightAction(p, 0, 9, 0, fight_action_data_turn, change);
    Done(true, "Switch chosen.");
    return 0;
  }
  return -1;
}

bool Online() { return fightFloorIsNowEncountTuusinTaisen(nullptr) != 0; }

/* drive the game's command menu toward sPend.want, then confirm it */
void Drive() {
  if (sPend.kind == 0) return;
  tagWINDOW_WORK* w = windowGetActiveID() == kTopMenu ? windowSearchID(kTopMenu) : nullptr;
  if (w == nullptr) {
    if (sPend.phase >= 2 && ++sPend.frames > 600) Done(false, "The game didn't take the choice; pick it on the top screen."); // stale
    return;
  }
  if (sPend.phase == 2) { // confirmed, but the menu is back: the game refused (or asked another Pokemon)
    if (++sPend.frames > 30) Done(false, "Pick it on the top screen.");
    return;
  }
  if (sPend.phase == 0) {
    if (++sPend.frames < 20) return; // let the menu finish opening
    sPend.phase = 1, sPend.cursor = 0, sPend.frames = 0;
    menuSetCursor(kTopMenu, 0);
    return;
  }
  /* phase 1: look for the cursor place whose value is the one wanted (the menu updates it each frame) */
  if (++sPend.frames < 3) return;
  sPend.frames = 0;
  if (w->cursor88 == sPend.want) {
    sPend.phase = 2;
    w->done = 1;
    return;
  }
  if (++sPend.cursor > 7) {
    Done(false, "That isn't on the game's menu right now.");
    return;
  }
  menuSetCursor(kTopMenu, static_cast<int8_t>(sPend.cursor));
}

}

extern "C" void PortXD_CompanionBattle(const char* dirText, int tick) {
  if (dirText == nullptr || dirText[0] == 0) return;
  if (!sHooked) {
    sHooked = true;
    sPrevHook = PortXD_FightMenuCommand;
    PortXD_FightMenuCommand = &Hook;
  }
  const fs::path dir(dirText);
  std::error_code ec;
  const bool fight = fightIsFight() != 0;
  void* hero = fight ? fightFloorGetGcHeroFightTrainerPtr(nullptr) : nullptr;
  const bool online = fight && Online();
  /* a tap from the page */
  const fs::path req = dir / "companion_battle.txt";
  if (fs::exists(req, ec)) {
    std::string line;
    {
      std::ifstream f(req);
      std::getline(f, line);
    }
    fs::remove(req, ec);
    char kind = 0;
    int sel = -1, target = 0, row = 0;
    long nonce = 0;
    if (std::sscanf(line.c_str(), "%c,%d,%d,%d,%ld", &kind, &sel, &target, &row, &nonce) == 5 && hero != nullptr && !online) {
      sPend = Pending{};
      sPend.kind = kind, sPend.sel = sel, sPend.target = target, sPend.row = row, sPend.nonce = nonce;
      sPend.want = kind == 'm' ? 0 : kind == 's' ? 2 : sel; // 't': 1 bag, 3 run or call
      if (kind == 'x') Done(false, "Cancelled.");
    } else if (nonce != 0) {
      sPend.nonce = nonce;
      Done(false, online ? "Not in online battles." : "Not in a battle.");
    }
  }
  if (!fight || hero == nullptr) {
    if (sPend.kind != 0) Done(false, "The battle ended.");
  } else {
    Drive();
    if (sPend.kind == 't' && sPend.phase == 2) Done(true, "Opened on the top screen.");
  }
  if (tick % 10 != 3 && !(sPend.kind == 0 && !sResult.empty() && tick % 2 == 0)) return;
  std::string t = "window.XDBattle&&XDBattle({\"on\":" + std::string(fight && hero != nullptr ? "1" : "0");
  if (fight && hero != nullptr) {
    tagWINDOW_WORK* w = windowGetActiveID() == kTopMenu ? windowSearchID(kTopMenu) : nullptr;
    const bool waiting = w != nullptr && !online;
    t += ",\"online\":" + std::string(online ? "1" : "0") + ",\"wait\":" + (waiting ? "1" : "0");
    void* ours[8] = {};
    void* foes[8] = {};
    const uint16_t nOurs = fightFloorGetFightTrainerFightOutPokemonPtrAry(nullptr, hero, ours, 1, 1);
    const uint16_t nFoes = fightFloorGetFightTrainerFightOutPokemonPtrAry(nullptr, hero, foes, 0, 1);
    int ask = 0;
    if (waiting && w->params[0] != 0) {
      const auto* name = reinterpret_cast<const uint16_t*>(w->params[0]); // the menu's work: the asking Pokemon's nickname first
      for (uint16_t i = 0; i < nOurs && i < 8 && ask == 0; i++)
        if (SameName(name, static_cast<const uint16_t*>(fightOutPokemonGetNicknamePtr(ours[i])))) ask = RowOf(ours[i]);
      t += ",\"run\":" + std::to_string(reinterpret_cast<const uint8_t*>(w->params[0])[0x16]);
    }
    t += ",\"ask\":" + std::to_string(ask) + ",\"ours\":[";
    for (uint16_t i = 0; i < nOurs && i < 8; i++) t += std::string(i ? "," : "") + std::to_string(RowOf(ours[i]));
    t += "],\"foes\":[";
    for (uint16_t i = 0; i < nFoes && i < 8; i++) {
      void* p = fightOutPokemonGetPokemonPtr(foes[i]);
      if (p == nullptr) continue;
      char b[200];
      std::snprintf(b, sizeof b, "%s{\"row\":%u,\"lv\":%u,\"hp\":%u,\"max\":%u,\"shadow\":%d,\"st\":%u}", t.back() == '[' ? "" : ",",
                    pokemonBiosGetPokemonDataId(p), pokemonBiosGetLevel(p), pokemon_GetHp(p) & 0xFFFF, pokemon_GetMaxHp(p) & 0xFFFF,
                    pokemonIsDarkPokemon(p) != 0 ? 1 : 0, pokemonGetJoutaiDataId(p));
      t += b;
    }
    t += "]";
    if (sPend.kind != 0) t += ",\"busy\":" + std::to_string(sPend.nonce);
  }
  if (!sResult.empty()) t += ",\"res\":" + sResult;
  t += "});\n";
  static std::string last;
  if (t == last) return;
  const fs::path part = dir / "battle.js.part";
  {
    std::ofstream f(part, std::ios::binary | std::ios::trunc);
    f << t;
  }
  fs::rename(part, dir / "battle.js", ec);
  last = t;
}
