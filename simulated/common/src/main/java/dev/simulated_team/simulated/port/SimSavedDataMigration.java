package dev.simulated_team.simulated.port;

import java.util.function.Function;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.dimension.DimensionType;

/** Read legacy unnamespaced per-dimension saved data once, retaining the source for recovery. */
public final class SimSavedDataMigration {
    private SimSavedDataMigration() {}
    public static <T extends SavedData> T load(ServerLevel level, String id, Function<CompoundTag,T> decoder, java.util.function.Supplier<T> fresh) {
        var folder = DimensionType.getStorageFolder(level.dimension(), level.getServer().getWorldPath(LevelResource.ROOT));
        var source = folder.resolve("data").resolve(id + ".dat");
        if (!java.nio.file.Files.isRegularFile(source)) return fresh.get();
        try {
            var root = NbtIo.readCompressed(source, NbtAccounter.create(64L * 1024 * 1024));
            T result = decoder.apply(root.getCompoundOrEmpty("data"));
            result.setDirty(); return result;
        } catch (java.io.IOException failure) { throw new IllegalStateException("Unable to migrate saved data " + id, failure); }
    }
}
