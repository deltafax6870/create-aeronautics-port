package dev.simulated_team.simulated.port;
import net.createmod.catnip.api.client.animation.AnimationTickHolder;
import net.minecraft.world.level.Level;
/** Preserves the explicit world's clock for virtual/Ponder scenes as well as normal worlds. */
public final class SimAnimation {
    private SimAnimation(){}
    public static float renderTime(Level level){return level==null?AnimationTickHolder.getRenderTime():(float)level.getGameTime()+AnimationTickHolder.getPartialTicks();}
}
