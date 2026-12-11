package dev.simulated_team.simulated.port;
import net.minecraft.client.Camera;
import org.joml.Matrix4f;
public final class SimCameraProjection {
    private SimCameraProjection() {}
    /** P = (P * V) * inverse(V), retaining the native camera's actual FOV and clip planes. */
    public static Matrix4f projection(Camera camera) {
        return camera.getViewRotationProjectionMatrix(new Matrix4f()).mul(camera.getViewRotationMatrix(new Matrix4f()).invert());
    }
}
