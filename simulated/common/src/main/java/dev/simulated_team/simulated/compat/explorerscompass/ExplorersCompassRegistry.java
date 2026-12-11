package dev.simulated_team.simulated.compat.explorerscompass;

import dev.simulated_team.simulated.port.SimOptionalComponents;
import net.minecraft.resources.Identifier;
import dev.simulated_team.simulated.Simulated;

public class ExplorersCompassRegistry {
    public static void init() {
        Simulated.getRegistrate().navTarget("explorers_compass", ExplorersCompassNavigationTarget::new, () -> SimOptionalComponents.requiredItem(Identifier.parse("explorerscompass:explorerscompass")));
    }
}
