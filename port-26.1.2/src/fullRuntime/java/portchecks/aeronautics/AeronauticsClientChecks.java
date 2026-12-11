package portchecks.aeronautics;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import java.nio.file.*;

/** Loads the full production renderer and real resources before opening a disposable local world. */
@EventBusSubscriber(modid="aeronautics_port_checks",value=Dist.CLIENT)
public final class AeronauticsClientChecks {
    private static final AeronauticsTcpClientChecks tcp=Boolean.getBoolean("simulated.port.tcpCheck") ? new AeronauticsTcpClientChecks() : null;
    private static boolean requested, done;
    private static int ticks;
    private static boolean screenshotRequested;
    private static volatile boolean screenshotReady;
    private static volatile Throwable screenshotFailure;
    private static long initialErrors;
    private static final java.util.concurrent.atomic.AtomicInteger heldScreenshots=new java.util.concurrent.atomic.AtomicInteger();
    private static final AeronauticsStructureChecks structures=Boolean.getBoolean("simulated.port.structureCheck") ? new AeronauticsStructureChecks() : null;
    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        var client=Minecraft.getInstance();
        if(done || client.getOverlay()!=null)return;
        if(!requested) {
            if(client.screen instanceof net.neoforged.neoforge.client.gui.LoadingErrorScreen) {
                String proceed=net.neoforged.fml.i18n.FMLTranslations.parseMessage("fml.button.continue.launch");
                for(var child:client.screen.children()) {
                    if(child instanceof net.minecraft.client.gui.components.Button button && button.active && button.getMessage().getString().equals(proceed)) {
                        button.onPress(new net.minecraft.client.input.KeyEvent(257,0,0));return;
                    }
                }
                throw new AssertionError("Full production mod loading failed; client fixture will not bypass errors");
            }
            if(!(client.screen instanceof net.minecraft.client.gui.screens.TitleScreen))return;
            requested=true;
            var models=client.getModelManager();
            var missing=models.getItemModel(Identifier.parse("aeronautics:missing_validation_item"));
            int checked=0;
            for(var entry:net.minecraft.core.registries.BuiltInRegistries.ITEM.entrySet()) {
                var id=entry.getKey().identifier();
                if(!java.util.Set.of("simulated","aeronautics","offroad").contains(id.getNamespace()))continue;
                if(models.getItemModel(id)==missing)throw new AssertionError("Missing native item definition: "+id);
                checked++;
            }
            if(checked<100)throw new AssertionError("Production item registry is incomplete: "+checked);
            System.out.println("Native production item definitions resolved: "+checked);
            int shaderCount=0;
            for(var resource:client.getResourceManager().listResources("pinwheel/shaders/program",location->location.getPath().endsWith(".json")).keySet()) {
                if(!java.util.Set.of("simulated","aeronautics","offroad").contains(resource.getNamespace()))continue;
                String path=resource.getPath();
                var id=Identifier.fromNamespaceAndPath(resource.getNamespace(),path.substring("pinwheel/shaders/program/".length(),path.length()-5));
                var program=foundry.veil.api.client.render.VeilRenderSystem.renderer().getShaderManager().getShader(id);
                if(program==null || !program.isValid())throw new AssertionError("Production shader failed to load: "+id);
                shaderCount++;
            }
            if(shaderCount<2)throw new AssertionError("Production shader resources were not enumerated");
            System.out.println("All production shader definitions compiled and linked: "+shaderCount);
            for (var partial : java.util.List.of(
                    dev.simulated_team.simulated.index.SimPartialModels.PHYSICS_STAFF_CORE,
                    dev.simulated_team.simulated.index.SimPartialModels.PHYSICS_STAFF_CORE_GLOW,
                    dev.simulated_team.simulated.index.SimPartialModels.PHYSICS_STAFF_RING,
                    dev.simulated_team.simulated.index.SimPartialModels.PHYSICS_STAFF_SIGMA,
                    dev.simulated_team.simulated.index.SimPartialModels.PHYSICS_STAFF_INNER_CUBE,
                    dev.simulated_team.simulated.index.SimPartialModels.PHYSICS_STAFF_OUTER_CUBE,
                    dev.simulated_team.simulated.index.SimPartialModels.LAUNCHED_PLUNGER_BODY,
                    dev.simulated_team.simulated.index.SimPartialModels.LAUNCHED_PLUNGER_JOINT,
                    dev.simulated_team.simulated.index.SimPartialModels.LAUNCHED_PLUNGER_SPOOL)) {
                var parts=new java.util.ArrayList<net.minecraft.client.renderer.block.dispatch.BlockStateModelPart>();
                partial.get().collectParts(net.minecraft.util.RandomSource.create(),parts);
                var quads=new java.util.ArrayList<net.minecraft.client.resources.model.geometry.BakedQuad>();
                for(var part:parts) {
                    quads.addAll(part.getQuads(null));
                    for(var face:net.minecraft.core.Direction.values())quads.addAll(part.getQuads(face));
                }
                if(quads.isEmpty() || quads.stream().anyMatch(q->!q.materialInfo().sprite().atlasLocation().equals(net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS)
                        || !q.materialInfo().sprite().contents().name().getPath().startsWith("block/port/")))
                    throw new AssertionError("Item partial lost its native block-atlas geometry: "+partial.modelId());
            }
            System.out.println("All nine animated staff/launcher partial models retain real block-atlas geometry");
            initialErrors=foundry.veil.VeilDebugHooks.errorCount();
            client.options.renderDistance().set(2);client.options.simulationDistance().set(5);client.options.pauseOnLostFocus=false;
            var settings=new net.minecraft.world.level.LevelSettings("Aeronautics isolated validation",net.minecraft.world.level.GameType.CREATIVE,
                    new net.minecraft.world.level.LevelSettings.DifficultySettings(net.minecraft.world.Difficulty.PEACEFUL,false,false),true,
                    net.minecraft.world.level.WorldDataConfiguration.DEFAULT);
            if(tcp!=null) {tcp.connect(client);return;}
            if(Boolean.getBoolean("simulated.port.reloadCheck")) {
                client.createWorldOpenFlows().openWorld(AeronauticsStructureChecks.savedWorld(),()->{throw new AssertionError("Disposable world failed to reopen");});
                return;
            }
            client.createWorldOpenFlows().createFreshLevel("aeronautics-validation-"+System.currentTimeMillis(),settings,
                    new net.minecraft.world.level.levelgen.WorldOptions(12345L,false,false),
                    net.minecraft.world.level.levelgen.presets.WorldPresets::createFlatWorldDimensions,client.screen);
            return;
        }
        if(tcp!=null && client.screen instanceof net.minecraft.client.gui.screens.DisconnectedScreen) throw new AssertionError("Native TCP connection was disconnected");
        if(client.level==null || client.player==null)return;
        if(ticks == 0) {
            var tutorial=net.createmod.ponder.api.client.PonderIndex.getTagAccess().getRegisteredTag(
                    dev.eriksonn.aeronautics.content.ponder.AeroPonderTags.LEVITITE_BREAKABLE).orElseThrow();
            if (!tutorial.getMainItem().is(dev.eriksonn.aeronautics.service.AeroLevititeService.INSTANCE.getBucket()))
                throw new AssertionError("Tutorial lost its real item icon while deferring component access");
        }
        if(tcp!=null)tcp.update(client,ticks);
        if(structures!=null)structures.update(client,ticks);
        if(ticks==40)verifyHandlePose(client);
        if(Boolean.getBoolean("simulated.port.heldItemCheck")) {
            if(ticks==50)client.player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,dev.simulated_team.simulated.index.SimItems.PHYSICS_STAFF.asStack());
            if(ticks==110)client.player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,dev.simulated_team.simulated.index.SimItems.PLUNGER_LAUNCHER.asStack());
            if(ticks==90 || ticks==150) {
                var expected=ticks==90 ? dev.simulated_team.simulated.index.SimItems.PHYSICS_STAFF.get() : dev.simulated_team.simulated.index.SimItems.PLUNGER_LAUNCHER.get();
                if(!client.player.getMainHandItem().is(expected))throw new AssertionError("Held-item fixture was replaced before rendering");
                String name=ticks==90 ? "held-staff-scene.png" : "held-launcher-scene.png";
                net.minecraft.client.Screenshot.takeScreenshot(client.getMainRenderTarget(),image->{
                    try(image) {image.writeToFile(Path.of(name));heldScreenshots.incrementAndGet();}
                    catch(Throwable error) {screenshotFailure=error;}
                });
            }
        }
        if(structures!=null && ticks>=180 && !screenshotRequested) {
            screenshotRequested=true;
            net.minecraft.client.Screenshot.takeScreenshot(client.getMainRenderTarget(),image->{
                try(image) {image.writeToFile(Path.of("assembly-scene.png"));screenshotReady=true;}
                catch(Throwable error){screenshotFailure=error;}
            });
        }
        if(screenshotFailure!=null)throw new AssertionError("Cannot capture verified scene",screenshotFailure);
        if(++ticks<(structures==null && tcp==null ? 120 : 240))return;
        if(structures!=null) {structures.verify(client);if(!screenshotReady)return;}
        if(Boolean.getBoolean("simulated.port.heldItemCheck")) {
            if(heldScreenshots.get()!=2)return;
            System.out.println("Animated staff and launcher rendered in the actual first-person hand; both GPU images captured");
        }
        if(tcp!=null)tcp.verify(client);
        if(foundry.veil.VeilDebugHooks.errorCount()!=initialErrors)throw new AssertionError("Production world emitted OpenGL driver errors");
        try { Files.writeString(Path.of("full-client-checks.passed"),"Full production client, item model resolution and disposable integrated world passed.\n"); }
        catch(java.io.IOException failure){throw new RuntimeException(failure);}
        done=true;client.stop();
    }
    @SuppressWarnings({"rawtypes","unchecked"})
    private static void verifyHandlePose(Minecraft client) {
        var renderer=(net.minecraft.client.renderer.entity.player.AvatarRenderer)client.getEntityRenderDispatcher().getRenderer(client.player);
        net.minecraft.client.renderer.entity.state.AvatarRenderState state;
        dev.simulated_team.simulated.content.blocks.handle.PlayerHoldingHandleRenderer.updatePlayerList(java.util.List.of(client.player.getUUID()));
        try {
            state=(net.minecraft.client.renderer.entity.state.AvatarRenderState)renderer.createRenderState(client.player,1.0f);
            if(!state.getRenderDataOrDefault(dev.simulated_team.simulated.content.blocks.handle.PlayerHoldingHandleRenderer.HOLDING_HANDLE,false))
                throw new AssertionError("Handle state was not extracted for the actual player renderer");
            var model=(net.minecraft.client.model.HumanoidModel)renderer.getModel();model.setupAnim(state);
            float expected=(float)Math.toRadians(-80)+model.head.xRot;
            if(Math.abs(model.leftArm.xRot-expected)>1e-5 || Math.abs(model.rightArm.xRot-expected)>1e-5
                    || model.leftArm.zRot!=0 || model.rightArm.zRot!=0)
                throw new AssertionError("Native handle animation did not preserve the hanging arm pose");
        } finally {dev.simulated_team.simulated.content.blocks.handle.PlayerHoldingHandleRenderer.updatePlayerList(java.util.List.of());}
        net.neoforged.neoforge.client.renderstate.RenderStateExtensions.onUpdateEntityRenderState(renderer,client.player,state);
        if(state.getRenderDataOrDefault(dev.simulated_team.simulated.content.blocks.handle.PlayerHoldingHandleRenderer.HOLDING_HANDLE,false))
            throw new AssertionError("Reused native render state retained a stale handle pose");
        System.out.println("Native avatar extraction, hanging animation and reused-state clearing verified");
    }
}
