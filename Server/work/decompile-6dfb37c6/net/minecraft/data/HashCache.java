package net.minecraft.data;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.UnmodifiableIterator;
import com.google.common.hash.HashCode;
import com.google.common.hash.Hashing;
import com.mojang.logging.LogUtils;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.WorldVersion;
import org.apache.commons.lang3.mutable.MutableInt;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

public class HashCache {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String HEADER_MARKER = "// ";
    private final Path rootDir;
    private final Path cacheDir;
    private final String versionId;
    private final Map<String, HashCache.ProviderCache> caches;
    private final Set<String> cachesToWrite = new HashSet();
    private final Set<Path> cachePaths = new HashSet();
    private final int initialCount;
    private int writes;

    private Path getProviderCachePath(String provider) {
        return this.cacheDir.resolve(Hashing.sha1().hashString(provider, StandardCharsets.UTF_8).toString());
    }

    public HashCache(Path rootDir, Collection<String> providerIds, WorldVersion version) throws IOException {
        this.versionId = version.id();
        this.rootDir = rootDir;
        this.cacheDir = rootDir.resolve(".cache");
        Files.createDirectories(this.cacheDir);
        Map<String, HashCache.ProviderCache> map = new HashMap();
        int i = 0;

        for (String s : providerIds) {
            Path path1 = this.getProviderCachePath(s);

            this.cachePaths.add(path1);
            HashCache.ProviderCache hashcache_providercache = readCache(rootDir, path1);

            map.put(s, hashcache_providercache);
            i += hashcache_providercache.count();
        }

        this.caches = map;
        this.initialCount = i;
    }

    private static HashCache.ProviderCache readCache(Path rootDir, Path providerCachePath) {
        if (Files.isReadable(providerCachePath)) {
            try {
                return HashCache.ProviderCache.load(rootDir, providerCachePath);
            } catch (Exception exception) {
                HashCache.LOGGER.warn("Failed to parse cache {}, discarding", providerCachePath, exception);
            }
        }

        return new HashCache.ProviderCache("unknown", ImmutableMap.of());
    }

    public boolean shouldRunInThisVersion(String providerId) {
        HashCache.ProviderCache hashcache_providercache = (HashCache.ProviderCache) this.caches.get(providerId);

        return hashcache_providercache == null || !hashcache_providercache.version.equals(this.versionId);
    }

    public CompletableFuture<HashCache.UpdateResult> generateUpdate(String providerId, HashCache.UpdateFunction function) {
        HashCache.ProviderCache hashcache_providercache = (HashCache.ProviderCache) this.caches.get(providerId);

        if (hashcache_providercache == null) {
            throw new IllegalStateException("Provider not registered: " + providerId);
        } else {
            HashCache.CacheUpdater hashcache_cacheupdater = new HashCache.CacheUpdater(providerId, this.versionId, hashcache_providercache);

            return function.update(hashcache_cacheupdater).thenApply((object) -> {
                return hashcache_cacheupdater.close();
            });
        }
    }

    public void applyUpdate(HashCache.UpdateResult result) {
        this.caches.put(result.providerId(), result.cache());
        this.cachesToWrite.add(result.providerId());
        this.writes += result.writes();
    }

