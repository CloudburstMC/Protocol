package org.cloudburstmc.protocol.bedrock.codec.v2272.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.BedrockPacketSerializer;
import org.cloudburstmc.protocol.bedrock.data.RemotePackSettingsPack;
import org.cloudburstmc.protocol.bedrock.data.RemotePackSettingsPack.*;
import org.cloudburstmc.protocol.bedrock.packet.ClientboundPackSettingsRemotePackCatalogPacket;
import org.cloudburstmc.protocol.common.util.VarInts;

import java.util.*;
import java.util.function.Function;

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
                writeValue(b, h, entry.getValue());
            });
            h.writeArray(buf, pack.getLocalizationKeys().entrySet(), (b, entry) -> {
                h.writeString(b, entry.getKey());
                h.writeArray(b, entry.getValue().entrySet(), (out, translation) -> {
                    h.writeString(out, translation.getKey());
                    h.writeString(out, translation.getValue());
                });
            });
        });
    }

    @Override
    public void deserialize(ByteBuf buffer, BedrockCodecHelper helper, ClientboundPackSettingsRemotePackCatalogPacket packet) {
        helper.readArray(buffer, packet.getPacks(), (buf, h) -> {
            UUID id = h.readUuid(buf);
            String version = h.readString(buf);
            String contentId = h.readStringMaxLen(buf, 256);
            String name = h.readStringMaxLen(buf, 256);
            String description = h.readStringMaxLen(buf, 1024);
            boolean marketplace = buf.readBoolean();
            boolean locked = buf.readBoolean();
            boolean addon = buf.readBoolean();
            List<Setting> settings = new ArrayList<>();
            h.readArray(buf, settings, this::readSetting);
            Map<String, Object> values = readMap(buf, h, b -> readValue(b, h));
            Map<String, Map<String, String>> keys = readMap(buf, h, b -> readMap(b, h, h::readString));
            return new RemotePackSettingsPack(id, version, contentId, name, description, marketplace,
                    locked, addon, settings, values, keys);
        });
    }

    private <T> Map<String, T> readMap(ByteBuf buf, BedrockCodecHelper helper, Function<ByteBuf, T> reader) {
        Map<String, T> result = new LinkedHashMap<>();
        int size = VarInts.readUnsignedInt(buf);
        if (size < 0 || size > buf.readableBytes()) {
            throw new IllegalArgumentException("Invalid map length " + size);
        }
        for (int i = 0; i < size; i++) {
            String key = helper.readString(buf);
            result.put(key, reader.apply(buf));
        }
        return result;
    }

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
            h.writeArray(buf, value.getOptions(), (b, option) -> {
                h.writeString(b, option.getName());
                h.writeString(b, option.getText());
            });
            h.writeString(buf, value.getDefaultValue());
        } else if (setting instanceof MultiSelect) {
            MultiSelect value = (MultiSelect) setting;
            VarInts.writeUnsignedInt(buf, 4);
            h.writeString(buf, "multiselect");
            h.writeString(buf, value.getName());
            h.writeString(buf, value.getText());
            h.writeArray(buf, value.getOptions(), (b, option) -> {
                h.writeString(b, option.getName());
                h.writeString(b, option.getText());
            });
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
                        readStrings(buf, h, 20),
                        h.readOptional(buf, null, h::readString));
            }
            default: {
                throw new IllegalArgumentException("Unknown pack setting type " + type);
            }
        }
    }

    private List<Option> readOptions(ByteBuf buf, BedrockCodecHelper helper) {
        List<Option> options = new ArrayList<>();
        helper.readArray(buf, options, (b, h) -> new Option(h.readString(b), h.readString(b)), 20);
        return options;
    }

    private List<String> readStrings(ByteBuf buf, BedrockCodecHelper helper, int limit) {
        List<String> strings = new ArrayList<>();
        helper.readArray(buf, strings, helper::readString, limit);
        return strings;
    }

    private void writeValue(ByteBuf buf, BedrockCodecHelper helper, Object value) {
        if (value instanceof Float) {
            VarInts.writeUnsignedInt(buf, 0);
            buf.writeFloatLE((Float) value);
        } else if (value instanceof Boolean) {
            VarInts.writeUnsignedInt(buf, 1);
            buf.writeBoolean((Boolean) value);
        } else if (value instanceof String) {
            VarInts.writeUnsignedInt(buf, 2);
            helper.writeString(buf, (String) value);
        } else if (value instanceof List) {
            VarInts.writeUnsignedInt(buf, 3);
            helper.writeArray(buf, (List<?>) value, (b, item) -> helper.writeString(b, (String) item));
        } else {
            throw new IllegalArgumentException("Unknown pack setting value " + value);
        }
    }

    private Object readValue(ByteBuf buf, BedrockCodecHelper helper) {
        int type = VarInts.readUnsignedInt(buf);
        switch (type) {
            case 0: {
                return buf.readFloatLE();
            }
            case 1: {
                return buf.readBoolean();
            }
            case 2: {
                return helper.readString(buf);
            }
            case 3: {
                return readStrings(buf, helper, 20);
            }
            default: {
                throw new IllegalArgumentException("Unknown pack setting value type " + type);
            }
        }
    }
}
