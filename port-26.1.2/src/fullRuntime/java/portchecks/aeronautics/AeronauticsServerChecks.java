package portchecks.aeronautics;

import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/** Runs only from the private validation source set, alongside the complete production mod. */
@EventBusSubscriber(modid="aeronautics_port_checks", value=net.neoforged.api.distmarker.Dist.DEDICATED_SERVER)
public final class AeronauticsServerChecks {
    @SubscribeEvent
    public static void started(ServerStartedEvent event) {
        if(Boolean.getBoolean("simulated.port.tcpCheck"))return;
        var server = event.getServer();
        server.execute(() -> {
            try {
                var registry=net.minecraft.core.registries.BuiltInRegistries.BLOCK;
                for (String id : new String[]{"simulated:physics_assembler","aeronautics:levitite","offroad:wheel_mount"}) {
                    if (!registry.containsKey(net.minecraft.resources.Identifier.parse(id))) throw new AssertionError("Missing production block: "+id);
                }
                for (String id : new String[]{"simulated:directional_gearshift", "aeronautics:smart_propeller", "aeronautics:mixing/levitite_blend", "simulated:sequenced_assembly/gyroscopic_mechanism"}) {
                    var key=net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.RECIPE,net.minecraft.resources.Identifier.parse(id));
                    if (server.getRecipeManager().byKey(key).isEmpty()) throw new AssertionError("Production recipe failed native decoding: "+id);
                }
                java.nio.file.Files.writeString(java.nio.file.Path.of("full-server-checks.passed"),"Full production mod registered and disposable server world loaded.\n");
            } catch (Exception failure) { throw new IllegalStateException(failure); }
            finally { server.halt(false); }
        });
    }
}
