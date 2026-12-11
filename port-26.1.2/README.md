# Create Aeronautics: Minecraft 26.1.2 port

Target: Minecraft 26.1.2, NeoForge 26.1.2.122, Java 25.

This directory currently provides a **diagnostic source build** for the upstream Simulated, Aeronautics and Offroad modules. It is unfinished and has no runnable port JAR.

The diagnostic classpath uses current Create Adapted, Catnip, Flywheel, Ponder and Registrate APIs, alongside the native 26.1.2 Sable, Sable Companion and Veil artifacts built in sibling projects. The complete Aeronautics, Simulated and Offroad sources still have compile errors; the initial full compilation reported 601 errors; the latest recorded compilation reports 215 remaining errors. Packaging remains disabled until compilation and runtime verification pass. Existing legacy Create datagen compatibility classes also require replacement with functional native generation; a successful diagnostic compile alone will not establish a runnable port.

## Build

Use the Gradle wrapper in this directory with a Java 25 runtime:

```sh
./port-26.1.2/gradlew -p port-26.1.2 compileJava --console=plain
```

Local dependency JARs belong in the ignored `.local-deps/` directory. Legacy diagnostic dependencies belong in `.local-deps/bootstrap/`. Compiler logs and local migration helpers are private development files outside the source tree.

## Implemented migration foundations

- Class and package changes recorded in `class-moves.json` against the current game and library JARs.
- Component-era interaction results, identifiers, direction properties and packet-buffer identifiers.
- Typed NBT defaults, UUID codecs, typed list checks and current world random access.
- Native partial-model buffer factories, directional model caching and fluent pose transforms.
- Native block-entity render-state submission for existing safe, smart and kinetic renderer geometry.
- Current input events and render extraction adapters for the existing screens.
- Native textured GUI gradients, receiver picture-in-picture rendering, and explicit text opacity.
- Nameplate editing and linked typewriter GUI extraction, item previews, keyboard bindings, confirmation controls, and icon tinting.
- Native particle extraction, sprite animation state, and initial entity persistence/item-component migrations.
- End Sea preset selection and one-time defeated dragon-fight initialization use the current world metadata and saved-data APIs; a disposable server save/reload check passes. The world-creation UI hook still requires validation with the complete mod.
- Hanging-diagram packet offsets and world-height bounds use the current entity and level APIs.
- Native client-event registration for 40 block-entity renderers and three entity renderers.
- Diagram render-state extraction, honey-glue damage/particle APIs, and off-screen renderer hooks.
- Native slot access and codec-based item persistence, with writable slot identity and inventory indexes retained across clearing/loading.

## Focused verification

```sh
./port-26.1.2/gradlew -p port-26.1.2 verifyGameplayApis verifyInventoryApis verifyPortAdapters verifyPersistence --console=plain
```

The adapter sources compile against the target APIs. Persistence checks exercise legacy block-position compounds, UUIDs, enum fallbacks, numeric tag checks, and native value input/output round trips. These checks pass independently of the unfinished full source build; they do not establish runtime compatibility for the complete mod.

The production inventory sources also passed a disposable NeoForge server fixture checking native slot writes, item/count persistence, populated-slot accounting, and clearing/reusing slots. This fixture uses only the inventory sources, not the complete Aeronautics mod.

To repeat the loader-backed inventory check, prepare `.local/inventory-runtime/server.properties` with `server-ip=127.0.0.1`, `server-port=0`, a disposable world name, and low view/simulation distances. Accept the Minecraft EULA in that disposable directory, then run:

```sh
./port-26.1.2/gradlew -p port-26.1.2 -PportInventoryRuntimeCheck runInventoryRuntimeServer --console=plain
```

Both Java 21 (asset tooling) and Java 25 (game/compiler) must be discoverable by Gradle. The fixture requires loopback binding and an ephemeral port, checks inventory behavior after startup, writes a success marker in its disposable directory, and stops the server. Packaging remains disabled. Omit the test property for the complete source build.

Rendering adapters preserve geometry for submission through the native collector. They still require runtime validation once the complete mod and its runtime dependencies build.

## Remaining work

The complete source build still fails. Remaining work includes GPU pipelines and world rendering, remaining screen and entity APIs, inventory APIs, data generation, platform integrations, and native Sable/Veil compatibility. Migrated rendering, particles, item components, and persistence still need end-to-end runtime validation. Dedicated-server, client and multiplayer validation must follow a successful complete runtime build.

See `../licenses/UPSTREAM.md` for original creator and license links.


## Additional native checks

The isolated transfer profile passes 40 assertions covering actual NeoForge inventory/fluid/energy transactions, nested rollback, connected storage routing, component-sensitive item matching, and block-item custom-data/component transport. It uses the production adapters with the real loader in a disposable server:

```sh
./port-26.1.2/gradlew -p port-26.1.2 -PportInventoryRuntimeCheck -PportTransferCheck runInventoryRuntimeServer
```

The `verifyGeometrySnapshot` task passes 24 assertions against Minecraft's real deferred submission storage and seven assertions against native item pose stacks. It checks detached geometry data, frozen submission poses, attribute replay, world-aligned item parts, preserved anchors, and singular hidden-hand transforms. This is a targeted native-class check, not an end-to-end client test.

The staff and launcher now have native item-model codecs and definitions. Procedural plunger geometry is extracted before submission. Offscreen diagrams use native submission queues, owned diagram lightmaps, explicit framebuffer views, and scoped projection/camera/fog/global state. These rendering paths compile but require complete-mod runtime validation.

Sodium's implementation is nested inside its distribution JAR. The build derives the matching compiler module from that supplied JAR automatically into the build directory; do not replace the distribution JAR in a game installation with the extracted compiler input.


The isolated inventory server additionally checks seven production Mixin accessors against actual server, entity-section, hanging-entity and movement-listener classes. `verifyEndSeaShader` checks native terrain/moving-block pipeline selection and validates the resulting GLSL with `glslangValidator`; its 20 assertions pass without implying full client visual validation. The End Sea renderer uses scoped native draw state and preserves the caller's GL bindings.

Native Sable/Veil dependency paths can be supplied through `-PportSableJar` and `-PportVeilJar`. Defaults point to optimized `perf1` artifacts in sibling native port projects.
