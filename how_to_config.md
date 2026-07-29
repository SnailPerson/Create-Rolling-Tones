Config Instructions:

Rolling Tones has two config files, one for broad listening controls and one 
for detailed tuning:

-> `config/rollingtones-client.toml` controls global factors
-> `config/rollingtones/tuning.json` controls surfaces, block tags, exact blocks,
  and wheels.

Both files are client-side. The JSON file is generated on first launch and can
be edited while the game is running. 
Run `/rollingtones reload` in chat after saving the JSON to directly import changes.
This makes it quicker to adjust values and saved me a ton of time.

# How are values calcuatred:

ROLLING volume:

- global × rolling master × speed curve × surface × tag/exact block × exact wheel


Skidding is the same, just with the skidding values and lateral-speed.

PITCH volume:

- speed pitch × surface pitch × tag/exact block pitch × exact wheel pitch


Minecraft clamps final pitch between the factors `0.5–2.0` and each individual sound
source's final volume between `0–1`. 
Staying near multipliers of roughly `0.5–1.5` generally prevents clipping and should be 
sufficient



If you want REALLY detailed readouts, type `/rollingtones diagnose` while near a wheel. 

It tells you stuff like:
```
wheel=offroad:large_tire
block=minecraft:gravel
surface=gravel
roll=0.1842 blocks/tick
lateral=0.0314 blocks/tick
radius=1.250
```



There are also some global values to play with, they should be self explanatory.

```toml
[volume]
global = 0.55
rolling = 1.0
skidding = 0.8
maxDistance = 42.0

[rolling]
startSpeed = 0.0125
fullSpeed = 0.35
minPitch = 0.78
maxPitch = 1.12

[skidding]
startSpeed = 0.025
fullSpeed = 0.30
minPitch = 0.88
maxPitch = 1.08
```

- Raise `startSpeed` if creeping wheels are audible too early.
- Lower `fullSpeed` if ordinary driving never becomes loud enough
- Keep the skid pitch span smaller if you want long drifts to remain weighty.
- `maxDistance` is the maximum distance you can hear wheel sounds from. 
   I eyeballed it to 42 but you can change it to whatever you like. 




Every block type has unique rolling and skidding multipliers:

```json
"gravel": {
  "rolling": {"volume": 0.9, "pitch": 1.0},
  "skidding": {"volume": 0.95, "pitch": 1.0}
}
```

Supported surface names are:

```text
clay, dirt, dirtlike, grass, gravel, leaves, metal,
snow, sand, ice, water, hard, unknown, silent
```

`hard` has no rolling sound event by design because i have not found a good sound
for it. It does use the stone skid however.
`silent` disables both rolling and skidding.


Exact block overrides

Use the registry ID shown by `/rollingtones diagnose` or Minecraft's F3 debug
screen. A minimal override only selects a surface:

```json
"examplemod:peat": {
  "surface": "dirtlike"
}
```

Add channel multipliers when that exact block needs its own balance:

```json
"examplemod:wet_peat": {
  "surface": "clay",
  "rolling": {"volume": 0.72, "pitch": 0.90},
  "skidding": {"volume": 0.80, "pitch": 0.94}
}
```

Block values multiply the chosen surface values. Set a channel volume to `0.0`
to mute it. To reserve an individual block completely:

```json
"examplemod:special_floor": {
  "surface": "silent"
}
```

Rolling Tones first checks exact overrides, then configured tag mappings, then
classifies common vanilla and modded blocks using built-in vanilla block tags,
step-sound types, and conservative registry-name hints. Blocks not recognized
as a listed soft/metal category are treated as `hard`, so they never fall back
to the reserved stone rolling audio.

## Block tag mappings

Entries under `tags` apply one tuning rule to every block in a vanilla or
common `c:` block tag. This is the preferred way to support whole families of
modded blocks:

```json
"tags": {
  "c:gravels": {"surface": "gravel"},
  "minecraft:planks": {"surface": "hard"},
  "c:stones": {"surface": "hard"}
}
```

Exact entries under `blocks` take priority over tag entries. When a block
belongs to more than one configured tag, the first matching entry in `tags`
wins. Tag entries may also contain `rolling` and `skidding` multipliers using
the same format as exact block entries.

The built-in classifier separately recognizes the vanilla dirt, sand, snow,
ice, and leaves tags. It checks grass-like step sounds before the broad dirt
tag so modded grass blocks do not accidentally receive dirt audio.

## Exact wheel tuning

Every Aeronautics-native and built-in Create-compatible wheel has a starter
entry. Custom Offroad-compatible wheel items can be added by registry ID:

```json
"examplemod:wide_tire": {
  "rollingVolume": 1.15,
  "rollingPitch": 0.93,
  "skiddingVolume": 1.10,
  "skiddingPitch": 0.96
}
```

If a wheel has no exact entry, Rolling Tones derives safe defaults from its
Offroad tire radius: larger radii become moderately louder and lower pitched.

## Random variants and restarting loops

Variants are listed together in `assets/rollingtones/sounds.json`. Minecraft
chooses one at random whenever Rolling Tones starts a new loop. A loop starts
again after the wheel has gone quiet or its selected surface/event changes.


WHile there are inside variants of the sounds used in the asset library, tehy are 
currently unused because im funny like that.
