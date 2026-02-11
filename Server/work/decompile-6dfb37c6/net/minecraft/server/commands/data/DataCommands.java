package net.minecraft.server.commands.data;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Iterables;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.CompoundTagArgument;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.commands.arguments.NbtTagArgument;
import net.minecraft.nbt.CollectionTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.EndTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.PrimitiveTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class DataCommands {

    private static final SimpleCommandExceptionType ERROR_MERGE_UNCHANGED = new SimpleCommandExceptionType(Component.translatable("commands.data.merge.failed"));
    private static final DynamicCommandExceptionType ERROR_GET_NOT_NUMBER = new DynamicCommandExceptionType((object) -> {
        return Component.translatableEscape("commands.data.get.invalid", object);
    });
    private static final DynamicCommandExceptionType ERROR_GET_NON_EXISTENT = new DynamicCommandExceptionType((object) -> {
        return Component.translatableEscape("commands.data.get.unknown", object);
    });
    private static final SimpleCommandExceptionType ERROR_MULTIPLE_TAGS = new SimpleCommandExceptionType(Component.translatable("commands.data.get.multiple"));
    private static final DynamicCommandExceptionType ERROR_EXPECTED_OBJECT = new DynamicCommandExceptionType((object) -> {
        return Component.translatableEscape("commands.data.modify.expected_object", object);
    });
    private static final DynamicCommandExceptionType ERROR_EXPECTED_VALUE = new DynamicCommandExceptionType((object) -> {
        return Component.translatableEscape("commands.data.modify.expected_value", object);
    });
    private static final Dynamic2CommandExceptionType ERROR_INVALID_SUBSTRING = new Dynamic2CommandExceptionType((object, object1) -> {
        return Component.translatableEscape("commands.data.modify.invalid_substring", object, object1);
    });
    public static final List<Function<String, DataCommands.DataProvider>> ALL_PROVIDERS = ImmutableList.of(EntityDataAccessor.PROVIDER, BlockDataAccessor.PROVIDER, StorageDataAccessor.PROVIDER);
    public static final List<DataCommands.DataProvider> TARGET_PROVIDERS = (List) DataCommands.ALL_PROVIDERS.stream().map((function) -> {
        return (DataCommands.DataProvider) function.apply("target");
    }).collect(ImmutableList.toImmutableList());
    public static final List<DataCommands.DataProvider> SOURCE_PROVIDERS = (List) DataCommands.ALL_PROVIDERS.stream().map((function) -> {
        return (DataCommands.DataProvider) function.apply("source");
    }).collect(ImmutableList.toImmutableList());

    public DataCommands() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> literalargumentbuilder = (LiteralArgumentBuilder) Commands.literal("data").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS));

        for (DataCommands.DataProvider datacommands_dataprovider : DataCommands.TARGET_PROVIDERS) {
            ((LiteralArgumentBuilder) ((LiteralArgumentBuilder) ((LiteralArgumentBuilder) literalargumentbuilder.then(datacommands_dataprovider.wrap(Commands.literal("merge"), (argumentbuilder) -> {
                return argumentbuilder.then(Commands.argument("nbt", CompoundTagArgument.compoundTag()).executes((commandcontext) -> {
                    return mergeData((CommandSourceStack) commandcontext.getSource(), datacommands_dataprovider.access(commandcontext), CompoundTagArgument.getCompoundTag(commandcontext, "nbt"));
                }));
            }))).then(datacommands_dataprovider.wrap(Commands.literal("get"), (argumentbuilder) -> {
                return argumentbuilder.executes((commandcontext) -> {
                    return getData((CommandSourceStack) commandcontext.getSource(), datacommands_dataprovider.access(commandcontext));
                }).then(((RequiredArgumentBuilder) Commands.argument("path", NbtPathArgument.nbtPath()).executes((commandcontext) -> {
                    return getData((CommandSourceStack) commandcontext.getSource(), datacommands_dataprovider.access(commandcontext), NbtPathArgument.getPath(commandcontext, "path"));
                })).then(Commands.argument("scale", DoubleArgumentType.doubleArg()).executes((commandcontext) -> {
                    return getNumeric((CommandSourceStack) commandcontext.getSource(), datacommands_dataprovider.access(commandcontext), NbtPathArgument.getPath(commandcontext, "path"), DoubleArgumentType.getDouble(commandcontext, "scale"));
                })));
            }))).then(datacommands_dataprovider.wrap(Commands.literal("remove"), (argumentbuilder) -> {
                return argumentbuilder.then(Commands.argument("path", NbtPathArgument.nbtPath()).executes((commandcontext) -> {
                    return removeData((CommandSourceStack) commandcontext.getSource(), datacommands_dataprovider.access(commandcontext), NbtPathArgument.getPath(commandcontext, "path"));
                }));
            }))).then(decorateModification((argumentbuilder, datacommands_datamanipulatordecorator) -> {
                argumentbuilder.then(Commands.literal("insert").then(Commands.argument("index", IntegerArgumentType.integer()).then(datacommands_datamanipulatordecorator.create((commandcontext, compoundtag, nbtpathargument_nbtpath, list) -> {
                    return nbtpathargument_nbtpath.insert(IntegerArgumentType.getInteger(commandcontext, "index"), compoundtag, list);
                })))).then(Commands.literal("prepend").then(datacommands_datamanipulatordecorator.create((commandcontext, compoundtag, nbtpathargument_nbtpath, list) -> {
                    return nbtpathargument_nbtpath.insert(0, compoundtag, list);
                }))).then(Commands.literal("append").then(datacommands_datamanipulatordecorator.create((commandcontext, compoundtag, nbtpathargument_nbtpath, list) -> {
                    return nbtpathargument_nbtpath.insert(-1, compoundtag, list);
                }))).then(Commands.literal("set").then(datacommands_datamanipulatordecorator.create((commandcontext, compoundtag, nbtpathargument_nbtpath, list) -> {
                    return nbtpathargument_nbtpath.set(compoundtag, (Tag) Iterables.getLast(list));
                }))).then(Commands.literal("merge").then(datacommands_datamanipulatordecorator.create((commandcontext, compoundtag, nbtpathargument_nbtpath, list) -> {
                    CompoundTag compoundtag1 = new CompoundTag();

                    for (Tag tag : list) {
                        if (NbtPathArgument.NbtPath.isTooDeep(tag, 0)) {
                            throw NbtPathArgument.ERROR_DATA_TOO_DEEP.create();
                        }

                        if (!(tag instanceof CompoundTag)) {
                            throw DataCommands.ERROR_EXPECTED_OBJECT.create(tag);
                        }

                        CompoundTag compoundtag2 = (CompoundTag) tag;

                        compoundtag1.merge(compoundtag2);
                    }

                    Collection<Tag> collection = nbtpathargument_nbtpath.getOrCreate(compoundtag, CompoundTag::new);
                    int i = 0;

                    for (Tag tag1 : collection) {
                        if (!(tag1 instanceof CompoundTag)) {
                            throw DataCommands.ERROR_EXPECTED_OBJECT.create(tag1);
                        }

                        CompoundTag compoundtag3 = (CompoundTag) tag1;
                        CompoundTag compoundtag4 = compoundtag3.copy();

                        compoundtag3.merge(compoundtag1);
                        i += compoundtag4.equals(compoundtag3) ? 0 : 1;
                    }

                    return i;
                })));
            }));
        }

        dispatcher.register(literalargumentbuilder);
    }

    private static String getAsText(Tag tag) throws CommandSyntaxException {
        Objects.requireNonNull(tag);
        byte b0 = 0;
        String s;

        //$FF: b0->value
        //0->net/minecraft/nbt/StringTag
        //1->net/minecraft/nbt/PrimitiveTag
        switch (tag.typeSwitch<invokedynamic>(tag, b0)) {
            case 0:
                StringTag stringtag = (StringTag)tag;
                StringTag stringtag1 = stringtag;

                try {
                    s1 = stringtag1.value();
                } catch (Throwable throwable) {
                    throw new MatchException(throwable.toString(), throwable);
                }

                String s2 = s1;

                s = s2;
                break;
            case 1:
                PrimitiveTag primitivetag = (PrimitiveTag)tag;

                s = primitivetag.toString();
                break;
            default:
                throw DataCommands.ERROR_EXPECTED_VALUE.create(tag);
        }

        return s;
    }

    private static List<Tag> stringifyTagList(List<Tag> source, DataCommands.StringProcessor stringProcessor) throws CommandSyntaxException {
        List<Tag> list1 = new ArrayList(source.size());

        for (Tag tag : source) {
            String s = getAsText(tag);

            list1.add(StringTag.valueOf(stringProcessor.process(s)));
        }

        return list1;
    }

    private static ArgumentBuilder<CommandSourceStack, ?> decorateModification(BiConsumer<ArgumentBuilder<CommandSourceStack, ?>, DataCommands.DataManipulatorDecorator> nodeSupplier) {
        LiteralArgumentBuilder<CommandSourceStack> literalargumentbuilder = Commands.literal("modify");

        for (DataCommands.DataProvider datacommands_dataprovider : DataCommands.TARGET_PROVIDERS) {
            datacommands_dataprovider.wrap(literalargumentbuilder, (argumentbuilder) -> {
                ArgumentBuilder<CommandSourceStack, ?> argumentbuilder1 = Commands.argument("targetPath", NbtPathArgument.nbtPath());

                for (DataCommands.DataProvider datacommands_dataprovider1 : DataCommands.SOURCE_PROVIDERS) {
                    nodeSupplier.accept(argumentbuilder1, (DataCommands.DataManipulatorDecorator) (datacommands_datamanipulator) -> {
                        return datacommands_dataprovider1.wrap(Commands.literal("from"), (argumentbuilder2) -> {
                            return argumentbuilder2.executes((commandcontext) -> {
                                return manipulateData(commandcontext, datacommands_dataprovider, datacommands_datamanipulator, getSingletonSource(commandcontext, datacommands_dataprovider1));
                            }).then(Commands.argument("sourcePath", NbtPathArgument.nbtPath()).executes((commandcontext) -> {
                                return manipulateData(commandcontext, datacommands_dataprovider, datacommands_datamanipulator, resolveSourcePath(commandcontext, datacommands_dataprovider1));
                            }));
                        });
                    });
                    nodeSupplier.accept(argumentbuilder1, (DataCommands.DataManipulatorDecorator) (datacommands_datamanipulator) -> {
                        return datacommands_dataprovider1.wrap(Commands.literal("string"), (argumentbuilder2) -> {
                            return argumentbuilder2.executes((commandcontext) -> {
                                return manipulateData(commandcontext, datacommands_dataprovider, datacommands_datamanipulator, stringifyTagList(getSingletonSource(commandcontext, datacommands_dataprovider1), (s) -> {
                                    return s;
                                }));
                            }).then(((RequiredArgumentBuilder) Commands.argument("sourcePath", NbtPathArgument.nbtPath()).executes((commandcontext) -> {
                                return manipulateData(commandcontext, datacommands_dataprovider, datacommands_datamanipulator, stringifyTagList(resolveSourcePath(commandcontext, datacommands_dataprovider1), (s) -> {
                                    return s;
                                }));
                            })).then(((RequiredArgumentBuilder) Commands.argument("start", IntegerArgumentType.integer()).executes((commandcontext) -> {
                                return manipulateData(commandcontext, datacommands_dataprovider, datacommands_datamanipulator, stringifyTagList(resolveSourcePath(commandcontext, datacommands_dataprovider1), (s) -> {
                                    return substring(s, IntegerArgumentType.getInteger(commandcontext, "start"));
                                }));
                            })).then(Commands.argument("end", IntegerArgumentType.integer()).executes((commandcontext) -> {
                                return manipulateData(commandcontext, datacommands_dataprovider, datacommands_datamanipulator, stringifyTagList(resolveSourcePath(commandcontext, datacommands_dataprovider1), (s) -> {
                                    return substring(s, IntegerArgumentType.getInteger(commandcontext, "start"), IntegerArgumentType.getInteger(commandcontext, "end"));
                                }));
                            }))));
                        });
                    });
                }

                nodeSupplier.accept(argumentbuilder1, (DataCommands.DataManipulatorDecorator) (datacommands_datamanipulator) -> {
                    return Commands.literal("value").then(Commands.argument("value", NbtTagArgument.nbtTag()).executes((commandcontext) -> {
                        List<Tag> list = Collections.singletonList(NbtTagArgument.getNbtTag(commandcontext, "value"));

                        return manipulateData(commandcontext, datacommands_dataprovider, datacommands_datamanipulator, list);
                    }));
                });
                return argumentbuilder.then(argumentbuilder1);
            });
        }

        return literalargumentbuilder;
    }

    private static String validatedSubstring(String input, int start, int end) throws CommandSyntaxException {
        if (start >= 0 && end <= input.length() && start <= end) {
            return input.substring(start, end);
        } else {
            throw DataCommands.ERROR_INVALID_SUBSTRING.create(start, end);
        }
    }

    private static String substring(String input, int start, int end) throws CommandSyntaxException {
        int k = input.length();
        int l = getOffset(start, k);
        int i1 = getOffset(end, k);

        return validatedSubstring(input, l, i1);
    }

    private static String substring(String input, int start) throws CommandSyntaxException {
        int j = input.length();

        return validatedSubstring(input, getOffset(start, j), j);
    }

    private static int getOffset(int index, int length) {
        return index >= 0 ? index : length + index;
    }

    private static List<Tag> getSingletonSource(CommandContext<CommandSourceStack> context, DataCommands.DataProvider sourceProvider) throws CommandSyntaxException {
        DataAccessor dataaccessor = sourceProvider.access(context);

        return Collections.singletonList(dataaccessor.getData());
    }

    private static List<Tag> resolveSourcePath(CommandContext<CommandSourceStack> context, DataCommands.DataProvider sourceProvider) throws CommandSyntaxException {
        DataAccessor dataaccessor = sourceProvider.access(context);
        NbtPathArgument.NbtPath nbtpathargument_nbtpath = NbtPathArgument.getPath(context, "sourcePath");

        return nbtpathargument_nbtpath.get(dataaccessor.getData());
    }

    private static int manipulateData(CommandContext<CommandSourceStack> context, DataCommands.DataProvider targetProvider, DataCommands.DataManipulator manipulator, List<Tag> source) throws CommandSyntaxException {
        DataAccessor dataaccessor = targetProvider.access(context);
        NbtPathArgument.NbtPath nbtpathargument_nbtpath = NbtPathArgument.getPath(context, "targetPath");
        CompoundTag compoundtag = dataaccessor.getData();
        int i = manipulator.modify(context, compoundtag, nbtpathargument_nbtpath, source);

        if (i == 0) {
            throw DataCommands.ERROR_MERGE_UNCHANGED.create();
        } else {
            dataaccessor.setData(compoundtag);
            ((CommandSourceStack) context.getSource()).sendSuccess(() -> {
                return dataaccessor.getModifiedSuccess();
            }, true);
            return i;
        }
    }

    private static int removeData(CommandSourceStack source, DataAccessor accessor, NbtPathArgument.NbtPath path) throws CommandSyntaxException {
        CompoundTag compoundtag = accessor.getData();
        int i = path.remove(compoundtag);

        if (i == 0) {
            throw DataCommands.ERROR_MERGE_UNCHANGED.create();
        } else {
            accessor.setData(compoundtag);
            source.sendSuccess(() -> {
                return accessor.getModifiedSuccess();
            }, true);
            return i;
        }
    }

    public static Tag getSingleTag(NbtPathArgument.NbtPath path, DataAccessor accessor) throws CommandSyntaxException {
        Collection<Tag> collection = path.get(accessor.getData());
        Iterator<Tag> iterator = collection.iterator();
        Tag tag = (Tag) iterator.next();

        if (iterator.hasNext()) {
            throw DataCommands.ERROR_MULTIPLE_TAGS.create();
        } else {
            return tag;
        }
    }

    private static int getData(CommandSourceStack source, DataAccessor accessor, NbtPathArgument.NbtPath path) throws CommandSyntaxException {
        Tag tag = getSingleTag(path, accessor);

        Objects.requireNonNull(tag);
        byte b0 = 0;
        int i;

        //$FF: b0->value
        //0->net/minecraft/nbt/NumericTag
        //1->net/minecraft/nbt/CollectionTag
        //2->net/minecraft/nbt/CompoundTag
        //3->net/minecraft/nbt/StringTag
        //4->net/minecraft/nbt/EndTag
        switch (tag.typeSwitch<invokedynamic>(tag, b0)) {
            case 0:
                NumericTag numerictag = (NumericTag)tag;

                i = Mth.floor(numerictag.doubleValue());
                break;
            case 1:
                CollectionTag collectiontag = (CollectionTag)tag;

                i = collectiontag.size();
                break;
            case 2:
                CompoundTag compoundtag = (CompoundTag)tag;

                i = compoundtag.size();
                break;
            case 3:
                StringTag stringtag = (StringTag)tag;
                StringTag stringtag1 = stringtag;

                try {
                    s = stringtag1.value();
                } catch (Throwable throwable) {
                    throw new MatchException(throwable.toString(), throwable);
                }

                String s1 = s;

                i = s1.length();
                break;
            case 4:
                EndTag endtag = (EndTag)tag;

                throw DataCommands.ERROR_GET_NON_EXISTENT.create(path.toString());
            default:
                throw new MatchException((String)null, (Throwable)null);
        }

        int j = i;

        source.sendSuccess(() -> {
            return accessor.getPrintSuccess(tag);
        }, false);
        return j;
    }

    private static int getNumeric(CommandSourceStack source, DataAccessor accessor, NbtPathArgument.NbtPath path, double scale) throws CommandSyntaxException {
        Tag tag = getSingleTag(path, accessor);

        if (!(tag instanceof NumericTag)) {
            throw DataCommands.ERROR_GET_NOT_NUMBER.create(path.toString());
        } else {
            int i = Mth.floor(((NumericTag) tag).doubleValue() * scale);

            source.sendSuccess(() -> {
                return accessor.getPrintSuccess(path, scale, i);
            }, false);
            return i;
        }
    }

    private static int getData(CommandSourceStack source, DataAccessor accessor) throws CommandSyntaxException {
        CompoundTag compoundtag = accessor.getData();

        source.sendSuccess(() -> {
            return accessor.getPrintSuccess(compoundtag);
        }, false);
        return 1;
    }

    private static int mergeData(CommandSourceStack source, DataAccessor accessor, CompoundTag nbt) throws CommandSyntaxException {
        CompoundTag compoundtag1 = accessor.getData();

        if (NbtPathArgument.NbtPath.isTooDeep(nbt, 0)) {
            throw NbtPathArgument.ERROR_DATA_TOO_DEEP.create();
        } else {
            CompoundTag compoundtag2 = compoundtag1.copy().merge(nbt);

            if (compoundtag1.equals(compoundtag2)) {
                throw DataCommands.ERROR_MERGE_UNCHANGED.create();
            } else {
                accessor.setData(compoundtag2);
                source.sendSuccess(() -> {
                    return accessor.getModifiedSuccess();
                }, true);
                return 1;
            }
        }
    }

    @FunctionalInterface
    private interface DataManipulator {

        int modify(CommandContext<CommandSourceStack> context, CompoundTag targetData, NbtPathArgument.NbtPath targetPath, List<Tag> source) throws CommandSyntaxException;
    }

    @FunctionalInterface
    private interface DataManipulatorDecorator {

        ArgumentBuilder<CommandSourceStack, ?> create(DataCommands.DataManipulator manipulator);
    }

    public interface DataProvider {

        DataAccessor access(CommandContext<CommandSourceStack> context) throws CommandSyntaxException;

        ArgumentBuilder<CommandSourceStack, ?> wrap(ArgumentBuilder<CommandSourceStack, ?> parent, Function<ArgumentBuilder<CommandSourceStack, ?>, ArgumentBuilder<CommandSourceStack, ?>> function);
    }

    @FunctionalInterface
    private interface StringProcessor {

        String process(String string) throws CommandSyntaxException;
    }
}
