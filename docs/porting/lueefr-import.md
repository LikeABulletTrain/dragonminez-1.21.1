# lueefr import: compatible fixes

Source: [lueefr/dragonminez](https://github.com/lueefr/dragonminez), Hotfix 37 (`9c41c0cf42508b616659332cf7133daddc35a4f4`). Original work by **lueefr**, reused under the repository GPL-3.0 license. Existing DragonMineZ and Ragnarok attribution remains intact.

This fixes branch starts at our `adfce6f8`; it does not merge the feature fork or alter workflow YAML.

| Source | Decision |
|---|---|
| `ea80f52a848acc95c71f56af8f7271e196d35fd8` | Adapt passenger seat anchors, mounted rendering and transactional dimension travel. Destination-ID lookup already fixed in our port. Exclude its workflow. |
| `10892d21f7147790d7b9ce7a2363ce572e5d17d7` | Keep Namek arrivals above terrain and the Y90 floor; validate world border and level bounds. |
| `e54144a00311d8e7de6700e1f6f8700d1bf7ddf5` | Preserve training readouts/pickup while preventing punch-machine health damage and restoring hidden protection effects. |
| `e48abc82bfcacb3d785cae2fddbcb1072c596f48` | Adapt skin/fur depth ordering to our existing derived render types. Retain other local render-state handling. |
| `a651c3f0b5747ee23c04363559feeaa3f2ae3df9` | Already addressed by our `UnblurredScreen`; retain our implementation. |
| `13cb8ccc638c655e7d1592078e5380bda7b31a9a` | Feature-only Oozaru defaults are absent here; evaluate on the full feature branch. |
| `df83c7a5fd1bbb73353212fc52b0e932c4ccea0e` | Defer auto-descent and the new StopPod packet to the feature branch. |
| Wish APIs, body/cape systems, runtime meters, Lua, configuration expansion | Feature branch only. Bugs depending on those systems are imported with their owning features. |

## Local quest correction

On quest load, replace only BIOME objects whose `biome` is exactly `#neoforge:is_snowy` with `#c:is_snowy`, regardless of filename or defaults version. Original bytes are saved in a sibling `.snowy-biome.bak` file before atomic replacement. Unknown fields, progression and version stamps are retained; unchanged and malformed files are not rewritten. Failed persistence is reported and repaired in memory only. Repeated loads do not create redundant backups.

## Verification

Regression coverage includes nested/current-version/custom quest files, exact backups, idempotence, unrelated tags and malformed JSON. Native GameTests cover punch machines and vehicle seating. Published build evidence and remaining runtime limits are recorded in the release notes after validation; upstream validation reports are not proof of this integration.

## Full feature branch

`integrate/lueefr-hotfix-37` merges the pinned Hotfix 37 history after the fixes commit. It imports the gameplay/configuration systems, resources, public APIs and Lua runtime from lueefr. The fixes-only branch remains independent of this merge and is suitable for updating the existing port PR separately.

Integration decisions:

- Retain original workflow files, Java 21 / NeoForge 21.1.248, dependency versions, MariaDB relocation, tests and `dragonminez-2.2.1.jar` packaging.
- Retain every Ragnarok compatibility helper, strict protocol predicates, bidirectional legacy registration and the null-safe Broly Z helmet lookup. Adapt upstream network-thread handling without dropping legacy APIs.
- Keep the original 147 packet registration IDs; append the eight new packets. Revision 25 and a class fingerprint distinguish this layout from upstream revision 24 and older port jars. Client and server must run the same feature jar.
- Keep camera capture invalidation and crosshair projection from our port; add upstream body-scale-aware camera offsets.
- Advance quest defaults to 2.2.2 so existing 2.2.1 defaults receive feature backfills, with backups and customizations preserved. The mod/jar version remains 2.2.1. On this feature branch the snowy-tag repair joins the validated content-schema migration: exact original bytes are backed up under `oldBackup`, and persistence uses the existing migration transaction. This differs from the fixes-only standalone `.snowy-biome.bak` repair.
- Keep upstream permanent punch-machine effects and the incoming-damage handler together. The fixes branch instead adapts the protection to its existing Pre-event combat pipeline.
- Exclude upstream workflow/tooling files, Graphify output, crash logs, development journals and historical validation claims. Import user/API documentation and third-party licenses.
- The XenoNPC deliverable is a guide only; no bridge code, dependency jar or XenoPixels worktree files are changed.

The merge retains original DMZ/lueefr author history and credits, with integration commits authored using this repository's configured human identity.

Retained local stat field storage, long stat budgets, attribute ceilings, async-load safeguards, health/pool restoration and the pinned NeoForge respawn hook. These are pre-existing port fixes that the feature source predates.

Native tests also caught one-point resource costs being snapped back to full; keep high-pool precision without erasing small costs.

## Integration verification

- Fixes-only branch: 17 unit tests and five native server GameTests passed; local build and both GitHub workflows passed. The published jar was downloaded and its SHA-256 matched the release asset digest.
- Feature branch: 91 unit tests and 124 native server GameTests passed, including the complete 147-slot legacy packet layout, eight appended packets, network-thread handling, deferred strict protocol validation, NBT stat retention, pinned respawn target, quest backups/backfills, Lua resource spending and the imported gameplay/API coverage.
- Packaging checks verify all 26 compatibility and 29 public API top-level classes, nested LuaJ, MariaDB relocation and bundled license notices. Lua editor declarations are regenerated from the runtime vocabulary.
- No manual client/modpack rendering validation was performed. The feature release is a prerelease; use the same feature jar on client and server. CI/release links and published jar checksums are recorded in release notes.

## Original port fixes

The [carry-forward audit](original-port-fix-coverage.md) tracks all 18 post-2.1.3 fixes and the eight distinct supplied v2.2/v2.2.1 commits. Our fixes remain part of both builds; lueefr gameplay additions remain exclusive to the feature branch.
