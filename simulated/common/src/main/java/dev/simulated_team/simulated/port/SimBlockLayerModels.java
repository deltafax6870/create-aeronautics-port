package dev.simulated_team.simulated.port;

/** Client-only bake listener for common cutout registration metadata. */
public final class SimBlockLayerModels {
    private SimBlockLayerModels() {}
    public static void modify(net.neoforged.neoforge.client.event.ModelEvent.ModifyBakingResult event) {
        event.getBakingResult().blockStateModels().replaceAll((state, model) ->
                SimBlockLayers.isCutout(state.getBlock()) ? new SimLayerMappedModel(model,
                        net.minecraft.client.renderer.chunk.ChunkSectionLayer.CUTOUT) : model);
    }
}
