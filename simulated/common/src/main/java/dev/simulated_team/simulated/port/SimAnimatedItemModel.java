package dev.simulated_team.simulated.port;

import java.util.*;
import java.util.function.Consumer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.*;
import net.minecraft.client.renderer.item.*;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.*;
import org.joml.*;

/** Native animated item model; captures animation once and submits real block-model geometry. */
public final class SimAnimatedItemModel implements ItemModel {
    private static final Vector3fc[] EXTENTS={new Vector3f(-2,-2,-2),new Vector3f(3,3,3)};
    // Used only by render callbacks; weak model keys release geometry after resource reloads.
    private static final Map<BlockStateModel,List<net.minecraft.client.resources.model.geometry.BakedQuad>> QUADS=new WeakHashMap<>();
    private static List<net.minecraft.client.resources.model.geometry.BakedQuad> quads(BlockStateModel model) {
        return QUADS.computeIfAbsent(model, selected -> {
            var parts=new ArrayList<BlockStateModelPart>();
            selected.collectParts(RandomSource.create(42L),parts);
            var result=new ArrayList<net.minecraft.client.resources.model.geometry.BakedQuad>();
            for(var part:parts) {
                result.addAll(part.getQuads(null));
                for(var face:Direction.values())result.addAll(part.getQuads(face));
            }
            return List.copyOf(result);
        });
    }
    private final SimAnimatedItemRenderer renderer;
    private final SimCustomItemModel base;
    private final ModelRenderProperties properties;
    private final Matrix4fc transform;
    private SimAnimatedItemModel(SimAnimatedItemRenderer renderer,SimCustomItemModel base,ModelRenderProperties properties,Matrix4fc transform){
        this.renderer=renderer;this.base=base;this.properties=properties;this.transform=new Matrix4f(transform);
    }
    @Override public void update(ItemStackRenderState output,ItemStack stack,ItemModelResolver resolver,ItemDisplayContext context,
            ClientLevel level,ItemOwner owner,int seed){
        var pose=new PoseStack();var parts=new SimItemParts(pose,base.original());
        renderer.render(stack,base,parts,context,pose,-1,0);
        var captured=new Captured(renderer,List.copyOf(parts.parts),parts.focus);
        var layer=output.newLayer();layer.setExtents(()->EXTENTS);layer.setLocalTransform(transform);
        layer.setupSpecialModel(RENDERER,captured);properties.applyToLayer(layer,context);
        if(stack.hasFoil())layer.setFoilType(ItemStackRenderState.FoilType.STANDARD);
        output.appendModelIdentityElement(this);output.appendModelIdentityElement(captured);output.setAnimated();
    }
    private record Captured(SimAnimatedItemRenderer renderer,List<SimItemParts.Part> parts,SimItemParts.Transform focus){}
    private static final SpecialModelRenderer<Captured> RENDERER=new SpecialModelRenderer<>(){
        @Override public Captured extractArgument(ItemStack stack){throw new IllegalStateException("Animated item arguments are captured by the native item model");}
        @Override public void getExtents(Consumer<Vector3fc> output){for(var point:EXTENTS)output.accept(point);}
        @Override public void submit(Captured captured,PoseStack root,SubmitNodeCollector output,int light,int overlay,boolean foil,int outline){
            for(var part:captured.parts){
                var pose=part.transform().apply(root);
                float determinant=pose.last().pose().determinant3x3();
                if(!Float.isFinite(determinant)||java.lang.Math.abs(determinant)<1e-12f)continue;
                int brightness=part.light()==-1?light:part.light();
                SubmitNodeCollector.CustomGeometryRenderer geometry=(matrix,vertices)->{
                    var instance=new com.mojang.blaze3d.vertex.QuadInstance();
                    instance.setLightCoords(brightness);instance.setOverlayCoords(overlay);
                    for(var quad:quads(part.model()))vertices.putBakedQuad(matrix,quad,instance);
                };
                output.submitCustomGeometry(pose,part.type(),geometry);
                if(foil&&part.base())output.submitCustomGeometry(pose,RenderTypes.glint(),geometry);
            }
            if(captured.focus!=null){
                var focused=captured.focus.apply(root);var point=focused.last().pose().transformPosition(new Vector3f());
                if(point.isFinite())captured.renderer.publishFocus(point,foundry.veil.port.NativeUniformState.projection());
            }
        }
    };
    private record Geometry(QuadCollection quads,Material.Baked particle) implements BlockStateModel,BlockStateModelPart{
        @Override public void collectParts(RandomSource random,List<BlockStateModelPart> output){output.add(this);}
        @Override public List<net.minecraft.client.resources.model.geometry.BakedQuad> getQuads(Direction face){return quads.getQuads(face);}
        @Override public boolean useAmbientOcclusion(){return true;}
        @Override public Material.Baked particleMaterial(){return particle;}
        @Override public int materialFlags(){return quads.materialFlags();}
    }
    public record Unbaked(Identifier base,String renderer) implements ItemModel.Unbaked{
        public static final MapCodec<Unbaked> MAP_CODEC=RecordCodecBuilder.mapCodec(instance->instance.group(
                Identifier.CODEC.fieldOf("base").forGetter(Unbaked::base),Codec.STRING.fieldOf("renderer").forGetter(Unbaked::renderer)).apply(instance,Unbaked::new));
        @Override public MapCodec<Unbaked> type(){return MAP_CODEC;}
        @Override public void resolveDependencies(ResolvableModel.Resolver resolver){resolver.markDependency(base);}
        @Override public ItemModel bake(ItemModel.BakingContext context,Matrix4fc transform){
            var baker=context.blockModelBaker();var model=baker.getModel(base);var textures=model.getTopTextureSlots();
            var properties=ModelRenderProperties.fromResolvedModel(baker,model,textures);
            var geometry=new Geometry(model.bakeTopGeometry(textures,baker,BlockModelRotation.IDENTITY),properties.particleMaterial());
            SimAnimatedItemRenderer implementation=switch(renderer){
                case "physics_staff"->new dev.simulated_team.simulated.content.physics_staff.PhysicsStaffItemRenderer();
                case "plunger_launcher"->new dev.simulated_team.simulated.content.items.plunger_launcher.PlungerLauncherItemRenderer();
                default->throw new IllegalArgumentException("Unknown animated item renderer "+renderer);
            };
            return new SimAnimatedItemModel(implementation,new SimCustomItemModel(geometry),properties,transform);
        }
    }
}
