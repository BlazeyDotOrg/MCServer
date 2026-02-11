package net.minecraft.data.registries;

import com.mojang.datafixers.DataFixUtils;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.Cloner;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public class RegistryPatchGenerator {

    public RegistryPatchGenerator() {}

    public static CompletableFuture<RegistrySetBuilder.PatchedRegistries> createLookup(CompletableFuture<HolderLookup.Provider> vanilla, RegistrySetBuilder packBuilder) {
        return vanilla.thenApply((holderlookup_provider) -> {
            RegistryAccess.Frozen registryaccess_frozen = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
            Cloner.Factory cloner_factory = new Cloner.Factory();

            RegistryDataLoader.WORLDGEN_REGISTRIES.forEach((registrydataloader_registrydata) -> {
                Objects.requireNonNull(cloner_factory);
                registrydataloader_registrydata.runWithArguments(cloner_factory::addCodec);
            });
            RegistrySetBuilder.PatchedRegistries registrysetbuilder_patchedregistries = packBuilder.buildPatch(registryaccess_frozen, holderlookup_provider, cloner_factory);
            HolderLookup.Provider holderlookup_provider1 = registrysetbuilder_patchedregistries.full();
            Optional<? extends HolderLookup.RegistryLookup<Biome>> optional = holderlookup_provider1.lookup(Registries.BIOME);
            Optional<? extends HolderLookup.RegistryLookup<PlacedFeature>> optional1 = holderlookup_provider1.lookup(Registries.PLACED_FEATURE);

            if (optional.isPresent() || optional1.isPresent()) {
                VanillaRegistries.validateThatAllBiomeFeaturesHaveBiomeFilter((HolderGetter) DataFixUtils.orElseGet(optional1, () -> {
                    return holderlookup_provider.lookupOrThrow(Registries.PLACED_FEATURE);
                }), (HolderLookup) DataFixUtils.orElseGet(optional, () -> {
                    return holderlookup_provider.lookupOrThrow(Registries.BIOME);
                }));
            }

            return registrysetbuilder_patchedregistries;
        });
    }
}
