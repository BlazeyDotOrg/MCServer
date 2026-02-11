package net.minecraft.data.info;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.Item;

public class ItemListReport implements DataProvider {

    private final PackOutput output;
    private final CompletableFuture<HolderLookup.Provider> registries;

    public ItemListReport(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        this.output = output;
        this.registries = registries;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        Path path = this.output.getOutputFolder(PackOutput.Target.REPORTS).resolve("items.json");

        return this.registries.thenCompose((holderlookup_provider) -> {
            JsonObject jsonobject = new JsonObject();
            RegistryOps<JsonElement> registryops = holderlookup_provider.<JsonElement>createSerializationContext(JsonOps.INSTANCE);

            holderlookup_provider.lookupOrThrow(Registries.ITEM).listElements().forEach((holder_reference) -> {
                JsonObject jsonobject1 = new JsonObject();

                jsonobject1.add("components", (JsonElement) DataComponentMap.CODEC.encodeStart(registryops, ((Item) holder_reference.value()).components()).getOrThrow((s) -> {
                    return new IllegalStateException("Failed to encode components: " + s);
                }));
                jsonobject.add(holder_reference.getRegisteredName(), jsonobject1);
            });
            return DataProvider.saveStable(cache, jsonobject, path);
        });
    }

    @Override
    public final String getName() {
        return "Item List";
    }
}
