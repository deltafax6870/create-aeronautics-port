package dev.simulated_team.simulated.neoforge.mixin.self_mixins;

import dev.simulated_team.simulated.content.entities.honey_glue.HoneyGlueEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.neoforged.neoforge.entity.IEntityWithComplexSpawn;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(HoneyGlueEntity.class)
public abstract class HoneyGlueEntityMixin implements IEntityWithComplexSpawn {

    @Shadow
    public abstract void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput tag);

    @Shadow
    public abstract void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput tag);

    @Override
    public void writeSpawnData(final RegistryFriendlyByteBuf registryFriendlyByteBuf) {
        final var output = net.minecraft.world.level.storage.TagValueOutput.createWithContext(net.minecraft.util.ProblemReporter.DISCARDING, registryFriendlyByteBuf.registryAccess());
        this.addAdditionalSaveData(output);
        registryFriendlyByteBuf.writeNbt(output.buildResult());
    }

    @Override
    public void readSpawnData(final RegistryFriendlyByteBuf registryFriendlyByteBuf) {
        this.readAdditionalSaveData(net.minecraft.world.level.storage.TagValueInput.create(net.minecraft.util.ProblemReporter.DISCARDING, registryFriendlyByteBuf.registryAccess(), java.util.Objects.requireNonNull(registryFriendlyByteBuf.readNbt(), "Missing entity spawn data")));
    }
    
}
