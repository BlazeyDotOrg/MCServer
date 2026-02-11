package net.minecraft.data.structures;

import com.google.common.hash.Hashing;
import com.google.common.hash.HashingOutputStream;
import com.mojang.logging.LogUtils;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.FastBufferedInputStream;
import net.minecraft.util.Util;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

public class NbtToSnbt implements DataProvider {

    private static final Logger LOGGER = LogUtils.getLogger();
    private final Iterable<Path> inputFolders;
    private final PackOutput output;

    public NbtToSnbt(PackOutput output, Collection<Path> inputFolders) {
        this.inputFolders = inputFolders;
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        Path path = this.output.getOutputFolder();
        List<CompletableFuture<?>> list = new ArrayList();

        for (Path path1 : this.inputFolders) {
            list.add(CompletableFuture.supplyAsync(() -> {
                try (Stream<Path> stream = Files.walk(path1)) {
                    return CompletableFuture.allOf((CompletableFuture[]) stream.filter((path2) -> {
                        return path2.toString().endsWith(".nbt");
                    }).map((path2) -> {
                        return CompletableFuture.runAsync(() -> {
                            convertStructure(cache, path2, getName(path1, path2), path);
                        }, Util.ioPool());
                    }).toArray((i) -> {
                        return new CompletableFuture[i];
                    }));
                } catch (IOException ioexception) {
                    NbtToSnbt.LOGGER.error("Failed to read structure input directory", ioexception);
                    return CompletableFuture.completedFuture((Object) null);
                }
            }, Util.backgroundExecutor().forName("NbtToSnbt")).thenCompose((completablefuture) -> {
                return completablefuture;
            }));
        }

        return CompletableFuture.allOf((CompletableFuture[]) list.toArray((i) -> {
            return new CompletableFuture[i];
        }));
    }

    @Override
    public final String getName() {
        return "NBT -> SNBT";
    }

    private static String getName(Path root, Path path) {
        String s = root.relativize(path).toString().replaceAll("\\\\", "/");

        return s.substring(0, s.length() - ".nbt".length());
    }

    public static @Nullable Path convertStructure(CachedOutput cache, Path path, String name, Path output) {
        try {
            Path path2;

            try (InputStream inputstream = Files.newInputStream(path); InputStream inputstream1 = new FastBufferedInputStream(inputstream);) {
                Path path3 = output.resolve(name + ".snbt");

                writeSnbt(cache, path3, NbtUtils.structureToSnbt(NbtIo.readCompressed(inputstream1, NbtAccounter.unlimitedHeap())));
                NbtToSnbt.LOGGER.info("Converted {} from NBT to SNBT", name);
                path2 = path3;
            }

            return path2;
        } catch (IOException ioexception) {
            NbtToSnbt.LOGGER.error("Couldn't convert {} from NBT to SNBT at {}", new Object[]{name, path, ioexception});
            return null;
        }
    }

    public static void writeSnbt(CachedOutput cache, Path destination, String text) throws IOException {
        ByteArrayOutputStream bytearrayoutputstream = new ByteArrayOutputStream();
        HashingOutputStream hashingoutputstream = new HashingOutputStream(Hashing.sha1(), bytearrayoutputstream);

        hashingoutputstream.write(text.getBytes(StandardCharsets.UTF_8));
        hashingoutputstream.write(10);
        cache.writeIfNeeded(destination, bytearrayoutputstream.toByteArray(), hashingoutputstream.hash());
    }
}
