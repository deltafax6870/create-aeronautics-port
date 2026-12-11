package dev.simulated_team.simulated.port;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemDisplayContext;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
/** Extraction reads gameplay animation; submission only consumes the captured parts. */
public abstract class SimAnimatedItemRenderer {
    protected abstract void render(ItemStack item, SimCustomItemModel model, SimItemParts parts,
            ItemDisplayContext context, PoseStack pose, int light, int overlay);
    protected abstract void publishFocus(Vector3f point, Matrix4fc projection);
}
