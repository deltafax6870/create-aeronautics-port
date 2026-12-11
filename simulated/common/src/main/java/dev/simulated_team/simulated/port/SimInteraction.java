package dev.simulated_team.simulated.port;

import net.minecraft.world.InteractionResult;

/** Retain the legacy client swing and server consume behavior. */
public final class SimInteraction {
    private SimInteraction() {}
    public static InteractionResult sidedSuccess(boolean client) {
        return client ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
    }
}
