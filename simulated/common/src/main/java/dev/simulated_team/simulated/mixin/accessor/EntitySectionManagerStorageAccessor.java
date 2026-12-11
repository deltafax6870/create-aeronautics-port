package dev.simulated_team.simulated.mixin.accessor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntitySectionStorage;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(PersistentEntitySectionManager.class)
public interface EntitySectionManagerStorageAccessor {
    @Accessor("sectionStorage") EntitySectionStorage<Entity> simulated$sections();
}
