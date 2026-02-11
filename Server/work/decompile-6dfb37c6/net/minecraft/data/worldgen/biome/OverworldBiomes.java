package net.minecraft.data.worldgen.biome;

import net.minecraft.core.HolderGetter;
import net.minecraft.data.worldgen.BiomeDefaultFeatures;
import net.minecraft.data.worldgen.Carvers;
import net.minecraft.data.worldgen.placement.AquaticPlacements;
import net.minecraft.data.worldgen.placement.MiscOverworldPlacements;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.sounds.Musics;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.attribute.BackgroundMusic;
import net.minecraft.world.attribute.EnvironmentAttributeMap;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.attribute.modifier.FloatModifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.BiomeSpecialEffects;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public class OverworldBiomes {

    protected static final int NORMAL_WATER_COLOR = 4159204;
    private static final int DARK_DRY_FOLIAGE_COLOR = 8082228;
    public static final int SWAMP_SKELETON_WEIGHT = 70;

    public OverworldBiomes() {}

    public static int calculateSkyColor(float temperature) {
        float f1 = temperature / 3.0F;

        f1 = Mth.clamp(f1, -1.0F, 1.0F);
        return ARGB.opaque(Mth.hsvToRgb(0.62222224F - f1 * 0.05F, 0.5F + f1 * 0.1F, 1.0F));
    }

    private static Biome.BiomeBuilder baseBiome(float temperature, float downfall) {
        return (new Biome.BiomeBuilder()).hasPrecipitation(true).temperature(temperature).downfall(downfall).setAttribute(EnvironmentAttributes.SKY_COLOR, calculateSkyColor(temperature)).specialEffects((new BiomeSpecialEffects.Builder()).waterColor(4159204).build());
    }

    private static void globalOverworldGeneration(BiomeGenerationSettings.Builder generation) {
        BiomeDefaultFeatures.addDefaultCarversAndLakes(generation);
        BiomeDefaultFeatures.addDefaultCrystalFormations(generation);
        BiomeDefaultFeatures.addDefaultMonsterRoom(generation);
        BiomeDefaultFeatures.addDefaultUndergroundVariety(generation);
        BiomeDefaultFeatures.addDefaultSprings(generation);
        BiomeDefaultFeatures.addSurfaceFreezing(generation);
    }

    public static Biome oldGrowthTaiga(HolderGetter<PlacedFeature> placedFeatures, HolderGetter<ConfiguredWorldCarver<?>> carvers, boolean spruce) {
        MobSpawnSettings.Builder mobspawnsettings_builder = new MobSpawnSettings.Builder();

        BiomeDefaultFeatures.farmAnimals(mobspawnsettings_builder);
        mobspawnsettings_builder.addSpawn(MobCategory.CREATURE, 8, new MobSpawnSettings.SpawnerData(EntityType.WOLF, 4, 4));
        mobspawnsettings_builder.addSpawn(MobCategory.CREATURE, 4, new MobSpawnSettings.SpawnerData(EntityType.RABBIT, 2, 3));
        mobspawnsettings_builder.addSpawn(MobCategory.CREATURE, 8, new MobSpawnSettings.SpawnerData(EntityType.FOX, 2, 4));
        if (spruce) {
            BiomeDefaultFeatures.commonSpawns(mobspawnsettings_builder);
        } else {
            BiomeDefaultFeatures.caveSpawns(mobspawnsettings_builder);
            BiomeDefaultFeatures.monsters(mobspawnsettings_builder, 100, 25, 0, 100, false);
        }

        BiomeGenerationSettings.Builder biomegenerationsettings_builder = new BiomeGenerationSettings.Builder(placedFeatures, carvers);

        globalOverworldGeneration(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addMossyStoneBlock(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addFerns(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultOres(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultSoftDisks(biomegenerationsettings_builder);
        biomegenerationsettings_builder.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, spruce ? VegetationPlacements.TREES_OLD_GROWTH_SPRUCE_TAIGA : VegetationPlacements.TREES_OLD_GROWTH_PINE_TAIGA);
        BiomeDefaultFeatures.addDefaultFlowers(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addGiantTaigaVegetation(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultMushrooms(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultExtraVegetation(biomegenerationsettings_builder, true);
        BiomeDefaultFeatures.addCommonBerryBushes(biomegenerationsettings_builder);
        return baseBiome(spruce ? 0.25F : 0.3F, 0.8F).setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_OLD_GROWTH_TAIGA)).mobSpawnSettings(mobspawnsettings_builder.build()).generationSettings(biomegenerationsettings_builder.build()).build();
    }

    public static Biome sparseJungle(HolderGetter<PlacedFeature> placedFeatures, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        MobSpawnSettings.Builder mobspawnsettings_builder = new MobSpawnSettings.Builder();

        BiomeDefaultFeatures.baseJungleSpawns(mobspawnsettings_builder);
        mobspawnsettings_builder.addSpawn(MobCategory.CREATURE, 8, new MobSpawnSettings.SpawnerData(EntityType.WOLF, 2, 4));
        return baseJungle(placedFeatures, carvers, 0.8F, false, true, false).mobSpawnSettings(mobspawnsettings_builder.build()).setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_SPARSE_JUNGLE)).build();
    }

    public static Biome jungle(HolderGetter<PlacedFeature> placedFeatures, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        MobSpawnSettings.Builder mobspawnsettings_builder = new MobSpawnSettings.Builder();

        BiomeDefaultFeatures.baseJungleSpawns(mobspawnsettings_builder);
        mobspawnsettings_builder.addSpawn(MobCategory.CREATURE, 40, new MobSpawnSettings.SpawnerData(EntityType.PARROT, 1, 2)).addSpawn(MobCategory.MONSTER, 2, new MobSpawnSettings.SpawnerData(EntityType.OCELOT, 1, 3)).addSpawn(MobCategory.CREATURE, 1, new MobSpawnSettings.SpawnerData(EntityType.PANDA, 1, 2));
        return baseJungle(placedFeatures, carvers, 0.9F, false, false, true).mobSpawnSettings(mobspawnsettings_builder.build()).setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_JUNGLE)).setAttribute(EnvironmentAttributes.INCREASED_FIRE_BURNOUT, true).build();
    }

    public static Biome bambooJungle(HolderGetter<PlacedFeature> placedFeatures, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        MobSpawnSettings.Builder mobspawnsettings_builder = new MobSpawnSettings.Builder();

        BiomeDefaultFeatures.baseJungleSpawns(mobspawnsettings_builder);
        mobspawnsettings_builder.addSpawn(MobCategory.CREATURE, 40, new MobSpawnSettings.SpawnerData(EntityType.PARROT, 1, 2)).addSpawn(MobCategory.CREATURE, 80, new MobSpawnSettings.SpawnerData(EntityType.PANDA, 1, 2)).addSpawn(MobCategory.MONSTER, 2, new MobSpawnSettings.SpawnerData(EntityType.OCELOT, 1, 1));
        return baseJungle(placedFeatures, carvers, 0.9F, true, false, true).mobSpawnSettings(mobspawnsettings_builder.build()).setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_BAMBOO_JUNGLE)).setAttribute(EnvironmentAttributes.INCREASED_FIRE_BURNOUT, true).build();
    }

    private static Biome.BiomeBuilder baseJungle(HolderGetter<PlacedFeature> placedFeatures, HolderGetter<ConfiguredWorldCarver<?>> carvers, float downfall, boolean bamboo, boolean sparse, boolean core) {
        BiomeGenerationSettings.Builder biomegenerationsettings_builder = new BiomeGenerationSettings.Builder(placedFeatures, carvers);

        globalOverworldGeneration(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultOres(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultSoftDisks(biomegenerationsettings_builder);
        if (bamboo) {
            BiomeDefaultFeatures.addBambooVegetation(biomegenerationsettings_builder);
        } else {
            if (core) {
                BiomeDefaultFeatures.addLightBambooVegetation(biomegenerationsettings_builder);
            }

            if (sparse) {
                BiomeDefaultFeatures.addSparseJungleTrees(biomegenerationsettings_builder);
            } else {
                BiomeDefaultFeatures.addJungleTrees(biomegenerationsettings_builder);
            }
        }

        BiomeDefaultFeatures.addWarmFlowers(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addJungleGrass(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultMushrooms(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultExtraVegetation(biomegenerationsettings_builder, true);
        BiomeDefaultFeatures.addJungleVines(biomegenerationsettings_builder);
        if (sparse) {
            BiomeDefaultFeatures.addSparseJungleMelons(biomegenerationsettings_builder);
        } else {
            BiomeDefaultFeatures.addJungleMelons(biomegenerationsettings_builder);
        }

        return baseBiome(0.95F, downfall).generationSettings(biomegenerationsettings_builder.build());
    }

    public static Biome windsweptHills(HolderGetter<PlacedFeature> placedFeatures, HolderGetter<ConfiguredWorldCarver<?>> carvers, boolean moreTrees) {
        MobSpawnSettings.Builder mobspawnsettings_builder = new MobSpawnSettings.Builder();

        BiomeDefaultFeatures.farmAnimals(mobspawnsettings_builder);
        mobspawnsettings_builder.addSpawn(MobCategory.CREATURE, 5, new MobSpawnSettings.SpawnerData(EntityType.LLAMA, 4, 6));
        BiomeDefaultFeatures.commonSpawns(mobspawnsettings_builder);
        BiomeGenerationSettings.Builder biomegenerationsettings_builder = new BiomeGenerationSettings.Builder(placedFeatures, carvers);

        globalOverworldGeneration(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultOres(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultSoftDisks(biomegenerationsettings_builder);
        if (moreTrees) {
            BiomeDefaultFeatures.addMountainForestTrees(biomegenerationsettings_builder);
        } else {
            BiomeDefaultFeatures.addMountainTrees(biomegenerationsettings_builder);
        }

        BiomeDefaultFeatures.addBushes(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultFlowers(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultGrass(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultMushrooms(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultExtraVegetation(biomegenerationsettings_builder, true);
        BiomeDefaultFeatures.addExtraEmeralds(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addInfestedStone(biomegenerationsettings_builder);
        return baseBiome(0.2F, 0.3F).mobSpawnSettings(mobspawnsettings_builder.build()).generationSettings(biomegenerationsettings_builder.build()).build();
    }

    public static Biome desert(HolderGetter<PlacedFeature> placedFeatures, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        MobSpawnSettings.Builder mobspawnsettings_builder = new MobSpawnSettings.Builder();

        BiomeDefaultFeatures.desertSpawns(mobspawnsettings_builder);
        BiomeGenerationSettings.Builder biomegenerationsettings_builder = new BiomeGenerationSettings.Builder(placedFeatures, carvers);

        BiomeDefaultFeatures.addFossilDecoration(biomegenerationsettings_builder);
        globalOverworldGeneration(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultOres(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultSoftDisks(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultFlowers(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultGrass(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDesertVegetation(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultMushrooms(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDesertExtraVegetation(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDesertExtraDecoration(biomegenerationsettings_builder);
        return baseBiome(2.0F, 0.0F).hasPrecipitation(false).setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_DESERT)).setAttribute(EnvironmentAttributes.SNOW_GOLEM_MELTS, true).mobSpawnSettings(mobspawnsettings_builder.build()).generationSettings(biomegenerationsettings_builder.build()).build();
    }

    public static Biome plains(HolderGetter<PlacedFeature> placedFeatures, HolderGetter<ConfiguredWorldCarver<?>> carvers, boolean sunflower, boolean snowy, boolean spikes) {
        MobSpawnSettings.Builder mobspawnsettings_builder = new MobSpawnSettings.Builder();
        BiomeGenerationSettings.Builder biomegenerationsettings_builder = new BiomeGenerationSettings.Builder(placedFeatures, carvers);

        globalOverworldGeneration(biomegenerationsettings_builder);
        if (snowy) {
            mobspawnsettings_builder.creatureGenerationProbability(0.07F);
            BiomeDefaultFeatures.snowySpawns(mobspawnsettings_builder, !spikes);
            if (spikes) {
                biomegenerationsettings_builder.addFeature(GenerationStep.Decoration.SURFACE_STRUCTURES, MiscOverworldPlacements.ICE_SPIKE);
                biomegenerationsettings_builder.addFeature(GenerationStep.Decoration.SURFACE_STRUCTURES, MiscOverworldPlacements.ICE_PATCH);
            }
        } else {
            BiomeDefaultFeatures.plainsSpawns(mobspawnsettings_builder);
            BiomeDefaultFeatures.addPlainGrass(biomegenerationsettings_builder);
            if (sunflower) {
                biomegenerationsettings_builder.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_SUNFLOWER);
            } else {
                BiomeDefaultFeatures.addBushes(biomegenerationsettings_builder);
            }
        }

        BiomeDefaultFeatures.addDefaultOres(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultSoftDisks(biomegenerationsettings_builder);
        if (snowy) {
            BiomeDefaultFeatures.addSnowyTrees(biomegenerationsettings_builder);
            BiomeDefaultFeatures.addDefaultFlowers(biomegenerationsettings_builder);
            BiomeDefaultFeatures.addDefaultGrass(biomegenerationsettings_builder);
        } else {
            BiomeDefaultFeatures.addPlainVegetation(biomegenerationsettings_builder);
        }

        BiomeDefaultFeatures.addDefaultMushrooms(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultExtraVegetation(biomegenerationsettings_builder, true);
        return baseBiome(snowy ? 0.0F : 0.8F, snowy ? 0.5F : 0.4F).mobSpawnSettings(mobspawnsettings_builder.build()).generationSettings(biomegenerationsettings_builder.build()).build();
    }

    public static Biome mushroomFields(HolderGetter<PlacedFeature> placedFeatures, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        MobSpawnSettings.Builder mobspawnsettings_builder = new MobSpawnSettings.Builder();

        BiomeDefaultFeatures.mooshroomSpawns(mobspawnsettings_builder);
        BiomeGenerationSettings.Builder biomegenerationsettings_builder = new BiomeGenerationSettings.Builder(placedFeatures, carvers);

        globalOverworldGeneration(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultOres(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultSoftDisks(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addMushroomFieldVegetation(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addNearWaterVegetation(biomegenerationsettings_builder);
        return baseBiome(0.9F, 1.0F).setAttribute(EnvironmentAttributes.INCREASED_FIRE_BURNOUT, true).setAttribute(EnvironmentAttributes.CAN_PILLAGER_PATROL_SPAWN, false).mobSpawnSettings(mobspawnsettings_builder.build()).generationSettings(biomegenerationsettings_builder.build()).build();
    }

    public static Biome savanna(HolderGetter<PlacedFeature> placedFeatures, HolderGetter<ConfiguredWorldCarver<?>> carvers, boolean shattered, boolean plateau) {
        BiomeGenerationSettings.Builder biomegenerationsettings_builder = new BiomeGenerationSettings.Builder(placedFeatures, carvers);

        globalOverworldGeneration(biomegenerationsettings_builder);
        if (!shattered) {
            BiomeDefaultFeatures.addSavannaGrass(biomegenerationsettings_builder);
        }

        BiomeDefaultFeatures.addDefaultOres(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultSoftDisks(biomegenerationsettings_builder);
        if (shattered) {
            BiomeDefaultFeatures.addShatteredSavannaTrees(biomegenerationsettings_builder);
            BiomeDefaultFeatures.addDefaultFlowers(biomegenerationsettings_builder);
            BiomeDefaultFeatures.addShatteredSavannaGrass(biomegenerationsettings_builder);
        } else {
            BiomeDefaultFeatures.addSavannaTrees(biomegenerationsettings_builder);
            BiomeDefaultFeatures.addWarmFlowers(biomegenerationsettings_builder);
            BiomeDefaultFeatures.addSavannaExtraGrass(biomegenerationsettings_builder);
        }

        BiomeDefaultFeatures.addDefaultMushrooms(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultExtraVegetation(biomegenerationsettings_builder, true);
        MobSpawnSettings.Builder mobspawnsettings_builder = new MobSpawnSettings.Builder();

        BiomeDefaultFeatures.farmAnimals(mobspawnsettings_builder);
        mobspawnsettings_builder.addSpawn(MobCategory.CREATURE, 1, new MobSpawnSettings.SpawnerData(EntityType.HORSE, 2, 6)).addSpawn(MobCategory.CREATURE, 1, new MobSpawnSettings.SpawnerData(EntityType.DONKEY, 1, 1)).addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.ARMADILLO, 2, 3));
        BiomeDefaultFeatures.commonSpawnWithZombieHorse(mobspawnsettings_builder);
        if (plateau) {
            mobspawnsettings_builder.addSpawn(MobCategory.CREATURE, 8, new MobSpawnSettings.SpawnerData(EntityType.LLAMA, 4, 4));
            mobspawnsettings_builder.addSpawn(MobCategory.CREATURE, 8, new MobSpawnSettings.SpawnerData(EntityType.WOLF, 4, 8));
        }

        return baseBiome(2.0F, 0.0F).hasPrecipitation(false).setAttribute(EnvironmentAttributes.SNOW_GOLEM_MELTS, true).mobSpawnSettings(mobspawnsettings_builder.build()).generationSettings(biomegenerationsettings_builder.build()).build();
    }

    public static Biome badlands(HolderGetter<PlacedFeature> placedFeatures, HolderGetter<ConfiguredWorldCarver<?>> carvers, boolean wooded) {
        MobSpawnSettings.Builder mobspawnsettings_builder = new MobSpawnSettings.Builder();

        BiomeDefaultFeatures.farmAnimals(mobspawnsettings_builder);
        BiomeDefaultFeatures.commonSpawns(mobspawnsettings_builder);
        mobspawnsettings_builder.addSpawn(MobCategory.CREATURE, 6, new MobSpawnSettings.SpawnerData(EntityType.ARMADILLO, 1, 2));
        mobspawnsettings_builder.creatureGenerationProbability(0.03F);
        if (wooded) {
            mobspawnsettings_builder.addSpawn(MobCategory.CREATURE, 2, new MobSpawnSettings.SpawnerData(EntityType.WOLF, 4, 8));
            mobspawnsettings_builder.creatureGenerationProbability(0.04F);
        }

        BiomeGenerationSettings.Builder biomegenerationsettings_builder = new BiomeGenerationSettings.Builder(placedFeatures, carvers);

        globalOverworldGeneration(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultOres(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addExtraGold(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultSoftDisks(biomegenerationsettings_builder);
        if (wooded) {
            BiomeDefaultFeatures.addBadlandsTrees(biomegenerationsettings_builder);
        }

        BiomeDefaultFeatures.addBadlandGrass(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultMushrooms(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addBadlandExtraVegetation(biomegenerationsettings_builder);
        return baseBiome(2.0F, 0.0F).hasPrecipitation(false).setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_BADLANDS)).setAttribute(EnvironmentAttributes.SNOW_GOLEM_MELTS, true).specialEffects((new BiomeSpecialEffects.Builder()).waterColor(4159204).foliageColorOverride(10387789).grassColorOverride(9470285).build()).mobSpawnSettings(mobspawnsettings_builder.build()).generationSettings(biomegenerationsettings_builder.build()).build();
    }

    private static Biome.BiomeBuilder baseOcean() {
        return baseBiome(0.5F, 0.5F).setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, BackgroundMusic.OVERWORLD.withUnderwater(Musics.UNDER_WATER));
    }

    private static BiomeGenerationSettings.Builder baseOceanGeneration(HolderGetter<PlacedFeature> placedFeatures, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder biomegenerationsettings_builder = new BiomeGenerationSettings.Builder(placedFeatures, carvers);

        globalOverworldGeneration(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultOres(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultSoftDisks(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addWaterTrees(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultFlowers(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultGrass(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultMushrooms(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultExtraVegetation(biomegenerationsettings_builder, true);
        return biomegenerationsettings_builder;
    }

    public static Biome coldOcean(HolderGetter<PlacedFeature> placedFeatures, HolderGetter<ConfiguredWorldCarver<?>> carvers, boolean deep) {
        MobSpawnSettings.Builder mobspawnsettings_builder = new MobSpawnSettings.Builder();

        BiomeDefaultFeatures.oceanSpawns(mobspawnsettings_builder, 3, 4, 15);
        mobspawnsettings_builder.addSpawn(MobCategory.WATER_AMBIENT, 15, new MobSpawnSettings.SpawnerData(EntityType.SALMON, 1, 5));
        mobspawnsettings_builder.addSpawn(MobCategory.WATER_CREATURE, 2, new MobSpawnSettings.SpawnerData(EntityType.NAUTILUS, 1, 1));
        BiomeGenerationSettings.Builder biomegenerationsettings_builder = baseOceanGeneration(placedFeatures, carvers);

        biomegenerationsettings_builder.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, deep ? AquaticPlacements.SEAGRASS_DEEP_COLD : AquaticPlacements.SEAGRASS_COLD);
        BiomeDefaultFeatures.addColdOceanExtraVegetation(biomegenerationsettings_builder);
        return baseOcean().specialEffects((new BiomeSpecialEffects.Builder()).waterColor(4020182).build()).mobSpawnSettings(mobspawnsettings_builder.build()).generationSettings(biomegenerationsettings_builder.build()).build();
    }

    public static Biome ocean(HolderGetter<PlacedFeature> placedFeatures, HolderGetter<ConfiguredWorldCarver<?>> carvers, boolean deep) {
        MobSpawnSettings.Builder mobspawnsettings_builder = new MobSpawnSettings.Builder();

        BiomeDefaultFeatures.oceanSpawns(mobspawnsettings_builder, 1, 4, 10);
        mobspawnsettings_builder.addSpawn(MobCategory.WATER_CREATURE, 1, new MobSpawnSettings.SpawnerData(EntityType.DOLPHIN, 1, 2)).addSpawn(MobCategory.WATER_CREATURE, 5, new MobSpawnSettings.SpawnerData(EntityType.NAUTILUS, 1, 1));
        BiomeGenerationSettings.Builder biomegenerationsettings_builder = baseOceanGeneration(placedFeatures, carvers);

        biomegenerationsettings_builder.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, deep ? AquaticPlacements.SEAGRASS_DEEP : AquaticPlacements.SEAGRASS_NORMAL);
        BiomeDefaultFeatures.addColdOceanExtraVegetation(biomegenerationsettings_builder);
        return baseOcean().mobSpawnSettings(mobspawnsettings_builder.build()).generationSettings(biomegenerationsettings_builder.build()).build();
    }

    public static Biome lukeWarmOcean(HolderGetter<PlacedFeature> placedFeatures, HolderGetter<ConfiguredWorldCarver<?>> carvers, boolean deep) {
        MobSpawnSettings.Builder mobspawnsettings_builder = new MobSpawnSettings.Builder();

        if (deep) {
            BiomeDefaultFeatures.oceanSpawns(mobspawnsettings_builder, 8, 4, 8);
        } else {
            BiomeDefaultFeatures.oceanSpawns(mobspawnsettings_builder, 10, 2, 15);
        }

        mobspawnsettings_builder.addSpawn(MobCategory.WATER_AMBIENT, 5, new MobSpawnSettings.SpawnerData(EntityType.PUFFERFISH, 1, 3)).addSpawn(MobCategory.WATER_AMBIENT, 25, new MobSpawnSettings.SpawnerData(EntityType.TROPICAL_FISH, 8, 8)).addSpawn(MobCategory.WATER_CREATURE, 2, new MobSpawnSettings.SpawnerData(EntityType.DOLPHIN, 1, 2)).addSpawn(MobCategory.WATER_CREATURE, 5, new MobSpawnSettings.SpawnerData(EntityType.NAUTILUS, 1, 1));
        BiomeGenerationSettings.Builder biomegenerationsettings_builder = baseOceanGeneration(placedFeatures, carvers);

        biomegenerationsettings_builder.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, deep ? AquaticPlacements.SEAGRASS_DEEP_WARM : AquaticPlacements.SEAGRASS_WARM);
        BiomeDefaultFeatures.addLukeWarmKelp(biomegenerationsettings_builder);
        return baseOcean().setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, -16509389).specialEffects((new BiomeSpecialEffects.Builder()).waterColor(4566514).build()).mobSpawnSettings(mobspawnsettings_builder.build()).generationSettings(biomegenerationsettings_builder.build()).build();
    }

    public static Biome warmOcean(HolderGetter<PlacedFeature> placedFeatures, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        MobSpawnSettings.Builder mobspawnsettings_builder = (new MobSpawnSettings.Builder()).addSpawn(MobCategory.WATER_AMBIENT, 15, new MobSpawnSettings.SpawnerData(EntityType.PUFFERFISH, 1, 3)).addSpawn(MobCategory.WATER_CREATURE, 5, new MobSpawnSettings.SpawnerData(EntityType.NAUTILUS, 1, 1));

        BiomeDefaultFeatures.warmOceanSpawns(mobspawnsettings_builder, 10, 4);
        BiomeGenerationSettings.Builder biomegenerationsettings_builder = baseOceanGeneration(placedFeatures, carvers).addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, AquaticPlacements.WARM_OCEAN_VEGETATION).addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, AquaticPlacements.SEAGRASS_WARM).addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, AquaticPlacements.SEA_PICKLE);

        return baseOcean().setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, -16507085).specialEffects((new BiomeSpecialEffects.Builder()).waterColor(4445678).build()).mobSpawnSettings(mobspawnsettings_builder.build()).generationSettings(biomegenerationsettings_builder.build()).build();
    }

    public static Biome frozenOcean(HolderGetter<PlacedFeature> placedFeatures, HolderGetter<ConfiguredWorldCarver<?>> carvers, boolean deep) {
        MobSpawnSettings.Builder mobspawnsettings_builder = (new MobSpawnSettings.Builder()).addSpawn(MobCategory.WATER_CREATURE, 1, new MobSpawnSettings.SpawnerData(EntityType.SQUID, 1, 4)).addSpawn(MobCategory.WATER_AMBIENT, 15, new MobSpawnSettings.SpawnerData(EntityType.SALMON, 1, 5)).addSpawn(MobCategory.CREATURE, 1, new MobSpawnSettings.SpawnerData(EntityType.POLAR_BEAR, 1, 2)).addSpawn(MobCategory.WATER_CREATURE, 2, new MobSpawnSettings.SpawnerData(EntityType.NAUTILUS, 1, 1));

        BiomeDefaultFeatures.commonSpawns(mobspawnsettings_builder);
        mobspawnsettings_builder.addSpawn(MobCategory.MONSTER, 5, new MobSpawnSettings.SpawnerData(EntityType.DROWNED, 1, 1));
        float f = deep ? 0.5F : 0.0F;
        BiomeGenerationSettings.Builder biomegenerationsettings_builder = new BiomeGenerationSettings.Builder(placedFeatures, carvers);

        BiomeDefaultFeatures.addIcebergs(biomegenerationsettings_builder);
        globalOverworldGeneration(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addBlueIce(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultOres(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultSoftDisks(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addWaterTrees(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultFlowers(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultGrass(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultMushrooms(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultExtraVegetation(biomegenerationsettings_builder, true);
        return baseBiome(f, 0.5F).temperatureAdjustment(Biome.TemperatureModifier.FROZEN).specialEffects((new BiomeSpecialEffects.Builder()).waterColor(3750089).build()).mobSpawnSettings(mobspawnsettings_builder.build()).generationSettings(biomegenerationsettings_builder.build()).build();
    }

    public static Biome forest(HolderGetter<PlacedFeature> placedFeatures, HolderGetter<ConfiguredWorldCarver<?>> carvers, boolean birch, boolean tall, boolean flower) {
        BiomeGenerationSettings.Builder biomegenerationsettings_builder = new BiomeGenerationSettings.Builder(placedFeatures, carvers);

        globalOverworldGeneration(biomegenerationsettings_builder);
        BackgroundMusic backgroundmusic;

        if (flower) {
            backgroundmusic = new BackgroundMusic(SoundEvents.MUSIC_BIOME_FLOWER_FOREST);
            biomegenerationsettings_builder.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.FLOWER_FOREST_FLOWERS);
        } else {
            backgroundmusic = new BackgroundMusic(SoundEvents.MUSIC_BIOME_FOREST);
            BiomeDefaultFeatures.addForestFlowers(biomegenerationsettings_builder);
        }

        BiomeDefaultFeatures.addDefaultOres(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultSoftDisks(biomegenerationsettings_builder);
        if (flower) {
            biomegenerationsettings_builder.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.TREES_FLOWER_FOREST);
            biomegenerationsettings_builder.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.FLOWER_FLOWER_FOREST);
            BiomeDefaultFeatures.addDefaultGrass(biomegenerationsettings_builder);
        } else {
            if (birch) {
                BiomeDefaultFeatures.addBirchForestFlowers(biomegenerationsettings_builder);
                if (tall) {
                    BiomeDefaultFeatures.addTallBirchTrees(biomegenerationsettings_builder);
                } else {
                    BiomeDefaultFeatures.addBirchTrees(biomegenerationsettings_builder);
                }
            } else {
                BiomeDefaultFeatures.addOtherBirchTrees(biomegenerationsettings_builder);
            }

            BiomeDefaultFeatures.addBushes(biomegenerationsettings_builder);
            BiomeDefaultFeatures.addDefaultFlowers(biomegenerationsettings_builder);
            BiomeDefaultFeatures.addForestGrass(biomegenerationsettings_builder);
        }

        BiomeDefaultFeatures.addDefaultMushrooms(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultExtraVegetation(biomegenerationsettings_builder, true);
        MobSpawnSettings.Builder mobspawnsettings_builder = new MobSpawnSettings.Builder();

        BiomeDefaultFeatures.farmAnimals(mobspawnsettings_builder);
        BiomeDefaultFeatures.commonSpawns(mobspawnsettings_builder);
        if (flower) {
            mobspawnsettings_builder.addSpawn(MobCategory.CREATURE, 4, new MobSpawnSettings.SpawnerData(EntityType.RABBIT, 2, 3));
        } else if (!birch) {
            mobspawnsettings_builder.addSpawn(MobCategory.CREATURE, 5, new MobSpawnSettings.SpawnerData(EntityType.WOLF, 4, 4));
        }

        return baseBiome(birch ? 0.6F : 0.7F, birch ? 0.6F : 0.8F).setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, backgroundmusic).mobSpawnSettings(mobspawnsettings_builder.build()).generationSettings(biomegenerationsettings_builder.build()).build();
    }

    public static Biome taiga(HolderGetter<PlacedFeature> placedFeatures, HolderGetter<ConfiguredWorldCarver<?>> carvers, boolean snowy) {
        MobSpawnSettings.Builder mobspawnsettings_builder = new MobSpawnSettings.Builder();

        BiomeDefaultFeatures.farmAnimals(mobspawnsettings_builder);
        mobspawnsettings_builder.addSpawn(MobCategory.CREATURE, 8, new MobSpawnSettings.SpawnerData(EntityType.WOLF, 4, 4)).addSpawn(MobCategory.CREATURE, 4, new MobSpawnSettings.SpawnerData(EntityType.RABBIT, 2, 3)).addSpawn(MobCategory.CREATURE, 8, new MobSpawnSettings.SpawnerData(EntityType.FOX, 2, 4));
        BiomeDefaultFeatures.commonSpawns(mobspawnsettings_builder);
        BiomeGenerationSettings.Builder biomegenerationsettings_builder = new BiomeGenerationSettings.Builder(placedFeatures, carvers);

        globalOverworldGeneration(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addFerns(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultOres(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultSoftDisks(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addTaigaTrees(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultFlowers(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addTaigaGrass(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultExtraVegetation(biomegenerationsettings_builder, true);
        if (snowy) {
            BiomeDefaultFeatures.addRareBerryBushes(biomegenerationsettings_builder);
        } else {
            BiomeDefaultFeatures.addCommonBerryBushes(biomegenerationsettings_builder);
        }

        int i = snowy ? 4020182 : 4159204;

        return baseBiome(snowy ? -0.5F : 0.25F, snowy ? 0.4F : 0.8F).specialEffects((new BiomeSpecialEffects.Builder()).waterColor(i).build()).mobSpawnSettings(mobspawnsettings_builder.build()).generationSettings(biomegenerationsettings_builder.build()).build();
    }

    public static Biome darkForest(HolderGetter<PlacedFeature> placedFeatures, HolderGetter<ConfiguredWorldCarver<?>> carvers, boolean isPaleGarden) {
        MobSpawnSettings.Builder mobspawnsettings_builder = new MobSpawnSettings.Builder();

        if (!isPaleGarden) {
            BiomeDefaultFeatures.farmAnimals(mobspawnsettings_builder);
        }

        BiomeDefaultFeatures.commonSpawns(mobspawnsettings_builder);
        BiomeGenerationSettings.Builder biomegenerationsettings_builder = new BiomeGenerationSettings.Builder(placedFeatures, carvers);

        globalOverworldGeneration(biomegenerationsettings_builder);
        biomegenerationsettings_builder.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, isPaleGarden ? VegetationPlacements.PALE_GARDEN_VEGETATION : VegetationPlacements.DARK_FOREST_VEGETATION);
        if (!isPaleGarden) {
            BiomeDefaultFeatures.addForestFlowers(biomegenerationsettings_builder);
        } else {
            biomegenerationsettings_builder.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PALE_MOSS_PATCH);
            biomegenerationsettings_builder.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PALE_GARDEN_FLOWERS);
        }

        BiomeDefaultFeatures.addDefaultOres(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultSoftDisks(biomegenerationsettings_builder);
        if (!isPaleGarden) {
            BiomeDefaultFeatures.addDefaultFlowers(biomegenerationsettings_builder);
        } else {
            biomegenerationsettings_builder.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.FLOWER_PALE_GARDEN);
        }

        BiomeDefaultFeatures.addForestGrass(biomegenerationsettings_builder);
        if (!isPaleGarden) {
            BiomeDefaultFeatures.addDefaultMushrooms(biomegenerationsettings_builder);
            BiomeDefaultFeatures.addLeafLitterPatch(biomegenerationsettings_builder);
        }

        BiomeDefaultFeatures.addDefaultExtraVegetation(biomegenerationsettings_builder, true);
        EnvironmentAttributeMap environmentattributemap = EnvironmentAttributeMap.builder().set(EnvironmentAttributes.SKY_COLOR, -4605511).set(EnvironmentAttributes.FOG_COLOR, -8292496).set(EnvironmentAttributes.WATER_FOG_COLOR, -11179648).set(EnvironmentAttributes.BACKGROUND_MUSIC, BackgroundMusic.EMPTY).set(EnvironmentAttributes.MUSIC_VOLUME, 0.0F).build();
        EnvironmentAttributeMap environmentattributemap1 = EnvironmentAttributeMap.builder().set(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_FOREST)).build();

        return baseBiome(0.7F, 0.8F).putAttributes(isPaleGarden ? environmentattributemap : environmentattributemap1).specialEffects(isPaleGarden ? (new BiomeSpecialEffects.Builder()).waterColor(7768221).grassColorOverride(7832178).foliageColorOverride(8883574).dryFoliageColorOverride(10528412).build() : (new BiomeSpecialEffects.Builder()).waterColor(4159204).dryFoliageColorOverride(8082228).grassColorModifier(BiomeSpecialEffects.GrassColorModifier.DARK_FOREST).build()).mobSpawnSettings(mobspawnsettings_builder.build()).generationSettings(biomegenerationsettings_builder.build()).build();
    }

    public static Biome swamp(HolderGetter<PlacedFeature> placedFeatures, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        MobSpawnSettings.Builder mobspawnsettings_builder = new MobSpawnSettings.Builder();

        BiomeDefaultFeatures.farmAnimals(mobspawnsettings_builder);
        BiomeDefaultFeatures.swampSpawns(mobspawnsettings_builder, 70);
        BiomeGenerationSettings.Builder biomegenerationsettings_builder = new BiomeGenerationSettings.Builder(placedFeatures, carvers);

        BiomeDefaultFeatures.addFossilDecoration(biomegenerationsettings_builder);
        globalOverworldGeneration(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultOres(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addSwampClayDisk(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addSwampVegetation(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultMushrooms(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addSwampExtraVegetation(biomegenerationsettings_builder);
        biomegenerationsettings_builder.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, AquaticPlacements.SEAGRASS_SWAMP);
        return baseBiome(0.8F, 0.9F).setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, -14474473).modifyAttribute(EnvironmentAttributes.WATER_FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.85F).setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_SWAMP)).setAttribute(EnvironmentAttributes.INCREASED_FIRE_BURNOUT, true).specialEffects((new BiomeSpecialEffects.Builder()).waterColor(6388580).foliageColorOverride(6975545).dryFoliageColorOverride(8082228).grassColorModifier(BiomeSpecialEffects.GrassColorModifier.SWAMP).build()).mobSpawnSettings(mobspawnsettings_builder.build()).generationSettings(biomegenerationsettings_builder.build()).build();
    }

    public static Biome mangroveSwamp(HolderGetter<PlacedFeature> placedFeatures, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        MobSpawnSettings.Builder mobspawnsettings_builder = new MobSpawnSettings.Builder();

        BiomeDefaultFeatures.swampSpawns(mobspawnsettings_builder, 70);
        mobspawnsettings_builder.addSpawn(MobCategory.WATER_AMBIENT, 25, new MobSpawnSettings.SpawnerData(EntityType.TROPICAL_FISH, 8, 8));
        BiomeGenerationSettings.Builder biomegenerationsettings_builder = new BiomeGenerationSettings.Builder(placedFeatures, carvers);

        BiomeDefaultFeatures.addFossilDecoration(biomegenerationsettings_builder);
        globalOverworldGeneration(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultOres(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addMangroveSwampDisks(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addMangroveSwampVegetation(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addMangroveSwampExtraVegetation(biomegenerationsettings_builder);
        return baseBiome(0.8F, 0.9F).setAttribute(EnvironmentAttributes.FOG_COLOR, -4138753).setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, -11699616).modifyAttribute(EnvironmentAttributes.WATER_FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.85F).setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_SWAMP)).setAttribute(EnvironmentAttributes.INCREASED_FIRE_BURNOUT, true).specialEffects((new BiomeSpecialEffects.Builder()).waterColor(3832426).foliageColorOverride(9285927).dryFoliageColorOverride(8082228).grassColorModifier(BiomeSpecialEffects.GrassColorModifier.SWAMP).build()).mobSpawnSettings(mobspawnsettings_builder.build()).generationSettings(biomegenerationsettings_builder.build()).build();
    }

    public static Biome river(HolderGetter<PlacedFeature> placedFeatures, HolderGetter<ConfiguredWorldCarver<?>> carvers, boolean frozen) {
        MobSpawnSettings.Builder mobspawnsettings_builder = (new MobSpawnSettings.Builder()).addSpawn(MobCategory.WATER_CREATURE, 2, new MobSpawnSettings.SpawnerData(EntityType.SQUID, 1, 4)).addSpawn(MobCategory.WATER_AMBIENT, 5, new MobSpawnSettings.SpawnerData(EntityType.SALMON, 1, 5));

        BiomeDefaultFeatures.commonSpawns(mobspawnsettings_builder);
        mobspawnsettings_builder.addSpawn(MobCategory.MONSTER, frozen ? 1 : 100, new MobSpawnSettings.SpawnerData(EntityType.DROWNED, 1, 1));
        BiomeGenerationSettings.Builder biomegenerationsettings_builder = new BiomeGenerationSettings.Builder(placedFeatures, carvers);

        globalOverworldGeneration(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultOres(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultSoftDisks(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addWaterTrees(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addBushes(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultFlowers(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultGrass(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultMushrooms(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultExtraVegetation(biomegenerationsettings_builder, true);
        if (!frozen) {
            biomegenerationsettings_builder.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, AquaticPlacements.SEAGRASS_RIVER);
        }

        return baseBiome(frozen ? 0.0F : 0.5F, 0.5F).setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, BackgroundMusic.OVERWORLD.withUnderwater(Musics.UNDER_WATER)).specialEffects((new BiomeSpecialEffects.Builder()).waterColor(frozen ? 3750089 : 4159204).build()).mobSpawnSettings(mobspawnsettings_builder.build()).generationSettings(biomegenerationsettings_builder.build()).build();
    }

    public static Biome beach(HolderGetter<PlacedFeature> placedFeatures, HolderGetter<ConfiguredWorldCarver<?>> carvers, boolean snowy, boolean stony) {
        MobSpawnSettings.Builder mobspawnsettings_builder = new MobSpawnSettings.Builder();
        boolean flag2 = !stony && !snowy;

        if (flag2) {
            mobspawnsettings_builder.addSpawn(MobCategory.CREATURE, 5, new MobSpawnSettings.SpawnerData(EntityType.TURTLE, 2, 5));
        }

        BiomeDefaultFeatures.commonSpawns(mobspawnsettings_builder);
        BiomeGenerationSettings.Builder biomegenerationsettings_builder = new BiomeGenerationSettings.Builder(placedFeatures, carvers);

        globalOverworldGeneration(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultOres(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultSoftDisks(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultFlowers(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultGrass(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultMushrooms(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultExtraVegetation(biomegenerationsettings_builder, true);
        float f;

        if (snowy) {
            f = 0.05F;
        } else if (stony) {
            f = 0.2F;
        } else {
            f = 0.8F;
        }

        int i = snowy ? 4020182 : 4159204;

        return baseBiome(f, flag2 ? 0.4F : 0.3F).specialEffects((new BiomeSpecialEffects.Builder()).waterColor(i).build()).mobSpawnSettings(mobspawnsettings_builder.build()).generationSettings(biomegenerationsettings_builder.build()).build();
    }

    public static Biome theVoid(HolderGetter<PlacedFeature> placedFeatures, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder biomegenerationsettings_builder = new BiomeGenerationSettings.Builder(placedFeatures, carvers);

        biomegenerationsettings_builder.addFeature(GenerationStep.Decoration.TOP_LAYER_MODIFICATION, MiscOverworldPlacements.VOID_START_PLATFORM);
        return baseBiome(0.5F, 0.5F).hasPrecipitation(false).mobSpawnSettings((new MobSpawnSettings.Builder()).build()).generationSettings(biomegenerationsettings_builder.build()).build();
    }

    public static Biome meadowOrCherryGrove(HolderGetter<PlacedFeature> placedFeatures, HolderGetter<ConfiguredWorldCarver<?>> carvers, boolean cherryGrove) {
        BiomeGenerationSettings.Builder biomegenerationsettings_builder = new BiomeGenerationSettings.Builder(placedFeatures, carvers);
        MobSpawnSettings.Builder mobspawnsettings_builder = new MobSpawnSettings.Builder();

        mobspawnsettings_builder.addSpawn(MobCategory.CREATURE, 1, new MobSpawnSettings.SpawnerData(cherryGrove ? EntityType.PIG : EntityType.DONKEY, 1, 2)).addSpawn(MobCategory.CREATURE, 2, new MobSpawnSettings.SpawnerData(EntityType.RABBIT, 2, 6)).addSpawn(MobCategory.CREATURE, 2, new MobSpawnSettings.SpawnerData(EntityType.SHEEP, 2, 4));
        BiomeDefaultFeatures.commonSpawns(mobspawnsettings_builder);
        globalOverworldGeneration(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addPlainGrass(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultOres(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultSoftDisks(biomegenerationsettings_builder);
        if (cherryGrove) {
            BiomeDefaultFeatures.addCherryGroveVegetation(biomegenerationsettings_builder);
        } else {
            BiomeDefaultFeatures.addMeadowVegetation(biomegenerationsettings_builder);
        }

        BiomeDefaultFeatures.addExtraEmeralds(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addInfestedStone(biomegenerationsettings_builder);
        if (cherryGrove) {
            BiomeSpecialEffects.Builder biomespecialeffects_builder = (new BiomeSpecialEffects.Builder()).waterColor(6141935).grassColorOverride(11983713).foliageColorOverride(11983713);

            return baseBiome(0.5F, 0.8F).setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, -10635281).setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_CHERRY_GROVE)).specialEffects(biomespecialeffects_builder.build()).mobSpawnSettings(mobspawnsettings_builder.build()).generationSettings(biomegenerationsettings_builder.build()).build();
        } else {
            return baseBiome(0.5F, 0.8F).setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_MEADOW)).specialEffects((new BiomeSpecialEffects.Builder()).waterColor(937679).build()).mobSpawnSettings(mobspawnsettings_builder.build()).generationSettings(biomegenerationsettings_builder.build()).build();
        }
    }

    private static Biome.BiomeBuilder basePeaks(HolderGetter<PlacedFeature> placedFeatures, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder biomegenerationsettings_builder = new BiomeGenerationSettings.Builder(placedFeatures, carvers);
        MobSpawnSettings.Builder mobspawnsettings_builder = new MobSpawnSettings.Builder();

        mobspawnsettings_builder.addSpawn(MobCategory.CREATURE, 5, new MobSpawnSettings.SpawnerData(EntityType.GOAT, 1, 3));
        BiomeDefaultFeatures.commonSpawns(mobspawnsettings_builder);
        globalOverworldGeneration(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addFrozenSprings(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultOres(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultSoftDisks(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addExtraEmeralds(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addInfestedStone(biomegenerationsettings_builder);
        return baseBiome(-0.7F, 0.9F).setAttribute(EnvironmentAttributes.INCREASED_FIRE_BURNOUT, true).mobSpawnSettings(mobspawnsettings_builder.build()).generationSettings(biomegenerationsettings_builder.build());
    }

    public static Biome frozenPeaks(HolderGetter<PlacedFeature> placedFeatures, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        return basePeaks(placedFeatures, carvers).setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_FROZEN_PEAKS)).build();
    }

    public static Biome jaggedPeaks(HolderGetter<PlacedFeature> placedFeatures, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        return basePeaks(placedFeatures, carvers).setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_JAGGED_PEAKS)).build();
    }

    public static Biome stonyPeaks(HolderGetter<PlacedFeature> placedFeatures, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder biomegenerationsettings_builder = new BiomeGenerationSettings.Builder(placedFeatures, carvers);
        MobSpawnSettings.Builder mobspawnsettings_builder = new MobSpawnSettings.Builder();

        BiomeDefaultFeatures.commonSpawns(mobspawnsettings_builder);
        globalOverworldGeneration(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultOres(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultSoftDisks(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addExtraEmeralds(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addInfestedStone(biomegenerationsettings_builder);
        return baseBiome(1.0F, 0.3F).setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_STONY_PEAKS)).mobSpawnSettings(mobspawnsettings_builder.build()).generationSettings(biomegenerationsettings_builder.build()).build();
    }

    public static Biome snowySlopes(HolderGetter<PlacedFeature> placedFeatures, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder biomegenerationsettings_builder = new BiomeGenerationSettings.Builder(placedFeatures, carvers);
        MobSpawnSettings.Builder mobspawnsettings_builder = new MobSpawnSettings.Builder();

        mobspawnsettings_builder.addSpawn(MobCategory.CREATURE, 4, new MobSpawnSettings.SpawnerData(EntityType.RABBIT, 2, 3)).addSpawn(MobCategory.CREATURE, 5, new MobSpawnSettings.SpawnerData(EntityType.GOAT, 1, 3));
        BiomeDefaultFeatures.commonSpawns(mobspawnsettings_builder);
        globalOverworldGeneration(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addFrozenSprings(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultOres(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultSoftDisks(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultExtraVegetation(biomegenerationsettings_builder, false);
        BiomeDefaultFeatures.addExtraEmeralds(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addInfestedStone(biomegenerationsettings_builder);
        return baseBiome(-0.3F, 0.9F).setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_SNOWY_SLOPES)).setAttribute(EnvironmentAttributes.INCREASED_FIRE_BURNOUT, true).mobSpawnSettings(mobspawnsettings_builder.build()).generationSettings(biomegenerationsettings_builder.build()).build();
    }

    public static Biome grove(HolderGetter<PlacedFeature> placedFeatures, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        BiomeGenerationSettings.Builder biomegenerationsettings_builder = new BiomeGenerationSettings.Builder(placedFeatures, carvers);
        MobSpawnSettings.Builder mobspawnsettings_builder = new MobSpawnSettings.Builder();

        mobspawnsettings_builder.addSpawn(MobCategory.CREATURE, 1, new MobSpawnSettings.SpawnerData(EntityType.WOLF, 1, 1)).addSpawn(MobCategory.CREATURE, 8, new MobSpawnSettings.SpawnerData(EntityType.RABBIT, 2, 3)).addSpawn(MobCategory.CREATURE, 4, new MobSpawnSettings.SpawnerData(EntityType.FOX, 2, 4));
        BiomeDefaultFeatures.commonSpawns(mobspawnsettings_builder);
        globalOverworldGeneration(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addFrozenSprings(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultOres(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultSoftDisks(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addGroveTrees(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultExtraVegetation(biomegenerationsettings_builder, false);
        BiomeDefaultFeatures.addExtraEmeralds(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addInfestedStone(biomegenerationsettings_builder);
        return baseBiome(-0.2F, 0.8F).setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_GROVE)).mobSpawnSettings(mobspawnsettings_builder.build()).generationSettings(biomegenerationsettings_builder.build()).build();
    }

    public static Biome lushCaves(HolderGetter<PlacedFeature> placedFeatures, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        MobSpawnSettings.Builder mobspawnsettings_builder = new MobSpawnSettings.Builder();

        mobspawnsettings_builder.addSpawn(MobCategory.AXOLOTLS, 10, new MobSpawnSettings.SpawnerData(EntityType.AXOLOTL, 4, 6));
        mobspawnsettings_builder.addSpawn(MobCategory.WATER_AMBIENT, 25, new MobSpawnSettings.SpawnerData(EntityType.TROPICAL_FISH, 8, 8));
        BiomeDefaultFeatures.commonSpawns(mobspawnsettings_builder);
        BiomeGenerationSettings.Builder biomegenerationsettings_builder = new BiomeGenerationSettings.Builder(placedFeatures, carvers);

        globalOverworldGeneration(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addPlainGrass(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultOres(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addLushCavesSpecialOres(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultSoftDisks(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addLushCavesVegetationFeatures(biomegenerationsettings_builder);
        return baseBiome(0.5F, 0.5F).setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_LUSH_CAVES)).mobSpawnSettings(mobspawnsettings_builder.build()).generationSettings(biomegenerationsettings_builder.build()).build();
    }

    public static Biome dripstoneCaves(HolderGetter<PlacedFeature> placedFeatures, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        MobSpawnSettings.Builder mobspawnsettings_builder = new MobSpawnSettings.Builder();

        BiomeDefaultFeatures.dripstoneCavesSpawns(mobspawnsettings_builder);
        BiomeGenerationSettings.Builder biomegenerationsettings_builder = new BiomeGenerationSettings.Builder(placedFeatures, carvers);

        globalOverworldGeneration(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addPlainGrass(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultOres(biomegenerationsettings_builder, true);
        BiomeDefaultFeatures.addDefaultSoftDisks(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addPlainVegetation(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultMushrooms(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultExtraVegetation(biomegenerationsettings_builder, false);
        BiomeDefaultFeatures.addDripstone(biomegenerationsettings_builder);
        return baseBiome(0.8F, 0.4F).setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_DRIPSTONE_CAVES)).mobSpawnSettings(mobspawnsettings_builder.build()).generationSettings(biomegenerationsettings_builder.build()).build();
    }

    public static Biome deepDark(HolderGetter<PlacedFeature> placedFeatures, HolderGetter<ConfiguredWorldCarver<?>> carvers) {
        MobSpawnSettings.Builder mobspawnsettings_builder = new MobSpawnSettings.Builder();
        BiomeGenerationSettings.Builder biomegenerationsettings_builder = new BiomeGenerationSettings.Builder(placedFeatures, carvers);

        biomegenerationsettings_builder.addCarver(Carvers.CAVE);
        biomegenerationsettings_builder.addCarver(Carvers.CAVE_EXTRA_UNDERGROUND);
        biomegenerationsettings_builder.addCarver(Carvers.CANYON);
        BiomeDefaultFeatures.addDefaultCrystalFormations(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultMonsterRoom(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultUndergroundVariety(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addSurfaceFreezing(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addPlainGrass(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultOres(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultSoftDisks(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addPlainVegetation(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultMushrooms(biomegenerationsettings_builder);
        BiomeDefaultFeatures.addDefaultExtraVegetation(biomegenerationsettings_builder, false);
        BiomeDefaultFeatures.addSculk(biomegenerationsettings_builder);
        return baseBiome(0.8F, 0.4F).setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_DEEP_DARK)).mobSpawnSettings(mobspawnsettings_builder.build()).generationSettings(biomegenerationsettings_builder.build()).build();
    }
}
