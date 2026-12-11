package dev.simulated_team.simulated.neoforge;

import dev.simulated_team.simulated.index.SimBlockEntityTypes;
import dev.simulated_team.simulated.index.SimEntityTypes;
import dev.simulated_team.simulated.content.entities.honey_glue.HoneyGlueRenderer;
import dev.simulated_team.simulated.content.entities.launched_plunger.LaunchedPlungerEntityRenderer;
import dev.simulated_team.simulated.content.entities.diagram.DiagramEntityRenderer;
import dev.simulated_team.simulated.content.blocks.altitude_sensor.AltitudeSensorRenderer;
import dev.simulated_team.simulated.content.blocks.analog_transmission.AnalogTransmissionRenderer;
import dev.simulated_team.simulated.content.blocks.auger_shaft.AugerShaftRenderer;
import dev.simulated_team.simulated.content.blocks.directional_gearshift.DirectionalGearshiftRenderer;
import dev.simulated_team.simulated.content.blocks.redstone.directional_receiver.DirectionalLinkedReceiverRenderer;
import dev.simulated_team.simulated.content.blocks.docking_connector.DockingConnectorRenderer;
import dev.simulated_team.simulated.content.blocks.gimbal_sensor.GimbalSensorRenderer;
import dev.simulated_team.simulated.content.blocks.lasers.laser_pointer.LaserPointerRenderer;
import dev.simulated_team.simulated.content.blocks.redstone.linked_typewriter.LinkedTypewriterRenderer;
import dev.simulated_team.simulated.content.blocks.merging_glue.MergingGlueRenderer;
import dev.simulated_team.simulated.content.blocks.redstone.modulating_receiver.ModulatingLinkedReceiverRenderer;
import dev.simulated_team.simulated.content.blocks.nameplate.NameplateRenderer;
import dev.simulated_team.simulated.content.blocks.nav_table.NavTableRenderer;
import dev.simulated_team.simulated.content.blocks.lasers.optical_sensor.OpticalSensorRenderer;
import dev.simulated_team.simulated.content.blocks.physics_assembler.PhysicsAssemblerRenderer;
import dev.simulated_team.simulated.content.blocks.portable_engine.PortableEngineRenderer;
import dev.simulated_team.simulated.content.blocks.redstone.redstone_accumulator.RedstoneAccumulatorRenderer;
import dev.simulated_team.simulated.content.blocks.redstone.redstone_inductor.RedstoneInductorRenderer;
import dev.simulated_team.simulated.content.blocks.rope.rope_connector.RopeConnectorRenderer;
import dev.simulated_team.simulated.content.blocks.rope.rope_winch.RopeWinchRenderer;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;
import dev.simulated_team.simulated.content.blocks.spring.SpringRenderer;
import dev.simulated_team.simulated.content.blocks.steering_wheel.SteeringWheelRenderer;
import dev.simulated_team.simulated.content.blocks.swivel_bearing.link_block.SwivelBearingPlateBlockRenderer;
import dev.simulated_team.simulated.content.blocks.swivel_bearing.SwivelBearingRenderer;
import dev.simulated_team.simulated.content.blocks.throttle_lever.ThrottleLeverRenderer;
import dev.simulated_team.simulated.content.blocks.torsion_spring.TorsionSpringRenderer;
import dev.simulated_team.simulated.content.blocks.velocity_sensor.VelocitySensorRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Native renderer registration avoids the legacy Registrate renderer ABI. */
@EventBusSubscriber(modid = "simulated", value = Dist.CLIENT)
public final class PortBlockEntityRenderers {
    private PortBlockEntityRenderers() {}
    @SubscribeEvent
    public static void register(final EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(SimBlockEntityTypes.SIMPLE_BE.get(), AnalogTransmissionRenderer::new);
        event.registerBlockEntityRenderer(SimBlockEntityTypes.TORSION_SPRING.get(), TorsionSpringRenderer::new);
        event.registerBlockEntityRenderer(SimBlockEntityTypes.PHYSICS_ASSEMBLER.get(), PhysicsAssemblerRenderer::new);
        event.registerBlockEntityRenderer(SimBlockEntityTypes.ROPE_WINCH.get(), RopeWinchRenderer::new);
        event.registerBlockEntityRenderer(SimBlockEntityTypes.ROPE_CONNECTOR.get(), RopeConnectorRenderer::new);
        event.registerBlockEntityRenderer(SimBlockEntityTypes.DOCKING_CONNECTOR.get(), DockingConnectorRenderer::new);
        event.registerBlockEntityRenderer(SimBlockEntityTypes.ALTITUDE_SENSOR.get(), AltitudeSensorRenderer::new);
        event.registerBlockEntityRenderer(SimBlockEntityTypes.GIMBAL_SENSOR.get(), GimbalSensorRenderer::new);
        event.registerBlockEntityRenderer(SimBlockEntityTypes.PORTABLE_ENGINE.get(), PortableEngineRenderer::new);
        event.registerBlockEntityRenderer(SimBlockEntityTypes.SWIVEL_BEARING.get(), SwivelBearingRenderer::new);
        event.registerBlockEntityRenderer(SimBlockEntityTypes.STEERING_WHEEL.get(), SteeringWheelRenderer::new);
        event.registerBlockEntityRenderer(SimBlockEntityTypes.SPRING.get(), SpringRenderer::new);
        event.registerBlockEntityRenderer(SimBlockEntityTypes.SWIVEL_BEARING_LINK_BLOCK.get(), SwivelBearingPlateBlockRenderer::new);
        event.registerBlockEntityRenderer(SimBlockEntityTypes.LINKED_TYPEWRITER.get(), LinkedTypewriterRenderer::new);
        event.registerBlockEntityRenderer(SimBlockEntityTypes.OPTICAL_SENSOR.get(), OpticalSensorRenderer::new);
        event.registerBlockEntityRenderer(SimBlockEntityTypes.LASER_POINTER.get(), LaserPointerRenderer::new);
        event.registerBlockEntityRenderer(SimBlockEntityTypes.LASER_SENSOR.get(), SmartBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(SimBlockEntityTypes.VELOCITY_SENSOR.get(), VelocitySensorRenderer::new);
        event.registerBlockEntityRenderer(SimBlockEntityTypes.DIRECTIONAL_LINKED_RECEIVER.get(), DirectionalLinkedReceiverRenderer::new);
        event.registerBlockEntityRenderer(SimBlockEntityTypes.NAMEPLATE.get(), NameplateRenderer::new);
        event.registerBlockEntityRenderer(SimBlockEntityTypes.MODULATING_LINKED_RECEIVER.get(), ModulatingLinkedReceiverRenderer::new);
        event.registerBlockEntityRenderer(SimBlockEntityTypes.REDSTONE_ACCUMULATOR.get(), RedstoneAccumulatorRenderer::new);
        event.registerBlockEntityRenderer(SimBlockEntityTypes.NAVIGATION_TABLE.get(), NavTableRenderer::new);
        event.registerBlockEntityRenderer(SimBlockEntityTypes.REDSTONE_INDUCTOR.get(), RedstoneInductorRenderer::new);
        event.registerBlockEntityRenderer(SimBlockEntityTypes.THROTTLE_LEVER.get(), ThrottleLeverRenderer::new);
        event.registerBlockEntityRenderer(SimBlockEntityTypes.AUGER_SHAFT.get(), AugerShaftRenderer::new);
        event.registerBlockEntityRenderer(SimBlockEntityTypes.MERGING_GLUE.get(), MergingGlueRenderer::new);
        event.registerBlockEntityRenderer(SimBlockEntityTypes.DIRECTIONAL_GEARSHIFT.get(), DirectionalGearshiftRenderer::new);
        event.registerEntityRenderer(SimEntityTypes.HONEY_GLUE.get(), HoneyGlueRenderer::new);
        event.registerEntityRenderer(SimEntityTypes.PLUNGER.get(), LaunchedPlungerEntityRenderer::new);
        event.registerEntityRenderer(SimEntityTypes.CONTRAPTION_DIAGRAM.get(), DiagramEntityRenderer::new);
    }
}
