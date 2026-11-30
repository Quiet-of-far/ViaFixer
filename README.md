# ViaFixer

A server-side compatibility patch for Minecraft 1.21.6 Fabric servers using ViaFabric and ViaVersion.

- Fixes the `AbstractSimpleProtocol` startup error in ViaFabric `0.4.19+111-main` and `0.4.19+114-main` with ViaVersion `5.12.2`.
- Makes Fabric use vanilla block particles on translated connections to prevent `level_particles` disconnects. See [ViaFabric #428](https://github.com/ViaVersion/ViaFabric/issues/428).

Put ViaFixer in the server's `mods` folder alongside one of the original ViaFabric builds and ViaVersion `5.12.2`. Remove any previously patched ViaFabric JAR.

Build with JDK 21 using `./build.sh <ViaVersion-5.12.2.jar> <sponge-mixin.jar>`. The JAR is written to `build/`.
