package dev.simulated_team.simulated.multiloader.energy;

import net.neoforged.neoforge.energy.IEnergyStorage;

public class SingleBatteryWrapper implements IEnergyStorage, net.neoforged.neoforge.transfer.energy.EnergyHandler {
    private final SingleBattery battery;
    public SingleBatteryWrapper(final SingleBattery battery) {
        this.battery = battery;
    }

    @Override
    public int receiveEnergy(final int toReceive, final boolean simulate) {
        return this.battery.receiveEnergy(toReceive, simulate);
    }

    @Override
    public int extractEnergy(final int toExtract, final boolean simulate) {
        return this.battery.extractEnergy(toExtract, simulate);
    }

    @Override
    public int getEnergyStored() {
        return this.battery.getEnergy();
    }

    @Override
    public int getMaxEnergyStored() {
        return this.battery.maxEnergy;
    }

    @Override
    public boolean canExtract() {
        return this.battery.canExtract();
    }

    @Override
    public boolean canReceive() {
        return this.battery.canReceive();
    }
    @Override public long getAmountAsLong() { return battery.getEnergy(); }
    @Override public long getCapacityAsLong() { return battery.maxEnergy; }
    @Override public int insert(int amount, net.neoforged.neoforge.transfer.transaction.TransactionContext transaction) {
        net.neoforged.neoforge.transfer.TransferPreconditions.checkNonNegative(amount);
        var destination = battery.insertionStorage();
        if (amount == 0 || destination == null || !battery.canReceive()) return 0;
        dev.simulated_team.simulated.port.SimTransferJournals.battery(destination, transaction);
        return battery.receiveEnergy(amount, false);
    }
    @Override public int extract(int amount, net.neoforged.neoforge.transfer.transaction.TransactionContext transaction) {
        net.neoforged.neoforge.transfer.TransferPreconditions.checkNonNegative(amount);
        if (amount == 0 || !battery.canExtract()) return 0;
        dev.simulated_team.simulated.port.SimTransferJournals.battery(battery, transaction);
        return battery.extractEnergy(amount, false);
    }

}
