package dev.simulated_team.simulated.compat.explorerscompass;

import dev.simulated_team.simulated.port.SimOptionalComponents;
import net.minecraft.resources.Identifier;
import dev.simulated_team.simulated.content.blocks.nav_table.NavTableBlockEntity;
import dev.simulated_team.simulated.content.blocks.nav_table.navigation_target.NavigationTarget;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class ExplorersCompassNavigationTarget implements NavigationTarget {
	@Override
	public @Nullable Vec3 getTarget(final NavTableBlockEntity navBE, final ItemStack self) {
		final Integer x = SimOptionalComponents.integer(self, Identifier.parse("explorerscompass:found_x"));
		final Integer z = SimOptionalComponents.integer(self, Identifier.parse("explorerscompass:found_z"));
		if (x != null && z != null) {
			final Vec3 pos = navBE.getProjectedSelfPos();
			return new Vec3(x, pos.y(), z);
		}

		return null;
	}
}
