package portchecks.inventory;

import dev.simulated_team.simulated.multiloader.inventory.SingleSlotContainer;
import dev.simulated_team.simulated.multiloader.inventory.ItemInfoWrapper;
import dev.simulated_team.simulated.multiloader.inventory.neoforge.NativeContainerHandler;
import dev.simulated_team.simulated.multiloader.inventory.neoforge.NativeItemHandlerView;
import dev.simulated_team.simulated.multiloader.tanks.SingleTank;
import dev.simulated_team.simulated.multiloader.tanks.CFluidType;
import dev.simulated_team.simulated.multiloader.tanks.neoforge.SingleTankWrapper;
import dev.simulated_team.simulated.multiloader.energy.SingleBattery;
import dev.simulated_team.simulated.multiloader.energy.SingleBatteryWrapper;
import dev.simulated_team.simulated.content.blocks.docking_connector.DockingConnectorBattery;
import dev.simulated_team.simulated.content.blocks.docking_connector.DockingConnectorSoloInventory;
import dev.simulated_team.simulated.content.blocks.docking_connector.DockingConnectorDuoInventory;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

/** Exercises real production stores and NeoForge transactions in a disposable server. */
public final class TransferRuntimeChecks {
    private static int assertions;
    private static void check(boolean condition, String message) {
        assertions++;
        if (!condition) throw new AssertionError(message);
    }
    private static final class Store extends SingleSlotContainer {
        int notifications;
        Store() { super(64); }
        @Override public boolean canInsertItem(ItemInfoWrapper item) { return item.type() == Items.DIAMOND; }
        @Override public void setChanged() { notifications++; }
    }
    public static void verify(net.minecraft.core.RegistryAccess registries) {
        inventory(); routedInventory(); fluids(); energy(); blockItems(registries);
        System.out.println(assertions + " actual NeoForge transfer, rollback and block-item persistence assertions passed");
    }
    private static void inventory() {
        Store store = new Store();
        var handler = NativeContainerHandler.of(store);
        var diamond = ItemResource.of(Items.DIAMOND);
        check(handler == NativeContainerHandler.of(store), "Repeated capability views must share the journal");
        try (var root = Transaction.openRoot()) {
            check(handler.insert(0, diamond, 20, root) == 20, "Insert into transaction");
            check(handler.getAmountAsLong(0) == 20, "Native reads must see tentative writes");
            check(store.getItem(0).isEmpty() && store.notifications == 0, "Tentative writes must not notify the real container");
        }
        check(handler.getAmountAsLong(0) == 0 && store.notifications == 0, "Abort must discard tentative inventory and notifications");
        try (var root = Transaction.openRoot()) { handler.insert(0, diamond, 20, root); root.commit(); }
        check(store.getItem(0).getCount() == 20 && store.notifications > 0, "Root commit must publish changes");
        int notifications = store.notifications;
        try (var root = Transaction.openRoot()) {
            handler.insert(0, diamond, 10, root);
            try (var child = Transaction.open(root)) { handler.insert(0, diamond, 5, child); }
            check(handler.getAmountAsLong(0) == 30, "Nested abort must restore parent view");
            try (var child = Transaction.open(root)) { handler.extract(0, diamond, 3, child); child.commit(); }
            check(handler.getAmountAsLong(0) == 27, "Nested commit must merge into parent");
        }
        check(store.getItem(0).getCount() == 20 && store.notifications == notifications, "Parent abort must discard committed child changes");
        var legacy = new NativeItemHandlerView(handler);
        check(legacy.insertItem(0, new ItemStack(Items.DIAMOND, 5), true).isEmpty(), "Legacy simulation must report inserted amount");
        check(store.getItem(0).getCount() == 20, "Legacy simulation must roll back");
        try (var root = Transaction.openRoot()) {
            legacy.insertItem(0, new ItemStack(Items.DIAMOND, 5), false);
            check(handler.getAmountAsLong(0) == 25, "Legacy view must nest inside the current transaction");
        }
        check(store.getItem(0).getCount() == 20, "Parent rollback must also revert legacy-view operations");
        try (var root = Transaction.openRoot()) {
            check(handler.insert(0, ItemResource.of(Items.GOLD_INGOT), 1, root) == 0, "Container item filters must remain active");
            check(handler.insert(4, diamond, 1, root) == 0, "Stale indices must be tolerated");
            try { handler.insert(0, diamond, -1, root); throw new AssertionError("Negative insertion accepted"); }
            catch (IllegalArgumentException expected) { assertions++; }
        }
        ItemStack named = new ItemStack(Items.DIAMOND);
        named.set(DataComponents.CUSTOM_NAME, Component.literal("Different component"));
        try (var root = Transaction.openRoot()) {
            check(handler.insert(0, ItemResource.of(named), 1, root) == 0, "Different component sets must not merge");
        }
    }
    private static void routedInventory() {
        var ours = new DockingConnectorSoloInventory();
        var theirs = new DockingConnectorSoloInventory();
        ours.dock(); theirs.dock();
        ours.setItem(0, new ItemStack(Items.DIAMOND, 10));
        var duo = NativeContainerHandler.of(new DockingConnectorDuoInventory(ours, theirs));
        var direct = NativeContainerHandler.of(theirs);
        var diamond = ItemResource.of(Items.DIAMOND);
        try (var root = Transaction.openRoot()) {
            check(duo.insert(0, diamond, 8, root) == 8, "Dock insertion must reach the remote physical slot");
            check(direct.getAmountAsLong(0) == 8 && theirs.isEmpty(), "Direct and routed views must share tentative state");
            check(duo.insert(1, diamond, 1, root) == 0, "Dock output cannot accept insertion");
            check(duo.extract(0, diamond, 1, root) == 0, "Dock input cannot be extracted");
            check(duo.extract(1, diamond, 3, root) == 3, "Dock extraction must use the local slot");
        }
        check(theirs.isEmpty() && ours.getItem(0).getCount() == 10, "Both routed stores must roll back");
        try (var root = Transaction.openRoot()) {
            duo.insert(0, diamond, 8, root); duo.extract(1, diamond, 3, root); root.commit();
        }
        check(theirs.getItem(0).getCount() == 8 && ours.getItem(0).getCount() == 7, "Routed commit must update the correct physical stores");
    }
    private static void fluids() {
        SingleTank store = new SingleTank(1000);
        var handler = new SingleTankWrapper(store);
        var water = FluidResource.of(Fluids.WATER);
        try (var root = Transaction.openRoot()) {
            check(handler.insert(0, water, 200, root) == 200, "Insert real fluid resource");
            check(store.amount == 200, "Fluid mutation visible inside transaction");
        }
        check(store.amount == 0 && store.type.isBlank(), "Fluid rollback must restore type and amount");
        try (var root = Transaction.openRoot()) { handler.insert(0, water, 200, root); root.commit(); }
        try (var root = Transaction.openRoot()) {
            handler.extract(0, water, 50, root);
            try (var nested = Transaction.open(root)) { handler.extract(0, water, 10, nested); nested.commit(); }
        }
        check(store.amount == 200 && store.type.fluid() == Fluids.WATER, "Fluid nested commit must still roll back with parent");
        try (var root = Transaction.openRoot()) {
            check(handler.insert(0, FluidResource.of(Fluids.LAVA), 1, root) == 0, "Incompatible fluid cannot mix");
        }
        var name = DataComponentPatch.builder().set(DataComponents.CUSTOM_NAME, Component.literal("Tagged fluid")).build();
        var typed = new CFluidType(Fluids.WATER, name);
        check(CFluidType.read(typed.write()).equals(typed), "Fluid component data must survive NBT encoding");
        var loaded = new SingleTank(1000); loaded.read(store.write());
        check(loaded.amount == 200 && loaded.type.fluid() == Fluids.WATER, "Tank long amount and identity must survive saved data");
    }
    private static void energy() {
        var ours = new DockingConnectorBattery(1000, 100);
        var theirs = new DockingConnectorBattery(1000, 100);
        ours.connect(theirs); theirs.connect(ours);
        var routed = new SingleBatteryWrapper(ours);
        var direct = new SingleBatteryWrapper(theirs);
        try (var root = Transaction.openRoot()) {
            check(routed.insert(60, root) == 60 && theirs.getEnergy() == 60 && ours.getEnergy() == 0, "Energy insertion must route to the connected physical store");
            try (var child = Transaction.open(root)) { direct.extract(20, child); child.commit(); }
            check(theirs.getEnergy() == 40, "Nested extraction must share the receiver's journal");
        }
        check(theirs.getEnergy() == 0 && ours.getEnergy() == 0, "Parent rollback must restore routed and direct energy operations");
        try (var root = Transaction.openRoot()) { routed.insert(60, root); root.commit(); }
        check(theirs.getEnergy() == 60, "Energy commit must persist receiver state");
        ours.disconnect();
        try (var root = Transaction.openRoot()) { check(routed.insert(1, root) == 0, "Disconnected connectors must reject energy insertion"); }
    }
    private static final class FixtureChest extends net.minecraft.world.level.block.entity.ChestBlockEntity {
        int counter;
        FixtureChest() { super(net.minecraft.core.BlockPos.ZERO, net.minecraft.world.level.block.Blocks.CHEST.defaultBlockState()); }
        @Override protected void saveAdditional(net.minecraft.world.level.storage.ValueOutput output) {
            super.saveAdditional(output); output.putInt("FixtureCounter", counter);
        }
        @Override protected void loadAdditional(net.minecraft.world.level.storage.ValueInput input) {
            super.loadAdditional(input); counter = input.getIntOr("FixtureCounter", -1);
        }
    }
    private static void blockItems(net.minecraft.core.RegistryAccess registries) {
        var chest = new FixtureChest();
        var name = new ItemStack(Items.CHEST); name.set(DataComponents.CUSTOM_NAME, Component.literal("Native block item fixture"));
        chest.applyComponentsFromItemStack(name); chest.counter = 73; chest.setItem(0, new ItemStack(Items.DIAMOND, 12));
        var stack = new ItemStack(Items.CHEST);
        dev.simulated_team.simulated.port.SimBlockEntityItems.save(chest, stack, registries);
        var typed = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        check(typed != null && typed.type() == chest.getType() && typed.getUnsafe().getIntOr("FixtureCounter", 0) == 73,
                "Block item data must preserve custom fields with a real registered block entity type");
        check(stack.getHoverName().getString().equals("Native block item fixture"), "Native custom name components must survive item conversion");
        var wire = new net.minecraft.network.RegistryFriendlyByteBuf(io.netty.buffer.Unpooled.buffer(), registries);
        try {
            ItemStack.STREAM_CODEC.encode(wire, stack); var received = ItemStack.STREAM_CODEC.decode(wire);
            var restored = new FixtureChest();
            check(received.get(DataComponents.BLOCK_ENTITY_DATA).loadInto(restored, registries) && restored.counter == 73,
                    "Typed custom data must survive native item transport and reload");
            restored.applyComponentsFromItemStack(received);
            check(restored.getItem(0).is(Items.DIAMOND) && restored.getItem(0).getCount() == 12
                            && restored.getCustomName().getString().equals("Native block item fixture"),
                    "Container contents and custom name must restore through native component application");
        } finally { wire.release(); }
    }

}
