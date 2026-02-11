package net.minecraft.data.structures;

import com.google.common.collect.Lists;
import com.google.common.hash.HashCode;
import com.google.common.hash.Hashing;
import com.google.common.hash.HashingOutputStream;
import com.mojang.logging.LogUtils;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.Util;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;

public class SnbtToNbt implements DataProvider {

    private static final Logger LOGGER = LogUtils.getLogger();
    private final PackOutput output;
    private final Iterable<Path> inputFolders;
    private final List<SnbtToNbt.Filter> filters = Lists.newArrayList();

    public SnbtToNbt(PackOutput output, Iterable<Path> inputFolders) {
        this.output = output;
        this.inputFolders = inputFolders;
    }

    public SnbtToNbt addFilter(SnbtToNbt.Filter filter) {
        this.filters.add(filter);
        return this;
    }

    private CompoundTag applyFilters(String name, CompoundTag input) {
        CompoundTag compoundtag1 = input;

        for (SnbtToNbt.Filter snbttonbt_filter : this.filters) {
            compoundtag1 = snbttonbt_filter.apply(name, compoundtag1);
        }

        return compoundtag1;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        Path path = this.output.getOutputFolder();
        List<CompletableFuture<?>> list = Lists.newArrayList();

        for (Path path1 : this.inputFolders) {
            list.add(CompletableFuture.supplyAsync(() -> {
                try (Stream<Path> stream = Files.walk(path1)) {
                    return CompletableFuture.allOf((CompletableFuture[]) stream.filter((path2) -> {
                        return path2.toString().endsWith(".snbt");
                    }).map((path2) -> {
                        return CompletableFuture.runAsync(() -> {
                            SnbtToNbt.TaskResult snbttonbt_taskresult = this.readStructure(path2, this.getName(path1, path2));

                            this.storeStructureIfChanged(cache, snbttonbt_taskresult, path);
                        }, Util.backgroundExecutor().forName("SnbtToNbt"));
                    }).toArray((i) -> {
                        return new CompletableFuture[i];
                    }));
                } catch (Exception exception) {
                    throw new RuntimeException("Failed to read structure input directory, aborting", exception);
                }
            }, Util.backgroundExecutor().forName("SnbtToNbt")).thenCompose((completablefuture) -> {
                return completablefuture;
            }));
        }

        return Util.sequenceFailFast(list);
    }

    @Override
    public final String getName() {
        return "SNBT -> NBT";
    }

    private String getName(Path root, Path path) {
        String s = root.relativize(path).toString().replaceAll("\\\\", "/");

        return s.substring(0, s.length() - ".snbt".length());
    }

    private SnbtToNbt.TaskResult readStructure(Path path, String name) {
        try (BufferedReader bufferedreader = Files.newBufferedReader(path)) {
            String s1 = IOUtils.toString(bufferedreader);
            CompoundTag compoundtag = this.applyFilters(name, NbtUtils.snbtToStructure(s1));
            ByteArrayOutputStream bytearrayoutputstream = new ByteArrayOutputStream();
            HashingOutputStream hashingoutputstream = new HashingOutputStream(Hashing.sha1(), bytearrayoutputstream);

            NbtIo.writeCompressed(compoundtag, (OutputStream) hashingoutputstream);
            byte[] abyte = bytearrayoutputstream.toByteArray();
            HashCode hashcode = hashingoutputstream.hash();

            return new SnbtToNbt.TaskResult(name, abyte, hashcode);
        } catch (Throwable throwable) {
            throw new SnbtToNbt.StructureConversionException(path, throwable);
        }
    }

    private void storeStructureIfChanged(CachedOutput cache, SnbtToNbt.TaskResult task, Path output) {
        Path path1 = output.resolve(task.name + ".nbt");

        try {
            cache.writeIfNeeded(path1, task.payload, task.hash);
        } catch (IOException ioexception) {
            SnbtToNbt.LOGGER.error("Couldn't write structure {} at {}", new Object[]{task.name, path1, ioexception});
        }

    }

    private static record TaskResult(String name, byte[] payload, HashCode hash) {

    }

    private static class StructureConversionException extends RuntimeException {

        public StructureConversionException(Path path, Throwable t) {
            super(path.toAbsolutePath().toString(), t);
        }
    }

    @FunctionalInterface
    public interface Filter {

        CompoundTag apply(String name, CompoundTag input);
    }
}
