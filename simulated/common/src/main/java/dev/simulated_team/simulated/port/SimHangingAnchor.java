package dev.simulated_team.simulated.port;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

/** Translate a hanging entity's rendered-center packet position to its block anchor. */
public final class SimHangingAnchor {
    private SimHangingAnchor() {}
    public static BlockPos fromPacket(BlockPos anchor, Vec3 currentCenter, Vec3 targetCenter) {
        return anchor.offset(BlockPos.containing(targetCenter.x - currentCenter.x,
                targetCenter.y - currentCenter.y, targetCenter.z - currentCenter.z));
    }
}
