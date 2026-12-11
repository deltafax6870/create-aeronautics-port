package dev.eriksonn.aeronautics.neoforge.compat.jei;

import com.simibubi.create.Create;
import com.simibubi.create.compat.jei.ConversionRecipe;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import dev.eriksonn.aeronautics.Aeronautics;
import dev.eriksonn.aeronautics.index.AeroBlocks;
import dev.eriksonn.aeronautics.index.AeroItems;
import dev.eriksonn.aeronautics.index.AeroTags;
import dev.eriksonn.aeronautics.neoforge.index.AeroFluidsNeoForge;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.List;

@JeiPlugin
public final class AeroJEI implements IModPlugin {

    private static final Identifier ID = Aeronautics.path("jei_plugin");
    private static final RecipeType<RecipeHolder<ConversionRecipe>> MYSTERY_CONVERSION =
            RecipeType.createRecipeHolderType(Aeronautics.path("conversion"));

    @Override
    public Identifier getPluginUid() {
        return ID;
    }

    @Override
    public void registerCategories(mezz.jei.api.registration.IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new ConversionCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(final IRecipeRegistration registration) {
        final ItemStack levititeBlend = AeroFluidsNeoForge.LEVITITE_BLEND.getBucket().get().getDefaultInstance();
        final var recipes = new java.util.ArrayList<RecipeHolder<ConversionRecipe>>();
        recipes.add(createConversion("levitite", Ingredient.of(levititeBlend.getItem()), AeroBlocks.LEVITITE.asStack()));
        recipes.add(createConversion("pearlescent_levitite", Ingredient.of(levititeBlend.getItem()), AeroBlocks.PEARLESCENT_LEVITITE.asStack()));
        net.minecraft.core.registries.BuiltInRegistries.ITEM.get(AeroTags.ItemTags.CONVERTS_TO_CLOUD_SKIPPER)
                .filter(items -> items.size() > 0).ifPresent(items -> recipes.add(createConversion(
                        "music_disc_cloud_skipper", Ingredient.of(items), AeroItems.MUSIC_DISC_CLOUD_SKIPPER.asStack())));
        registration.addRecipes(MYSTERY_CONVERSION, recipes);
    }

    private static RecipeHolder<ConversionRecipe> createConversion(
            final String name,
            final Ingredient input,
            final ItemStack output
    ) {
        final Identifier recipeId = Aeronautics.path("conversion_" + name);
        final ConversionRecipe recipe = new StandardProcessingRecipe.Builder<>(ConversionRecipe::new, recipeId)
                .withItemIngredients(input)
                .withSingleItemOutput(output)
                .build();
        return new RecipeHolder<>(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.RECIPE, recipeId), recipe);
    }
    /** Native JEI category replaces the removed Create mystery-conversion category. */
    private static final class ConversionCategory implements mezz.jei.api.recipe.category.IRecipeCategory<RecipeHolder<ConversionRecipe>> {
        private final mezz.jei.api.gui.drawable.IDrawable icon;
        ConversionCategory(mezz.jei.api.helpers.IGuiHelper gui) { icon=gui.createDrawableItemLike(AeroBlocks.LEVITITE); }
        @Override public RecipeType<RecipeHolder<ConversionRecipe>> getRecipeType() { return MYSTERY_CONVERSION; }
        @Override public net.minecraft.network.chat.Component getTitle() { return net.minecraft.network.chat.Component.literal("Mysterious Conversion"); }
        @Override public int getWidth() { return 116; }
        @Override public int getHeight() { return 34; }
        @Override public mezz.jei.api.gui.drawable.IDrawable getIcon() { return icon; }
        @Override public Identifier getIdentifier(RecipeHolder<ConversionRecipe> recipe) { return recipe.id().identifier(); }
        @Override public void setRecipe(mezz.jei.api.gui.builder.IRecipeLayoutBuilder builder,RecipeHolder<ConversionRecipe> recipe,mezz.jei.api.recipe.IFocusGroup focuses) {
            builder.addSlot(mezz.jei.api.recipe.RecipeIngredientRole.INPUT,9,9).setStandardSlotBackground()
                    .add(recipe.value().getIngredients().getFirst());
            builder.addSlot(mezz.jei.api.recipe.RecipeIngredientRole.OUTPUT,91,9).setOutputSlotBackground()
                    .addItemStacks(recipe.value().getRollableResultsAsItemStacks());
        }
        @Override public void draw(RecipeHolder<ConversionRecipe> recipe,mezz.jei.api.gui.ingredient.IRecipeSlotsView slots,
                net.minecraft.client.gui.GuiGraphicsExtractor graphics,double mouseX,double mouseY) {
            graphics.text(net.minecraft.client.Minecraft.getInstance().font,"?",54,12,0xFF7777AA,false);
        }
    }
}
