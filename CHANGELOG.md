# Changelog

## 1.21.1-1.1.0 - NeoForge port

Ported the mod from Minecraft 1.20.1 / Forge 47 to **Minecraft 1.21.1 / NeoForge 21.1**, and fixed the
issues reported against the upstream repository
([Uraneptus/FrycooksDelight](https://github.com/Uraneptus/FrycooksDelight/issues)).

### Port

* Build: ForgeGradle 5 -> NeoForge moddev (`net.neoforged.moddev` 2.0.144), Java 17 -> Java 21.
* Registries: `DeferredRegister`/`DeferredItem`/`DeferredBlock`/`DeferredHolder`, block items are
  registered explicitly through `registerSimpleBlockItem`.
* Recipes: the hand-written JSON (de)serializer became a `MapCodec` + `StreamCodec`
  (`FryingRecipeSerializer`); results use the 1.21 item stack format.
* Fluids: `ForgeFlowingFluid` -> `BaseFlowingFluid`, `FluidType` client data moved into
  `HotGreaseClientExtensions` (registered through `RegisterClientExtensionsEvent`).
* Effects, particles, criteria triggers and creative tabs use the 1.21 `Holder` based API.
* Mixins removed: the 1.20.1 mixin configuration was empty, and the three access transformers it needed
  are gone - damage sources are built from the vanilla `DamageSource` constructors and compostables are
  registered through NeoForge's composter data map.
* 1.21 data pack layout (singular `recipe/`, `loot_table/`, `advancement/`, `tags/item/` ...), `c:` common
  tags instead of `forge:` tags.

### Fixed - reported issues

* **#6 "Missing texture of canola crop when used with FD 1.3.1"** - Farmer's Delight 1.3 renamed its crop
  model template from `farmersdelight:block/crop_cross` to `farmersdelight:block/template_crop_cross`.
  The crop models still pointed at the old, now nonexistent parent, so the whole crop failed to bake and
  rendered as the purple/black missing model. The data generator now emits the correct parent.
* **#2 "Client disconnects when opening block inventories"** (`NullPointerException: Registry Object not
  present: frycooks_delight:canola_oil`) - the mod handled cauldron right-clicks in a global
  `PlayerInteractEvent.RightClickBlock` listener that dereferenced registry holders and ran on both
  sides. Cauldron behaviour now lives in proper `CauldronInteraction` maps (server authoritative, no
  global event, no holder dereference), and item checks use item tags instead of registry lookups.
* **#4 "Allow other mods' oils to be used in cauldron"** - new `#frycooks_delight:oils` item tag.
  Filling and topping up a frying cauldron accepts any item from that tag, including other mods' oils.
* **#5 "1.21.1?"** - this release.
* **#3 "deep-fried painting"** - a suggestion rather than a bug; not implemented, kept open upstream.

### Fixed - other bugs found during the port

* The cauldron fried items on the client as well as the server, creating ghost items and desync. All
  item handling is server-side now.
* Frying recipes were matched against the first ingredient only, the item entity was discarded once per
  result, and the result count was multiplied twice. Rewritten.
* Dirtying the oil reused a stale block state inside the loop, so several stage increases in one batch
  collapsed into one. The live block state is re-read now.
* Unlit campfires counted as a heat source because the check read the campfire's default state instead of
  the actual block state.
* Hot grease damaged every entity, while the cauldron respected `#frycooks_delight:frying_immune_entity_types`;
  both honour the tag now.
* Fried results were dropped straight back into the cauldron and got fried again forever; they are thrown
  out of the cauldron now.
* Oiling a mob consumed the bottle twice (client and server). Server-side only now.

### Cleanup

* Removed dead code: an unused empty config spec, an unused duplicate criterion trigger, empty event
  shim classes, an unused sound registry and the empty mixin configuration.
* The creative tab uses an explicit ordered item list instead of iterating every registered item and
  filtering one out.
* `OilPanicGoal` no longer re-rolls a random destination every tick.
* The heat-source predicate is a static method instead of a per-instance field, and the lard block is a
  proper block class with its own codec instead of an anonymous subclass.
