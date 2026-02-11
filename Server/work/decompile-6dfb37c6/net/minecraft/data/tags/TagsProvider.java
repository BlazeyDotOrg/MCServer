package net.minecraft.data.tags;

import com.google.common.collect.Maps;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagBuilder;
import net.minecraft.tags.TagEntry;
import net.minecraft.tags.TagFile;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Util;

public abstract class TagsProvider<T> implements DataProvider {

    protected final PackOutput.PathProvider pathProvider;
    private final CompletableFuture<HolderLookup.Provider> lookupProvider;
    private final CompletableFuture<Void> contentsDone;
    private final CompletableFuture<TagsProvider.TagLookup<T>> parentProvider;
    protected final ResourceKey<? extends Registry<T>> registryKey;
    private final Map<Identifier, TagBuilder> builders;

    protected TagsProvider(PackOutput output, ResourceKey<? extends Registry<T>> registryKey, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        this(output, registryKey, lookupProvider, CompletableFuture.completedFuture(TagsProvider.TagLookup.empty()));
    }

    protected TagsProvider(PackOutput output, ResourceKey<? extends Registry<T>> registryKey, CompletableFuture<HolderLookup.Provider> lookupProvider, CompletableFuture<TagsProvider.TagLookup<T>> parentProvider) {
        this.contentsDone = new CompletableFuture();
        this.builders = Maps.newLinkedHashMap();
        this.pathProvider = output.createRegistryTagsPathProvider(registryKey);
        this.registryKey = registryKey;
        this.parentProvider = parentProvider;
        this.lookupProvider = lookupProvider;
    }

    @Override
    public final String getName() {
        return "Tags for " + String.valueOf(this.registryKey.identifier());
    }

    protected abstract void addTags(HolderLookup.Provider registries);

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        return this.createContentsProvider().thenApply((holderlookup_provider) -> {
            this.contentsDone.complete((Object)null);
            return holderlookup_provider;
        }).thenCombineAsync(this.parentProvider, (holderlookup_provider, tagsprovider_taglookup) -> {
            record 1CombinedData<T>(HolderLookup.Provider contents, TagsProvider.TagLookup<T> parent) {

            }


            return new 1CombinedData(holderlookup_provider, tagsprovider_taglookup);
        }, Util.backgroundExecutor()).thenCompose((1combineddata) -> {
            HolderLookup.RegistryLookup<T> holderlookup_registrylookup = 1combineddata.contents.lookupOrThrow(this.registryKey);
            Predicate<Identifier> predicate = (identifier) -> {
                return holderlookup_registrylookup.get(ResourceKey.create(this.registryKey, identifier)).isPresent();
            };
            Predicate<Identifier> predicate1 = (identifier) -> {
                return this.builders.containsKey(identifier) || 1combineddata.parent.contains(TagKey.create(this.registryKey, identifier));
            };

            return CompletableFuture.allOf((CompletableFuture[])this.builders.entrySet().stream().map((entry) -> {
                Identifier identifier = (Identifier)entry.getKey();
                TagBuilder tagbuilder = (TagBuilder)entry.getValue();
                List<TagEntry> list = tagbuilder.build();
                List<TagEntry> list1 = list.stream().filter((tagentry) -> {
                    return !tagentry.verifyIfPresent(predicate, predicate1);
                }).toList();

                if (!list1.isEmpty()) {
                    throw new IllegalArgumentException(String.format(Locale.ROOT, "Couldn't define tag %s as it is missing following references: %s", identifier, list1.stream().map(Objects::toString).collect(Collectors.joining(","))));
                } else {
                    Path path = this.pathProvider.json(identifier);

                    return DataProvider.saveStable(cache, 1combineddata.contents, TagFile.CODEC, new TagFile(list, false), path);
                }
            }).toArray((i) -> {
                return new CompletableFuture[i];
            }));
        });
    }

    protected TagBuilder getOrCreateRawBuilder(TagKey<T> tag) {
        return (TagBuilder) this.builders.computeIfAbsent(tag.location(), (identifier) -> {
            return TagBuilder.create();
        });
    }

    public CompletableFuture<TagsProvider.TagLookup<T>> contentsGetter() {
        return this.contentsDone.thenApply((ovoid) -> {
            return (tagkey) -> {
                return Optional.ofNullable((TagBuilder) this.builders.get(tagkey.location()));
            };
        });
    }

    protected CompletableFuture<HolderLookup.Provider> createContentsProvider() {
        return this.lookupProvider.thenApply((holderlookup_provider) -> {
            this.builders.clear();
            this.addTags(holderlookup_provider);
            return holderlookup_provider;
        });
    }

    @FunctionalInterface
    public interface TagLookup<T> extends Function<TagKey<T>, Optional<TagBuilder>> {

        static <T> TagsProvider.TagLookup<T> empty() {
            return (tagkey) -> {
                return Optional.empty();
            };
        }

        default boolean contains(TagKey<T> key) {
            return ((Optional) this.apply(key)).isPresent();
        }
    }
}