    public void purgeStaleAndWrite() throws IOException {
        final Set<Path> set = new HashSet();

        this.caches.forEach((s, hashcache_providercache) -> {
            if (this.cachesToWrite.contains(s)) {
                Path path = this.getProviderCachePath(s);
                Path path1 = this.rootDir;
                String s1 = DateTimeFormatter.ISO_LOCAL_DATE_TIME.format(ZonedDateTime.now());

                hashcache_providercache.save(path1, path, s1 + "\t" + s);
            }

            set.addAll(hashcache_providercache.data().keySet());
        });
        set.add(this.rootDir.resolve("version.json"));
        final MutableInt mutableint = new MutableInt();
        final MutableInt mutableint1 = new MutableInt();

        Files.walkFileTree(this.rootDir, new SimpleFileVisitor<Path>() {
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                if (HashCache.this.cachePaths.contains(file)) {
                    return FileVisitResult.CONTINUE;
                } else {
                    mutableint.increment();
                    if (set.contains(file)) {
                        return FileVisitResult.CONTINUE;
                    } else {
                        try {
                            Files.delete(file);
                        } catch (IOException ioexception) {
                            HashCache.LOGGER.warn("Failed to delete file {}", file, ioexception);
                        }

                        mutableint1.increment();
                        return FileVisitResult.CONTINUE;
                    }
                }
            }
        });
        HashCache.LOGGER.info("Caching: total files: {}, old count: {}, new count: {}, removed stale: {}, written: {}", new Object[]{mutableint, this.initialCount, set.size(), mutableint1, this.writes});
    }

    private static record ProviderCache(String version, ImmutableMap<Path, HashCode> data) {

        public @Nullable HashCode get(Path path) {
            return (HashCode) this.data.get(path);
        }

        public int count() {
            return this.data.size();
        }

        public static HashCache.ProviderCache load(Path rootDir, Path cacheFile) throws IOException {
            try (BufferedReader bufferedreader = Files.newBufferedReader(cacheFile, StandardCharsets.UTF_8)) {
                String s = bufferedreader.readLine();

                if (!s.startsWith("// ")) {
                    throw new IllegalStateException("Missing cache file header");
                } else {
                    String[] astring = s.substring("// ".length()).split("\t", 2);
                    String s1 = astring[0];
                    ImmutableMap.Builder<Path, HashCode> immutablemap_builder = ImmutableMap.builder();

                    bufferedreader.lines().forEach((s2) -> {
                        int i = s2.indexOf(32);

                        immutablemap_builder.put(rootDir.resolve(s2.substring(i + 1)), HashCode.fromString(s2.substring(0, i)));
                    });
                    return new HashCache.ProviderCache(s1, immutablemap_builder.build());
                }
            }
        }

        public void save(Path rootDir, Path cacheFile, String extraHeaderInfo) {
            try (BufferedWriter bufferedwriter = Files.newBufferedWriter(cacheFile, StandardCharsets.UTF_8)) {
                bufferedwriter.write("// ");
                bufferedwriter.write(this.version);
                bufferedwriter.write(9);
                bufferedwriter.write(extraHeaderInfo);
                bufferedwriter.newLine();
                UnmodifiableIterator unmodifiableiterator = this.data.entrySet().iterator();

                while (unmodifiableiterator.hasNext()) {
                    Map.Entry<Path, HashCode> map_entry = (Entry) unmodifiableiterator.next();

                    bufferedwriter.write(((HashCode) map_entry.getValue()).toString());
                    bufferedwriter.write(32);
                    bufferedwriter.write(rootDir.relativize((Path) map_entry.getKey()).toString());
                    bufferedwriter.newLine();
                }
            } catch (IOException ioexception) {
                HashCache.LOGGER.warn("Unable write cachefile {}: {}", cacheFile, ioexception);
            }

        }
    }

    private static record ProviderCacheBuilder(String version, ConcurrentMap<Path, HashCode> data) {

        ProviderCacheBuilder(String version) {
            this(version, new ConcurrentHashMap());
        }

        public void put(Path path, HashCode hash) {
            this.data.put(path, hash);
        }

        public HashCache.ProviderCache build() {
            return new HashCache.ProviderCache(this.version, ImmutableMap.copyOf(this.data));
        }
    }

    private static class CacheUpdater implements CachedOutput {

        private final String provider;
        private final HashCache.ProviderCache oldCache;
        private final HashCache.ProviderCacheBuilder newCache;
        private final AtomicInteger writes = new AtomicInteger();
        private volatile boolean closed;

        private CacheUpdater(String provider, String newVersionId, HashCache.ProviderCache oldCache) {
            this.provider = provider;
            this.oldCache = oldCache;
            this.newCache = new HashCache.ProviderCacheBuilder(newVersionId);
        }

        private boolean shouldWrite(Path path, HashCode hash) {
            return !Objects.equals(this.oldCache.get(path), hash) || !Files.exists(path, new LinkOption[0]);
        }

        @Override
        public void writeIfNeeded(Path path, byte[] input, HashCode hash) throws IOException {
            if (this.closed) {
                throw new IllegalStateException("Cannot write to cache as it has already been closed");
            } else {
                if (this.shouldWrite(path, hash)) {
                    this.writes.incrementAndGet();
                    Files.createDirectories(path.getParent());
                    Files.write(path, input, new OpenOption[0]);
                }

                this.newCache.put(path, hash);
            }
        }

        public HashCache.UpdateResult close() {
            this.closed = true;
            return new HashCache.UpdateResult(this.provider, this.newCache.build(), this.writes.get());
        }
    }

    public static record UpdateResult(String providerId, HashCache.ProviderCache cache, int writes) {

    }

    @FunctionalInterface
    public interface UpdateFunction {

        CompletableFuture<?> update(CachedOutput output);
    }
}
