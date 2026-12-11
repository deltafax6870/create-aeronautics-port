package dev.simulated_team.simulated.service;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;

public interface SimItemService {

    SimItemService INSTANCE = ServiceUtil.load(SimItemService.class);

    static DyeColor getDyeColor(final ItemStack itemStack) {
        return itemStack.getItem() instanceof DyeItem ? itemStack.get(net.minecraft.core.component.DataComponents.DYE) : null;
    }

    int getBurnTime(final ItemStack stack, final net.minecraft.world.level.Level level);

    int getSuperheatedBurnTime(final ItemStack stack);
}
