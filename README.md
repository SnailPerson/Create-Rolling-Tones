# Rolling Tones

Rolling Tones is a client-only sound addon for the wheel mounts in Create
Aeronautics' Offroad module. Each contacting wheel gets a terrain-aware rolling
loop and, when its motion becomes lateral to the wheel's normal path, a separate
skid/drift loop.

The addon currently targets this exact stack:

- Minecraft 1.21.1
- NeoForge 21.1.228 or newer
- Create 6.0.10
- Create Aeronautics / Offroad 1.3.0
- Sable 2.x
- SnAssets 1.0.0 or newer

Offroad 1.3.0 is intentionally version-pinned because its wheel contact state is
not a public API. Check compatibility before widening that version range.

## Behavior

- Very slow wheels are silent.
- Rolling volume rises smoothly with traversal/tread speed.
- Fast rolling is louder and pitched slightly upward.
- Lateral wheel velocity drives the skid layer; tiny drifts remain silent.
- Radius and exact wheel item both affect volume and pitch. Larger wheels are
  louder and lower by default.
- Each new rolling/skidding episode randomly selects one of the available
  variants from SnAssets.
- Sound layers fade in and out and follow each individual moving wheel.
- Water uses the water loop only when the lower wheel intersects water while
  its upper portion remains out of the water.
- Hard surfaces intentionally have no rolling loop yet. They do use
  `groundskid_stone` while skidding.
- No `ground_inside`, `_inside`, or `ground_stone` rolling asset is referenced.

The closest available skid assets are used where SnAssets has no exact pair:
leaves use grass skid, dirtlike uses dirt skid, metal/hard uses stone skid, and
sand uses gravel skid. Every one of these choices can be changed in the tuning
file.

## Installation

Put these JARs in the **client's** `mods` folder:

1. Create, Create Aeronautics Bundled, and Sable in the compatible versions
   listed above.
2. `snassets-1.0.0.jar`.
3. `rolling-tones-0.1.0.jar`.

In multiplayer, the server still needs the gameplay mods required by
Aeronautics, but it does **not** need Rolling Tones or SnAssets. Rolling Tones
registers no packets, blocks, items, or server data.

Rolling Tones does not copy or bundle SnAssets audio. Its `sounds.json` points
to the separately installed `snassets` namespace, as required by that library's
usage rules.

## Building

Java 21 is required.

```bash
./gradlew build
```

The release JAR is written to:

```text
build/libs/rolling-tones-0.1.0.jar
```

For a development launch, put Create Aeronautics Bundled and SnAssets in
`run/mods`, then run:

```bash
./gradlew runClient
```

## Configuration

After the first client launch, Rolling Tones creates:

```text
config/rollingtones-client.toml
config/rollingtones/tuning.json
```

The TOML file controls global rolling/skidding volume, speed thresholds, pitch
curves, audible distance, and fade response. The JSON file controls each
surface, block tag, exact block ID, and exact wheel item ID.

Client commands:

```text
/rollingtones reload
/rollingtones diagnose
/rollingtones status
/rollingtones config
```

`diagnose` reports the nearest observed wheel, contacted block, selected
surface, radius, forward/tread speed, and lateral speed. This is particularly
useful while tuning thresholds.

See [TUNING_GUIDE.md](TUNING_GUIDE.md) for the full workflow and examples.
