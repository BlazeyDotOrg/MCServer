package net.minecraft.data;

import com.google.common.base.Stopwatch;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import net.minecraft.WorldVersion;
import net.minecraft.server.Bootstrap;
import org.slf4j.Logger;

public class DataGenerator {

    private static final Logger LOGGER = LogUtils.getLogger();
    private final Path rootOutputFolder;
    private final PackOutput vanillaPackOutput;
    private final Set<String> allProviderIds = new HashSet();
    private final Map<String, DataProvider> providersToRun = new LinkedHashMap();
    private final WorldVersion version;
    private final boolean alwaysGenerate;

    public DataGenerator(Path output, WorldVersion version, boolean alwaysGenerate) {
        this.rootOutputFolder = output;
        this.vanillaPackOutput = new PackOutput(this.rootOutputFolder);
        this.version = version;
        this.alwaysGenerate = alwaysGenerate;
    }

    public void run() throws IOException {
        HashCache hashcache = new HashCache(this.rootOutputFolder, this.allProviderIds, this.version);
        Stopwatch stopwatch = Stopwatch.createStarted();
        Stopwatch stopwatch1 = Stopwatch.createUnstarted();

        this.providersToRun.forEach((s, dataprovider) -> {
            if (!this.alwaysGenerate && !hashcache.shouldRunInThisVersion(s)) {
                DataGenerator.LOGGER.debug("Generator {} already run for version {}", s, this.version.name());
            } else {
                DataGenerator.LOGGER.info("Starting provider: {}", s);
                stopwatch1.start();
                Objects.requireNonNull(dataprovider);
                hashcache.applyUpdate((HashCache.UpdateResult) hashcache.generateUpdate(s, dataprovider::run).join());
                stopwatch1.stop();
                DataGenerator.LOGGER.info("{} finished after {} ms", s, stopwatch1.elapsed(TimeUnit.MILLISECONDS));
                stopwatch1.reset();
            }
        });
        DataGenerator.LOGGER.info("All providers took: {} ms", stopwatch.elapsed(TimeUnit.MILLISECONDS));
        hashcache.purgeStaleAndWrite();
    }

    public DataGenerator.PackGenerator getVanillaPack(boolean toRun) {
        return new DataGenerator.PackGenerator(toRun, "vanilla", this.vanillaPackOutput);
    }

    public DataGenerator.PackGenerator getBuiltinDatapack(boolean toRun, String packId) {
        Path path = this.vanillaPackOutput.getOutputFolder(PackOutput.Target.DATA_PACK).resolve("minecraft").resolve("datapacks").resolve(packId);

        return new DataGenerator.PackGenerator(toRun, packId, new PackOutput(path));
    }

    static {
        Bootstrap.bootStrap();
    }

    public class PackGenerator {

        private final boolean toRun;
        private final String providerPrefix;
        private final PackOutput output;

        private PackGenerator(boolean toRun, String providerPrefix, PackOutput output) {
            this.toRun = toRun;
            this.providerPrefix = providerPrefix;
            this.output = output;
        }

        public <T extends DataProvider> T addProvider(DataProvider.Factory<T> factory) {
            T t0 = factory.create(this.output);
            String s = this.providerPrefix + "/" + t0.getName();

            if (!DataGenerator.this.allProviderIds.add(s)) {
                throw new IllegalStateException("Duplicate provider: " + s);
            } else {
                if (this.toRun) {
                    DataGenerator.this.providersToRun.put(s, t0);
                }

                return t0;
            }
        }
    }
}
