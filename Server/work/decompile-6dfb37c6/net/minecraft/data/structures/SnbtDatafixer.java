package net.minecraft.data.structures;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;
import net.minecraft.DetectedVersion;
import net.minecraft.SharedConstants;
import net.minecraft.data.CachedOutput;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.Bootstrap;

public class SnbtDatafixer {

    public SnbtDatafixer() {}

    public static void main(String[] args) throws IOException {
        SharedConstants.setVersion(DetectedVersion.BUILT_IN);
        Bootstrap.bootStrap();

        for (String s : args) {
            updateInDirectory(s);
        }

    }

    private static void updateInDirectory(String structureDir) throws IOException {
        try (Stream<Path> stream = Files.walk(Paths.get(structureDir))) {
            stream.filter((path) -> {
                return path.toString().endsWith(".snbt");
            }).forEach((path) -> {
                try {
                    String s1 = Files.readString(path);
                    CompoundTag compoundtag = NbtUtils.snbtToStructure(s1);
                    CompoundTag compoundtag1 = StructureUpdater.update(path.toString(), compoundtag);

                    NbtToSnbt.writeSnbt(CachedOutput.NO_CACHE, path, NbtUtils.structureToSnbt(compoundtag1));
                } catch (IOException | CommandSyntaxException commandsyntaxexception) {
                    throw new RuntimeException(commandsyntaxexception);
                }
            });
        }

    }
}
