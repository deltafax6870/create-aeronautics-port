package dev.eriksonn.aeronautics.neoforge;

import dev.eriksonn.aeronautics.index.AeroBlockEntityTypes;
import dev.eriksonn.aeronautics.content.blocks.propeller.small.andesite.AndesitePropellerRenderer;
import dev.eriksonn.aeronautics.content.blocks.propeller.bearing.gyroscopic_propeller_bearing.GyroscopicPropellerBearingRenderer;
import dev.eriksonn.aeronautics.content.blocks.hot_air.hot_air_burner.HotAirBurnerRenderer;
import dev.eriksonn.aeronautics.content.blocks.mounted_potato_cannon.MountedPotatoCannonRenderer;
import dev.eriksonn.aeronautics.content.blocks.propeller.bearing.propeller_bearing.PropellerBearingRenderer;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import dev.eriksonn.aeronautics.content.blocks.propeller.small.smart_propeller.SmartPropellerRenderer;
import dev.eriksonn.aeronautics.content.blocks.hot_air.steam_vent.SteamVentRenderer;
import dev.eriksonn.aeronautics.content.blocks.propeller.small.wooden.WoodenPropellerRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Native renderer registration avoids the legacy Registrate renderer ABI. */
@EventBusSubscriber(modid = "aeronautics", value = Dist.CLIENT)
public final class PortBlockEntityRenderers {
    private PortBlockEntityRenderers() {}
    @SubscribeEvent
    public static void register(final EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(dev.eriksonn.aeronautics.index.AeroEntityTypes.PROPELLER_CONTROLLED_CONTRAPTION.get(), com.simibubi.create.content.contraptions.render.ContraptionEntityRenderer::new);
        event.registerEntityRenderer(dev.eriksonn.aeronautics.index.AeroEntityTypes.GUST.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerBlockEntityRenderer(AeroBlockEntityTypes.STEAM_VENT.get(), SteamVentRenderer::new);
        event.registerBlockEntityRenderer(AeroBlockEntityTypes.HOT_AIR_BURNER.get(), HotAirBurnerRenderer::new);
        event.registerBlockEntityRenderer(AeroBlockEntityTypes.PROPELLER_BEARING.get(), PropellerBearingRenderer::new);
        event.registerBlockEntityRenderer(AeroBlockEntityTypes.GYROSCOPIC_PROPELLER_BEARING.get(), GyroscopicPropellerBearingRenderer::new);
        event.registerBlockEntityRenderer(AeroBlockEntityTypes.ENVELOPE_ENCASED_SHAFT.get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(AeroBlockEntityTypes.ANDESITE_PROPELLER.get(), AndesitePropellerRenderer::new);
        event.registerBlockEntityRenderer(AeroBlockEntityTypes.WOODEN_PROPELLER.get(), WoodenPropellerRenderer::new);
        event.registerBlockEntityRenderer(AeroBlockEntityTypes.SMART_PROPELLER.get(), SmartPropellerRenderer::new);
        event.registerBlockEntityRenderer(AeroBlockEntityTypes.MOUNTED_POTATO_CANNON.get(), MountedPotatoCannonRenderer::new);
    }
}
