package portchecks.aeronautics.mixin;
import io.netty.channel.ChannelFuture;
import java.util.List;
import net.minecraft.server.network.ServerConnectionListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
/** Fixture-only discovery of the actual ephemeral loopback listener. */
@Mixin(ServerConnectionListener.class)
public interface ServerChannelsAccessor {
    @Accessor("channels") List<ChannelFuture> checks$listeningChannels();
}
