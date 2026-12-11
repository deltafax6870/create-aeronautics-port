package dev.eriksonn.aeronautics.api.levitite_blend_crystallization;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

public class CrystallizationWorldSaveData extends SavedData {
	public static final String ID = "aeronautics_levitite_data";
	
	Level level;
	
	public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
		ListTag list = new ListTag();
		LevititeCrystallizerManager.saveData(list, level);
		tag.put("Levitite Manager Data", list);
		
		return tag;
	}

	public static CrystallizationWorldSaveData load(ServerLevel level, CompoundTag tag, final HolderLookup.Provider registries) {
		CrystallizationWorldSaveData data = new CrystallizationWorldSaveData();
		data.level = level;

		LevititeCrystallizerManager.loadData(tag, level);

		return data;
	}

    public static final net.minecraft.world.level.saveddata.SavedDataType<CrystallizationWorldSaveData> TYPE =
            new net.minecraft.world.level.saveddata.SavedDataType<>(net.minecraft.resources.Identifier.parse("aeronautics:" + ID),
                    level -> dev.simulated_team.simulated.port.SimSavedDataMigration.load(java.util.Objects.requireNonNull(level), ID,
                            tag -> load(level, tag, level.registryAccess()), () -> fresh(level)),
                    level -> CompoundTag.CODEC.xmap(tag -> load(java.util.Objects.requireNonNull(level), tag, level.registryAccess()),
                            data -> data.save(new CompoundTag(), level.registryAccess())));
    private static CrystallizationWorldSaveData fresh(ServerLevel level) {
        var data = new CrystallizationWorldSaveData(); data.level = level; return data;
    }
    public static CrystallizationWorldSaveData get(ServerLevel level) {
        var data = level.getDataStorage().computeIfAbsent(TYPE); data.level = level; return data;
    }
}
