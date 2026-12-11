package dev.eriksonn.aeronautics.content.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.ryanhcode.sable.api.particle.ParticleSubLevelKickable;
import dev.ryanhcode.sable.mixinterface.particle.ParticleExtension;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import org.joml.Quaterniondc;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class GustParticle extends SingleQuadParticle implements ParticleSubLevelKickable {

	private static final float FPS = 16.0f;
	private static final float FRAMES = 8.0f;

	private final Quaternionf orientation;
	private final Quaternionf renderOrientation = new Quaternionf();
	private final Quaternionf subLevelOrientation = new Quaternionf();

	protected GustParticle(final ClientLevel level, final double x, final double y, final double z, final Quaternionf orientation, final SpriteSet sprites) {
		super(level, x, y, z, sprites.first());
		this.orientation = orientation.normalize();
		this.quadSize = 2;
		this.lifetime = (int) (FRAMES / FPS * 20) - 1;
		this.alpha = 0.25f;
	}

    @Override
    public void extract(final net.minecraft.client.renderer.state.level.QuadParticleRenderState state,
                        final Camera camera, final float partialTick) {
        this.renderOrientation.set(this.orientation);
        final ParticleExtension extension = (ParticleExtension) this;
        if (extension.sable$getTrackingSubLevel() instanceof final ClientSubLevel subLevel) {
            this.renderOrientation.premul(this.subLevelOrientation.set(subLevel.renderPose().orientation()));
        }
        this.extractRotatedQuad(state, camera, this.renderOrientation, partialTick);
    }

    @Override
    protected void extractRotatedQuad(final net.minecraft.client.renderer.state.level.QuadParticleRenderState state,
            final Quaternionf rotation, final float x, final float y, final float z, final float partialTick) {
        super.extractRotatedQuad(state, rotation, x, y, z, partialTick);
        // Keep the original rear face and its UV orientation for non-billboard gusts.
        Quaternionf back = new Quaternionf(rotation).rotateY((float) Math.PI);
        state.add(getLayer(), x, y, z, back.x, back.y, back.z, back.w, getQuadSize(partialTick),
            getU1(), getU0(), getV0(), getV1(),
            net.minecraft.util.ARGB.colorFromFloat(alpha, rCol, gCol, bCol), getLightCoords(partialTick));
    }

	@Override
	protected float getU0() {
		float offset = getFrameOffset(this.getFrame());
		return super.getU0() + offset;
	}

	@Override
	protected float getU1() {
		float offset = getFrameOffset((this.getFrame() + 1));
		return super.getU0() + offset;
	}

	private float getFrameOffset(int frame) {
		float width = this.sprite.getU1() - this.sprite.getU0();
		float frameWidth = width / FRAMES;
		return frameWidth * frame;
	}

	private int getFrame() {
		final float age = this.age / 20f;
		return (int) (age * FPS);
	}

	@Override
	public void tick() {
		super.tick();
	}

	@Override
	public net.minecraft.client.particle.SingleQuadParticle.Layer getLayer() {
		return net.minecraft.client.particle.SingleQuadParticle.Layer.TRANSLUCENT;
	}

	@Override
	public boolean sable$shouldKickFromTracking() {
		return false;
	}

	@Override
	public boolean sable$shouldCollideWithTrackingSubLevel() {
		return false;
	}

	public static class Factory implements ParticleProvider<GustParticleData> {
		private final SpriteSet spriteSet;

		public Factory(final SpriteSet animatedSprite) {
			this.spriteSet = animatedSprite;
		}

		public Particle createParticle(final GustParticleData data, final ClientLevel worldIn, final double x, final double y, final double z,
									   final double xSpeed, final double ySpeed, final double zSpeed, net.minecraft.util.RandomSource random) {
			final GustParticle particle = new GustParticle(worldIn, x, y, z, data.orientation(), this.spriteSet);
			particle.setSprite(this.spriteSet.get(worldIn.getRandom()));
			return particle;
		}

	}
}
