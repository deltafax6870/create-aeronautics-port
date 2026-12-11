package dev.eriksonn.aeronautics.index;

import java.util.Map;
import dev.eriksonn.aeronautics.Aeronautics;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;

/** Armor materials are component inputs rather than registry entries in the target game. */
public final class AeroArmorMaterials {
    public static final ArmorMaterial AVIATORS_GOGGLES = new ArmorMaterial(
        0, Map.of(ArmorType.HELMET, 1), 15, SoundEvents.ARMOR_EQUIP_LEATHER, 0, 0,
        AeroTags.ItemTags.LEATHERS, ResourceKey.create(EquipmentAssets.ROOT_ID, Aeronautics.path("aviators_goggles")));
    private AeroArmorMaterials() {}
    public static void init() {}
}
