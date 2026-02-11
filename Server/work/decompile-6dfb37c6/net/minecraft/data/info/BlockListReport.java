package net.minecraft.data.info;

import com.google.common.collect.UnmodifiableIterator;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.RegistryOps;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BlockTypes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;

public class BlockListReport implements DataProvider {

    private final PackOutput output;
    private final CompletableFuture<HolderLookup.Provider> registries;

    public BlockListReport(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        this.output = output;
        this.registries = registries;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        Path path = this.output.getOutputFolder(PackOutput.Target.REPORTS).resolve("blocks.json");

        return this.registries.thenCompose((holderlookup_provider) -> {
            JsonObject jsonobject = new JsonObject();
            RegistryOps<JsonElement> registryops = holderlookup_provider.<JsonElement>createSerializationContext(JsonOps.INSTANCE);

            holderlookup_provider.lookupOrThrow(Registries.BLOCK).listElements().forEach((holder_reference) -> {
                JsonObject jsonobject1 = new JsonObject();
                StateDefinition<Block, BlockState> statedefinition = ((Block) holder_reference.value()).getStateDefinition();

                if (!statedefinition.getProperties().isEmpty()) {
                    JsonObject jsonobject2 = new JsonObject();

                    for (Property<?> property : statedefinition.getProperties()) {
                        JsonArray jsonarray = new JsonArray();

                        for (Comparable<?> comparable : property.getPossibleValues()) {
                            jsonarray.add(Util.getPropertyName(property, comparable));
                        }

                        jsonobject2.add(property.getName(), jsonarray);
                    }

                    jsonobject1.add("properties", jsonobject2);
                }

                JsonArray jsonarray1 = new JsonArray();

                JsonObject jsonobject3;

                for (UnmodifiableIterator unmodifiableiterator = statedefinition.getPossibleStates().iterator(); unmodifiableiterator.hasNext(); jsonarray1.add(jsonobject3)) {
                    BlockState blockstate = (BlockState) unmodifiableiterator.next();

                    jsonobject3 = new JsonObject();
                    JsonObject jsonobject4 = new JsonObject();

                    for (Property<?> property1 : statedefinition.getProperties()) {
                        jsonobject4.addProperty(property1.getName(), Util.getPropertyName(property1, blockstate.getValue(property1)));
                    }

                    if (!jsonobject4.isEmpty()) {
                        jsonobject3.add("properties", jsonobject4);
                    }

                    jsonobject3.addProperty("id", Block.getId(blockstate));
                    if (blockstate == ((Block) holder_reference.value()).defaultBlockState()) {
                        jsonobject3.addProperty("default", true);
                    }
                }

                jsonobject1.add("states", jsonarray1);
                String s = holder_reference.getRegisteredName();
                JsonElement jsonelement = (JsonElement) BlockTypes.CODEC.codec().encodeStart(registryops, (Block) holder_reference.value()).getOrThrow((s1) -> {
                    return new AssertionError("Failed to serialize block " + s + " (is type registered in BlockTypes?): " + s1);
                });

                jsonobject1.add("definition", jsonelement);
                jsonobject.add(s, jsonobject1);
            });
            return DataProvider.saveStable(cache, jsonobject, path);
        });
    }

    @Override
    public final String getName() {
        return "Block List";
    }
}
