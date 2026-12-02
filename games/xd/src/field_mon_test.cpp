/* Field Pokemon test (0.5.x, the test kit's "Unown in the room"): can a Pokemon's battle (PKX) model stand in a field room?
   The answer decides the overworld Unown plan. It loads the model the way the companion's model pictures do
   (Sequence_LoadPokemon, from the player's disc), shows it in the room's scene and puts it a little in front of the player.
   Nothing is saved; leaving the room forgets it (the room's memory goes with the room). Runs in a game thread (the developer
   menu's), never in a battle. Everything it finds goes to the log as "[field mon]". */
#include <cmath>
#include <cstdint>
#include <cstdio>
#include <string>

extern "C" {
struct FmVec {
  float x, y, z;
};
void* Sequence_LoadPokemon(uint16_t id, uint32_t variant, bool rare);
void* Sequence_GetGSmodel(void* seq);
void Sequence_SetVisibility(void* seq, bool visible);
void Sequence_DoAnimation(void* seq, int index);
void Sequence_Free(void* seq);
void GSmodelSetPosition(void* model, FmVec* position);
void GSmodelSetScale(void* model, FmVec* scale);
void GSmodelSetRotation(void* model, FmVec* rotation);
void GSmodelSetBoundCheck(void* model, uint8_t enable);
void GSmodelSetRenderCamera(void* model, void* camera);
uintptr_t pokemonGetStatus(void* pokemon, uint16_t id, uint16_t kind, uint16_t index);
void peopleGetPos(uint32_t groupID, uint32_t peopleID, FmVec* out);
uint32_t peopleGetHumanID(int32_t groupID, int32_t peopleID);
void* peopleSearchID(void* id);
void peopleBiosGetRot(void* work, FmVec* out);
int32_t GSfloorGetCurrent(void);
}

namespace {
void* sSeq = nullptr;
int32_t sFloor = 0;
}

/* "row variant scale_tenths" from the developer menu; row 0 removes it. Returns what happened, for the status line. */
extern "C" const char* PortXD_FieldMonTest(int row, int variant, int scaleTenths) {
  static std::string msg;
  if (sSeq != nullptr && GSfloorGetCurrent() == sFloor) {
    Sequence_SetVisibility(sSeq, false);
    Sequence_Free(sSeq);
    std::fprintf(stderr, "[field mon] removed\n");
  }
  sSeq = nullptr;
  if (row <= 0) return (msg = "field mon: removed").c_str();
  const uint16_t model = static_cast<uint16_t>(static_cast<uint32_t>(pokemonGetStatus(nullptr, static_cast<uint16_t>(row), 0x66, 0)));
  void* seq = model != 0 ? Sequence_LoadPokemon(model, static_cast<uint32_t>(variant), false) : nullptr;
  void* m = seq != nullptr ? Sequence_GetGSmodel(seq) : nullptr;
  std::fprintf(stderr, "[field mon] row %d model %u variant %d: sequence %p, model %p\n", row, model, variant, seq, m);
  if (m == nullptr) {
    if (seq != nullptr) Sequence_Free(seq);
    return (msg = "field mon: the model did not load (row " + std::to_string(row) + ")").c_str();
  }
  FmVec pos{0.f, 0.f, 0.f}, rot{0.f, 0.f, 0.f};
  peopleGetPos(0, 0x64, &pos); // the player
  void* hero = peopleSearchID(reinterpret_cast<void*>(static_cast<uintptr_t>(peopleGetHumanID(0, 0x64))));
  if (hero != nullptr) peopleBiosGetRot(hero, &rot);
  /* a little in front of the player, turned to face them; the angle's unit is logged so the test shows it */
  const float d = 3.f, a = rot.y;
  FmVec at{pos.x + d * std::sin(a), pos.y, pos.z + d * std::cos(a)};
  FmVec face{0.f, a + 3.14159265f, 0.f};
  const float s = (scaleTenths > 0 ? scaleTenths : 10) / 10.f;
  FmVec scale{s, s, s};
  GSmodelSetRenderCamera(m, nullptr);
  GSmodelSetBoundCheck(m, 0);
  GSmodelSetPosition(m, &at);
  GSmodelSetRotation(m, &face);
  GSmodelSetScale(m, &scale);
  Sequence_SetVisibility(seq, true);
  Sequence_DoAnimation(seq, 0);
  sSeq = seq;
  sFloor = GSfloorGetCurrent();
  std::fprintf(stderr, "[field mon] shown at %.2f %.2f %.2f (player %.2f %.2f %.2f, turned %.3f), scale %.1f, room 0x%X\n", at.x, at.y, at.z, pos.x,
               pos.y, pos.z, a, s, static_cast<unsigned>(sFloor));
  return (msg = "field mon: shown in front of you (row " + std::to_string(row) + ", variant " + std::to_string(variant) + ")").c_str();
}

/* each frame: a new room took the room's memory with it, so the model is only forgotten, never freed */
extern "C" void PortXD_FieldMonFrame(void) {
  if (sSeq != nullptr && GSfloorGetCurrent() != sFloor) {
    sSeq = nullptr;
    std::fprintf(stderr, "[field mon] the room changed: forgotten\n");
  }
}
