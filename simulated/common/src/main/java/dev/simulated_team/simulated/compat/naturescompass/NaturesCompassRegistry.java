package dev.simulated_team.simulated.compat.naturescompass;

import dev.simulated_team.simulated.port.SimOptionalComponents;
import net.minecraft.resources.Identifier;
import dev.simulated_team.simulated.Simulated;

public class NaturesCompassRegistry {
    public static void init() {
        Simulated.getRegistrate().navTarget("natures_compass", NaturesCompassNavigationTarget::new, () -> SimOptionalComponents.requiredItem(Identifier.parse("naturescompass:naturescompass")));
    }
}
