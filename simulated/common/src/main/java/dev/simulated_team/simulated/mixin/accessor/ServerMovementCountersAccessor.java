package dev.simulated_team.simulated.mixin.accessor;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(ServerGamePacketListenerImpl.class)
public interface ServerMovementCountersAccessor {
    @Accessor("aboveGroundTickCount") void simulated$aboveGroundTicks(int value);
    @Accessor("aboveGroundVehicleTickCount") void simulated$aboveGroundVehicleTicks(int value);
}
