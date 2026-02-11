package net.minecraft.data.structures;

import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.packs.PackType;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.slf4j.Logger;

public class StructureUpdater implements SnbtToNbt.Filter {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String PREFIX = PackType.SERVER_DATA.getDirectory() + "/minecraft/structure/";

    public StructureUpdater() {}

    @Override
    public CompoundTag apply(String name, CompoundTag input) {
        return name.startsWith(StructureUpdater.PREFIX) ? update(name, input) : input;
    }

    public static CompoundTag update(String name, CompoundTag tag) {
        StructureTemplate structuretemplate = new StructureTemplate();
        int i = NbtUtils.getDataVersion(tag, 500);
        int j = 4650;

        if (i < 4650) {
            StructureUpdater.LOGGER.warn("SNBT Too old, do not forget to update: {} < {}: {}", new Object[]{i, 4650, name});
        }

        CompoundTag compoundtag1 = DataFixTypes.STRUCTURE.updateToCurrentVersion(DataFixers.getDataFixer(), tag, i);

        structuretemplate.load(BuiltInRegistries.BLOCK, compoundtag1);
        return structuretemplate.save(new CompoundTag());
    }
}
