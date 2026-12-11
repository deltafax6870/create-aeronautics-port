package dev.simulated_team.simulated.content.blocks.steering_wheel;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import dev.simulated_team.simulated.port.SimKineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.waterwheel.WaterWheelRenderer;
import com.simibubi.create.foundation.model.BakedModelHelper;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import dev.simulated_team.simulated.index.SimPartialModels;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;
import net.createmod.catnip.api.registry.RegisteredObjectsHelper;
import net.createmod.catnip.api.client.render.CachedBuffers;
import net.createmod.catnip.api.client.render.SuperBufferFactory;
import dev.simulated_team.simulated.port.SimBuffer;
import net.createmod.catnip.api.client.render.SuperByteBufferCache;
import net.createmod.catnip.api.theme.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import dev.simulated_team.simulated.port.SimSpriteMappedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

public class SteeringWheelRenderer extends SimKineticBlockEntityRenderer<SteeringWheelBlockEntity> {
    public static final SuperByteBufferCache.Compartment<ModelKey> STEERING_WHEEL = new SuperByteBufferCache.Compartment<>();


    public SteeringWheelRenderer(final BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(final SteeringWheelBlockEntity be, final float partialTicks, final PoseStack ms, final MultiBufferSource buffer,
                              final int light, final int overlay) {
        if (VisualizationManager.supportsVisualization(be.getLevel())) {
            return;
        }

        final boolean floor = be.getBlockState().getValue(SteeringWheelBlock.ON_FLOOR);
        final Direction facing = be.getBlockState().getValue(SteeringWheelBlock.FACING);

        if (be.shouldRenderShaft()) {
            final BlockState state = this.getRenderedBlockState(be);
            final RenderType type = this.getRenderType(be, state);
            renderRotatingBuffer(be, dev.simulated_team.simulated.port.SimPartials.partialFacing(
                    AllPartialModels.SHAFT_HALF,
                    be.getBlockState(),
                    floor ? Direction.DOWN : Direction.UP
            ), ms, buffer.getBuffer(type), light);
        }

        final SimBuffer model = this.getWheelModel(be);

        model.rotateCentered(facing.getRotation());
        if (floor) {
            model.translate(0, 6.5 / 16f, -5 / 16f);
        } else {
            model.translate(0, 6.5 / 16f, 5 / 16f);
        }
        model.rotateCentered(be.getRenderAngle(partialTicks), Direction.UP);

        model.light(light);
        model.color(Color.WHITE);
        model.renderInto(ms, buffer.getBuffer(net.minecraft.client.renderer.rendertype.RenderTypes.solidMovingBlock()));
    }

    private SimBuffer getWheelModel(final SteeringWheelBlockEntity be) {
        final ModelKey key = new ModelKey(be.material);
        return SimBuffer.wrap(SuperByteBufferCache.getInstance().get(STEERING_WHEEL, key, () -> {
            final BlockStateModel model = generateModel(SimPartialModels.STEERING_WHEEL.get(), be.material);
            return SuperBufferFactory.getInstance().createForBlock(model, Blocks.AIR.defaultBlockState(), new PoseStack());
        }));
    }

    public static BlockStateModel generateModel(final BlockStateModel template, final BlockState planksBlockState) {
        final Block planksBlock = planksBlockState.getBlock();
        final Identifier id = RegisteredObjectsHelper.getKeyOrThrow(planksBlock);
        final String wood = plankStateToWoodName(planksBlockState);

        if (wood == null)
            return template;

        final Map<TextureAtlasSprite, TextureAtlasSprite> map = new Reference2ReferenceOpenHashMap<>();
        map.put(getSpriteOnSide(Blocks.OAK_PLANKS.defaultBlockState(), Direction.UP), getSpriteOnSide(planksBlockState, Direction.UP));

        return new SimSpriteMappedModel(template, map::get);
    }

    public record ModelKey(BlockState material) {
    }

    // todo tell create to make these public :p
    @Nullable
    private static String plankStateToWoodName(final BlockState planksBlockState) {
        final Block planksBlock = planksBlockState.getBlock();
        final Identifier id = RegisteredObjectsHelper.getKeyOrThrow(planksBlock);
        final String path = id.getPath();

        if (path.endsWith("_planks")) // Covers most wood types
            return (path.startsWith("archwood") ? "blue_" : "") + path.substring(0, path.length() - 7);

        if (path.contains("wood/planks/")) // TerraFirmaCraft
            return path.substring(12);

        return null;
    }

    private static TextureAtlasSprite getSpriteOnSide(final BlockState state, final Direction side) {
        final BlockStateModel model = Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(state);
        final var parts = new java.util.ArrayList<BlockStateModelPart>();
        model.collectParts(RandomSource.create(42L), parts);
        for (var part : parts) {
            var quads = part.getQuads(side);
            if (!quads.isEmpty()) return quads.getFirst().materialInfo().sprite();
            for (var quad : part.getQuads(null)) if (quad.direction() == side) return quad.materialInfo().sprite();
        }
        return model.particleMaterial().sprite();
    }
}
