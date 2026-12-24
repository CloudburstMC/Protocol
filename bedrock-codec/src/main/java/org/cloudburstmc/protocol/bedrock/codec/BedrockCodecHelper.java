package org.cloudburstmc.protocol.bedrock.codec;

import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.cloudburstmc.math.vector.Vector2f;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.nbt.NbtType;
import org.cloudburstmc.protocol.bedrock.data.*;
import org.cloudburstmc.protocol.bedrock.data.command.CommandEnumData;
import org.cloudburstmc.protocol.bedrock.data.command.CommandOriginData;
import org.cloudburstmc.protocol.bedrock.data.definitions.BlockDefinition;
import org.cloudburstmc.protocol.bedrock.data.definitions.ItemDefinition;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataMap;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityLinkData;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityProperties;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerSlotType;
import org.cloudburstmc.protocol.bedrock.data.inventory.FullContainerName;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.cloudburstmc.protocol.bedrock.data.inventory.descriptor.ItemDescriptorWithCount;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.ItemStackRequest;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.response.ItemStackResponseContainer;
import org.cloudburstmc.protocol.bedrock.data.inventory.transaction.InventoryActionData;
import org.cloudburstmc.protocol.bedrock.data.inventory.transaction.InventorySource;
import org.cloudburstmc.protocol.bedrock.data.skin.SerializedSkin;
import org.cloudburstmc.protocol.bedrock.data.structure.StructureSettings;
import org.cloudburstmc.protocol.bedrock.packet.InventoryTransactionPacket;
import org.cloudburstmc.protocol.common.util.TextConverter;
import org.cloudburstmc.protocol.common.DefinitionRegistry;
import org.cloudburstmc.protocol.common.NamedDefinition;
import org.cloudburstmc.protocol.common.util.TriConsumer;
import org.cloudburstmc.protocol.common.util.VarInts;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.ObjIntConsumer;
import java.util.function.Predicate;
import java.util.function.ToLongFunction;

public interface BedrockCodecHelper {

    void setItemDefinitions(DefinitionRegistry<ItemDefinition> registry);

    void setBlockDefinitions(DefinitionRegistry<BlockDefinition> registry);

    void setCameraPresetDefinitions(DefinitionRegistry<NamedDefinition> registry);

    DefinitionRegistry<ItemDefinition> getItemDefinitions();

    DefinitionRegistry<BlockDefinition> getBlockDefinitions();

    DefinitionRegistry<NamedDefinition> getCameraPresetDefinitions();

    EncodingSettings getEncodingSettings();

    TextConverter getTextConverter();

    void setTextConverter(TextConverter textConverter);

    void setEncodingSettings(EncodingSettings settings);

    /**
     * Reads a VarInt count for entries that each occupy at least one byte.
     * A non-positive field limit leaves the configured list limit in effect.
     */
    default int readCollectionSize(ByteBuf buffer, int maxLength) {
        int size = VarInts.readUnsignedInt(buffer);
        int limit = getEncodingSettings().maxListSize();
        if (size < 0 || size > buffer.readableBytes()
                || (limit > 0 && size > limit) || (maxLength > 0 && size > maxLength)) {
            throw new IllegalArgumentException("Invalid collection length " + size);
        }
        return size;
    }

    /** Reads an unmodifiable list of length-prefixed or fixed-width values. */
    default <T> List<T> readList(ByteBuf buffer, BiFunction<ByteBuf, BedrockCodecHelper, T> reader) {
        return readList(buffer, reader, 0);
    }

