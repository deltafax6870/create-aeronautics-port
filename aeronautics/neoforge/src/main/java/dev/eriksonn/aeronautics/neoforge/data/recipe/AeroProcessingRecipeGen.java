package dev.eriksonn.aeronautics.neoforge.data.recipe;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.RecipeOutput;
import java.util.concurrent.CompletableFuture;

/** Native recipe runner shares the registry lookup, output sink and duplicate checks across generators. */
public final class AeroProcessingRecipeGen {
    private AeroProcessingRecipeGen() {}
    public static DataProvider registerAll(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
        return new RecipeProvider.Runner(output, lookup) {
            @Override protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, RecipeOutput sink) {
                return new RecipeProvider(registries, sink) {
                    @Override protected void buildRecipes() {
                        new AeroMixingRecipes(registries, sink).emitRecipes();
                        new AeroCrushingRecipes(registries, sink).emitRecipes();
                        new AeroMechanicalCraftingRecipes(registries, sink).emitRecipes();
                        new AeroWashingRecipes(registries, sink).emitRecipes();
                        new AeroDeployingRecipes(registries, sink).emitRecipes();
                    }
                };
            }
            @Override public String getName() { return "AeroProcessingRecipeGen native processing recipes"; }
        };
    }
}
