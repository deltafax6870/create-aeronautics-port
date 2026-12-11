package dev.simulated_team.simulated.content.blocks.handle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.player.Player;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class PlayerHoldingHandleRenderer {
    public static final net.minecraft.util.context.ContextKey<Boolean> HOLDING_HANDLE = new net.minecraft.util.context.ContextKey<>(dev.simulated_team.simulated.Simulated.path("holding_handle"));
    private static final Set<UUID> holdingPlayers = new HashSet<>();

    public static void updatePlayerList(final Collection<UUID> uuids) {
        holdingPlayers.clear();
        holdingPlayers.addAll(uuids);
    }

    public static boolean isHolding(UUID player) { return holdingPlayers.contains(player); }

    public static void afterSetupAnim(final Player player, final HumanoidModel<?> model) {
        if (holdingPlayers.contains(player.getUUID()) && !Minecraft.getInstance().isPaused())
            applyHangingPose(model);
    }

    public static void applyHangingPose(final HumanoidModel<?> model) {
        model.leftArm.zRot = 0.0f;
        model.rightArm.zRot = 0.0f;

        model.leftArm.xRot = (float) Math.toRadians(-80.0f)+ model.head.xRot;
        model.rightArm.xRot = (float) Math.toRadians(-80.0f)+ model.head.xRot;

        model.rightArm.yRot = (float) Math.toRadians(-15);
        model.leftArm.yRot = (float) Math.toRadians(15);
    }
}
