package dev.simulated_team.simulated.data.neoforge;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.RecipeOutput;
import java.util.concurrent.CompletableFuture;

/** Native recipe runner shares the registry lookup, output sink and duplicate checks across generators. */
public final class SimProcessingRecipeGen {
    private SimProcessingRecipeGen() {}
    public static DataProvider registerAll(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
        return new RecipeProvider.Runner(output, lookup) {
            @Override protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, RecipeOutput sink) {
                return new RecipeProvider(registries, sink) {
                    @Override protected void buildRecipes() {
                        new SimFillingRecipes(registries, sink).emitRecipes();
                        new SimMechanicalCraftingRecipes(registries, sink).emitRecipes();
                        new SimSequencedAssemblyRecipes(registries, sink).emitRecipes();
                        new SimStandardRecipeGen(registries, sink).emitRecipes();
                    }
                };
            }
            @Override public String getName() { return "SimProcessingRecipeGen native processing recipes"; }
        };
    }
}
