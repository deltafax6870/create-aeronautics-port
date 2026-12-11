package dev.ryanhcode.offroad.mixin.client;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.ActorVisual;
import com.simibubi.create.content.contraptions.render.ContraptionMatrices;
import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.ryanhcode.offroad.content.blocks.borehead_bearing.BoreheadBearingBlockEntity;
import dev.ryanhcode.offroad.content.entities.BoreheadContraptionEntity;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.SubLevelHelper;
import net.createmod.catnip.api.animation.LerpedFloat;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING;
import dev.ryanhcode.offroad.content.blocks.rock_cutting_wheel.RockCuttingWheelActor;
import dev.ryanhcode.offroad.content.blocks.rock_cutting_wheel.*;
import org.spongepowered.asm.mixin.Mixin;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
/** Client-only movement rendering keeps native render-world types off dedicated servers. */
@Mixin(RockCuttingWheelActor.class)
public abstract class RockCuttingWheelClientMixin implements MovementBehaviour {
    @Override
    public void renderInContraption(final MovementContext context, final VirtualRenderWorld renderWorld, final ContraptionMatrices matrices, final net.createmod.catnip.impl.client.render.MultiBufferSource source) {
        final MultiBufferSource buffer = source::getBuffer;
        if (renderWorld.supportsVisualization()) {
            return;
        }

        if (context.temporaryData == null) {
            context.temporaryData = LerpedFloat.angular();
        }

        RockCuttingWheelRenderer.renderInContraption(context, renderWorld, matrices, buffer);
    }

    @Override
    public @Nullable ActorVisual createVisual(final VisualizationContext visualizationContext, final VirtualRenderWorld simulationWorld, final MovementContext context) {
        if (context.temporaryData == null) {
            context.temporaryData = LerpedFloat.angular();
        }

        return new RockCuttingWheelActorVisual(visualizationContext, simulationWorld, context);
    }
}
