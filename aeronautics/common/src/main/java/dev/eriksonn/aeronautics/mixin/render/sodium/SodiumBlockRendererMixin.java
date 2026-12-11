package dev.eriksonn.aeronautics.mixin.render.sodium;
import dev.eriksonn.aeronautics.port.LevititeSodiumMeshes;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockRenderer;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.material.Material;
import net.caffeinemc.mods.sodium.client.render.model.MutableQuadViewImpl;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(BlockRenderer.class)
public abstract class SodiumBlockRendererMixin extends net.caffeinemc.mods.sodium.client.render.model.AbstractBlockRenderContext {
    @Unique private static final boolean AERONAUTICS_DIAGNOSTIC=Boolean.getBoolean("simulated.port.structureCheck");
    @Unique private boolean aeronautics$reported;
    @Inject(method="renderModel",at=@At("HEAD"))
    private void aeronautics$diagnoseModel(net.minecraft.client.renderer.block.dispatch.BlockStateModel model,
            net.minecraft.world.level.block.state.BlockState block,BlockPos position,BlockPos offset,CallbackInfo ci) {
        if(!AERONAUTICS_DIAGNOSTIC || aeronautics$reported
                || !block.is(dev.eriksonn.aeronautics.index.AeroBlocks.LEVITITE.get()))return;
        aeronautics$reported=true;
        var selected=new java.util.ArrayList<net.minecraft.client.renderer.block.dispatch.BlockStateModelPart>();
        model.collectParts(level,position,block,net.minecraft.util.RandomSource.create(),selected);
        long custom=selected.stream().flatMap(part->part.getQuads(net.minecraft.core.Direction.NORTH).stream())
                .filter(quad->quad.materialInfo().itemRenderType()==dev.eriksonn.aeronautics.index.client.AeroRenderTypes.levitite()).count();
        System.out.println("Sodium received mineral model="+model.getClass().getName()+", custom north quads="+custom);
    }
    @Inject(method = "bufferQuad", at = @At("HEAD"), cancellable = true)
    private void aeronautics$captureLayer(MutableQuadViewImpl quad, float[] brightness, Material material, CallbackInfo ci) {
        if (LevititeSodiumMeshes.capture(quad, brightness, pos)) ci.cancel();
    }
}
