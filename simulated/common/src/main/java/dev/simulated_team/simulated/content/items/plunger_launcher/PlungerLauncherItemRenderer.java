package dev.simulated_team.simulated.content.items.plunger_launcher;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.equipment.zapper.ShootableGadgetRenderHandler;
import dev.simulated_team.simulated.port.SimCustomItemModel;
import dev.simulated_team.simulated.port.SimAnimatedItemRenderer;
import dev.simulated_team.simulated.port.SimItemParts;
import com.simibubi.create.foundation.particle.AirParticleData;
import dev.engine_room.flywheel.lib.transform.TransformStack;
import dev.simulated_team.simulated.content.entities.launched_plunger.LaunchedPlungerEntity;
import dev.simulated_team.simulated.content.entities.launched_plunger.LaunchedPlungerEntityRenderer;
import dev.simulated_team.simulated.index.SimItems;
import dev.simulated_team.simulated.index.SimPartialModels;
import dev.simulated_team.simulated.mixin_interface.PlayerLaunchedPlungerExtension;
import net.createmod.catnip.api.math.VecHelper;
import net.createmod.catnip.api.client.render.CachedBuffers;
import dev.simulated_team.simulated.port.SimBuffer;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3d;
import org.joml.Vector3f;

public class PlungerLauncherItemRenderer extends SimAnimatedItemRenderer {

    public static final Vector3d focusPos = new Vector3d();
    public static final Matrix4f itemProjMat = new Matrix4f();

    @Override protected void publishFocus(Vector3f point, org.joml.Matrix4fc projection) {
        focusPos.set(point); itemProjMat.set(projection);
    }

    @Override
    protected void render(final ItemStack stack, final SimCustomItemModel model, final SimItemParts renderer, final ItemDisplayContext transformType, final PoseStack ms, final int light, final int overlay) {
        ms.scale(0.8f, 0.8f, 0.8f);
        ms.translate(0, 0, 0.15f);
        renderer.render(model.getOriginalModel(), light);

        final LocalPlayer player = Minecraft.getInstance().player;
        final DeltaTracker timer = Minecraft.getInstance().getDeltaTracker();
        final float partialTicks = timer.getGameTimeDeltaPartialTick(false);

        final PlayerLaunchedPlungerExtension duck = (PlayerLaunchedPlungerExtension) player;

        final LaunchedPlungerEntity plunger = duck == null ? null : duck.simulated$getLaunchedPlunger();
        if ((player == null ? 0 : player.getCooldowns().getCooldownPercent(stack, partialTicks)) <= 0.6f || (plunger != null && plunger.getOther() == null)) {
            if ((plunger == null || plunger.isRemoved() || plunger.getOther() != null) && (player == null ? 0 : player.getCooldowns().getCooldownPercent(stack, partialTicks)) <= 0.4f) {
                this.renderPlunger(ms, renderer, stack, light, true);
            }

            this.renderPlunger(ms, renderer, stack, light, false);
        }

        ms.translate(2 / 16f, -1 / 16f, -5 / 16f);
        ms.translate(0, 0, 1 / 16f);

        if (transformType.firstPerson()) {
            renderer.captureFocus();
        }
    }

    private void renderPlunger(final PoseStack ms, final SimItemParts renderer, final ItemStack stack, final int light, final boolean first) {
        ms.pushPose();

        ms.translate(2 / 16f * (first ? -1 : 1), -1 / 16f, -5 / 16f);

        final DeltaTracker timer = Minecraft.getInstance().getDeltaTracker();
        final float partialTicks = timer.getGameTimeDeltaPartialTick(false);

        final ItemCooldowns cooldowns = Minecraft.getInstance().player == null ? null : Minecraft.getInstance().player.getCooldowns();
        final float cooldown = cooldowns == null ? 0 : cooldowns.getCooldownPercent(stack, partialTicks);
        if (cooldown > 0 && PlungerLauncherItem.reloadCooldown) {
            if (!first) {
                float slideIn = Mth.clamp(Mth.map(cooldown, 0.3f, 0.6f, 0, 1), 0, 1);
                slideIn = (float) Math.pow(slideIn,3);
                ms.translate(0, 0, -slideIn / 12f);
            } else {
                float slideIn = Mth.clamp(Mth.map(cooldown, 0.1f, 0.4f, 0, 1), 0, 1);
                slideIn = (float) Math.pow(slideIn,3);
                ms.translate(0, 0, -slideIn / 12f);
            }
        }

        renderer.render(SimPartialModels.LAUNCHED_PLUNGER_BODY.get(), net.minecraft.client.renderer.rendertype.RenderTypes.solidMovingBlock(), light);
        renderer.render(SimPartialModels.LAUNCHED_PLUNGER_JOINT.get(), net.minecraft.client.renderer.rendertype.RenderTypes.solidMovingBlock(), light);

        ms.translate(0, 0, 3 / 16f);
        renderer.render(SimPartialModels.LAUNCHED_PLUNGER_SPOOL.get(), net.minecraft.client.renderer.rendertype.RenderTypes.solidMovingBlock(), light);
        ms.popPose();
    }

    public static class RenderHandler extends ShootableGadgetRenderHandler {

        public void basicShoot(final InteractionHand hand) {
            final LocalPlayer player = Minecraft.getInstance().player;

            if (player != null) {
                final boolean rightHand = hand == InteractionHand.MAIN_HAND ^ player.getMainArm() == HumanoidArm.LEFT;
                if (rightHand) {
                    this.rightHandAnimation = .2f;
                    this.dontReequipRight = false;
                } else {
                    this.leftHandAnimation = .2f;
                    this.dontReequipLeft = false;
                }

                final Vec3 focusPos1 = LaunchedPlungerEntityRenderer.getFirstPersonFocusPos(0f);
                for (int i = 0; i < Math.random() * 4; i++) {
                    final Vec3 m2 = VecHelper.offsetRandomly(player.getViewVector(0), player.level().getRandom(), 0.5f);
                    player.level().addParticle(new AirParticleData(1, 1 / 4f), focusPos1.x, focusPos1.y, focusPos1.z, m2.x, m2.y, m2.z);
                }

                this.playSound(hand, player.position());
            }
        }

        @Override
        public void playSound(final InteractionHand hand, final Vec3 position) {

        }

        @Override
        protected boolean appliesTo(final ItemStack stack) {
            return SimItems.PLUNGER_LAUNCHER.is(stack.getItem());
        }

        @Override
        protected void transformTool(final PoseStack ms, final float flip, final float equipProgress, final float recoil, final float pt) {
            ms.translate(flip * -.1f, 0.05f, .14f);
            TransformStack.of(ms).rotateXDegrees(recoil * 80);
        }

        @Override
        protected void transformHand(final PoseStack ms, final float flip, final float equipProgress, final float recoil, final float pt) {
            ms.scale(0, 0, 0);
        }
    }
}
