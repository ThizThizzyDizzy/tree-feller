# Folia integration

Folia uses the Bukkit plugin entry point, configuration, event translation, NBT
connectors, and packet decoders. Its separate native connectors provide the
region/entity schedulers and direct access to region-owned player connections.
Core owns delayed cutting, falling-block lifecycles, cascades, and test logic.
An owned synchronous scan can fell a local tree during the initiating event.
If a read needs another region or an unloaded chunk, the scan reports an incomplete
result and Core discards it before cutting, then starts the asynchronous coordinator.
Cascade searches use the same access check; natural settlement enters the coordinator
before scanning for destinations.
Each region supplies immutable chunk data; Core validates the read set before
committing and routes mutations back to the owning region. Region threads never
wait on another region. Player changes use the entity scheduler, and falling
callbacks retain their coordinator through movement and retirement.
World updates during planning request a fresh snapshot and plan (up to four
attempts for the initiating fell); tool and configuration changes still stop
the operation before it commits.

The initiating vanilla break completes normally. Its captured loot is withheld
while Core plans the cross-region fell, then returned if felling is refused or
the initiating root is outside the selected tree. Tool validation prevents an
asynchronous fell from replacing an item the player has switched away from.

`Platform/Folia/Core/build.xml` downloads a pinned Folia 1.19.4 API and its compile dependencies
into the ignored `Libraries/Folia` directory. The scheduler API is shared by all
supported Folia releases. Native channel connectors compile against the existing
Bukkit version libraries. Their compile-only stubs describe Folia's public
connection fields; the stubs are excluded from every distribution jar.

Build with the usual `ant -f Builder/build.xml jar` command. Run all existing
MCAutoTester sequences on every published, supported Folia release with:

```sh
./test/mcautotester/run-folia.sh
```

Pass sequence names to select a smaller run. For one version, use
`MCAUTOTESTER_TARGET=folia:1.21.5 ./test/mcautotester/run.sh`. For a custom matrix,
set `MCAUTOTESTER_TARGETS` to space-separated server targets. The normal remote
host preference and client recording behavior still apply.

The approved `treefeller-folia-cross-region` sequence creates all fixtures together
and checks accepted felling with inventory replanting, refusal with the remote
tree intact, and falling-block inventory delivery. Each action first verifies
that its endpoints tick independently. A native item-spawn capture verifies
the initiating root's loot exactly once. Select `-accepted`, `-refused`, or
`-falling` to run one case. The Folia matrix includes the shared-fixture suite
and allows 30 minutes per sequence for the oldest regionizer's large fixture.
That version loads the bridge in small batches separated by region-task barriers.
Override that deadline with `MCAUTOTESTER_SEQUENCE_TIMEOUT_MS` when needed.
