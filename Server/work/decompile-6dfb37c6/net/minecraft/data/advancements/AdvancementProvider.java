package net.minecraft.data.advancements;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;

public class AdvancementProvider implements DataProvider {

    private final PackOutput.PathProvider pathProvider;
    private final List<AdvancementSubProvider> subProviders;
    private final CompletableFuture<HolderLookup.Provider> registries;

    public AdvancementProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries, List<AdvancementSubProvider> subProviders) {
        this.pathProvider = output.createRegistryElementsPathProvider(Registries.ADVANCEMENT);
        this.subProviders = subProviders;
        this.registries = registries;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        return this.registries.thenCompose((holderlookup_provider) -> {
            Set<Identifier> set = new HashSet();
            List<CompletableFuture<?>> list = new ArrayList();
            Consumer<AdvancementHolder> consumer = (advancementholder) -> {
                if (!set.add(advancementholder.id())) {
                    throw new IllegalStateException("Duplicate advancement " + String.valueOf(advancementholder.id()));
                } else {
                    Path path = this.pathProvider.json(advancementholder.id());

                    list.add(DataProvider.saveStable(cache, holderlookup_provider, Advancement.CODEC, advancementholder.value(), path));
                }
            };

            for (AdvancementSubProvider advancementsubprovider : this.subProviders) {
                advancementsubprovider.generate(holderlookup_provider, consumer);
            }

            return CompletableFuture.allOf((CompletableFuture[]) list.toArray((i) -> {
                return new CompletableFuture[i];
            }));
        });
    }

    @Override
    public final String getName() {
        return "Advancements";
    }
}
