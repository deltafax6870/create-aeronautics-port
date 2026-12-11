package dev.simulated_team.simulated.multiloader.tanks.neoforge;

import dev.simulated_team.simulated.multiloader.tanks.CFluidType;
import dev.simulated_team.simulated.multiloader.tanks.SingleTank;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.NotNull;

public class SingleTankWrapper extends FluidTank implements net.neoforged.neoforge.transfer.ResourceHandler<net.neoforged.neoforge.transfer.fluid.FluidResource> {
    private final SingleTank tank;

    public SingleTankWrapper(final SingleTank tank) {
        super((int) tank.capacity);
        this.tank = tank;
    }

    public static FluidStack fromCType(final CFluidType type, final int amount) {
        return new FluidStack(type.fluid().builtInRegistryHolder(), amount, type.data());
    }

    public static CFluidType toCType(final FluidStack stack) {
        return new CFluidType(stack.getFluid(), stack.getComponentsPatch());
    }

    @Override
    public int fill(final FluidStack resource, final FluidAction action) {
        return (int) this.tank.insert(toCType(resource), resource.getAmount(), action.simulate());
    }

    @Override
    public @NotNull FluidStack drain(final int maxDrain, final FluidAction action) {
        return fromCType(this.tank.type, (int) this.tank.extract(this.tank.type, maxDrain, action.simulate()));
    }

    @Override
    public @NotNull FluidStack getFluid() {
        return fromCType(this.tank.type, (int) this.tank.amount);
    }
    @Override public int size() { return 1; }
    @Override public net.neoforged.neoforge.transfer.fluid.FluidResource getResource(int index) {
        return index == 0 && tank.amount > 0 ? net.neoforged.neoforge.transfer.fluid.FluidResource.of(tank.type.fluid(), tank.type.data())
                : net.neoforged.neoforge.transfer.fluid.FluidResource.EMPTY;
    }
    @Override public long getAmountAsLong(int index) { return index == 0 ? tank.amount : 0; }
    @Override public long getCapacityAsLong(int index, net.neoforged.neoforge.transfer.fluid.FluidResource resource) { return index == 0 ? tank.capacity : 0; }
    @Override public boolean isValid(int index, net.neoforged.neoforge.transfer.fluid.FluidResource resource) { return index == 0 && !resource.isEmpty(); }
    @Override public int insert(int index, net.neoforged.neoforge.transfer.fluid.FluidResource resource, int amount, net.neoforged.neoforge.transfer.transaction.TransactionContext transaction) {
        net.neoforged.neoforge.transfer.TransferPreconditions.checkNonNegative(amount);
        if (resource.isEmpty()) throw new IllegalArgumentException("Cannot insert an empty fluid resource");
        var destination = tank.insertionStorage();
        if (index != 0 || amount == 0 || destination == null) return 0;
        return (int)tank.insert(toCType(resource.toStack(1)), amount, false,
                () -> dev.simulated_team.simulated.port.SimTransferJournals.tank(destination, transaction));
    }
    @Override public int extract(int index, net.neoforged.neoforge.transfer.fluid.FluidResource resource, int amount, net.neoforged.neoforge.transfer.transaction.TransactionContext transaction) {
        net.neoforged.neoforge.transfer.TransferPreconditions.checkNonNegative(amount);
        if (resource.isEmpty()) throw new IllegalArgumentException("Cannot extract an empty fluid resource");
        if (index != 0 || amount == 0) return 0;
        return (int)tank.extract(toCType(resource.toStack(1)), amount, false,
                () -> dev.simulated_team.simulated.port.SimTransferJournals.tank(tank, transaction));
    }

}
