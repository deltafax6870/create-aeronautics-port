package dev.simulated_team.simulated.port.data;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.criterion.*;
import net.minecraft.core.registries.*;
import net.minecraft.resources.*;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
public final class NativeRecipes {
    private NativeRecipes(){}
    public static Criterion<InventoryChangeTrigger.TriggerInstance> has(ItemLike item){return InventoryChangeTrigger.TriggerInstance.hasItems(item);}
    public static Criterion<InventoryChangeTrigger.TriggerInstance> has(TagKey<Item> tag){return InventoryChangeTrigger.TriggerInstance.hasItems(ItemPredicate.Builder.item().of(BuiltInRegistries.ITEM,tag).build());}
    public static ResourceKey<Recipe<?>> key(Identifier id){return ResourceKey.create(Registries.RECIPE,id);}
}
