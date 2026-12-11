package dev.eriksonn.aeronautics.neoforge.content.fluids;

import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.environment.FogEnvironment;
import org.joml.Vector4f;
import com.mojang.blaze3d.systems.RenderSystem;
import com.tterrag.registrate.builders.FluidBuilder;
import net.createmod.catnip.api.theme.Color;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidType;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;

import java.util.function.Supplier;

public abstract class AeroFluidType extends FluidType implements IClientFluidTypeExtensions {
	private Vector3f fogColor;
	private Supplier<Float> fogDistance;
	private final Identifier stillTexture;
	private final Identifier flowingTexture;

	public AeroFluidType(Properties properties, Identifier stillTexture, Identifier flowingTexture) {
		super(properties);
		this.stillTexture = stillTexture;
		this.flowingTexture = flowingTexture;
	}

	public static FluidBuilder.FluidTypeFactory create(int fogColor, Supplier<Float> fogDistance, Factory factory) {
		return (p, s, f) -> {
			AeroFluidType fluidType = factory.create(p, s, f);
			fluidType.fogColor = new Color(fogColor, false).asVectorF();
			fluidType.fogDistance = fogDistance;
			return fluidType;
		};
	}

	public interface Factory {
		AeroFluidType create(Properties properties, Identifier stillTexture, Identifier flowingTexture);
	}

	public @NotNull Identifier getStillTexture() {
		return this.stillTexture;
	}

	public @NotNull Identifier getFlowingTexture() {
		return this.flowingTexture;
	}

	@Override
    public void modifyFogColor(Camera camera, float partialTick, ClientLevel level, int renderDistance, float darkenWorldAmount, Vector4f fluidFogColor) {
        Vector3f custom = this.getCustomFogColor();
        if (custom != null) fluidFogColor.set(custom.x, custom.y, custom.z, fluidFogColor.w);
    }

    @Override
    public void modifyFogRender(Camera camera, FogEnvironment environment, float renderDistance, float partialTick, FogData fogData) {
        float modifier = this.getFogDistanceModifier();
        if (modifier != 1.0f) {
            fogData.environmentalStart = -8;
            fogData.environmentalEnd = 96.0f * modifier;
        }
    }

	public Vector3f getCustomFogColor() {
		return this.fogColor;
	}

	public float getFogDistanceModifier() {
		return this.fogDistance.get();
	}
}
