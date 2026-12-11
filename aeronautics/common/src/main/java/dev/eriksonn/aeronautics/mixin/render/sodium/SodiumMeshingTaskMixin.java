package dev.eriksonn.aeronautics.mixin.render.sodium;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.eriksonn.aeronautics.port.LevititeSodiumMeshes;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.*;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.tasks.ChunkBuilderMeshingTask;
import net.caffeinemc.mods.sodium.client.util.task.CancellationToken;
import org.spongepowered.asm.mixin.Mixin;
@Mixin(ChunkBuilderMeshingTask.class)
public class SodiumMeshingTaskMixin {
    @WrapMethod(method = "execute(Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/ChunkBuildContext;Lnet/caffeinemc/mods/sodium/client/util/task/CancellationToken;)Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/ChunkBuildOutput;")
    private ChunkBuildOutput aeronautics$compileLayers(ChunkBuildContext context, CancellationToken cancellation, Operation<ChunkBuildOutput> original) {
        try (var build = LevititeSodiumMeshes.begin()) {
            var output = original.call(context, cancellation);
            if (output != null) ((LevititeSodiumMeshes.Result) output).aeronautics$setMesh(build.finish());
            return output;
        }
    }
}
