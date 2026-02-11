package net.minecraft.data.recipes;

import com.google.common.collect.BiMap;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Sets;
import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.criterion.EnterBlockTrigger;
import net.minecraft.advancements.criterion.ImpossibleTrigger;
import net.minecraft.advancements.criterion.InventoryChangeTrigger;
import net.minecraft.advancements.criterion.ItemPredicate;
import net.minecraft.advancements.criterion.MinMaxBounds;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.BlockFamilies;
import net.minecraft.data.BlockFamily;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.BlastingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.equipment.trim.TrimPattern;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SuspiciousEffectHolder;
import org.jspecify.annotations.Nullable;

public abstract class RecipeProvider {

    protected final HolderLookup.Provider registries;
    private final HolderGetter<Item> items;
    protected final RecipeOutput output;
    private static final Map<BlockFamily.Variant, RecipeProvider.FamilyRecipeProvider> SHAPE_BUILDERS = ImmutableMap.builder().put(BlockFamily.Variant.BUTTON, (RecipeProvider.FamilyRecipeProvider) (recipeprovider, itemlike, itemlike1) -> {
        return recipeprovider.buttonBuilder(itemlike, Ingredient.of(itemlike1));
    }).put(BlockFamily.Variant.CHISELED, (RecipeProvider.FamilyRecipeProvider) (recipeprovider, itemlike, itemlike1) -> {
        return recipeprovider.chiseledBuilder(RecipeCategory.BUILDING_BLOCKS, itemlike, Ingredient.of(itemlike1));
    }).put(BlockFamily.Variant.CUT, (RecipeProvider.FamilyRecipeProvider) (recipeprovider, itemlike, itemlike1) -> {
        return recipeprovider.cutBuilder(RecipeCategory.BUILDING_BLOCKS, itemlike, Ingredient.of(itemlike1));
    }).put(BlockFamily.Variant.DOOR, (RecipeProvider.FamilyRecipeProvider) (recipeprovider, itemlike, itemlike1) -> {
        return recipeprovider.doorBuilder(itemlike, Ingredient.of(itemlike1));
    }).put(BlockFamily.Variant.CUSTOM_FENCE, (RecipeProvider.FamilyRecipeProvider) (recipeprovider, itemlike, itemlike1) -> {
        return recipeprovider.fenceBuilder(itemlike, Ingredient.of(itemlike1));
    }).put(BlockFamily.Variant.FENCE, (RecipeProvider.FamilyRecipeProvider) (recipeprovider, itemlike, itemlike1) -> {
        return recipeprovider.fenceBuilder(itemlike, Ingredient.of(itemlike1));
    }).put(BlockFamily.Variant.CUSTOM_FENCE_GATE, (RecipeProvider.FamilyRecipeProvider) (recipeprovider, itemlike, itemlike1) -> {
        return recipeprovider.fenceGateBuilder(itemlike, Ingredient.of(itemlike1));
    }).put(BlockFamily.Variant.FENCE_GATE, (RecipeProvider.FamilyRecipeProvider) (recipeprovider, itemlike, itemlike1) -> {
        return recipeprovider.fenceGateBuilder(itemlike, Ingredient.of(itemlike1));
    }).put(BlockFamily.Variant.SIGN, (RecipeProvider.FamilyRecipeProvider) (recipeprovider, itemlike, itemlike1) -> {
        return recipeprovider.signBuilder(itemlike, Ingredient.of(itemlike1));
    }).put(BlockFamily.Variant.SLAB, (RecipeProvider.FamilyRecipeProvider) (recipeprovider, itemlike, itemlike1) -> {
        return recipeprovider.slabBuilder(RecipeCategory.BUILDING_BLOCKS, itemlike, Ingredient.of(itemlike1));
    }).put(BlockFamily.Variant.STAIRS, (RecipeProvider.FamilyRecipeProvider) (recipeprovider, itemlike, itemlike1) -> {
        return recipeprovider.stairBuilder(itemlike, Ingredient.of(itemlike1));
    }).put(BlockFamily.Variant.PRESSURE_PLATE, (RecipeProvider.FamilyRecipeProvider) (recipeprovider, itemlike, itemlike1) -> {
        return recipeprovider.pressurePlateBuilder(RecipeCategory.REDSTONE, itemlike, Ingredient.of(itemlike1));
    }).put(BlockFamily.Variant.POLISHED, (RecipeProvider.FamilyRecipeProvider) (recipeprovider, itemlike, itemlike1) -> {
        return recipeprovider.polishedBuilder(RecipeCategory.BUILDING_BLOCKS, itemlike, Ingredient.of(itemlike1));
    }).put(BlockFamily.Variant.TRAPDOOR, (RecipeProvider.FamilyRecipeProvider) (recipeprovider, itemlike, itemlike1) -> {
        return recipeprovider.trapdoorBuilder(itemlike, Ingredient.of(itemlike1));
    }).put(BlockFamily.Variant.WALL, (RecipeProvider.FamilyRecipeProvider) (recipeprovider, itemlike, itemlike1) -> {
        return recipeprovider.wallBuilder(RecipeCategory.DECORATIONS, itemlike, Ingredient.of(itemlike1));
    }).build();

