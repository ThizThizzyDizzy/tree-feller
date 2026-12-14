# Fabric integration (Fabric, Quilt, and Legacy Fabric)

The universal TreeFeller jar contains a single `fabric.mod.json` entry point
(`TreeFellerFabric`) loaded by Fabric, Quilt, and Legacy Fabric. At startup,
`TreeFellerFabric` inspects the running Minecraft version via `FabricLoader` and
dispatches through `VersionMatcher` to the appropriate backend family.
Configuration, felling, commands, UI models, and test cases remain in Core.

Modules:

- `Core`: `fabric.mod.json`, `TreeFellerFabric` version dispatcher, `FabricBackend`, and shared `FabricPermissions`.
- `V1_7_10`: Legacy Fabric 1.7.10 pre-flattening backend compiled against Legacy Intermediary and Legacy Fabric API.
- `V1_14`: Shared Intermediary backend for Fabric `1.14`–`1.21.11` and Quilt `1.18.2`–`1.21.10`, plus `IntermediaryVersions` and 1.14 defaults.
- `V1_16`, `V1_17`, `V1_18_2`, `V1_19`, `V1_19_3`, `V1_20_2`, `V1_20_5`, `V1_21`, `V1_21_2`, `V1_21_6`, `V1_21_11`: Chained minimal Intermediary sub-connectors overriding only Minecraft / Fabric API methods that changed at each version boundary.
- `V26`: Unobfuscated Minecraft 26.1+ (26.2) backend compiled directly against Mojang names and Fabric API.

Build through `ant -f Builder/build.xml -Dmkdist.disabled=true jar`. Fabric build
failures stop the Builder. Minecraft, Fabric Loader, and Fabric API dependencies
are compile-only and are not bundled into TreeFeller. Compile jars live under
`Libraries/Fabric/<version>/` (gitignored):

- `Libraries/Fabric/1_7_10`: Legacy Intermediary 1.7.10 server jar + Legacy Fabric API jars.
- `Libraries/Fabric/1_14_4` through `1_21_11`: Intermediary-remapped Minecraft server jars + Fabric API jars for the respective version boundaries.
- `Libraries/Fabric/26_2`: Unobfuscated Minecraft 26.2 server jar + bundled libraries + Fabric API jars.

Run `./test/mcautotester/run-fabric.sh` from the repository root to select all
Fabric, Quilt, and Legacy Fabric targets marked working by MCAutoTester's
compatibility matrix. It uses the remote configured in `test/mcautotester/local.env`
and requires client recordings, just like `run.sh`. Pass sequence names to select
existing tests.

Fabric registers the existing command defaults: help and toggle are public by
default, while debug, reload, and config require operator permission unless
overridden.
