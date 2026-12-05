# Upstream issue audit

Audit of every issue filed against the original 1.20.1 mod at
<https://github.com/Uraneptus/FrycooksDelight/issues>, done while porting the mod to 1.21.1 / NeoForge.
Each entry lists what the reporter described, whether the problem is real in the code, the evidence, and
what was changed.

## #6 "Missing texture of canola crop when used with FD 1.3.1" — REAL, fixed

The canola crop rendered as the purple/black missing model.

The mod's crop blockstates point at models generated from the Farmer's Delight crop template:

```java
// 1.20.1 data generator (old)
models().withExistingParent(name(block) + age, fdBlockLocation("crop_cross"))
```

Inspecting the Farmer's Delight 1.21.1 (1.3.4) jar shows the template was renamed:

```
assets/farmersdelight/models/block/template_crop_cross.json   <- exists
assets/farmersdelight/models/block/crop_cross.json            <- does not exist
```

A model with a nonexistent parent fails to bake and the block falls back to the missing model, which is
exactly the reported symptom. Fixed in `FCDBlockStateProvider`:

```
"parent": "farmersdelight:block/template_crop_cross"
```

(the `cross` texture key and the `cutout` render type of the template are unchanged in 1.3.x).

## #2 "My client disconnects when I open block inventories" — REAL, fixed

```
java.lang.NullPointerException: Registry Object not present: frycooks_delight:canola_oil
    at net.minecraftforge.registries.RegistryObject.get(RegistryObject.java:572)
    at ...core.events.FCDPlayerEvents.onBlockInteract(FCDPlayerEvents.java:72)
    at ...__FCDPlayerEvents_onBlockInteract_RightClickBlock.invoke(...)
```

`FCDPlayerEvents.onBlockInteract` was a global `PlayerInteractEvent.RightClickBlock` listener that

* ran on **both** sides, and
* dereferenced registry holders (`FCDItems.CANOLA_OIL.get()`, `FCDBlocks.CANOLA_OIL_CAULDRON.get()`)
  from inside the event, on every right click of any block.

On the reporter's client the registry holder was not bound (the crash stack also shows a registry
optimisation mixin from another mod rewriting `RegistryObject.get`), so any right click - including
opening a chest, which fires a right click - threw and disconnected the client. The listener was also
mutating the world client-side.

Fixed by removing the listener altogether and moving all cauldron behaviour into vanilla's
`CauldronInteraction` maps, which

* are server authoritative by construction,
* resolve items once per interaction instead of per event,
* and compare items through item tags (`stack.is(tag)`) instead of registry objects.

The item interactions that remain in `FCDPlayerEvents` (oiling animals, oiling item frames) run server-side
only and also use tags.

## #4 "[Suggestion] Allow other mods' oils to be used in cauldron?" — implemented

The oil was hardcoded: an empty cauldron could only be filled with `frycooks_delight:canola_oil`, and only
exact `Item` equality was accepted.

Implemented with a new item tag `#frycooks_delight:oils`:

* any item in that tag fills an empty vanilla cauldron with one level of oil,
* any item in that tag tops up an existing frying cauldron,
* modded oils are added by datapack, no code change needed (for example
  `{"replace": false, "values": ["rusticdelight:cooking_oil"]}`),
* the glass bottle (or the item's crafting remainder) is returned to the player.

## #5 "1.21.1?" — done

This repository is that port: Minecraft 1.21.1, NeoForge 21.1.x, Farmer's Delight 1.3.x.

## #3 "[suggestion] deep-fried painting" — suggestion, not implemented

Not a bug; it is an asset-heavy content idea (a second "deep fried" painting variant). Left open upstream
and out of scope for the port.

## Other defects found while auditing the code

* Frying happened on the client too (`entityInside` had no side check) -> ghost items/desync.
* Recipe matching only looked at the first ingredient and discarded the item entity once per result.
* Oil stage increases used a stale block state, so simultaneous increments collapsed into one.
* Unlit campfires were treated as heat sources (`CampfireBlock.LIT` was read from the *default* state).
* Hot grease burned entities that the `frying_immune_entity_types` tag exempts; the cauldron did not.
* Fried results were dropped back into the cauldron and re-fried in an endless loop.
* The oil bottle was consumed twice when oiling a mob (client + server both ran the handler).
