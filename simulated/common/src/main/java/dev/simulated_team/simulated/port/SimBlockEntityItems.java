package dev.simulated_team.simulated.port;

import net.minecraft.core.HolderLookup;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.TagValueOutput;

/** Writes custom block data and native item components without duplicating component-owned fields. */
public final class SimBlockEntityItems {
    private SimBlockEntityItems() {}
    public static void save(BlockEntity entity, ItemStack stack, HolderLookup.Provider registries) {
        var output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
        entity.saveCustomOnly(output);
        entity.removeComponentsFromTag(output);
        stack.applyComponents(entity.collectComponents());
        BlockItem.setBlockEntityData(stack, entity.getType(), output);
    }
}
