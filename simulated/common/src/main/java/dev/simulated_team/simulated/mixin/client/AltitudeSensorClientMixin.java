package dev.simulated_team.simulated.mixin.client;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.ContraptionMatrices;
import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.SubLevelHelper;
import dev.ryanhcode.sable.companion.math.JOMLConversion;
import net.createmod.catnip.api.client.animation.AnimationTickHolder;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.util.Tuple;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import dev.simulated_team.simulated.content.blocks.altitude_sensor.AltitudeSensorMovementBehaviour;
import dev.simulated_team.simulated.content.blocks.altitude_sensor.*;
import org.spongepowered.asm.mixin.Mixin;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
/** Client-only movement rendering keeps native render-world types off dedicated servers. */
@Mixin(AltitudeSensorMovementBehaviour.class)
public abstract class AltitudeSensorClientMixin implements MovementBehaviour {
    @Override
    public void renderInContraption(final MovementContext context, final VirtualRenderWorld renderWorld, final ContraptionMatrices matrices, final net.createmod.catnip.impl.client.render.MultiBufferSource source) {
        final MultiBufferSource buffer = source::getBuffer;
        final float lowSignal = context.blockEntityData.getFloatOr("low_signal", 0F);
        final float highSignal = context.blockEntityData.getFloatOr("high_signal", 0F);

        final float visualHeight;
        if (context.temporaryData instanceof final Tuple<?, ?> heights) {
            visualHeight = ((float) heights.getA()) * (1 - AnimationTickHolder.getPartialTicks()) + (float) heights.getB() * AnimationTickHolder.getPartialTicks();
        } else {
            final Vector3d pos = context.position != null ? JOMLConversion.toJOML(context.position) : new Vector3d();
            visualHeight = (float) Sable.HELPER.projectOutOfSubLevel(context.world, pos).y;
        }

        final Level level = context.contraption.entity.level();
        final float y = (float) Mth.map(context.position.y, level.getMinY(), level.getMaxY() + 1, 0.0f, 1.0f);
        final float value = Mth.clampedMap(y, 0.0f, 1.0f, lowSignal, highSignal);

        AltitudeSensorRenderer.render(context.state, 1000, value, visualHeight, matrices.getViewProjection(), matrices.getModel(), matrices.getWorld(), buffer, LevelRenderer.getLightCoords(renderWorld, context.localPos));
    }
}
