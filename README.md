# Instant Auto Totem — modern port matrix

Always keeps a Totem of Undying in your offhand. The instant the offhand totem is consumed, another is moved from inventory into the offhand — no health threshold, no condition.
Unofficial modern port by Itamio. **Silent by design:** the mod never sends chat
messages; it writes one initialization line to the log and a single CI marker file.

All building, testing, and launcher verification happens on **GitHub Actions**.
Nothing is compiled or tested locally.

## Variant matrix (24)

| Version | Fabric | Forge | NeoForge |
|---|---|---|---|
| 1.12.2 | — | ✓ | — (loader did not exist) |
| 1.20.1 | ✓ | ✓ | — (loader did not exist) |
| 1.21.1 | ✓ | ✓ | ✓ |
| 1.21.4 | ✓ | ✓ | ✓ |
| 1.21.8 | ✓ | ✓ | ✓ |
| 1.21.11 | ✓ | ✓ | ✓ |
| 26.1.2 | ✓ | ✓ | ✓ |
| 26.3 | ✓ | ✓ | ✓ |
| 26.4 | ✓ | ✓ | ✓ |

## Workflows

- `build.yml` — 24 matrix legs. Each compiles the variant, runs the JUnit
  `AutoTotemLogicTest` suite, verifies a non-empty mod JAR, and uploads the JAR
  plus test results.
- `runtime-test.yml` — 24 positive launcher legs plus 3 vanilla negative
  controls. Each positive leg boots the real Minecraft version/loader headlessly
  with the mod installed and asserts:
  - exactly one `INSTANTAUTOTOTEM_TEST_RESULT: PASS ...` marker,
  - exactly one init line in the log (**no chat spam / repeated messages**).
  Negative legs assert the marker is absent without the mod.

## MANDATORY: in-game test before any change ships

**Rule:** no merge, release, or CurseForge upload is allowed unless BOTH
workflows are green on GitHub AND the in-game probe passes on **every** variant.
This applies to new variants, behavior changes, loader upgrades, build/config
edits, and "trivial" fixes. Compilation + JUnit alone is **not** sufficient.

### What the mandatory in-game test proves

`runtime-test.yml` boots each real Minecraft version/loader headlessly with the
mod **and** the CI-only probe mod installed. On every positive leg:

1. The probe takes the joined test player, clears the offhand, and places
   **3 Totems of Undying** in the main inventory.
2. It waits at normal health, then asserts a totem was **auto-equipped** into
   the offhand (`equip=true`) — behavior is unconditional, not health-gated.
3. It simulates the pop by **consuming the offhand totem** (direct lethal damage
   is unreliable in the headless client), without changing health.
4. It waits, then asserts the **next totem was auto-equipped** (`reequip=true`)
   and that the total count fell from 3 to 2, proving no item duplication.
5. It asserts there is **no chat spam**: exactly one init line in the log.

Negative vanilla legs (mod absent) must produce no `INSTANTAUTOTOTEM_TEST_RESULT`
marker and no probe result file.

### Required result on every positive leg

```
IAT_TOTEM_TEST_RESULT: PASS equip=true reequip=true before=3 after=2 reasons=
PASS: single init line, no chat spam
```

Any `FAIL`, missing result file, `before >= after`, or extra init lines = block
the change and fix it before shipping.

### Checklist when adding a variant or another mod to this repo

- [ ] `src/main/java/itamio/instantautototem/TotemRuntime.java` — tick behavior
      registered on the loader's **server tick** event. Forge 26.3 must use
      `TickEvent.ServerTickEvent.Post.BUS.addListener(...)`; older Forge uses
      `@SubscribeEvent`; Fabric uses `ServerTickEvents.END_SERVER_TICK`;
      NeoForge uses `ServerTickEvent.Post`.
- [ ] Inventory transfer must **move** the totem (`Container.removeItem`), never
      copy it.
- [ ] `src/main/java/itamio/instantautototem_test/` — `TotemProbe.java` plus the
      loader-specific probe entrypoint.
- [ ] `src/testmod/resources/` — probe metadata (`fabric.mod.json`,
      `mods.toml`, or `neoforge.mods.toml`).
- [ ] `build.gradle` — main `jar` excludes `itamio/instantautototem_test/**`;
      add `testmodJar`. Fabric < 26.3 also needs `remapTestmodJar`; Forge
      1.20.1 also needs `reobfTestmodJar`.
- [ ] `runtime-test.yml` — add the variant to the matrix, stage both mod and
      probe JARs, and keep the in-game result + no-chat-spam assertions.
- [ ] Both workflows green on GitHub with the exact PASS strings above.

All verification is GitHub-only. Do not substitute a local build or a JUnit run
for the in-game test.

## Layout

One self-contained Gradle project per variant: `<version>-<loader>/`. Each has
its own wrapper, gradle.properties, source, resources, and JUnit test.

## Logic

`AutoTotemLogic` holds the pure selection rules (first totem slot, offhand
precedence). `TotemRuntime` applies them on server tick whenever the offhand is
empty, regardless of health. It has no Minecraft dependencies and is
unit-tested on every variant. Loader entrypoints only register the mod and
log a single silent marker.