    protected RecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
        this.registries = registries;
        this.items = registries.lookupOrThrow(Registries.ITEM);
        this.output = output;
    }

    protected abstract void buildRecipes();

    protected void generateForEnabledBlockFamilies(FeatureFlagSet flagSet) {
        BlockFamilies.getAllFamilies().filter(BlockFamily::shouldGenerateRecipe).forEach((blockfamily) -> {
            this.generateRecipes(blockfamily, flagSet);
        });
    }

    protected void oneToOneConversionRecipe(ItemLike product, ItemLike resource, @Nullable String group) {
        this.oneToOneConversionRecipe(product, resource, group, 1);
    }

    protected void oneToOneConversionRecipe(ItemLike product, ItemLike resource, @Nullable String group, int productCount) {
        this.shapeless(RecipeCategory.MISC, product, productCount).requires(resource).group(group).unlockedBy(getHasName(resource), this.has(resource)).save(this.output, getConversionRecipeName(product, resource));
    }

    protected void oreSmelting(List<ItemLike> smeltables, RecipeCategory category, ItemLike result, float experience, int cookingTime, String group) {
        this.oreCooking(RecipeSerializer.SMELTING_RECIPE, SmeltingRecipe::new, smeltables, category, result, experience, cookingTime, group, "_from_smelting");
    }

    protected void oreBlasting(List<ItemLike> smeltables, RecipeCategory category, ItemLike result, float experience, int cookingTime, String group) {
        this.oreCooking(RecipeSerializer.BLASTING_RECIPE, BlastingRecipe::new, smeltables, category, result, experience, cookingTime, group, "_from_blasting");
    }

    private <T extends AbstractCookingRecipe> void oreCooking(RecipeSerializer<T> serializer, AbstractCookingRecipe.Factory<T> factory, List<ItemLike> smeltables, RecipeCategory category, ItemLike result, float experience, int cookingTime, String group, String fromDesc) {
        for (ItemLike itemlike1 : smeltables) {
            SimpleCookingRecipeBuilder.generic(Ingredient.of(itemlike1), category, result, experience, cookingTime, serializer, factory).group(group).unlockedBy(getHasName(itemlike1), this.has(itemlike1)).save(this.output, getItemName(result) + fromDesc + "_" + getItemName(itemlike1));
        }

    }

    protected void netheriteSmithing(Item base, RecipeCategory category, Item result) {
        SmithingTransformRecipeBuilder.smithing(Ingredient.of((ItemLike) Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE), Ingredient.of((ItemLike) base), this.tag(ItemTags.NETHERITE_TOOL_MATERIALS), category, result).unlocks("has_netherite_ingot", this.has(ItemTags.NETHERITE_TOOL_MATERIALS)).save(this.output, getItemName(result) + "_smithing");
    }

    protected void trimSmithing(Item trimTemplate, ResourceKey<TrimPattern> patternId, ResourceKey<Recipe<?>> id) {
        Holder.Reference<TrimPattern> holder_reference = this.registries.lookupOrThrow(Registries.TRIM_PATTERN).getOrThrow(patternId);

        SmithingTrimRecipeBuilder.smithingTrim(Ingredient.of((ItemLike) trimTemplate), this.tag(ItemTags.TRIMMABLE_ARMOR), this.tag(ItemTags.TRIM_MATERIALS), holder_reference, RecipeCategory.MISC).unlocks("has_smithing_trim_template", this.has(trimTemplate)).save(this.output, id);
    }

    protected void twoByTwoPacker(RecipeCategory category, ItemLike result, ItemLike ingredient) {
        this.shaped(category, result, 1).define('#', ingredient).pattern("##").pattern("##").unlockedBy(getHasName(ingredient), this.has(ingredient)).save(this.output);
    }

    protected void threeByThreePacker(RecipeCategory category, ItemLike result, ItemLike ingredient, String unlockedBy) {
        this.shapeless(category, result).requires(ingredient, 9).unlockedBy(unlockedBy, this.has(ingredient)).save(this.output);
    }

    protected void threeByThreePacker(RecipeCategory category, ItemLike result, ItemLike ingredient) {
        this.threeByThreePacker(category, result, ingredient, getHasName(ingredient));
    }

    protected void planksFromLog(ItemLike result, TagKey<Item> logs, int count) {
        this.shapeless(RecipeCategory.BUILDING_BLOCKS, result, count).requires(logs).group("planks").unlockedBy("has_log", this.has(logs)).save(this.output);
    }

    protected void planksFromLogs(ItemLike result, TagKey<Item> logs, int count) {
        this.shapeless(RecipeCategory.BUILDING_BLOCKS, result, count).requires(logs).group("planks").unlockedBy("has_logs", this.has(logs)).save(this.output);
    }

    protected void woodFromLogs(ItemLike result, ItemLike log) {
        this.shaped(RecipeCategory.BUILDING_BLOCKS, result, 3).define('#', log).pattern("##").pattern("##").group("bark").unlockedBy("has_log", this.has(log)).save(this.output);
    }

    protected void woodenBoat(ItemLike result, ItemLike planks) {
        this.shaped(RecipeCategory.TRANSPORTATION, result).define('#', planks).pattern("# #").pattern("###").group("boat").unlockedBy("in_water", insideOf(Blocks.WATER)).save(this.output);
    }

    protected void chestBoat(ItemLike chestBoat, ItemLike boat) {
        this.shapeless(RecipeCategory.TRANSPORTATION, chestBoat).requires(Blocks.CHEST).requires(boat).group("chest_boat").unlockedBy("has_boat", this.has(ItemTags.BOATS)).save(this.output);
    }

    private RecipeBuilder buttonBuilder(ItemLike result, Ingredient base) {
        return this.shapeless(RecipeCategory.REDSTONE, result).requires(base);
    }

    protected RecipeBuilder doorBuilder(ItemLike result, Ingredient base) {
        return this.shaped(RecipeCategory.REDSTONE, result, 3).define('#', base).pattern("##").pattern("##").pattern("##");
    }

    private RecipeBuilder fenceBuilder(ItemLike result, Ingredient base) {
        int i = result == Blocks.NETHER_BRICK_FENCE ? 6 : 3;
        Item item = result == Blocks.NETHER_BRICK_FENCE ? Items.NETHER_BRICK : Items.STICK;

        return this.shaped(RecipeCategory.DECORATIONS, result, i).define('W', base).define('#', item).pattern("W#W").pattern("W#W");
    }

    private RecipeBuilder fenceGateBuilder(ItemLike result, Ingredient planks) {
        return this.shaped(RecipeCategory.REDSTONE, result).define('#', Items.STICK).define('W', planks).pattern("#W#").pattern("#W#");
    }

    protected void pressurePlate(ItemLike result, ItemLike base) {
        this.pressurePlateBuilder(RecipeCategory.REDSTONE, result, Ingredient.of(base)).unlockedBy(getHasName(base), this.has(base)).save(this.output);
    }

    private RecipeBuilder pressurePlateBuilder(RecipeCategory category, ItemLike result, Ingredient base) {
        return this.shaped(category, result).define('#', base).pattern("##");
    }

    protected void slab(RecipeCategory category, ItemLike result, ItemLike base) {
        this.slabBuilder(category, result, Ingredient.of(base)).unlockedBy(getHasName(base), this.has(base)).save(this.output);
    }

    protected void shelf(ItemLike result, ItemLike strippedLogs) {
        this.shaped(RecipeCategory.DECORATIONS, result, 6).define('#', strippedLogs).pattern("###").pattern("   ").pattern("###").group("shelf").unlockedBy(getHasName(strippedLogs), this.has(strippedLogs)).save(this.output);
    }

    protected RecipeBuilder slabBuilder(RecipeCategory category, ItemLike result, Ingredient base) {
        return this.shaped(category, result, 6).define('#', base).pattern("###");
    }

    protected RecipeBuilder stairBuilder(ItemLike result, Ingredient base) {
        return this.shaped(RecipeCategory.BUILDING_BLOCKS, result, 4).define('#', base).pattern("#  ").pattern("## ").pattern("###");
    }

    protected RecipeBuilder trapdoorBuilder(ItemLike result, Ingredient base) {
        return this.shaped(RecipeCategory.REDSTONE, result, 2).define('#', base).pattern("###").pattern("###");
    }

    private RecipeBuilder signBuilder(ItemLike result, Ingredient planks) {
        return this.shaped(RecipeCategory.DECORATIONS, result, 3).group("sign").define('#', planks).define('X', Items.STICK).pattern("###").pattern("###").pattern(" X ");
    }

    protected void hangingSign(ItemLike result, ItemLike ingredient) {
        this.shaped(RecipeCategory.DECORATIONS, result, 6).group("hanging_sign").define('#', ingredient).define('X', Items.IRON_CHAIN).pattern("X X").pattern("###").pattern("###").unlockedBy("has_stripped_logs", this.has(ingredient)).save(this.output);
    }

    protected void colorItemWithDye(List<Item> dyes, List<Item> items, String groupName, RecipeCategory category) {
        this.colorWithDye(dyes, items, (Item) null, groupName, category);
    }

    protected void colorWithDye(List<Item> dyes, List<Item> dyedItems, @Nullable Item uncoloredItem, String groupName, RecipeCategory category) {
        for (int i = 0; i < dyes.size(); ++i) {
            Item item1 = (Item) dyes.get(i);
            Item item2 = (Item) dyedItems.get(i);
            Stream<Item> stream = dyedItems.stream().filter((item3) -> {
                return !item3.equals(item2);
            });

            if (uncoloredItem != null) {
                stream = Stream.concat(stream, Stream.of(uncoloredItem));
            }

            this.shapeless(category, (ItemLike) item2).requires(item1).requires(Ingredient.of(stream)).group(groupName).unlockedBy("has_needed_dye", this.has(item1)).save(this.output, "dye_" + getItemName(item2));
        }

    }

    protected void carpet(ItemLike result, ItemLike sourceItem) {
        this.shaped(RecipeCategory.DECORATIONS, result, 3).define('#', sourceItem).pattern("##").group("carpet").unlockedBy(getHasName(sourceItem), this.has(sourceItem)).save(this.output);
    }

    protected void bedFromPlanksAndWool(ItemLike result, ItemLike wool) {
        this.shaped(RecipeCategory.DECORATIONS, result).define('#', wool).define('X', ItemTags.PLANKS).pattern("###").pattern("XXX").group("bed").unlockedBy(getHasName(wool), this.has(wool)).save(this.output);
    }

    protected void banner(ItemLike result, ItemLike wool) {
        this.shaped(RecipeCategory.DECORATIONS, result).define('#', wool).define('|', Items.STICK).pattern("###").pattern("###").pattern(" | ").group("banner").unlockedBy(getHasName(wool), this.has(wool)).save(this.output);
    }

    protected void stainedGlassFromGlassAndDye(ItemLike result, ItemLike dye) {
        this.shaped(RecipeCategory.BUILDING_BLOCKS, result, 8).define('#', Blocks.GLASS).define('X', dye).pattern("###").pattern("#X#").pattern("###").group("stained_glass").unlockedBy("has_glass", this.has(Blocks.GLASS)).save(this.output);
    }

    protected void dryGhast(ItemLike result) {
        this.shaped(RecipeCategory.BUILDING_BLOCKS, result, 1).define('#', Items.GHAST_TEAR).define('X', Items.SOUL_SAND).pattern("###").pattern("#X#").pattern("###").group("dry_ghast").unlockedBy(getHasName(Items.GHAST_TEAR), this.has(Items.GHAST_TEAR)).save(this.output);
    }

    protected void harness(ItemLike result, ItemLike wool) {
        this.shaped(RecipeCategory.COMBAT, result).define('#', wool).define('G', Items.GLASS).define('L', Items.LEATHER).pattern("LLL").pattern("G#G").group("harness").unlockedBy("has_dried_ghast", this.has(Blocks.DRIED_GHAST)).save(this.output);
    }

    protected void stainedGlassPaneFromStainedGlass(ItemLike result, ItemLike stainedGlass) {
        this.shaped(RecipeCategory.DECORATIONS, result, 16).define('#', stainedGlass).pattern("###").pattern("###").group("stained_glass_pane").unlockedBy("has_glass", this.has(stainedGlass)).save(this.output);
    }

    protected void stainedGlassPaneFromGlassPaneAndDye(ItemLike result, ItemLike dye) {
        this.shaped(RecipeCategory.DECORATIONS, result, 8).define('#', Blocks.GLASS_PANE).define('$', dye).pattern("###").pattern("#$#").pattern("###").group("stained_glass_pane").unlockedBy("has_glass_pane", this.has(Blocks.GLASS_PANE)).unlockedBy(getHasName(dye), this.has(dye)).save(this.output, getConversionRecipeName(result, Blocks.GLASS_PANE));
    }

    protected void coloredTerracottaFromTerracottaAndDye(ItemLike result, ItemLike dye) {
        this.shaped(RecipeCategory.BUILDING_BLOCKS, result, 8).define('#', Blocks.TERRACOTTA).define('X', dye).pattern("###").pattern("#X#").pattern("###").group("stained_terracotta").unlockedBy("has_terracotta", this.has(Blocks.TERRACOTTA)).save(this.output);
    }

    protected void concretePowder(ItemLike result, ItemLike dye) {
        this.shapeless(RecipeCategory.BUILDING_BLOCKS, result, 8).requires(dye).requires((ItemLike) Blocks.SAND, 4).requires((ItemLike) Blocks.GRAVEL, 4).group("concrete_powder").unlockedBy("has_sand", this.has(Blocks.SAND)).unlockedBy("has_gravel", this.has(Blocks.GRAVEL)).save(this.output);
    }

    protected void candle(ItemLike result, ItemLike dye) {
        this.shapeless(RecipeCategory.DECORATIONS, result).requires(Blocks.CANDLE).requires(dye).group("dyed_candle").unlockedBy(getHasName(dye), this.has(dye)).save(this.output);
    }

    protected void wall(RecipeCategory category, ItemLike result, ItemLike base) {
        this.wallBuilder(category, result, Ingredient.of(base)).unlockedBy(getHasName(base), this.has(base)).save(this.output);
    }

    private RecipeBuilder wallBuilder(RecipeCategory category, ItemLike result, Ingredient base) {
        return this.shaped(category, result, 6).define('#', base).pattern("###").pattern("###");
    }

    protected void polished(RecipeCategory category, ItemLike result, ItemLike base) {
        this.polishedBuilder(category, result, Ingredient.of(base)).unlockedBy(getHasName(base), this.has(base)).save(this.output);
    }

    private RecipeBuilder polishedBuilder(RecipeCategory category, ItemLike result, Ingredient base) {
        return this.shaped(category, result, 4).define('S', base).pattern("SS").pattern("SS");
    }

    protected void cut(RecipeCategory category, ItemLike result, ItemLike base) {
        this.cutBuilder(category, result, Ingredient.of(base)).unlockedBy(getHasName(base), this.has(base)).save(this.output);
    }

    private ShapedRecipeBuilder cutBuilder(RecipeCategory category, ItemLike result, Ingredient base) {
        return this.shaped(category, result, 4).define('#', base).pattern("##").pattern("##");
    }

    protected void chiseled(RecipeCategory category, ItemLike result, ItemLike base) {
        this.chiseledBuilder(category, result, Ingredient.of(base)).unlockedBy(getHasName(base), this.has(base)).save(this.output);
    }

    protected void mosaicBuilder(RecipeCategory category, ItemLike result, ItemLike base) {
        this.shaped(category, result).define('#', base).pattern("#").pattern("#").unlockedBy(getHasName(base), this.has(base)).save(this.output);
    }

    protected ShapedRecipeBuilder chiseledBuilder(RecipeCategory category, ItemLike result, Ingredient base) {
        return this.shaped(category, result).define('#', base).pattern("#").pattern("#");
    }

    protected void stonecutterResultFromBase(RecipeCategory category, ItemLike result, ItemLike base) {
        this.stonecutterResultFromBase(category, result, base, 1);
    }

    protected void stonecutterResultFromBase(RecipeCategory category, ItemLike result, ItemLike base, int count) {
        SingleItemRecipeBuilder singleitemrecipebuilder = SingleItemRecipeBuilder.stonecutting(Ingredient.of(base), category, result, count).unlockedBy(getHasName(base), this.has(base));
        RecipeOutput recipeoutput = this.output;
        String s = getConversionRecipeName(result, base);

        singleitemrecipebuilder.save(recipeoutput, s + "_stonecutting");
    }

    private void smeltingResultFromBase(ItemLike result, ItemLike base) {
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(base), RecipeCategory.BUILDING_BLOCKS, result, 0.1F, 200).unlockedBy(getHasName(base), this.has(base)).save(this.output);
    }

    protected void nineBlockStorageRecipes(RecipeCategory unpackedFormCategory, ItemLike unpackedForm, RecipeCategory packedFormCategory, ItemLike packedForm) {
        this.nineBlockStorageRecipes(unpackedFormCategory, unpackedForm, packedFormCategory, packedForm, getSimpleRecipeName(packedForm), (String) null, getSimpleRecipeName(unpackedForm), (String) null);
    }

    protected void nineBlockStorageRecipesWithCustomPacking(RecipeCategory unpackedFormCategory, ItemLike unpackedForm, RecipeCategory packedFormCategory, ItemLike packedForm, String packingRecipeId, String packingRecipeGroup) {
        this.nineBlockStorageRecipes(unpackedFormCategory, unpackedForm, packedFormCategory, packedForm, packingRecipeId, packingRecipeGroup, getSimpleRecipeName(unpackedForm), (String) null);
    }

    protected void nineBlockStorageRecipesRecipesWithCustomUnpacking(RecipeCategory unpackedFormCategory, ItemLike unpackedForm, RecipeCategory packedFormCategory, ItemLike packedForm, String unpackingRecipeId, String unpackingRecipeGroup) {
        this.nineBlockStorageRecipes(unpackedFormCategory, unpackedForm, packedFormCategory, packedForm, getSimpleRecipeName(packedForm), (String) null, unpackingRecipeId, unpackingRecipeGroup);
    }

    private void nineBlockStorageRecipes(RecipeCategory unpackedFormCategory, ItemLike unpackedForm, RecipeCategory packedFormCategory, ItemLike packedForm, String packingRecipeId, @Nullable String packingRecipeGroup, String unpackingRecipeId, @Nullable String unpackingRecipeGroup) {
        this.shapeless(unpackedFormCategory, unpackedForm, 9).requires(packedForm).group(unpackingRecipeGroup).unlockedBy(getHasName(packedForm), this.has(packedForm)).save(this.output, ResourceKey.create(Registries.RECIPE, Identifier.parse(unpackingRecipeId)));
        this.shaped(packedFormCategory, packedForm).define('#', unpackedForm).pattern("###").pattern("###").pattern("###").group(packingRecipeGroup).unlockedBy(getHasName(unpackedForm), this.has(unpackedForm)).save(this.output, ResourceKey.create(Registries.RECIPE, Identifier.parse(packingRecipeId)));
    }

    protected void copySmithingTemplate(ItemLike smithingTemplate, ItemLike baseMaterial) {
        this.shaped(RecipeCategory.MISC, smithingTemplate, 2).define('#', Items.DIAMOND).define('C', baseMaterial).define('S', smithingTemplate).pattern("#S#").pattern("#C#").pattern("###").unlockedBy(getHasName(smithingTemplate), this.has(smithingTemplate)).save(this.output);
    }

    protected void copySmithingTemplate(ItemLike smithingTemplate, Ingredient baseMaterials) {
        this.shaped(RecipeCategory.MISC, smithingTemplate, 2).define('#', Items.DIAMOND).define('C', baseMaterials).define('S', smithingTemplate).pattern("#S#").pattern("#C#").pattern("###").unlockedBy(getHasName(smithingTemplate), this.has(smithingTemplate)).save(this.output);
    }

    protected <T extends AbstractCookingRecipe> void cookRecipes(String source, RecipeSerializer<T> type, AbstractCookingRecipe.Factory<T> factory, int cookingTime) {
        this.simpleCookingRecipe(source, type, factory, cookingTime, Items.BEEF, Items.COOKED_BEEF, 0.35F);
        this.simpleCookingRecipe(source, type, factory, cookingTime, Items.CHICKEN, Items.COOKED_CHICKEN, 0.35F);
        this.simpleCookingRecipe(source, type, factory, cookingTime, Items.COD, Items.COOKED_COD, 0.35F);
        this.simpleCookingRecipe(source, type, factory, cookingTime, Items.KELP, Items.DRIED_KELP, 0.1F);
        this.simpleCookingRecipe(source, type, factory, cookingTime, Items.SALMON, Items.COOKED_SALMON, 0.35F);
        this.simpleCookingRecipe(source, type, factory, cookingTime, Items.MUTTON, Items.COOKED_MUTTON, 0.35F);
        this.simpleCookingRecipe(source, type, factory, cookingTime, Items.PORKCHOP, Items.COOKED_PORKCHOP, 0.35F);
        this.simpleCookingRecipe(source, type, factory, cookingTime, Items.POTATO, Items.BAKED_POTATO, 0.35F);
        this.simpleCookingRecipe(source, type, factory, cookingTime, Items.RABBIT, Items.COOKED_RABBIT, 0.35F);
    }

    private <T extends AbstractCookingRecipe> void simpleCookingRecipe(String source, RecipeSerializer<T> type, AbstractCookingRecipe.Factory<T> factory, int cookingTime, ItemLike base, ItemLike result, float experience) {
        SimpleCookingRecipeBuilder simplecookingrecipebuilder = SimpleCookingRecipeBuilder.generic(Ingredient.of(base), RecipeCategory.FOOD, result, experience, cookingTime, type, factory).unlockedBy(getHasName(base), this.has(base));
        RecipeOutput recipeoutput = this.output;
        String s1 = getItemName(result);

        simplecookingrecipebuilder.save(recipeoutput, s1 + "_from_" + source);
    }

    protected void waxRecipes(FeatureFlagSet flagSet) {
        ((BiMap) HoneycombItem.WAXABLES.get()).forEach((block, block1) -> {
            if (block1.requiredFeatures().isSubsetOf(flagSet)) {
                Pair<RecipeCategory, String> pair = (Pair) HoneycombItem.WAXED_RECIPES.getOrDefault(block1, Pair.of(RecipeCategory.BUILDING_BLOCKS, getItemName(block1)));
                RecipeCategory recipecategory = (RecipeCategory) pair.getFirst();
                String s = (String) pair.getSecond();

                this.shapeless(recipecategory, (ItemLike) block1).requires(block).requires(Items.HONEYCOMB).group(s).unlockedBy(getHasName(block), this.has(block)).save(this.output, getConversionRecipeName(block1, Items.HONEYCOMB));
            }
        });
    }

    protected void grate(Block grateBlock, Block material) {
        this.shaped(RecipeCategory.BUILDING_BLOCKS, grateBlock, 4).define('M', material).pattern(" M ").pattern("M M").pattern(" M ").group(getItemName(grateBlock)).unlockedBy(getHasName(material), this.has(material)).save(this.output);
    }

    protected void copperBulb(Block copperBulb, Block copperMaterial) {
        this.shaped(RecipeCategory.REDSTONE, copperBulb, 4).define('C', copperMaterial).define('R', Items.REDSTONE).define('B', Items.BLAZE_ROD).pattern(" C ").pattern("CBC").pattern(" R ").unlockedBy(getHasName(copperMaterial), this.has(copperMaterial)).group(getItemName(copperBulb)).save(this.output);
    }

    protected void waxedChiseled(Block result, Block material) {
        this.shaped(RecipeCategory.BUILDING_BLOCKS, result).define('M', material).pattern(" M ").pattern(" M ").group(getItemName(result)).unlockedBy(getHasName(material), this.has(material)).save(this.output);
    }

    protected void suspiciousStew(Item item, SuspiciousEffectHolder effectHolder) {
        ItemStack itemstack = new ItemStack(Items.SUSPICIOUS_STEW.builtInRegistryHolder(), 1, DataComponentPatch.builder().set(DataComponents.SUSPICIOUS_STEW_EFFECTS, effectHolder.getSuspiciousEffects()).build());
        ShapelessRecipeBuilder shapelessrecipebuilder = this.shapeless(RecipeCategory.FOOD, itemstack).requires(Items.BOWL).requires(Items.BROWN_MUSHROOM).requires(Items.RED_MUSHROOM).requires(item).group("suspicious_stew").unlockedBy(getHasName(item), this.has(item));
        RecipeOutput recipeoutput = this.output;
        String s = getItemName(itemstack.getItem());

        shapelessrecipebuilder.save(recipeoutput, s + "_from_" + getItemName(item));
    }

    protected void generateRecipes(BlockFamily family, FeatureFlagSet flagSet) {
        family.getVariants().forEach((blockfamily_variant, block) -> {
            if (block.requiredFeatures().isSubsetOf(flagSet)) {
                RecipeProvider.FamilyRecipeProvider recipeprovider_familyrecipeprovider = (RecipeProvider.FamilyRecipeProvider) RecipeProvider.SHAPE_BUILDERS.get(blockfamily_variant);
                ItemLike itemlike = this.getBaseBlock(family, blockfamily_variant);

                if (recipeprovider_familyrecipeprovider != null) {
                    RecipeBuilder recipebuilder = recipeprovider_familyrecipeprovider.create(this, block, itemlike);

                    family.getRecipeGroupPrefix().ifPresent((s) -> {
                        recipebuilder.group(s + (blockfamily_variant == BlockFamily.Variant.CUT ? "" : "_" + blockfamily_variant.getRecipeGroup()));
                    });
                    recipebuilder.unlockedBy((String) family.getRecipeUnlockedBy().orElseGet(() -> {
                        return getHasName(itemlike);
                    }), this.has(itemlike));
                    recipebuilder.save(this.output);
                }

                if (blockfamily_variant == BlockFamily.Variant.CRACKED) {
                    this.smeltingResultFromBase(block, itemlike);
                }

            }
        });
    }

    private Block getBaseBlock(BlockFamily family, BlockFamily.Variant blockfamily_variant) {
        if (blockfamily_variant == BlockFamily.Variant.CHISELED) {
            if (!family.getVariants().containsKey(BlockFamily.Variant.SLAB)) {
                throw new IllegalStateException("Slab is not defined for the family.");
            } else {
                return family.get(BlockFamily.Variant.SLAB);
            }
        } else {
            return family.getBaseBlock();
        }
    }

    private static Criterion<EnterBlockTrigger.TriggerInstance> insideOf(Block block) {
        return CriteriaTriggers.ENTER_BLOCK.createCriterion(new EnterBlockTrigger.TriggerInstance(Optional.empty(), Optional.of(block.builtInRegistryHolder()), Optional.empty()));
    }

    private Criterion<InventoryChangeTrigger.TriggerInstance> has(MinMaxBounds.Ints count, ItemLike item) {
        return inventoryTrigger(ItemPredicate.Builder.item().of(this.items, item).withCount(count));
    }

    protected Criterion<InventoryChangeTrigger.TriggerInstance> has(ItemLike item) {
        return inventoryTrigger(ItemPredicate.Builder.item().of(this.items, item));
    }

    protected Criterion<InventoryChangeTrigger.TriggerInstance> has(TagKey<Item> tag) {
        return inventoryTrigger(ItemPredicate.Builder.item().of(this.items, tag));
    }

    private static Criterion<InventoryChangeTrigger.TriggerInstance> inventoryTrigger(ItemPredicate.Builder... predicates) {
        return inventoryTrigger((ItemPredicate[]) Arrays.stream(predicates).map(ItemPredicate.Builder::build).toArray((i) -> {
            return new ItemPredicate[i];
        }));
    }

    private static Criterion<InventoryChangeTrigger.TriggerInstance> inventoryTrigger(ItemPredicate... predicates) {
        return CriteriaTriggers.INVENTORY_CHANGED.createCriterion(new InventoryChangeTrigger.TriggerInstance(Optional.empty(), InventoryChangeTrigger.TriggerInstance.Slots.ANY, List.of(predicates)));
    }

    protected static String getHasName(ItemLike baseBlock) {
        return "has_" + getItemName(baseBlock);
    }

    protected static String getItemName(ItemLike itemLike) {
        return BuiltInRegistries.ITEM.getKey(itemLike.asItem()).getPath();
    }

    protected static String getSimpleRecipeName(ItemLike itemLike) {
        return getItemName(itemLike);
    }

    protected static String getConversionRecipeName(ItemLike product, ItemLike material) {
        String s = getItemName(product);

        return s + "_from_" + getItemName(material);
    }

    protected static String getSmeltingRecipeName(ItemLike product) {
        return getItemName(product) + "_from_smelting";
    }

    protected static String getBlastingRecipeName(ItemLike product) {
        return getItemName(product) + "_from_blasting";
    }

    protected Ingredient tag(TagKey<Item> id) {
        return Ingredient.of((HolderSet) this.items.getOrThrow(id));
    }

    protected ShapedRecipeBuilder shaped(RecipeCategory category, ItemLike item) {
        return ShapedRecipeBuilder.shaped(this.items, category, item);
    }

    protected ShapedRecipeBuilder shaped(RecipeCategory category, ItemLike item, int count) {
        return ShapedRecipeBuilder.shaped(this.items, category, item, count);
    }

    protected ShapelessRecipeBuilder shapeless(RecipeCategory category, ItemStack result) {
        return ShapelessRecipeBuilder.shapeless(this.items, category, result);
    }

    protected ShapelessRecipeBuilder shapeless(RecipeCategory category, ItemLike item) {
        return ShapelessRecipeBuilder.shapeless(this.items, category, item);
    }

    protected ShapelessRecipeBuilder shapeless(RecipeCategory category, ItemLike item, int count) {
        return ShapelessRecipeBuilder.shapeless(this.items, category, item, count);
    }

    protected abstract static class Runner implements DataProvider {

        private final PackOutput packOutput;
        private final CompletableFuture<HolderLookup.Provider> registries;

        protected Runner(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> registries) {
            this.packOutput = packOutput;
            this.registries = registries;
        }

        @Override
        public final CompletableFuture<?> run(CachedOutput cache) {
            return this.registries.thenCompose((holderlookup_provider) -> {
                final PackOutput.PathProvider packoutput_pathprovider = this.packOutput.createRegistryElementsPathProvider(Registries.RECIPE);
                final PackOutput.PathProvider packoutput_pathprovider1 = this.packOutput.createRegistryElementsPathProvider(Registries.ADVANCEMENT);
                final Set<ResourceKey<Recipe<?>>> set = Sets.newHashSet();
                final List<CompletableFuture<?>> list = new ArrayList();
                RecipeOutput recipeoutput = new RecipeOutput() {
                    @Override
                    public void accept(ResourceKey<Recipe<?>> id, Recipe<?> recipe, @Nullable AdvancementHolder advancementHolder) {
                        if (!set.add(id)) {
                            throw new IllegalStateException("Duplicate recipe " + String.valueOf(id.identifier()));
                        } else {
                            this.saveRecipe(id, recipe);
                            if (advancementHolder != null) {
                                this.saveAdvancement(advancementHolder);
                            }

                        }
                    }

                    @Override
                    public Advancement.Builder advancement() {
                        return Advancement.Builder.recipeAdvancement().parent(RecipeBuilder.ROOT_RECIPE_ADVANCEMENT);
                    }

                    @Override
                    public void includeRootAdvancement() {
                        AdvancementHolder advancementholder = Advancement.Builder.recipeAdvancement().addCriterion("impossible", CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance())).build(RecipeBuilder.ROOT_RECIPE_ADVANCEMENT);

                        this.saveAdvancement(advancementholder);
                    }

                    private void saveRecipe(ResourceKey<Recipe<?>> id, Recipe<?> recipe) {
                        list.add(DataProvider.saveStable(cache, holderlookup_provider, Recipe.CODEC, recipe, packoutput_pathprovider.json(id.identifier())));
                    }

                    private void saveAdvancement(AdvancementHolder advancementHolder) {
                        list.add(DataProvider.saveStable(cache, holderlookup_provider, Advancement.CODEC, advancementHolder.value(), packoutput_pathprovider1.json(advancementHolder.id())));
                    }
                };

                this.createRecipeProvider(holderlookup_provider, recipeoutput).buildRecipes();
                return CompletableFuture.allOf((CompletableFuture[]) list.toArray((i) -> {
                    return new CompletableFuture[i];
                }));
            });
        }

        protected abstract RecipeProvider createRecipeProvider(HolderLookup.Provider registries, RecipeOutput output);
    }

    @FunctionalInterface
    private interface FamilyRecipeProvider {

        RecipeBuilder create(RecipeProvider context, ItemLike result, ItemLike base);
    }
}
