package org.cloudburstmc.protocol.bedrock.codec.v2272.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.BedrockPacketSerializer;
import org.cloudburstmc.protocol.bedrock.data.RemotePackSettingsPack;
import org.cloudburstmc.protocol.bedrock.data.RemotePackSettingsPack.*;
import org.cloudburstmc.protocol.bedrock.packet.ClientboundPackSettingsRemotePackCatalogPacket;
import org.cloudburstmc.protocol.common.util.VarInts;

import java.util.*;
import java.util.function.BiFunction;

import static org.cloudburstmc.protocol.bedrock.codec.v2193.serializer.ServerboundPackSettingChangeSerializer_v2193.readSettingValue;
import static org.cloudburstmc.protocol.bedrock.codec.v2193.serializer.ServerboundPackSettingChangeSerializer_v2193.writeSettingValue;

public class ClientboundPackSettingsRemotePackCatalogSerializer_v2272 implements BedrockPacketSerializer<ClientboundPackSettingsRemotePackCatalogPacket> {
    public static final ClientboundPackSettingsRemotePackCatalogSerializer_v2272 INSTANCE = new ClientboundPackSettingsRemotePackCatalogSerializer_v2272();
    private static final List<String> TYPES = Arrays.asList("label", "slider", "toggle", "dropdown", "multiselect");

    @Override
    public void serialize(ByteBuf buffer, BedrockCodecHelper helper, ClientboundPackSettingsRemotePackCatalogPacket packet) {
        helper.writeArray(buffer, packet.getPacks(), (buf, h, pack) -> {
            h.writeUuid(buf, pack.getPackId());
            h.writeString(buf, pack.getPackVersion());
            h.writeString(buf, pack.getContentId());
            h.writeString(buf, pack.getName());
            h.writeString(buf, pack.getDescription());
            buf.writeBoolean(pack.isMarketplaceItem());
            buf.writeBoolean(pack.isPlatformLocked());
            buf.writeBoolean(pack.isAddon());
            h.writeArray(buf, pack.getSettings(), this::writeSetting);
            h.writeArray(buf, pack.getValues().entrySet(), (b, entry) -> {
                h.writeString(b, entry.getKey());
                writeSettingValue(b, h, entry.getValue());
            });
            h.writeArray(buf, pack.getLocalizationKeys(), (b, localization) -> {
                h.writeString(b, localization.getLocKey());
                h.writeArray(b, localization.getLocalizedValues().entrySet(), (out, translation) -> {
                    h.writeString(out, translation.getKey());
                    h.writeString(out, translation.getValue());
                });
            });
        });
    }

    @Override
    public void deserialize(ByteBuf buffer, BedrockCodecHelper helper, ClientboundPackSettingsRemotePackCatalogPacket packet) {
        helper.readList(buffer, packet.getPacks(), (buf, h) -> {
            UUID id = h.readUuid(buf);
            String version = h.readString(buf);
            String contentId = h.readStringMaxLen(buf, 256);
            String name = h.readStringMaxLen(buf, 256);
            String description = h.readStringMaxLen(buf, 1024);
            boolean marketplace = buf.readBoolean();
            boolean locked = buf.readBoolean();
            boolean addon = buf.readBoolean();
            List<Setting> settings = h.readList(buf, this::readSetting);
            Map<String, Object> values = readMap(buf, h, this::readCatalogValue);
            List<Localization> keys = h.readList(buf, this::readLocalization);
            return new RemotePackSettingsPack(id, version, contentId, name, description, marketplace,
                    locked, addon, settings, values, keys);
        });
    }

    private Localization readLocalization(ByteBuf buf, BedrockCodecHelper helper) {
        String key = helper.readString(buf);
        Map<String, String> translations = readMap(buf, helper, (b, h) -> h.readString(b));
        return new Localization(key, translations);
    }

    private Object readCatalogValue(ByteBuf buf, BedrockCodecHelper helper) {
        Object value = readSettingValue(buf, helper);
        // The shared setting-change reader returns mutable lists for existing packet consumers.
        if (value instanceof List) {
            return Collections.unmodifiableList((List<?>) value);
        }
        return value;
    }

