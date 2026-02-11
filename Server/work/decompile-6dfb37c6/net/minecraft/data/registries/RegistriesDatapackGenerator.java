package net.minecraft.data.registries;

import com.google.gson.JsonElement;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Encoder;
import com.mojang.serialization.JsonOps;
import java.nio.file.Path;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.resources.ResourceKey;

public class RegistriesDatapackGenerator implements DataProvider {

    private final PackOutput output;
    private final CompletableFuture<HolderLookup.Provider> registries;

    public RegistriesDatapackGenerator(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        this.registries = registries;
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        return this.registries.thenCompose((holderlookup_provider) -> {
            DynamicOps<JsonElement> dynamicops = holderlookup_provider.<JsonElement>createSerializationContext(JsonOps.INSTANCE);

            return CompletableFuture.allOf((CompletableFuture[]) RegistryDataLoader.WORLDGEN_REGISTRIES.stream().flatMap((registrydataloader_registrydata) -> {
                return this.dumpRegistryCap(cache, holderlookup_provider, dynamicops, registrydataloader_registrydata).stream();
            }).toArray((i) -> {
                return new CompletableFuture[i];
            }));
        });
    }

    private <T> Optional<CompletableFuture<?>> dumpRegistryCap(CachedOutput cache, HolderLookup.Provider registries, DynamicOps<JsonElement> writeOps, RegistryDataLoader.RegistryData<T> v) {
        ResourceKey<? extends Registry<T>> resourcekey = v.key();

        return registries.lookup(resourcekey).map((holderlookup_registrylookup) -> {
            PackOutput.PathProvider packoutput_pathprovider = this.output.createRegistryElementsPathProvider(resourcekey);

            return CompletableFuture.allOf((CompletableFuture[]) holderlookup_registrylookup.listElements().map((holder_reference) -> {
                return dumpValue(packoutput_pathprovider.json(holder_reference.key().identifier()), cache, writeOps, v.elementCodec(), holder_reference.value());
            }).toArray((i) -> {
                return new CompletableFuture[i];
            }));
        });
    }

    private static <E> CompletableFuture<?> dumpValue(Path path, CachedOutput cache, DynamicOps<JsonElement> ops, Encoder<E> codec, E value) {
        return (CompletableFuture) codec.encodeStart(ops, value).mapOrElse((jsonelement) -> {
            return DataProvider.saveStable(cache, jsonelement, path);
        }, (error) -> {
            String s = String.valueOf(path);

            return CompletableFuture.failedFuture(new IllegalStateException("Couldn't generate file '" + s + "': " + error.message()));
        });
    }

    @Override
    public final String getName() {
        return "Registries";
    }
}
