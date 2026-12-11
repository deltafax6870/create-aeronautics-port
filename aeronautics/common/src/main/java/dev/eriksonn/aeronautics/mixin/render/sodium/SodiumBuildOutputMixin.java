package dev.eriksonn.aeronautics.mixin.render.sodium;
import dev.eriksonn.aeronautics.port.LevititeSodiumMeshes;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.ChunkBuildOutput;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(ChunkBuildOutput.class)
public class SodiumBuildOutputMixin implements LevititeSodiumMeshes.Result {
    @Unique private LevititeSodiumMeshes.Mesh aeronautics$mesh;
    public LevititeSodiumMeshes.Mesh aeronautics$takeMesh() { var old=aeronautics$mesh;aeronautics$mesh=null;return old; }
    public void aeronautics$setMesh(LevititeSodiumMeshes.Mesh mesh) { if(aeronautics$mesh!=null)aeronautics$mesh.close();aeronautics$mesh=mesh; }
    @Inject(method = "destroy", at = @At("HEAD"))
    private void aeronautics$freeUnclaimedMesh(CallbackInfo ci) { var old=aeronautics$takeMesh();if(old!=null)old.close(); }
}
