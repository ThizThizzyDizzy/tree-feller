# Sponge integration

The universal TreeFeller jar contains the API 7 annotation-based entry point and
an API 8+ entry point in `META-INF/sponge_plugins.json`. Minecraft versions use
native connectors where Sponge's APIs are unimplemented or have incompatible
method signatures. Configuration, felling, commands, UI models, and test cases
remain in Core.

Modules:

- `V7`: Minecraft 1.12.2 / Sponge API 7 integration, including SRG native hooks.
- `V8`: common modern Sponge integration and Minecraft 1.16.5 native hooks.
- `V9`: native world heights, biome palettes, and older actionbar packet accessors.
- `V12`: inventory and item snapshot signatures introduced in Sponge API 12.
- `V13`: Minecraft 1.21.2 explosion-list compatibility hook.
- `V17`: modern native client packet observations, height access, and explosion hooks.
- `V26`: Minecraft 26 item-instance loot, particle signatures, and world clocks.

Build through `ant -f Builder/build.xml -Dmkdist.disabled=true jar`. Sponge build
failures stop the Builder; unfinished platforms retain their existing behavior.
Native and API dependencies are compile-only and are not bundled into TreeFeller.
The native compile jars use Minecraft 1.12.2 SRG names in `Libraries/Sponge/7`,
Mojang names for 1.16.5 in `Libraries/Sponge/8`, 1.18.2 in `Libraries/Sponge/9`,
1.21.2 in `Libraries/Sponge/13`,
and 1.21.11 in `Libraries/Sponge/17`, and the unobfuscated 26.2 server in
`Libraries/Sponge/26`. The NetBeans project properties list API and supporting
compile dependencies, following the other platform modules' library layout.

Run `./test/mcautotester/run-sponge.sh` from the repository root to select all
26 Sponge targets marked working by MCAutoTester's compatibility matrix. It uses
the remote configured in `test/mcautotester/local.env` and requires client
recordings, just like `run.sh`. Pass sequence names to select existing tests.

Sponge registers the existing command defaults: help and toggle are public by
default, while debug, reload, and config are assigned to the admin role.

Core reports unsupported capabilities explicitly as skipped. Bukkit integration
and Bukkit persistent block-tag fixtures do not apply to Sponge. API 7 also
lacks custom model data, leaf-distance state, and configurable dust size.

## Configuration identifiers

Biome, dimension, block, item, enchantment, particle, and sound names use lowercase
resource identifiers, such as `minecraft:plains` and `minecraft:iron_axe`.
An omitted namespace defaults to `minecraft:`; generated configuration includes it.
Other namespaces are preserved. Names follow the running Minecraft version rather
than translating every historical name to its newest replacement.

Bukkit enum spellings and Sponge catalog names remain accepted on their respective
platforms. Where a legacy native spelling conflicts with a vanilla name, exact native
capitalization takes precedence (`SNOW` on old Bukkit means a snow layer), while
lowercase vanilla names and explicitly namespaced IDs take their vanilla meaning
(`snow` / `minecraft:snow` means the full snow block). Versions using metadata or
numeric IDs also accept readable variant names such as `minecraft:spruce_log` on
Sponge 1.12.2. NBT keys, plugin tags, permission nodes, and enum settings are not
Minecraft registry identifiers and retain their own syntax.

Legacy custom worlds use a readable world name plus the native world UUID to keep
distinct names from collapsing to the same identifier. Exact native world names
remain accepted as aliases. Standard primary-world dimension identifiers retain
their existing names. World aliases discovered after config loading are resolved
again when dimension restrictions are evaluated.

Unresolved native world aliases are retained
until the world is discovered, so configurations can name worlds loaded later.
Once discovered, saving emits their canonical identifier. Available vanilla dimension IDs and explicitly namespaced IDs are normalized
immediately. Qualified IDs never fall back to an unqualified world-name alias.

Dimension restrictions retain unqualified input names until matching. An exact
native world name takes precedence over an unqualified dimension path; use an
explicit namespace such as `minecraft:overworld` to select the vanilla dimension
unambiguously. Generated configuration uses the key resolved when it is saved.

Modern Sponge world identifiers are complete resource keys. A key in another
namespace requires that namespace; its bare path is not a native-world alias.
The legacy world-name aliases described above apply to pre-resource-key worlds
and Bukkit native folder names.
