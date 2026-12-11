package dev.simulated_team.simulated.gametest;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import dev.simulated_team.simulated.util.extra_kinetics.ExtraKinetics;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestAssertPosException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.ToDoubleBiFunction;
import java.util.function.ToDoubleFunction;

public final class SimulatedGameTestHelper {
    private SimulatedGameTestHelper() {}
    public static <T extends BlockEntity> void assertExtraKinetics(GameTestHelper helper, BlockPos pos, Class<T> type,
            BiPredicate<T,KineticBlockEntity> predicate, BiFunction<T,KineticBlockEntity,String> message) {
        T blockEntity=helper.getBlockEntity(pos,type);
        if (!(blockEntity instanceof ExtraKinetics extra)) {
            throw new GameTestAssertPosException(Component.literal("Expected extra kinetics on block entity"),helper.absolutePos(pos),pos,Math.toIntExact(helper.getTick()));
        }
        var extraEntity=extra.getExtraKinetics();
        if(!predicate.test(blockEntity,extraEntity)) {
            throw new GameTestAssertPosException(Component.literal(message.apply(blockEntity,extraEntity)),helper.absolutePos(pos),pos,Math.toIntExact(helper.getTick()));
        }
    }
    public static <T extends KineticBlockEntity> void assertKineticsSpeed(GameTestHelper helper,BlockPos pos,Class<T> type,ToDoubleFunction<T> speed,double delta) {
        helper.assertBlockEntityData(pos,type,be->Math.abs(Math.abs(be.getSpeed())-Math.abs(speed.applyAsDouble(be)))<delta,()-> {
            T be=helper.getBlockEntity(pos,type);
            return Component.literal("Expected %.2f speed, got %.2f".formatted(Math.abs(speed.applyAsDouble(be)),Math.abs(be.getSpeed())));
        });
    }
    public static <T extends KineticBlockEntity> void assertKineticsSpeed(GameTestHelper helper,BlockPos pos,Class<T> type,ToDoubleFunction<T> speed) {
        assertKineticsSpeed(helper,pos,type,speed,1e-6);
    }
    public static void assertKineticsSpeed(GameTestHelper helper,BlockPos pos,double speed,double delta) {
        assertKineticsSpeed(helper,pos,KineticBlockEntity.class,be->speed,delta);
    }
    public static void assertKineticsSpeed(GameTestHelper helper,BlockPos pos,double speed) {assertKineticsSpeed(helper,pos,speed,1e-6);}
    public static <T extends KineticBlockEntity> void assertExtraKineticsSpeed(GameTestHelper helper,BlockPos pos,Class<T> type,
            ToDoubleBiFunction<T,KineticBlockEntity> speed,ToDoubleBiFunction<T,KineticBlockEntity> extraSpeed,double delta) {
        assertExtraKinetics(helper,pos,type,(be,extra)->extra!=null
                && Math.abs(Math.abs(be.getSpeed())-Math.abs(speed.applyAsDouble(be,extra)))<delta
                && Math.abs(Math.abs(extra.getSpeed())-Math.abs(extraSpeed.applyAsDouble(be,extra)))<delta,(be,extra)-> {
            if(extra==null)return "Expected extra kinetics, got null";
            double expected=Math.abs(speed.applyAsDouble(be,extra));
            if(Math.abs(Math.abs(be.getSpeed())-expected)>=delta)return "Expected %.2f speed, got %.2f".formatted(expected,Math.abs(be.getSpeed()));
            return "Expected %.2f extra kinetics speed, got %.2f".formatted(Math.abs(extraSpeed.applyAsDouble(be,extra)),Math.abs(extra.getSpeed()));
        });
    }
    public static <T extends KineticBlockEntity> void assertExtraKineticsSpeed(GameTestHelper helper,BlockPos pos,Class<T> type,
            ToDoubleBiFunction<T,KineticBlockEntity> speed,ToDoubleBiFunction<T,KineticBlockEntity> extraSpeed) {
        assertExtraKineticsSpeed(helper,pos,type,speed,extraSpeed,1e-6);
    }
    public static void assertExtraKineticsSpeed(GameTestHelper helper,BlockPos pos,double speed,double extraSpeed,double delta) {
        assertExtraKineticsSpeed(helper,pos,KineticBlockEntity.class,(be,extra)->speed,(be,extra)->extraSpeed,delta);
    }
    public static void assertExtraKineticsSpeed(GameTestHelper helper,BlockPos pos,double speed,double extraSpeed) {
        assertExtraKineticsSpeed(helper,pos,speed,extraSpeed,1e-6);
    }
}
