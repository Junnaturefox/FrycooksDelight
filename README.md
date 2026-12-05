# Frycook's Delight

A [Farmer's Delight](https://github.com/vectorwing/FarmersDelight) addon that adds deep frying to Minecraft:
canola crops, oil cauldrons and hot grease.

This repository is the **Minecraft 1.21.1 / NeoForge** port of the original 1.20.1 Forge mod by
[Uraneptus](https://github.com/Uraneptus/FrycooksDelight), maintained by
[Junnaturefox](https://github.com/Junnaturefox).

## Requirements

| | |
|---|---|
| Minecraft | 1.21.1 |
| Mod loader | NeoForge 21.1.x |
| Java | 21 |
| Required dependency | Farmer's Delight 1.3.x for 1.21.1 |
| Optional dependency | JEI (frying recipes are shown in a JEI category) |

## Building

```bash
./gradlew build
```

The jar is written to `build/libs/`. The generated resources (`src/generated/resources`) are produced
by the mod's own data generators:

```bash
./gradlew runData
```

CI (`.github/workflows/build.yml`) builds the mod on every push and additionally fails when
`src/generated` is out of date with the data generators.

## Gameplay

* **Canola** grows from canola seeds, can be cut into seeds and yellow dye, and spawns as a wild crop
  in the `#frycooks_delight:canola_spawn_in` biomes.
* **Canola oil** is cooked in a Farmer's Delight cooking pot from three canola seeds and a glass bottle.
* **Frying cauldron**: pour oil into a vanilla cauldron (one oil per fill level) and put it on a heat
  source from `#frycooks_delight:fry_heat_sources` (campfires work too). Oil heats up while it boils.
* Throw food into the **boiling** oil to fry it. Frying an item dirties the oil; hot oil that has been
  dirtied all the way boils over into **hot grease**, which burns everything that touches it.
  Take the cauldron off the heat and the boiling grease cools down into a **lard block** that can be
  pulled out by hand or with a hopper.
* Use a **glass bottle** to take oil back out, a **bucket** to scoop up hot grease, and throw **ice**
  into the oil for a (very bad) surprise.

## Compatibility

* Other mods' frying oils can be used in a cauldron by adding them to the
  `#frycooks_delight:oils` item tag - an empty vanilla cauldron accepts any item from that tag.
* `#c:seeds/canola` and `#c:crops/canola` are provided for crop interoperability.

## Changes in this port

See [CHANGELOG.md](CHANGELOG.md) for the full list of fixes and improvements made while porting.

## License

GNU Lesser General Public License v3.0 - see [LICENSE](LICENSE).
Original mod, code and assets: Uraneptus, assets by ArBeet.
