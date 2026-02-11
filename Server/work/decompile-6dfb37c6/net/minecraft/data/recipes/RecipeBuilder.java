package net.minecraft.data.recipes;

import net.minecraft.advancements.Criterion;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import org.jspecify.annotations.Nullable;

public interface RecipeBuilder {

    Identifier ROOT_RECIPE_ADVANCEMENT = Identifier.withDefaultNamespace("recipes/root");

    RecipeBuilder unlockedBy(String name, Criterion<?> criterion);

    RecipeBuilder group(@Nullable String group);

    Item getResult();

    void save(RecipeOutput output, ResourceKey<Recipe<?>> location);

    default void save(RecipeOutput output) {
        this.save(output, ResourceKey.create(Registries.RECIPE, getDefaultRecipeId(this.getResult())));
    }

    default void save(RecipeOutput output, String id) {
        Identifier identifier = getDefaultRecipeId(this.getResult());
        Identifier identifier1 = Identifier.parse(id);

        if (identifier1.equals(identifier)) {
            throw new IllegalStateException("Recipe " + id + " should remove its 'save' argument as it is equal to default one");
        } else {
            this.save(output, ResourceKey.create(Registries.RECIPE, identifier1));
        }
    }

    static Identifier getDefaultRecipeId(ItemLike itemLike) {
        return BuiltInRegistries.ITEM.getKey(itemLike.asItem());
    }

    static CraftingBookCategory determineBookCategory(RecipeCategory category) {
        CraftingBookCategory craftingbookcategory;

        switch (category) {
            case BUILDING_BLOCKS:
                craftingbookcategory = CraftingBookCategory.BUILDING;
                break;
            case TOOLS:
            case COMBAT:
                craftingbookcategory = CraftingBookCategory.EQUIPMENT;
                break;
            case REDSTONE:
                craftingbookcategory = CraftingBookCategory.REDSTONE;
                break;
            default:
                craftingbookcategory = CraftingBookCategory.MISC;
        }

        return craftingbookcategory;
    }
}