    private <T> Map<String, T> readMap(ByteBuf buf, BedrockCodecHelper helper, BiFunction<ByteBuf, BedrockCodecHelper, T> reader) {
        int size = helper.readCollectionSize(buf, 0);
        if (size == 0) {
            return Collections.emptyMap();
        }
        // Each key needs a length byte and each value needs at least a length or variant tag.
        if (size > buf.readableBytes() / 2) {
            throw new IllegalArgumentException("Invalid map length " + size);
        }
        if (size == 1) {
            String key = helper.readString(buf);
            return Collections.singletonMap(key, reader.apply(buf, helper));
        }
        // Account for LinkedHashMap's default load factor to avoid resizing during decode.
        int capacity = (int) Math.ceil(size / 0.75d);
        Map<String, T> result = new LinkedHashMap<>(capacity);
        for (int i = 0; i < size; i++) {
            String key = helper.readString(buf);
            result.put(key, reader.apply(buf, helper));
        }
        return Collections.unmodifiableMap(result);
    }

    // Each definition carries both a variant index and the setting's type name.
    private void writeSetting(ByteBuf buf, BedrockCodecHelper h, Setting setting) {
        if (setting instanceof Label) {
            Label value = (Label) setting;
            VarInts.writeUnsignedInt(buf, 0);
            h.writeString(buf, "label");
            h.writeString(buf, value.getText());
        } else if (setting instanceof Slider) {
            Slider value = (Slider) setting;
            VarInts.writeUnsignedInt(buf, 1);
            h.writeString(buf, "slider");
            h.writeString(buf, value.getName());
            h.writeString(buf, value.getText());
            buf.writeFloatLE(value.getMin());
            buf.writeFloatLE(value.getMax());
            buf.writeFloatLE(value.getStep());
            buf.writeFloatLE(value.getDefaultValue());
        } else if (setting instanceof Toggle) {
            Toggle value = (Toggle) setting;
            VarInts.writeUnsignedInt(buf, 2);
            h.writeString(buf, "toggle");
            h.writeString(buf, value.getName());
            h.writeString(buf, value.getText());
            buf.writeBoolean(value.isDefaultValue());
        } else if (setting instanceof Dropdown) {
            Dropdown value = (Dropdown) setting;
            VarInts.writeUnsignedInt(buf, 3);
            h.writeString(buf, "dropdown");
            h.writeString(buf, value.getName());
            h.writeString(buf, value.getText());
            h.writeArray(buf, value.getOptions(), this::writeOption);
            h.writeString(buf, value.getDefaultValue());
        } else if (setting instanceof MultiSelect) {
            MultiSelect value = (MultiSelect) setting;
            VarInts.writeUnsignedInt(buf, 4);
            h.writeString(buf, "multiselect");
            h.writeString(buf, value.getName());
            h.writeString(buf, value.getText());
            h.writeArray(buf, value.getOptions(), this::writeOption);
            h.writeArray(buf, value.getDefaults(), h::writeString);
            h.writeOptionalNull(buf, value.getSelectionText(), h::writeString);
        } else {
            throw new IllegalArgumentException("Unknown pack setting " + setting);
        }
    }

    private Setting readSetting(ByteBuf buf, BedrockCodecHelper h) {
        int type = VarInts.readUnsignedInt(buf);
        String name = h.readString(buf);
        if (type < 0 || type >= TYPES.size() || !TYPES.get(type).equals(name)) {
            throw new IllegalArgumentException("Invalid pack setting " + type + " " + name);
        }
        switch (type) {
            case 0: {
                return new Label(h.readString(buf));
            }
            case 1: {
                return new Slider(h.readString(buf),
                        h.readString(buf),
                        buf.readFloatLE(),
                        buf.readFloatLE(),
                        buf.readFloatLE(),
                        buf.readFloatLE());
            }
            case 2: {
                return new Toggle(h.readString(buf),
                        h.readString(buf),
                        buf.readBoolean());
            }
            case 3: {
                return new Dropdown(h.readString(buf),
                        h.readString(buf),
                        readOptions(buf, h),
                        h.readString(buf));
            }
            case 4: {
                return new MultiSelect(h.readString(buf),
                        h.readString(buf),
                        readOptions(buf, h),
                        h.readList(buf, (b, helper) -> helper.readString(b), 20),
                        h.readOptional(buf, null, h::readString));
            }
            default: {
                throw new IllegalArgumentException("Unknown pack setting type " + type);
            }
        }
    }

    private void writeOption(ByteBuf buf, BedrockCodecHelper helper, Option option) {
        helper.writeString(buf, option.getName());
        helper.writeString(buf, option.getText());
    }

    private List<Option> readOptions(ByteBuf buf, BedrockCodecHelper helper) {
        return helper.readList(buf, (b, h) -> new Option(h.readString(b), h.readString(b)), 20);
    }
}
