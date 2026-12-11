package dev.simulated_team.simulated.gametest;

import dev.simulated_team.simulated.Simulated;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Rotation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.function.Consumer;

/** Native registrations for all four original extra-kinetics tests and structures. */
public final class SimulatedGameTests {
    private static final DeferredRegister<Consumer<GameTestHelper>> FUNCTIONS=DeferredRegister.create(Registries.TEST_FUNCTION,Simulated.MOD_ID);
    static {
        FUNCTIONS.register("extrakineticstest.analogtransmission",()->ExtraKineticsTest::analogTransmission);
        FUNCTIONS.register("extrakineticstest.analogtransmissionreverse",()->ExtraKineticsTest::analogTransmissionReverse);
        FUNCTIONS.register("extrakineticstest.swivelbearing",()->ExtraKineticsTest::swivelBearing);
        FUNCTIONS.register("extrakineticstest.torsionspring",()->ExtraKineticsTest::torsionSpring);
    }
    private SimulatedGameTests() {}
    public static void register(IEventBus bus) {FUNCTIONS.register(bus);bus.addListener(SimulatedGameTests::registerTests);}
    private static void registerTests(RegisterGameTestsEvent event) {
        var environment=event.registerEnvironment(Simulated.path("extra_kinetics"));
        for(String name:new String[]{"analogtransmission","analogtransmissionreverse","swivelbearing","torsionspring"}) {
            var id=Simulated.path("extrakineticstest."+name);
            var data=new TestData<>(environment,id,100,0,true,Rotation.NONE,false,1,1,false,0);
            event.registerTest(id,new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION,id),data));
        }
    }
}
