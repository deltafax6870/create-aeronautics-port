package dev.simulated_team.simulated.port;

import java.util.function.Supplier;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.api.client.render.CachedBuffers;
import net.createmod.catnip.api.client.render.SuperBufferFactory;
import net.createmod.catnip.api.client.render.SuperByteBufferCache;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/** Partial model cache using native block model parts and buffer factories. */
public final class SimPartials {
    private record Key(PartialModel model, BlockState state, Direction facing, int kind) {}
    private static final SuperByteBufferCache.Compartment<Key> CACHE = new SuperByteBufferCache.Compartment<>();
    static { SuperByteBufferCache.getInstance().registerCompartment(CACHE); }
    private SimPartials() {}
    private static SimBuffer get(PartialModel model, BlockState state, Direction facing, int kind, Supplier<PoseStack> transform) {
        return SimBuffer.wrap(SuperByteBufferCache.getInstance().get(CACHE, new Key(model, state, facing, kind),
            () -> SuperBufferFactory.getInstance().createForBlock(model.get(), state, transform.get())));
    }
    public static SimBuffer partial(PartialModel model, BlockState state) {
        return get(model, state, null, 0, PoseStack::new);
    }
    public static SimBuffer partialFacing(PartialModel model, BlockState state) {
        return partialFacing(model, state, state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING));
    }
    public static SimBuffer partialFacing(PartialModel model, BlockState state, Direction facing) {
        return get(model, state, facing, 1, CachedBuffers.rotateToFace(facing));
    }
    public static SimBuffer partialFacingVertical(PartialModel model, BlockState state, Direction facing) {
        return get(model, state, facing, 2, CachedBuffers.rotateToFaceVertical(facing));
    }
    public static SimBuffer partialDirectional(PartialModel model, BlockState state, Direction facing, Supplier<PoseStack> transform) {
        return get(model, state, facing, 3, transform);
    }
}
