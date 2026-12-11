package dev.simulated_team.simulated.port;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** Registry-based optional integration without linking another mod's implementation classes. */
public final class SimOptionalComponents {
    private SimOptionalComponents() { }

    public static @Nullable Integer integer(ItemStack stack, Identifier id) {
        var type = BuiltInRegistries.DATA_COMPONENT_TYPE.getValue(id);
        if (type == null) return null;
        Object value = stack.get(type);
        return value instanceof Integer coordinate ? coordinate : null;
    }

    public static Item requiredItem(Identifier id) {
        if (!BuiltInRegistries.ITEM.containsKey(id))
            throw new IllegalStateException("Installed optional integration did not register item " + id);
        return BuiltInRegistries.ITEM.getValue(id);
    }
}
