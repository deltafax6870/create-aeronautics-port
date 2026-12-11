# Create Aeronautics: Minecraft 26.1.2 port

Native target: Minecraft **26.1.2**, NeoForge **26.1.2.122**, Java **25**. The production artifact combines the upstream Simulated, Aeronautics and Offroad modules and retains their original creator and license notices. See [original project attribution](../licenses/UPSTREAM.md).

All production source roots compile against the native target APIs. The production build includes their models, textures, shaders, recipes, tags, item definitions, mixins and service registrations. Verification sources are separate opt-in profiles and cannot be packaged into a production artifact.

## Build and dependencies

Use the Gradle wrapper with Java 25:

```sh
./port-26.1.2/gradlew -p port-26.1.2 build --console=plain
```

Supply matching dependencies in the ignored `port-26.1.2/.local-deps/` directory. The build uses Create Adapted, Catnip, Flywheel, Ponder, Registrate, Sable, Sable Companion and Veil. Optional integration compiler inputs also include Curios, ComputerCraft, JEI, Sodium and Iris. Dependency artifacts remain external; they are not bundled into this mod. The GitHub workflow provisions native dependency builds and the compatible compiler inputs.

Native Sable and Veil paths can be supplied with `-PportSableJar` and `-PportVeilJar`; the defaults use sibling native port builds. Sodium distributes its implementation as a nested mod. The build derives the compiler module into its build directory without changing the original distribution JAR.

## Verified behavior

The following checks use actual target game and loader classes, disposable worlds and native rendering rather than replacement Minecraft classes:

| Check | Result |
| --- | --- |
| Complete production compilation and JAR packaging | Passed; all three modules included, verification classes rejected |
| Packaged dedicated-server startup, module registration, representative shaped/shapeless/fluid/sequenced recipes, world save and shutdown | Passed |
| Production item definitions | All 139 resolved |
| Production shader definitions | All 12 compiled and linked |
| Glued assembly with mineral block and populated chest | Passed; inventory survives assembly |
| Native Rapier velocity and structure movement | Passed |
| Structure save/reopen and client replication | Passed |
| Sodium static mineral mesh capture, accepted section ownership and overlay rendering | Passed with the packaged mod |
| Player handle animation and reused render-state clearing | Passed with the packaged mod |
| First-person staff/launcher rendering and framebuffer image captures | Passed with the packaged mod, Sodium and Iris loaded |
| Separate client/dedicated server and production assembly packet over TCP | Passed with the packaged mod, including UDP authentication |
| Native transaction, inventory, geometry, item-pose and persistence checks | Passed |

The client checks use a virtual X display and GPU readback. They run outside launcher instances. Dedicated fixtures bind only to loopback on ephemeral ports, and the TCP test verifies that its connection is not an integrated-server memory connection. Original full logs and machine-specific run manifests stay private and are not committed.

Nine staff/launcher partial models use block-atlas aliases for their original item textures, preserving their authored geometry and avoiding native block-model rejection. Animated items emit native baked quads with complete overlay, light, color, UV and normal attributes. A render-thread cache reuses immutable quad lists and releases old models through weak keys after resource reloads.

The Sodium compatibility layer preserves the mineral shader type before Sodium's vanilla-only packed material enum discards it. Worker-owned geometry transfers with accepted section build results; discarded, replaced and unloaded meshes release their memory. The native vanilla/Sable paths preserve the original layered mineral geometry, including moving-body ghost layers. File-backed shader textures preload during resource reload so rendering does not attempt texture uploads inside an active native pass.

## Repeat isolated checks

The full source server profile runs the complete mod and stops after its assertions:

```sh
./port-26.1.2/gradlew -p port-26.1.2 -PportFullCheck -PportDedicatedCheck runPortServer
```

After building the production JAR, verify that actual binary with:

```sh
./port-26.1.2/gradlew -p port-26.1.2 -PportFullCheck -PportPackagedCheck -PportDedicatedCheck runPortServer
xvfb-run -a -s '-screen 0 1280x720x24 -nolisten tcp' ./port-26.1.2/gradlew -p port-26.1.2 -PportFullCheck -PportPackagedCheck -PportStructureCheck -PportReloadCheck -PportSodiumCheck runPortClient
```

The reload check expects a disposable validation world previously created by the same client profile without `-PportReloadCheck`. Add `-PportHeldItemCheck` for first-person staff/launcher rendering and GPU image captures. Add `-PportIrisCheck` to check compatibility with the supplied Iris distribution; shader-pack-specific behavior needs its own selected pack.

For the real two-process packet check, first prepare the launch descriptors, then start both native game commands under one virtual display:

```sh
./port-26.1.2/gradlew -p port-26.1.2 -PportFullCheck -PportPackagedCheck -PportTcpCheck prepareTcpLaunch
xvfb-run -a -s '-screen 0 1280x720x24 -nolisten tcp' python3 port-26.1.2/tools/run_tcp_checks.py
```

The TCP helper checks both working directories, uses an ephemeral loopback TCP listener, sends the production `AssemblePacket`, checks the preserved chest inventory and replicated structure, records source/log hashes, and stops only its own child processes. The listener collection also contains a Sable UDP channel; discovery explicitly selects an active server TCP channel.

Focused checks remain available through `verifyGameplayApis`, `verifyInventoryApis`, `verifyPortAdapters`, `verifyPersistence`, `verifyGeometrySnapshot` and `verifyEndSeaShader`. These complement the complete-mod runs and do not replace them.