    /** Reads an unmodifiable list, checking both the field and configured limits before allocation. */
    default <T> List<T> readList(ByteBuf buffer, BiFunction<ByteBuf, BedrockCodecHelper, T> reader, int maxLength) {
        int size = readCollectionSize(buffer, maxLength);
        if (size == 0) {
            return Collections.emptyList();
        }
        if (size == 1) {
            return Collections.singletonList(reader.apply(buffer, this));
        }
        List<T> values = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            values.add(reader.apply(buffer, this));
        }
        return Collections.unmodifiableList(values);
    }

    /** Appends directly to a mutable list owned by the packet. */
    default <T> void readList(ByteBuf buffer, List<T> values, BiFunction<ByteBuf, BedrockCodecHelper, T> reader) {
        readList(buffer, values, reader, 0);
    }

    default <T> void readList(ByteBuf buffer, List<T> values, BiFunction<ByteBuf, BedrockCodecHelper, T> reader, int maxLength) {
        int size = readCollectionSize(buffer, maxLength);
        int capacity = Math.addExact(values.size(), size);
        if (values instanceof ArrayList) {
            ((ArrayList<?>) values).ensureCapacity(capacity);
        } else if (values instanceof ObjectArrayList) {
            ((ObjectArrayList<?>) values).ensureCapacity(capacity);
        }
        for (int i = 0; i < size; i++) {
            values.add(reader.apply(buffer, this));
        }
    }

    /** Reads an unmodifiable map in wire order. Each key and value must occupy at least one byte. */
    default <K, V> Map<K, V> readMap(ByteBuf buffer, Function<ByteBuf, K> keyReader, Function<ByteBuf, V> valueReader) {
        return readMap(buffer, keyReader, valueReader, 0);
    }

    /**
     * Reads a VarInt-prefixed map, checking both the field and configured limits before allocation.
     * Repeated keys keep their original position and take the last value.
     */
    default <K, V> Map<K, V> readMap(ByteBuf buffer, Function<ByteBuf, K> keyReader,
                                     Function<ByteBuf, V> valueReader, int maxLength) {
        int size = readCollectionSize(buffer, maxLength);
        if (size == 0) {
            return Collections.emptyMap();
        }
        if (size > buffer.readableBytes() / 2) {
            throw new IllegalArgumentException("Invalid map length " + size);
        }
        if (size == 1) {
            K key = keyReader.apply(buffer);
            return Collections.singletonMap(key, valueReader.apply(buffer));
        }
        // Account for LinkedHashMap's default load factor to avoid resizing during decode.
        int capacity = (int) Math.ceil(size / 0.75d);
        Map<K, V> values = new LinkedHashMap<>(capacity);
        for (int i = 0; i < size; i++) {
            K key = keyReader.apply(buffer);
            values.put(key, valueReader.apply(buffer));
        }
        return Collections.unmodifiableMap(values);
    }

    // Array serialization (with helper)

    <T> void readArray(ByteBuf buffer, Collection<T> array, BiFunction<ByteBuf, BedrockCodecHelper, T> function);

    default <T> void readArray(ByteBuf buffer, Collection<T> array, BiFunction<ByteBuf, BedrockCodecHelper, T> function, int maxLength) {
        this.readArray(buffer, array, VarInts::readUnsignedInt, function, maxLength);
    }

    <T> void readArray(ByteBuf buffer, Collection<T> array, ToLongFunction<ByteBuf> lengthReader, BiFunction<ByteBuf, BedrockCodecHelper, T> function);

    <T> void readArray(ByteBuf buffer, Collection<T> array, ToLongFunction<ByteBuf> lengthReader, BiFunction<ByteBuf, BedrockCodecHelper, T> function, int maxLength);

    default <T> void writeArray(ByteBuf buffer, Collection<T> array, TriConsumer<ByteBuf, BedrockCodecHelper, T> consumer) {
        this.writeArray(buffer, array, VarInts::writeUnsignedInt, consumer);
    }

    <T> void writeArray(ByteBuf buffer, Collection<T> array, ObjIntConsumer<ByteBuf> lengthWriter, TriConsumer<ByteBuf, BedrockCodecHelper, T> consumer);

    <T> T[] readArray(ByteBuf buffer, T[] array, BiFunction<ByteBuf, BedrockCodecHelper, T> function);

    <T> T[] readArray(ByteBuf buffer, T[] array, BiFunction<ByteBuf, BedrockCodecHelper, T> function, int maxLength);

    <T> void writeArray(ByteBuf buffer, T[] array, TriConsumer<ByteBuf, BedrockCodecHelper, T> consumer);

    // Array serialization (without helper)

    <T> void readArray(ByteBuf buffer, Collection<T> array, Function<ByteBuf, T> function);

    <T> void readArray(ByteBuf buffer, Collection<T> array, ToLongFunction<ByteBuf> lengthReader, Function<ByteBuf, T> function);

    <T> void readArray(ByteBuf buffer, Collection<T> array, ToLongFunction<ByteBuf> lengthReader, Function<ByteBuf, T> function, int maxLength);

    <T> void readArray(ByteBuf buffer, Collection<T> array, Function<ByteBuf, T> function, int maxLength);

    <T> void writeArray(ByteBuf buffer, Collection<T> array, BiConsumer<ByteBuf, T> consumer);

    <T> void writeArray(ByteBuf buffer, Collection<T> array, ObjIntConsumer<ByteBuf> lengthWriter, BiConsumer<ByteBuf, T> consumer);

    <T> T[] readArray(ByteBuf buffer, T[] array, Function<ByteBuf, T> function);

    <T> T[] readArray(ByteBuf buffer, T[] array, Function<ByteBuf, T> function, int maxLength);

    <T> void writeArray(ByteBuf buffer, T[] array, BiConsumer<ByteBuf, T> consumer);

    // Encoding methods

    EntityLinkData readEntityLink(ByteBuf buffer);

    void writeEntityLink(ByteBuf buffer, EntityLinkData link);

    ItemData readNetItem(ByteBuf buffer);

    void writeNetItem(ByteBuf buffer, ItemData item);

    ItemData readItem(ByteBuf buffer);

    void writeItem(ByteBuf buffer, ItemData item);

    ItemData readNetworkItemStackDescriptor(ByteBuf buffer);

    void writeNetworkItemStackDescriptor(ByteBuf buffer, ItemData item);

    ItemData readItemInstance(ByteBuf buffer);

    void writeItemInstance(ByteBuf buffer, ItemData item);

    CommandOriginData readCommandOrigin(ByteBuf buffer);

    void writeCommandOrigin(ByteBuf buffer, CommandOriginData commandOrigin);

    GameRuleData<?> readGameRule(ByteBuf buffer);

    void writeGameRule(ByteBuf buffer, GameRuleData<?> gameRule);

    void writeGameRuleInStartGame(ByteBuf buffer, GameRuleData<?> gameRule);

    GameRuleData<?> readGameRuleInStartGame(ByteBuf buffer);

    void readEntityData(ByteBuf buffer, EntityDataMap entityData);

    void writeEntityData(ByteBuf buffer, EntityDataMap entityData);

    CommandEnumData readCommandEnum(ByteBuf buffer, boolean soft);

    void writeCommandEnum(ByteBuf buffer, CommandEnumData commandEnum);

    StructureSettings readStructureSettings(ByteBuf buffer);

    void writeStructureSettings(ByteBuf buffer, StructureSettings settings);

    SerializedSkin readSkin(ByteBuf buffer);

    void writeSkin(ByteBuf buffer, SerializedSkin skin);

    byte[] readByteArray(ByteBuf buffer);

    byte[] readByteArray(ByteBuf buffer, int maxLength);

    void writeByteArray(ByteBuf buffer, byte[] bytes);

    ByteBuf readByteBuf(ByteBuf buffer);

    void writeByteBuf(ByteBuf buffer, ByteBuf toWrite);

    String readString(ByteBuf buffer);

    String readStringMaxLen(ByteBuf buffer, int maxLength);

    void writeString(ByteBuf buffer, String string);

    default List<String> readStringList(ByteBuf buffer) {
        return readStringList(buffer, 0);
    }

    default List<String> readStringList(ByteBuf buffer, int maxLength) {
        List<String> values = new ArrayList<>(0);
        readList(buffer, values, (buf, helper) -> helper.readString(buf), maxLength);
        return values;
    }

    UUID readUuid(ByteBuf buffer);

    void writeUuid(ByteBuf buffer, UUID uuid);

    Vector3f readVector3f(ByteBuf buffer);

    void writeVector3f(ByteBuf buffer, Vector3f vector3f);

    Vector2f readVector2f(ByteBuf buffer);

    void writeVector2f(ByteBuf buffer, Vector2f vector2f);

    Vector3i readVector3i(ByteBuf buffer);

    void writeVector3i(ByteBuf buffer, Vector3i vector3i);

    float readByteAngle(ByteBuf buffer);

    void writeByteAngle(ByteBuf buffer, float angle);

    Vector3i readBlockPosition(ByteBuf buffer);

    void writeBlockPosition(ByteBuf buffer, Vector3i blockPosition);

    <T> T readTag(ByteBuf buffer, Class<T> expected);

    <T> T readTag(ByteBuf buffer, Class<T> expected, long maxReadSize);

    void writeTag(ByteBuf buffer, Object tag);

    <T> T readTagLE(ByteBuf buffer, Class<T> expected);

    <T> T readTagLE(ByteBuf buffer, Class<T> expected, long maxReadSize);

    void writeTagLE(ByteBuf buffer, Object tag);

    <T> T readTagValue(ByteBuf buffer, NbtType<T> type);

    <T> T readTagValue(ByteBuf buffer, NbtType<T> type, long maxReadSize);

    void writeTagValue(ByteBuf buffer, Object tag);

    @Deprecated
    void readItemUse(ByteBuf buffer, InventoryTransactionPacket packet);

    @Deprecated
    void writeItemUse(ByteBuf buffer, InventoryTransactionPacket packet);

    boolean readInventoryActions(ByteBuf buffer, List<InventoryActionData> actions);

    void writeInventoryActions(ByteBuf buffer, List<InventoryActionData> actions, boolean hasNetworkIds);

    void readExperiments(ByteBuf buffer, List<ExperimentData> experiments);

    InventorySource readSource(ByteBuf buffer);

    void writeSource(ByteBuf buffer, InventorySource inventorySource);

    void writeExperiments(ByteBuf buffer, List<ExperimentData> experiments);

    ItemStackRequest readItemStackRequest(ByteBuf buffer);

    void writeItemStackRequest(ByteBuf buffer, ItemStackRequest request);

    <O> O readOptional(ByteBuf buffer, O emptyValue, Function<ByteBuf, O> function);

    <T> T readOptional(ByteBuf buffer, T emptyValue, BiFunction<ByteBuf, BedrockCodecHelper, T> function);

    <T> void writeOptional(ByteBuf buffer, Predicate<T> isPresent, T object, BiConsumer<ByteBuf, T> consumer);

    <T> void writeOptional(ByteBuf buffer, Predicate<T> isPresent, T object, TriConsumer<ByteBuf, BedrockCodecHelper, T> consumer);

    <T> void writeOptionalNull(ByteBuf buffer, T object, BiConsumer<ByteBuf, T> consumer);

    <T> void writeOptionalNull(ByteBuf buffer, T object, TriConsumer<ByteBuf, BedrockCodecHelper, T> consumer);

    void readEntityProperties(ByteBuf buffer, EntityProperties properties);

    void writeEntityProperties(ByteBuf buffer, EntityProperties properties);

    ItemDescriptorWithCount readIngredient(ByteBuf buffer);

    void writeIngredient(ByteBuf buffer, ItemDescriptorWithCount ingredient);

    void writeContainerSlotType(ByteBuf buffer, ContainerSlotType slotType);

    ContainerSlotType readContainerSlotType(ByteBuf buffer);

    void writePlayerAbilities(ByteBuf buffer, PlayerAbilityHolder abilityHolder);

    void readPlayerAbilities(ByteBuf buffer, PlayerAbilityHolder abilityHolder);

    void writeItemStackResponseContainer(ByteBuf buffer, ItemStackResponseContainer container);

    ItemStackResponseContainer readItemStackResponseContainer(ByteBuf buffer);

    void writeFullContainerName(ByteBuf buffer, FullContainerName containerName);

    FullContainerName readFullContainerName(ByteBuf buffer);

    <T extends Enum<?>> void writeLargeVarIntFlags(ByteBuf buffer, Set<T> flags, Class<T> clazz);

    <T extends Enum<?>> void readLargeVarIntFlags(ByteBuf buffer, Set<T> flags, Class<T> clazz);

    void writePresenceConfiguration(ByteBuf buffer, PresenceConfiguration configuration);

    PresenceConfiguration readPresenceConfiguration(ByteBuf buffer);

    void writeGatheringsConfiguration(ByteBuf byteBuf, BedrockCodecHelper bedrockCodecHelper, GatheringsConfigurationJoinInfo gatheringsConfigurationJoinInfo);

    GatheringsConfigurationJoinInfo readGatheringsConfiguration(ByteBuf byteBuf, BedrockCodecHelper bedrockCodecHelper);

    void writePassengerOfBlockArguments(ByteBuf buf, PassengerOfBlockArguments passengerOfBlockArguments);

    PassengerOfBlockArguments readPassengerOfBlockArguments(ByteBuf buf);
}
