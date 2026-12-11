package dev.eriksonn.aeronautics.content.items;

import com.simibubi.create.content.equipment.goggles.GogglesItem;
import dev.eriksonn.aeronautics.index.AeroArmorMaterials;
import dev.eriksonn.aeronautics.index.AeroItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.Equippable;

public class AviatorsGogglesItem extends Item {
    public static final ArmorType TYPE = ArmorType.HELMET;

    public AviatorsGogglesItem(final Properties properties) {
        // Upstream defines no durability; retain that while supplying native armor/equipment components.
        super(properties.stacksTo(1).attributes(AeroArmorMaterials.AVIATORS_GOGGLES.createAttributes(TYPE))
            .enchantable(AeroArmorMaterials.AVIATORS_GOGGLES.enchantmentValue())
            .repairable(AeroArmorMaterials.AVIATORS_GOGGLES.repairIngredient())
            .component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.HEAD)
                .setEquipSound(AeroArmorMaterials.AVIATORS_GOGGLES.equipSound())
                .setAsset(AeroArmorMaterials.AVIATORS_GOGGLES.assetId()).build()));
        GogglesItem.addIsWearingPredicate(player -> AeroItems.AVIATORS_GOGGLES.isIn(player.getItemBySlot(EquipmentSlot.HEAD)));
    }
}
