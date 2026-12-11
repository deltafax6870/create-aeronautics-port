package dev.eriksonn.aeronautics.content.blocks.hot_air.balloon.map;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import dev.eriksonn.aeronautics.content.blocks.hot_air.balloon.Balloon;
import dev.eriksonn.aeronautics.content.blocks.hot_air.balloon.ServerBalloon;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class BalloonLevelSavedData extends SavedData {
    public static final String ID = "aeronautics_unloaded_balloons";
    public static Codec<List<SavedBalloon>> CODEC = Codec.list(SavedBalloon.CODEC);

    private Level level;

    private static BalloonLevelSavedData create(final ServerLevel level, final CompoundTag tag, final HolderLookup.Provider registries) {
        final BalloonLevelSavedData sd = fresh(level);

        if (tag.contains(ID)) {
            final DataResult<Pair<List<SavedBalloon>, Tag>> result = CODEC.decode(NbtOps.INSTANCE, dev.simulated_team.simulated.port.SimNbt.list(tag, ID, Tag.TAG_COMPOUND));

            final BalloonMap map = BalloonMap.MAP.get(level);
            result.ifSuccess(x -> map.getUnloadedBalloons().addAll(x.getFirst()));
        }
        return sd;
    }

    public static final net.minecraft.world.level.saveddata.SavedDataType<BalloonLevelSavedData> TYPE =
            new net.minecraft.world.level.saveddata.SavedDataType<>(net.minecraft.resources.Identifier.parse("aeronautics:" + ID),
                    level -> dev.simulated_team.simulated.port.SimSavedDataMigration.load(java.util.Objects.requireNonNull(level), ID,
                            tag -> create(level, tag, level.registryAccess()), () -> fresh(level)),
                    level -> CompoundTag.CODEC.xmap(tag -> create(java.util.Objects.requireNonNull(level), tag, level.registryAccess()),
                            data -> data.save(new CompoundTag(), level.registryAccess())));
    private static BalloonLevelSavedData fresh(ServerLevel level) {
        var data = new BalloonLevelSavedData(); data.level = level; return data;
    }
    public static BalloonLevelSavedData get(ServerLevel level) {
        var data = level.getDataStorage().computeIfAbsent(TYPE); data.level = level; return data;
    }

    public @NotNull CompoundTag save(final CompoundTag tag, final HolderLookup.@NotNull Provider provider) {
        final BalloonMap map = BalloonMap.MAP.get(this.level);
        final ObjectArrayList<SavedBalloon> list = new ObjectArrayList<>(map.getUnloadedBalloons());

        for (final Balloon balloon : map.getBalloons()) {
            list.add(BalloonMap.saveBalloon((ServerBalloon) balloon));
        }

        final DataResult<Tag> result = CODEC.encodeStart(NbtOps.INSTANCE, list);
        result.ifSuccess(data -> tag.put(ID, data));

        return tag;
    }
}
