package portchecks.inventory;
import dev.simulated_team.simulated.mixin.accessor.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
public final class AccessorRuntimeChecks {
    private static int checks;
    private static void check(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
    public static void verify(MinecraftServer server){
        var level=server.overworld();
        check(level instanceof ServerLevelStorageAccessor,"Assembly access must be injected into the actual server level");
        var manager=((ServerLevelStorageAccessor)level).simulated$entityManager();
        check(manager!=null,"Actual entity section manager is accessible");
        check(((EntitySectionManagerStorageAccessor)manager).simulated$sections()!=null,"Actual section storage is accessible");
        var frame=EntityType.ITEM_FRAME.create(level,EntitySpawnReason.COMMAND);
        check(frame!=null,"Real hanging entity factory creates the fixture");
        check(((EntityLevelCallbackAccessor)frame).simulated$levelCallback()!=null,"Actual entity callback field has a valid native value");
        ((HangingBoundsInvoker)frame).simulated$recalculateBounds();
        var bounds=frame.getBoundingBox();
        check(Double.isFinite(bounds.minX)&&Double.isFinite(bounds.maxY)&&Double.isFinite(bounds.maxZ),"Native hanging bounding-box invoker executes");
        check(ServerMovementCountersAccessor.class.isAssignableFrom(net.minecraft.server.network.ServerGamePacketListenerImpl.class),"Rope movement counter accessors are applied to the real packet listener");
        System.out.println(checks+" native assembly, hanging entity and movement accessor assertions passed");
    }
}
