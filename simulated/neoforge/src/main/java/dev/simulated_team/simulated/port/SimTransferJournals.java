package dev.simulated_team.simulated.port;

import com.google.common.collect.MapMaker;
import dev.simulated_team.simulated.multiloader.energy.SingleBattery;
import dev.simulated_team.simulated.multiloader.tanks.CFluidType;
import dev.simulated_team.simulated.multiloader.tanks.SingleTank;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import java.util.Map;

/** Journals belong to physical stores, so both sides of routed transfers share rollback state. */
public final class SimTransferJournals {
    private SimTransferJournals() { }
    private static final Map<SingleTank, TankJournal> TANKS = new MapMaker().weakKeys().weakValues().makeMap();
    private static final Map<SingleBattery, BatteryJournal> BATTERIES = new MapMaker().weakKeys().weakValues().makeMap();
    public static void tank(SingleTank tank, TransactionContext transaction) {
        TANKS.computeIfAbsent(tank, TankJournal::new).updateSnapshots(transaction);
    }
    public static void battery(SingleBattery battery, TransactionContext transaction) {
        BATTERIES.computeIfAbsent(battery, BatteryJournal::new).updateSnapshots(transaction);
    }
    private record TankState(CFluidType type, long amount) { }
    private static final class TankJournal extends SnapshotJournal<TankState> {
        private final SingleTank tank;
        TankJournal(SingleTank tank) { this.tank = tank; }
        @Override protected TankState createSnapshot() { return new TankState(tank.type, tank.amount); }
        @Override protected void revertToSnapshot(TankState state) { tank.type = state.type; tank.amount = state.amount; }
    }
    private static final class BatteryJournal extends SnapshotJournal<Integer> {
        private final SingleBattery battery;
        BatteryJournal(SingleBattery battery) { this.battery = battery; }
        @Override protected Integer createSnapshot() { return battery.getEnergy(); }
        @Override protected void revertToSnapshot(Integer amount) { battery.setEnergy(amount); }
    }
}
