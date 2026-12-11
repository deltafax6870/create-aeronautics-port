package dev.simulated_team.simulated.port;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.Level;

/** Native item model resolution and deferred submission inside migrated block entity renderers. */
public final class SimNativeItems {
    private SimNativeItems() {}
    public static ItemStackRenderState extract(ItemStack stack,ItemDisplayContext context,Level level,int seed){
        var state=new ItemStackRenderState();
        Minecraft.getInstance().getItemModelResolver().updateForTopItem(state,stack,context,level,null,seed);
        return state;
    }
    public static boolean isThreeDimensional(ItemStackRenderState state){
        // The native dropped-item renderer uses the same geometry-depth boundary.
        return state.getModelBoundingBox().getZsize() > .0625;
    }
    public static void render(ItemStack stack,ItemDisplayContext context,int light,int overlay,PoseStack pose,
            MultiBufferSource buffers,Level level,int seed){
        render(extract(stack,context,level,seed),light,overlay,pose,buffers);
    }
    public static void render(ItemStackRenderState state,int light,int overlay,PoseStack pose,MultiBufferSource buffers){
        captured(buffers).enqueue(pose,(frozen,output)->state.submit(frozen,output,light,overlay,0));
    }
    public static void filtering(com.simibubi.create.foundation.blockEntity.SmartBlockEntity entity,PoseStack pose,MultiBufferSource buffers,int light){
        captured(buffers).enqueue(pose,(frozen,output)->com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringRenderer.submitOnBlockEntity(entity,frozen,output,light));
    }
    private static CapturedRenderBuffers captured(MultiBufferSource buffers){
        if(buffers instanceof CapturedRenderBuffers captured)return captured;
        throw new IllegalStateException("Native item submission requires the migrated renderer's captured buffer context");
    }
}
