package dev.simulated_team.simulated.port;

import java.util.*;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.TextureAtlas;
import org.joml.*;

/** Captured native partial-model poses, including world-aligned parts in first-person hands. */
public final class SimItemParts {
    final List<Part> parts=new ArrayList<>();
    final PoseStack pose;
    final BlockStateModel base;
    Transform focus;
    private Matrix4f alignmentBasis;
    private Quaternionf alignment;
    SimItemParts(PoseStack pose,BlockStateModel base){this.pose=pose;this.base=base;}
    public void render(BlockStateModel model,int light){render(model,Sheets.cutoutBlockItemSheet(),light);}
    public void render(BlockStateModel model,RenderType type,int light){
        if(model==base&&model.particleMaterial().sprite().atlasLocation().equals(TextureAtlas.LOCATION_ITEMS))type=Sheets.cutoutItemSheet();
        parts.add(new Part(model,type,transform(),light,model==base));
    }
    public void alignToWorld(Quaternionfc orientation){alignmentBasis=new Matrix4f(pose.last().pose());alignment=new Quaternionf(orientation);}
    public void captureFocus(){focus=transform();}
    private Transform transform(){return new Transform(new Matrix4f(pose.last().pose()),alignmentBasis==null?null:new Matrix4f(alignmentBasis),alignment==null?null:new Quaternionf(alignment));}
    record Part(BlockStateModel model,RenderType type,Transform transform,int light,boolean base){}
    record Transform(Matrix4f local,Matrix4f alignmentBasis,Quaternionf alignment){
        PoseStack apply(PoseStack root){
            var result=new PoseStack();result.last().set(root.last());
            if(alignmentBasis==null){result.mulPose(local);return result;}
            result.mulPose(alignmentBasis);
            if (java.lang.Math.abs(result.last().pose().determinant3x3()) < 1e-12f) return result;
            var inverseRotation=new Matrix4f(result.last().pose()).m30(0).m31(0).m32(0).invert().rotate(alignment);
            result.mulPose(inverseRotation);
            result.mulPose(new Matrix4f(alignmentBasis).invert().mul(local));
            return result;
        }
    }
}
