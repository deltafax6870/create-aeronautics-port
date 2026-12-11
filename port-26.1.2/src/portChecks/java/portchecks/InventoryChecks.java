package portchecks;

import dev.simulated_team.simulated.multiloader.inventory.MultiSlotContainer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Exercise production slots through the native container API and saved inventory format. */
public final class InventoryChecks {
    private static final class Inventory extends MultiSlotContainer {
        Inventory() { super(3); }
        @Override public void setChanged() {}
        @Override public boolean stillValid(Player player) { return true; }
    }
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
    // Invoke from a bootstrapped NeoForge test server, never a plain Java process.
    public static void verify(net.minecraft.core.HolderLookup.Provider registries) {
        var inventory = new Inventory();
        Container nativeContainer = inventory;
        check(nativeContainer.getSlot(-1) == null && nativeContainer.getSlot(3) == null, "Invalid native slots must be absent");
        check(nativeContainer.getSlot(1).set(new ItemStack(Items.STONE, 17)), "Native slot write must succeed");
        check(inventory.storedItemCount == 17 && inventory.getPopulatedSlots().size() == 1, "Native slot writes must update inventory indexes");
        var saved = inventory.write(registries);
        var restored = new Inventory();
        restored.read(registries, saved);
        check(restored.getItem(1).is(Items.STONE) && restored.getItem(1).getCount() == 17, "Stack codec must preserve saved items and counts");
        check(restored.storedItemCount == 17 && restored.getPopulatedSlots().size() == 1, "Reload must rebuild populated slots without empty slots");
        var originalSlot = inventory.getSlot(1);
        inventory.clearContent();
        check(inventory.storedItemCount == 0 && inventory.isEmpty(), "Clearing must reset inventory accounting");
        check(inventory.getSlot(1) == originalSlot, "Clearing must preserve writable slot identity");
        check(nativeContainer.getSlot(1).set(new ItemStack(Items.DIRT, 4)) && inventory.storedItemCount == 4, "Cleared slots must remain writable");
        System.out.println("Inventory compatibility checks passed");
    }
}
