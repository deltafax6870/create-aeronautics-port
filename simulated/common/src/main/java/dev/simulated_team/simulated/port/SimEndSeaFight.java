package dev.simulated_team.simulated.port;

import net.minecraft.world.level.dimension.end.EnderDragonFight;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Initial fight state for newly-created End Sea worlds. */
public final class SimEndSeaFight {
    private SimEndSeaFight() {}
    public static void initializeIfPending(net.minecraft.server.level.ServerLevel level,
            dev.simulated_team.simulated.mixin_interface.PrimaryLevelDataExtension worldData) {
        if (!worldData.isEndSeaFightPending()) return;
        if (level.getDragonFight() != null) {
            EnderDragonFight fight = createDefeated();
            fight.init(level, level.getSeed(), net.minecraft.core.BlockPos.ZERO);
            level.getDataStorage().set(EnderDragonFight.TYPE, fight);
            level.setDragonFight(fight);
        }
        worldData.setEndSeaFightPending(false);
    }
    public static EnderDragonFight createDefeated() {
        return new EnderDragonFight(false, true, true, Optional.empty(), 0,
                Optional.empty(), Optional.empty(), new ArrayList<>(), List.of());
    }
}
