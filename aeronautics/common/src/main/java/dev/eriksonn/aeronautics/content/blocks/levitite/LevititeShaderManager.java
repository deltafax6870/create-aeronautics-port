package dev.eriksonn.aeronautics.content.blocks.levitite;

import dev.eriksonn.aeronautics.index.AeroBlocks;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import dev.ryanhcode.sable.physics.config.block_properties.PhysicsBlockPropertyHelper;
import dev.ryanhcode.sable.physics.config.dimension_physics.DimensionPhysicsData;
import dev.ryanhcode.sable.physics.floating_block.FloatingBlockMaterial;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import dev.ryanhcode.sable.util.SableMathUtils;
import foundry.veil.api.client.render.VeilRenderSystem;
import net.minecraft.client.Minecraft;
import foundry.veil.api.client.render.shader.uniform.UniformView;
import java.util.function.Function;
import org.joml.Matrix3f;
import org.joml.Quaterniond;
import org.joml.Vector3d;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class LevititeShaderManager {
    private static final double SMOOTHING_SPEED = 0.5;

    private static final Vector3d linearVelocity = new Vector3d();
    private static final Vector3d angularVelocity = new Vector3d();
    private static final Vector3d temp = new Vector3d();
    private static final Vector3d currentPos = new Vector3d();
    private static final Quaterniond currentOrientation = new Quaterniond();
    private static final Vector3d offset = new Vector3d();
    private static final Matrix3f matrix = new Matrix3f();
    private static final Vector3d gravityVector1 = new Vector3d();
    private static final Vector3f gravityVector2 = new Vector3f();
    private static boolean enabled = false;

    public static HashMap<ClientSubLevel, LevititeShaderManager> managers = new HashMap<>();

    private final Vector3d smoothedLinearVelocity = new Vector3d();
    private final Vector3d lastSmoothedLinearVelocity = new Vector3d();
    private final Vector3d smoothedAngularVelocity = new Vector3d();
    private final Vector3d lastSmoothedAngularVelocity = new Vector3d();
    private final Vector3d accumulatedPosition = new Vector3d();

    public static void tick() {
        if (managers.isEmpty()) {
            return;
        }

        Iterator<Map.Entry<ClientSubLevel, LevititeShaderManager>> iterator = managers.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<ClientSubLevel, LevititeShaderManager> entry = iterator.next();

            ClientSubLevel subLevel = entry.getKey();
            if (subLevel.isRemoved()) {
                iterator.remove();
                continue;
            }

            entry.getValue().internalTick(subLevel);
        }
    }

    public static LevititeShaderManager getInstance(ClientSubLevel subLevel) {
        return managers.computeIfAbsent(subLevel, ignored -> new LevititeShaderManager());
    }

    public static void disableShader() {
        enabled = false;
    }

    public static void prepareShaderForWorld(Function<String, UniformView> shader, double camX, double camY, double camZ) {
        camX = camX % 10000;
        camY = camY % 10000;
        camZ = camZ % 10000;
        setMaterialProperties(shader);
        { var uniform = shader.apply("offset"); if (uniform != null) uniform.set(-(float) camX, -(float) camY, -(float) camZ); }
        { var uniform = shader.apply("currentOrientation"); if (uniform != null) uniform.set(matrix.identity()); }
        { var uniform = shader.apply("sublevelPosition"); if (uniform != null) uniform.set(0f, 0f, 0f); }
        { var uniform = shader.apply("linearVelocity"); if (uniform != null) uniform.set(0f, 0f, 0f); }
        { var uniform = shader.apply("angularVelocity"); if (uniform != null) uniform.set(0f, 0f, 0f); }
        { var uniform = shader.apply("onSublevel"); if (uniform != null) uniform.set(0); }
        { var uniform = shader.apply("gravityStrength"); if (uniform != null) uniform.set(0); }
        enabled = true;
    }

    public static void setMaterialProperties(Function<String, UniformView> shader) {
        FloatingBlockMaterial material = PhysicsBlockPropertyHelper.getFloatingMaterial(AeroBlocks.LEVITITE.getDefaultState());
        if (material == null)
            return;
        { var uniform = shader.apply("materialTransitionSpeed"); if (uniform != null) uniform.set((float) material.transitionSpeed()); }
        { var uniform = shader.apply("materialMatrixSlow"); if (uniform != null) uniform.set(getGravityMatrix(gravityVector2, (float) material.slowVerticalFriction(), (float) material.slowHorizontalFriction(), matrix)); }
        { var uniform = shader.apply("materialMatrixFast"); if (uniform != null) uniform.set(getGravityMatrix(gravityVector2, (float) material.fastVerticalFriction(), (float) material.fastHorizontalFriction(), matrix)); }
    }

    private static Matrix3f getGravityMatrix(final Vector3f g, final float verticalDrag, final float horizontalDrag, Matrix3f target) {
        if (g.lengthSquared() > 0.00001) {
            float scale = (horizontalDrag - verticalDrag) / g.dot(g);
            target.m00 = g.x() * g.x() * scale;
            target.m01 = g.y() * g.x() * scale;
            target.m02 = g.z() * g.x() * scale;
            target.m10 = g.x() * g.y() * scale;
            target.m11 = g.y() * g.y() * scale;
            target.m12 = g.z() * g.y() * scale;
            target.m20 = g.x() * g.z() * scale;
            target.m21 = g.y() * g.z() * scale;
            target.m22 = g.z() * g.z() * scale;
        } else
            target.identity();
        target.m00 -= horizontalDrag;
        target.m11 -= horizontalDrag;
        target.m22 -= horizontalDrag;
        return target;
    }

    void internalTick(ClientSubLevel subLevel) {
        lastSmoothedLinearVelocity.set(smoothedLinearVelocity);
        lastSmoothedAngularVelocity.set(smoothedAngularVelocity);

        subLevel.logicalPose().position().sub(subLevel.lastPose().position(), linearVelocity);
        subLevel.logicalPose().rotationPoint().sub(subLevel.lastPose().rotationPoint(), temp);
        DimensionPhysicsData.getGravity(subLevel.getLevel(), subLevel.logicalPose().position(), gravityVector1);
        subLevel.logicalPose().orientation().transform(temp);
        linearVelocity.sub(temp);
        SableMathUtils.getAngularVelocity(subLevel.lastPose().orientation(), subLevel.logicalPose().orientation(), angularVelocity);

        smoothedLinearVelocity.lerp(linearVelocity, SMOOTHING_SPEED);
        smoothedAngularVelocity.lerp(angularVelocity, SMOOTHING_SPEED);
        accumulatedPosition.add(smoothedLinearVelocity);
        accumulatedPosition.set(
                (accumulatedPosition.x % 10000),
                (accumulatedPosition.y % 10000),
                (accumulatedPosition.z % 10000));

    }

    public boolean needsLayers() {
        return (smoothedAngularVelocity.lengthSquared() > 1E-6 || smoothedLinearVelocity.lengthSquared() > 1E-6) && gravityVector1.lengthSquared() > 0.001;
    }

    public void prepareShaderForSublevel(ClientSubLevel subLevel, Function<String, UniformView> shader, double camX, double camY, double camZ) {
        final float pt = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(true);

        Pose3dc currentPose = subLevel.renderPose(pt);
        currentPos.set(currentPose.position());
        currentOrientation.set(currentPose.orientation());
        currentPos.sub(camX, camY, camZ, offset);

        lastSmoothedLinearVelocity.lerp(smoothedLinearVelocity, pt, linearVelocity);
        lastSmoothedAngularVelocity.lerp(smoothedAngularVelocity, pt, angularVelocity);

        currentOrientation.transformInverse(offset);
        currentOrientation.transformInverse(linearVelocity);
        currentOrientation.transformInverse(angularVelocity);
        currentOrientation.transformInverse(gravityVector1);
        gravityVector2.set(gravityVector1);

        { var uniform = shader.apply("offset"); if (uniform != null) uniform.set((float) offset.x, (float) offset.y, (float) offset.z); }
        { var uniform = shader.apply("linearVelocity"); if (uniform != null) uniform.set((float) linearVelocity.x * 20, (float) linearVelocity.y * 20, (float) linearVelocity.z * 20); }
        { var uniform = shader.apply("angularVelocity"); if (uniform != null) uniform.set((float) angularVelocity.x * 20, (float) angularVelocity.y * 20, (float) angularVelocity.z * 20); }
        { var uniform = shader.apply("sublevelPosition"); if (uniform != null) uniform.set((float) currentPos.x % 10000, (float) currentPos.y % 10000, (float) currentPos.z % 10000); }
        { var uniform = shader.apply("currentOrientation"); if (uniform != null) uniform.set(matrix.set(currentOrientation)); }
        { var uniform = shader.apply("onSublevel"); if (uniform != null) uniform.set(1); }
        { var uniform = shader.apply("gravityStrength"); if (uniform != null) uniform.set((float) gravityVector1.length()); }
    }

    public static boolean isEnabled() {
        return VeilRenderSystem.tessellationSupported() && enabled;
    }
}
