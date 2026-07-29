Rolling Tones is a clientside sound addon for the wheel mounts in Create
Aeronautics.
Each wheel gets a block-specific rolling and skidding sound, which improves immersion and
the auditory experience. 

== The Add-on requires: ==

- Minecraft 1.21.1
- NeoForge 21.1.228 or newer
- Create 6.0.10
- Create Aeronautics / Offroad 1.3.0
- Sable 2.x
- SnAssets 1.0.0 or newer (asset library C:RT pulls from)

Offroad 1.3.0s wheel contact state is not a public API, so 
check compatibility before widening that version range.


== Create: Rolling Tones Functionalities: ==

- Stationary / slow wheels dont make any sound
- Rolling volume rises smoothly with speed
- Fast rolling is louder and pitched slightly upward
- Tiny drifts remain silent, bigger ones trigger a unique block specific skidding sound
- Wheel size (radius) affect volume and pitch of rolling sounds. Larger wheels are
  louder and lower by default.
- Sounds smoothly fade in and out for each individual moving wheel.
- Rolling Tones currently has unique sounds for: Dirt, Leaves, Sand, Clay, Sand, Snow, 
  Metal(type blocks), Gravel, Grass, Ice and "hard" blocks such as Stone, concrete etc

The closest available skid assets are used where SnAssets has no exact pair:
leaves use grass skid, dirtlike uses dirt skid, metal/hard uses stone skid, and
sand uses gravel skid. Every one of these choices can be changed in the tuning
file.



== How to install it: ==

Put these JARs in the **client's** `mods` folder:

1. Create, Create Aeronautics Bundled, and Sable in the compatible versions
   listed above.
2. `snassets-1.0.0.jar`.
3. `rolling-tones-0.1.0.jar`.

In multiplayer, the server itself does **not** need Rolling Tones or SnAssets, as its a
client side mod. What is important is that the clients themselves have the mod in order 
to hear rolling tones™

Rolling Tones also registers no packets, blocks, items, or server data.

Rolling Tones itself does not contain/bundle SnAssets audio. 
Its `sounds.json` points to the separately installed `snassets` library, 
as required by that library's usage rules.



== CONFIG FILES ==


-> config/rollingtones-client.toml (main config)
-> config/rollingtones/tuning.json (wheel specific/super detailed tweaking)


client.TOML file is for global rolling/skidding volume, speed clamps, pitch
curves, audible range, and fading speed. 

The JSON file controls each block surface, block tag, block ID, and exact wheel item ID.



== Client commands: ==

/rollingtones reload (imports configs)
/rollingtones diagnose (read below)


"/rollingtones diagnose" reports the nearest observed wheel, contacted block, selected
surface, radius, forward/tread speed, and lateral speed. I used it to fine tune values for 
the wheels, but feel free to use it yourself too.


