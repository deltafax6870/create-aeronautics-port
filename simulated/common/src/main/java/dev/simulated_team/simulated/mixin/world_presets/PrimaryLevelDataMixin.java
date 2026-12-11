package dev.simulated_team.simulated.mixin.world_presets;

import com.mojang.serialization.Dynamic;
import com.mojang.serialization.Lifecycle;
import dev.simulated_team.simulated.mixin_interface.PrimaryLevelDataExtension;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.storage.PrimaryLevelData;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.UUID;

@Mixin(PrimaryLevelData.class)
public class PrimaryLevelDataMixin implements PrimaryLevelDataExtension {
    @Unique private static final String PRESET_KEY = "simulated:world_preset";
    @Unique private static final String END_FIGHT_PENDING_KEY = "simulated:end_sea_fight_pending";
    @Unique private Identifier simulated$worldPresetKey = WorldPresets.NORMAL.identifier();
    @Unique private boolean simulated$endSeaFightPending;

    @Inject(method = "parse", at = @At("RETURN"))
    private static <T> void simulated$parse(Dynamic<T> input, LevelSettings settings,
            PrimaryLevelData.SpecialWorldProperty property, Lifecycle lifecycle,
            CallbackInfoReturnable<PrimaryLevelData> callback) {
        var state = (PrimaryLevelDataExtension) callback.getReturnValue();
        input.get(PRESET_KEY).asString().result().flatMap(value -> java.util.Optional.ofNullable(Identifier.tryParse(value))).ifPresent(state::setPreset);
        state.setEndSeaFightPending(input.get(END_FIGHT_PENDING_KEY).asBoolean(false));
    }

    @Inject(method = "setTagData", at = @At("TAIL"))
    private void simulated$setTagData(CompoundTag tag, @Nullable UUID player, CallbackInfo callback) {
        tag.putString(PRESET_KEY, getPreset().toString());
        tag.putBoolean(END_FIGHT_PENDING_KEY, isEndSeaFightPending());
    }
    @Override public Identifier getPreset() { return simulated$worldPresetKey; }
    @Override public void setPreset(Identifier identifier) { simulated$worldPresetKey = identifier; }
    @Override public boolean isEndSeaFightPending() { return simulated$endSeaFightPending; }
    @Override public void setEndSeaFightPending(boolean pending) { simulated$endSeaFightPending = pending; }
}
