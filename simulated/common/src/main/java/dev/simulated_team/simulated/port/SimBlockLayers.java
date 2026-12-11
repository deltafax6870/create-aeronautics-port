package dev.simulated_team.simulated.port;

import com.tterrag.registrate.util.nullness.NonNullConsumer;
import net.minecraft.world.level.block.Block;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

/** Common registration metadata; client model types are isolated in the client listener. */
public final class SimBlockLayers {
    private static final Set<Block> CUTOUT = Collections.synchronizedSet(Collections.newSetFromMap(new IdentityHashMap<>()));
    private SimBlockLayers() {}
    public static <T extends Block> NonNullConsumer<T> cutout() { return CUTOUT::add; }
    public static boolean isCutout(Block block) { return CUTOUT.contains(block); }
}
