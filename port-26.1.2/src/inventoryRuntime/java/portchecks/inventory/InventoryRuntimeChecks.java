package portchecks.inventory;

import java.nio.file.Files;
import java.nio.file.Path;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import portchecks.InventoryChecks;

/** Disposable loader-backed inventory check; never included in the port artifact. */
@Mod("inventory_runtime_checks")
public final class InventoryRuntimeChecks {
    public InventoryRuntimeChecks(IEventBus bus) {
        NeoForge.EVENT_BUS.addListener(InventoryRuntimeChecks::started);
    }
    private static void started(ServerStartedEvent event) {
        try {
            InventoryChecks.verify(event.getServer().registryAccess());
            AccessorRuntimeChecks.verify(event.getServer());
            if (Boolean.getBoolean("simulated.port.transferCheck")) TransferRuntimeChecks.verify(event.getServer().registryAccess());
            Files.writeString(Path.of("inventory-checks-passed.txt"), "Inventory compatibility checks passed\n");
        } catch (Exception exception) {
            throw new IllegalStateException("Inventory compatibility checks failed", exception);
        } finally {
            event.getServer().execute(() -> event.getServer().halt(false));
        }
    }
}
