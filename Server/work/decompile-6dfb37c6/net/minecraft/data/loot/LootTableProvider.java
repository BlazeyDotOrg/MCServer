package net.minecraft.data.loot;

import com.google.common.collect.Sets;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Lifecycle;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.RegistrationInfo;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.Util;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.world.RandomSequence;
import net.minecraft.world.level.levelgen.RandomSupport;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import org.slf4j.Logger;

public class LootTableProvider implements DataProvider {

    private static final Logger LOGGER = LogUtils.getLogger();
    private final PackOutput.PathProvider pathProvider;
    private final Set<ResourceKey<LootTable>> requiredTables;
    private final List<LootTableProvider.SubProviderEntry> subProviders;
    private final CompletableFuture<HolderLookup.Provider> registries;

    public LootTableProvider(PackOutput output, Set<ResourceKey<LootTable>> requiredTables, List<LootTableProvider.SubProviderEntry> subProviders, CompletableFuture<HolderLookup.Provider> registries) {
        this.pathProvider = output.createRegistryElementsPathProvider(Registries.LOOT_TABLE);
        this.subProviders = subProviders;
        this.requiredTables = requiredTables;
        this.registries = registries;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        return this.registries.thenCompose((holderlookup_provider) -> {
            return this.run(cache, holderlookup_provider);
        });
    }

    private CompletableFuture<?> run(CachedOutput cache, HolderLookup.Provider registries) {
        WritableRegistry<LootTable> writableregistry = new MappedRegistry<LootTable>(Registries.LOOT_TABLE, Lifecycle.experimental());
        Map<RandomSupport.Seed128bit, Identifier> map = new Object2ObjectOpenHashMap();

        this.subProviders.forEach((loottableprovider_subproviderentry) -> {
            ((LootTableSubProvider) loottableprovider_subproviderentry.provider().apply(registries)).generate((resourcekey, loottable_builder) -> {
                Identifier identifier = sequenceIdForLootTable(resourcekey);
                Identifier identifier1 = (Identifier) map.put(RandomSequence.seedForKey(identifier), identifier);

                if (identifier1 != null) {
                    String s = String.valueOf(identifier1);

                    Util.logAndPauseIfInIde("Loot table random sequence seed collision on " + s + " and " + String.valueOf(resourcekey.identifier()));
                }

                loottable_builder.setRandomSequence(identifier);
                LootTable loottable = loottable_builder.setParamSet(loottableprovider_subproviderentry.paramSet).build();

                writableregistry.register(resourcekey, loottable, RegistrationInfo.BUILT_IN);
            });
        });
        writableregistry.freeze();
        ProblemReporter.Collector problemreporter_collector = new ProblemReporter.Collector();
        HolderGetter.Provider holdergetter_provider = (new RegistryAccess.ImmutableRegistryAccess(List.of(writableregistry))).freeze();
        ValidationContext validationcontext = new ValidationContext(problemreporter_collector, LootContextParamSets.ALL_PARAMS, holdergetter_provider);

        for (ResourceKey<LootTable> resourcekey : Sets.difference(this.requiredTables, writableregistry.registryKeySet())) {
            problemreporter_collector.report(new LootTableProvider.MissingTableProblem(resourcekey));
        }

        writableregistry.listElements().forEach((holder_reference) -> {
            ((LootTable) holder_reference.value()).validate(validationcontext.setContextKeySet(((LootTable) holder_reference.value()).getParamSet()).enterElement(new ProblemReporter.RootElementPathElement(holder_reference.key()), holder_reference.key()));
        });
        if (!problemreporter_collector.isEmpty()) {
            problemreporter_collector.forEach((s, problemreporter_problem) -> {
                LootTableProvider.LOGGER.warn("Found validation problem in {}: {}", s, problemreporter_problem.description());
            });
            throw new IllegalStateException("Failed to validate loot tables, see logs");
        } else {
            return CompletableFuture.allOf((CompletableFuture[]) writableregistry.entrySet().stream().map((entry) -> {
                ResourceKey<LootTable> resourcekey1 = (ResourceKey) entry.getKey();
                LootTable loottable = (LootTable) entry.getValue();
                Path path = this.pathProvider.json(resourcekey1.identifier());

                return DataProvider.saveStable(cache, registries, LootTable.DIRECT_CODEC, loottable, path);
            }).toArray((i) -> {
                return new CompletableFuture[i];
            }));
        }
    }

    private static Identifier sequenceIdForLootTable(ResourceKey<LootTable> id) {
        return id.identifier();
    }

    @Override
    public final String getName() {
        return "Loot Tables";
    }

    public static record SubProviderEntry(Function<HolderLookup.Provider, LootTableSubProvider> provider, ContextKeySet paramSet) {

    }

    public static record MissingTableProblem(ResourceKey<LootTable> id) implements ProblemReporter.Problem {

        @Override
        public String description() {
            return "Missing built-in table: " + String.valueOf(this.id.identifier());
        }
    }
}
