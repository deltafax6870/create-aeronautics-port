package portchecks.worldpreset;

import dev.simulated_team.simulated.mixin_interface.PrimaryLevelDataExtension;
import dev.simulated_team.simulated.port.SimEndSeaFight;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.PrimaryLevelData;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import java.nio.file.Files;
import java.nio.file.Path;

@Mod("worldpreset_checks")
public final class WorldPresetChecks {
    public WorldPresetChecks(IEventBus bus) { NeoForge.EVENT_BUS.addListener(WorldPresetChecks::started); }
    private static void check(boolean pass, String message) { if (!pass) throw new AssertionError(message); }
    private static void started(ServerStartedEvent event) {
        MinecraftServer server = event.getServer();
        try {
            var worldData = (PrimaryLevelData) server.getWorldData();
            var extension = (PrimaryLevelDataExtension) worldData;
            var end = server.getLevel(Level.END);
            check(end != null, "End dimension missing");
            String phase = System.getProperty("worldpreset.checkPhase", "initial");
            Identifier preset = Identifier.parse("simulated:end_sea");
            if (phase.equals("initial")) {
                extension.setPreset(preset);
                extension.setEndSeaFightPending(true);
                var before = worldData.createTag(null);
                check(before.getBooleanOr("simulated:end_sea_fight_pending", false), "Pending marker must serialize");
                SimEndSeaFight.initializeIfPending(end, extension);
                check(!extension.isEndSeaFightPending(), "Pending marker must be consumed");
                check(end.getDragonFight().hasPreviouslyKilledDragon(), "Initial End Sea fight must be defeated");
                var original = end.getDragonFight();
                SimEndSeaFight.initializeIfPending(end, extension);
                check(end.getDragonFight() == original, "Initialization must run only once");
                check(!worldData.createTag(null).getBooleanOr("simulated:end_sea_fight_pending", true), "Consumed marker must serialize");
            } else {
                check(extension.getPreset().equals(preset), "Preset must survive world reload");
                check(!extension.isEndSeaFightPending(), "Consumed marker must survive world reload");
                check(end.getDragonFight() != null && end.getDragonFight().hasPreviouslyKilledDragon(), "Defeated fight must survive world reload");
                var original = end.getDragonFight();
                SimEndSeaFight.initializeIfPending(end, extension);
                check(end.getDragonFight() == original, "Reload must not replace existing fight");
            }
            Files.writeString(Path.of("worldpreset-check-" + phase + ".txt"), "World preset " + phase + " checks passed\n");
        } catch (Exception e) { throw new IllegalStateException(e); }
        finally { server.execute(() -> server.halt(false)); }
    }
}
