package dev.eriksonn.aeronautics.port;

import java.util.*;
import java.util.function.UnaryOperator;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TriState;
import net.minecraft.world.level.block.state.BlockState;

/** Native terrain layer override preserving authored geometry, tint, normals and multipart selection. */
public final class LevititeModel implements BlockStateModel {
    private final BlockStateModel source;

    private final Map<BlockStateModelPart, BlockStateModelPart> parts = Collections.synchronizedMap(new IdentityHashMap<>());
    public LevititeModel(BlockStateModel source) {
        this.source = Objects.requireNonNull(source);
    }
    public BlockStateModel base() { return source; }
    @Override public void collectParts(RandomSource random, List<BlockStateModelPart> output) {
        var selected = new ArrayList<BlockStateModelPart>(); source.collectParts(random, selected); append(selected, output);
    }
    @Override public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> output) {
        var selected = new ArrayList<BlockStateModelPart>(); source.collectParts(level, pos, state, random, selected); append(selected, output);
    }
    private void append(List<BlockStateModelPart> selected, List<BlockStateModelPart> output) {
        for (var part : selected) output.add(parts.computeIfAbsent(part, MappedPart::new));
    }
    private Material.Baked material(Material.Baked original) { return original; }
    @Override public Material.Baked particleMaterial() { return material(source.particleMaterial()); }
    @Override public Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) { return material(source.particleMaterial(level,pos,state)); }
    @Override public int materialFlags() { return source.materialFlags(); }
    @Override public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state) { return source.materialFlags(level,pos,state); }
    private BakedQuad map(BakedQuad quad, net.minecraft.client.renderer.rendertype.RenderType type) {
        var info = quad.materialInfo();
        var mapped = new BakedQuad.MaterialInfo(info.sprite(), info.layer(), type,
                info.tintIndex(), info.shade(), info.lightEmission(), info.ambientOcclusion());
        return new BakedQuad(quad.position0(),quad.position1(),quad.position2(),quad.position3(),
                quad.packedUV(0),quad.packedUV(1),quad.packedUV(2),quad.packedUV(3),
                quad.direction(),mapped,quad.bakedNormals(),quad.bakedColors());
    }
    private final class MappedPart implements BlockStateModelPart {
        private final BlockStateModelPart original;
        private final List<List<BakedQuad>> faces;
        private final int flags;
        MappedPart(BlockStateModelPart original) {
            this.original = original;
            var lists = new ArrayList<List<BakedQuad>>(7); int union = 0;
            for (int face = 0; face < 7; face++) {
                var quads = new ArrayList<BakedQuad>();
                for (var quad : original.getQuads(face == 6 ? null : Direction.values()[face])) {
                    quads.add(quad);
                    quads.add(map(quad, dev.eriksonn.aeronautics.index.client.AeroRenderTypes.levitite()));
                    quads.add(map(quad, dev.eriksonn.aeronautics.index.client.AeroRenderTypes.levititeGhosts()));
                }
                lists.add(quads); for (var quad : quads) union |= quad.materialInfo().flags();
            }
            faces = List.copyOf(lists); flags = union;
        }
        @Override public List<BakedQuad> getQuads(Direction face) { return faces.get(face == null ? 6 : face.ordinal()); }
        @Override public boolean useAmbientOcclusion() { return original.useAmbientOcclusion(); }
        @Override public TriState ambientOcclusion() { return original.ambientOcclusion(); }
        @Override public Material.Baked particleMaterial() { return material(original.particleMaterial()); }
        @Override public int materialFlags() { return flags; }
    }
}
