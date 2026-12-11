package dev.ryanhcode.offroad.neoforge;

import dev.ryanhcode.offroad.index.OffroadBlockEntityTypes;
import dev.ryanhcode.offroad.content.blocks.borehead_bearing.BoreheadBearingRenderer;
import dev.ryanhcode.offroad.content.blocks.rock_cutting_wheel.RockCuttingWheelRenderer;
import dev.ryanhcode.offroad.content.blocks.wheel_mount.WheelMountRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Native renderer registration avoids the legacy Registrate renderer ABI. */
@EventBusSubscriber(modid = "offroad", value = Dist.CLIENT)
public final class PortBlockEntityRenderers {
    private PortBlockEntityRenderers() {}
    @SubscribeEvent
    public static void register(final EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(dev.ryanhcode.offroad.index.OffroadEntityTypes.BOREHEAD_CONTRAPTION_ENTITY.get(), com.simibubi.create.content.contraptions.render.ContraptionEntityRenderer::new);
        event.registerBlockEntityRenderer(OffroadBlockEntityTypes.WHEEL_MOUNT.get(), WheelMountRenderer::new);
        event.registerBlockEntityRenderer(OffroadBlockEntityTypes.BOREHEAD_BEARING.get(), BoreheadBearingRenderer::new);
        event.registerBlockEntityRenderer(OffroadBlockEntityTypes.ROCKCUTTING_WHEEL_BLOCK_ENTITY.get(), RockCuttingWheelRenderer::new);
    }
}
