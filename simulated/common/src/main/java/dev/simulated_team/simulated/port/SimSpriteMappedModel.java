package dev.simulated_team.simulated.port;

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

/** Immutable native quad remapping; preserves multipart selection and authored local UVs. */
public final class SimSpriteMappedModel implements BlockStateModel {
    private final BlockStateModel source;
    private final UnaryOperator<TextureAtlasSprite> sprites;
    private final Map<BlockStateModelPart, BlockStateModelPart> parts = Collections.synchronizedMap(new IdentityHashMap<>());
    public SimSpriteMappedModel(BlockStateModel source, UnaryOperator<TextureAtlasSprite> sprites) {
        this.source = Objects.requireNonNull(source); this.sprites = Objects.requireNonNull(sprites);
    }
    @Override public void collectParts(RandomSource random, List<BlockStateModelPart> output) {
        var selected = new ArrayList<BlockStateModelPart>(); source.collectParts(random, selected); append(selected, output);
    }
    @Override public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> output) {
        var selected = new ArrayList<BlockStateModelPart>(); source.collectParts(level, pos, state, random, selected); append(selected, output);
    }
    private void append(List<BlockStateModelPart> selected, List<BlockStateModelPart> output) {
        for (var part : selected) output.add(parts.computeIfAbsent(part, MappedPart::new));
    }
    private TextureAtlasSprite sprite(TextureAtlasSprite original) {
        var replacement = sprites.apply(original); return replacement == null ? original : replacement;
    }
    private Material.Baked material(Material.Baked original) {
        var replacement = sprite(original.sprite()); return replacement == original.sprite() ? original : new Material.Baked(replacement, original.forceTranslucent());
    }
    @Override public Material.Baked particleMaterial() { return material(source.particleMaterial()); }
    @Override public Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) { return material(source.particleMaterial(level,pos,state)); }
    @Override public int materialFlags() { return source.materialFlags(); }
    @Override public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state) { return source.materialFlags(level,pos,state); }
    private BakedQuad map(BakedQuad quad) {
        var info = quad.materialInfo(); var original = info.sprite(); var replacement = sprite(original);
        if (original == replacement) return quad;
        long[] uv = new long[4];
        for (int vertex = 0; vertex < 4; vertex++) {
            float u = (UVPair.unpackU(quad.packedUV(vertex)) - original.getU0()) / (original.getU1() - original.getU0());
            float v = (UVPair.unpackV(quad.packedUV(vertex)) - original.getV0()) / (original.getV1() - original.getV0());
            uv[vertex] = UVPair.pack(replacement.getU0() + u * (replacement.getU1() - replacement.getU0()),
                    replacement.getV0() + v * (replacement.getV1() - replacement.getV0()));
        }
        var mapped = new BakedQuad.MaterialInfo(replacement, info.layer(), info.itemRenderType(), info.tintIndex(), info.shade(), info.lightEmission(), info.ambientOcclusion());
        return new BakedQuad(quad.position0(),quad.position1(),quad.position2(),quad.position3(),uv[0],uv[1],uv[2],uv[3],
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
                var quads = original.getQuads(face == 6 ? null : Direction.values()[face]).stream().map(SimSpriteMappedModel.this::map).toList();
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
