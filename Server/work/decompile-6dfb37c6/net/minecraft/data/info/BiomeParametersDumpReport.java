package net.minecraft.data.info;

import com.google.gson.JsonElement;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Encoder;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterList;
import org.slf4j.Logger;

public class BiomeParametersDumpReport implements DataProvider {

    private static final Logger LOGGER = LogUtils.getLogger();
    private final Path topPath;
    private final CompletableFuture<HolderLookup.Provider> registries;
    private static final MapCodec<ResourceKey<Biome>> ENTRY_CODEC = ResourceKey.codec(Registries.BIOME).fieldOf("biome");
    private static final Codec<Climate.ParameterList<ResourceKey<Biome>>> CODEC = Climate.ParameterList.codec(BiomeParametersDumpReport.ENTRY_CODEC).fieldOf("biomes").codec();

    public BiomeParametersDumpReport(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        this.topPath = output.getOutputFolder(PackOutput.Target.REPORTS).resolve("biome_parameters");
        this.registries = registries;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        return this.registries.thenCompose((holderlookup_provider) -> {
            DynamicOps<JsonElement> dynamicops = holderlookup_provider.<JsonElement>createSerializationContext(JsonOps.INSTANCE);
            List<CompletableFuture<?>> list = new ArrayList();

            MultiNoiseBiomeSourceParameterList.knownPresets().forEach((multinoisebiomesourceparameterlist_preset, climate_parameterlist) -> {
                list.add(dumpValue(this.createPath(multinoisebiomesourceparameterlist_preset.id()), cache, dynamicops, BiomeParametersDumpReport.CODEC, climate_parameterlist));
            });
            return CompletableFuture.allOf((CompletableFuture[]) list.toArray((i) -> {
                return new CompletableFuture[i];
            }));
        });
    }

    private static <E> CompletableFuture<?> dumpValue(Path path, CachedOutput cache, DynamicOps<JsonElement> ops, Encoder<E> codec, E value) {
        Optional<JsonElement> optional = codec.encodeStart(ops, value).resultOrPartial((s) -> {
            BiomeParametersDumpReport.LOGGER.error("Couldn't serialize element {}: {}", path, s);
        });

        return optional.isPresent() ? DataProvider.saveStable(cache, (JsonElement) optional.get(), path) : CompletableFuture.completedFuture((Object) null);
    }

    private Path createPath(Identifier element) {
        return this.topPath.resolve(element.getNamespace()).resolve(element.getPath() + ".json");
    }

    @Override
    public final String getName() {
        return "Biome Parameters";
    }
}
