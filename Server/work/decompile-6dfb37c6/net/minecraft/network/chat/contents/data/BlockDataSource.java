package net.minecraft.network.chat.contents.data;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.stream.Stream;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.commands.arguments.coordinates.Coordinates;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jspecify.annotations.Nullable;

public record BlockDataSource(String posPattern, @Nullable Coordinates compiledPos) implements DataSource {

    public static final MapCodec<BlockDataSource> MAP_CODEC = RecordCodecBuilder.mapCodec((instance) -> {
        return instance.group(Codec.STRING.fieldOf("block").forGetter(BlockDataSource::posPattern)).apply(instance, BlockDataSource::new);
    });

    public BlockDataSource(String pos) {
        this(pos, compilePos(pos));
    }

    private static @Nullable Coordinates compilePos(String pos) {
        try {
            return BlockPosArgument.blockPos().parse(new StringReader(pos));
        } catch (CommandSyntaxException commandsyntaxexception) {
            return null;
        }
    }

    @Override
    public Stream<CompoundTag> getData(CommandSourceStack sender) {
        if (this.compiledPos != null) {
            ServerLevel serverlevel = sender.getLevel();
            BlockPos blockpos = this.compiledPos.getBlockPos(sender);

            if (serverlevel.isLoaded(blockpos)) {
                BlockEntity blockentity = serverlevel.getBlockEntity(blockpos);

                if (blockentity != null) {
                    return Stream.of(blockentity.saveWithFullMetadata((HolderLookup.Provider) sender.registryAccess()));
                }
            }
        }

        return Stream.empty();
    }

    @Override
    public MapCodec<BlockDataSource> codec() {
        return BlockDataSource.MAP_CODEC;
    }

    public String toString() {
        return "block=" + this.posPattern;
    }

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        } else {
            boolean flag;

            if (o instanceof BlockDataSource) {
                BlockDataSource blockdatasource = (BlockDataSource) o;

                if (this.posPattern.equals(blockdatasource.posPattern)) {
                    flag = true;
                    return flag;
                }
            }

            flag = false;
            return flag;
        }
    }

    public int hashCode() {
        return this.posPattern.hashCode();
    }
}
