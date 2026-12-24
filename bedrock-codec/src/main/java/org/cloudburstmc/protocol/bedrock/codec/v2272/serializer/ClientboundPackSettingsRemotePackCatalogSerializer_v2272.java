package org.cloudburstmc.protocol.bedrock.codec.v2272.serializer;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.BedrockPacketSerializer;
import org.cloudburstmc.protocol.bedrock.codec.PackSettingValueCodec;
import org.cloudburstmc.protocol.bedrock.data.RemotePackSettingsPack;
import org.cloudburstmc.protocol.bedrock.data.RemotePackSettingsPack.*;
import org.cloudburstmc.protocol.bedrock.packet.ClientboundPackSettingsRemotePackCatalogPacket;
import org.cloudburstmc.protocol.common.util.VarInts;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ClientboundPackSettingsRemotePackCatalogSerializer_v2272 implements BedrockPacketSerializer<ClientboundPackSettingsRemotePackCatalogPacket> {
    public static final ClientboundPackSettingsRemotePackCatalogSerializer_v2272 INSTANCE = new ClientboundPackSettingsRemotePackCatalogSerializer_v2272();
    private static final int MAX_CONTENT_ID_LENGTH = 256;
    private static final int MAX_NAME_LENGTH = 256;
    private static final int MAX_DESCRIPTION_LENGTH = 1024;
    private static final int MAX_OPTIONS = 20;
    private static final List<String> TYPES = Arrays.asList("label", "slider", "toggle", "dropdown", "multiselect");

    @Override
    public void serialize(ByteBuf buffer, BedrockCodecHelper helper, ClientboundPackSettingsRemotePackCatalogPacket packet) {
        helper.writeArray(buffer, packet.getPacks(), (buf, h, pack) -> {
            h.writeUuid(buf, pack.getPackId());
            h.writeString(buf, pack.getPackVersion());
            writePackString(buf, h, pack.getContentId(), MAX_CONTENT_ID_LENGTH);
            writePackString(buf, h, pack.getName(), MAX_NAME_LENGTH);
            writePackString(buf, h, pack.getDescription(), MAX_DESCRIPTION_LENGTH);
            buf.writeBoolean(pack.isMarketplaceItem());
            buf.writeBoolean(pack.isPlatformLocked());
            buf.writeBoolean(pack.isAddon());
            h.writeArray(buf, pack.getSettings(), this::writeSetting);
            h.writeArray(buf, pack.getValues().entrySet(), (b, entry) -> {
                h.writeString(b, entry.getKey());
                PackSettingValueCodec.write(b, h, entry.getValue());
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
            String contentId = readPackString(buf, h, MAX_CONTENT_ID_LENGTH);
            String name = readPackString(buf, h, MAX_NAME_LENGTH);
            String description = readPackString(buf, h, MAX_DESCRIPTION_LENGTH);
            boolean marketplace = buf.readBoolean();
            boolean locked = buf.readBoolean();
            boolean addon = buf.readBoolean();
            List<Setting> settings = h.readList(buf, this::readSetting);
            Map<String, Object> values = h.readMap(buf, h::readString, b -> readCatalogValue(b, h));
            List<Localization> keys = h.readList(buf, this::readLocalization);
            return new RemotePackSettingsPack(id, version, contentId, name, description, marketplace,
                    locked, addon, settings, values, keys);
        });
    }

    private static String readPackString(ByteBuf buf, BedrockCodecHelper helper, int maxLength) {
        int configured = helper.getEncodingSettings().maxStringLength();
        return helper.readStringMaxLen(buf, configured > 0 ? Math.min(configured, maxLength) : maxLength);
    }

    private static void writePackString(ByteBuf buf, BedrockCodecHelper helper, String value, int maxLength) {
        if (ByteBufUtil.utf8Bytes(value) > maxLength) {
            throw new IllegalArgumentException("Pack string exceeds " + maxLength + " bytes");
        }
        helper.writeString(buf, value);
    }

    private Localization readLocalization(ByteBuf buf, BedrockCodecHelper helper) {
        String key = helper.readString(buf);
        Map<String, String> translations = helper.readMap(buf, helper::readString, helper::readString);
        return new Localization(key, translations);
    }

    private Object readCatalogValue(ByteBuf buf, BedrockCodecHelper helper) {
        Object value = PackSettingValueCodec.read(buf, helper);
        // The shared setting-change reader returns mutable lists for existing packet consumers.
        if (value instanceof List) {
            return Collections.unmodifiableList((List<?>) value);
        }
        return value;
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
            writeOptions(buf, h, value.getOptions());
            h.writeString(buf, value.getDefaultValue());
        } else if (setting instanceof MultiSelect) {
            MultiSelect value = (MultiSelect) setting;
            VarInts.writeUnsignedInt(buf, 4);
            h.writeString(buf, "multiselect");
            h.writeString(buf, value.getName());
            h.writeString(buf, value.getText());
            writeOptions(buf, h, value.getOptions());
            if (value.getDefaults().size() > MAX_OPTIONS) {
                throw new IllegalArgumentException("Too many default selections");
            }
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
                        h.readList(buf, (b, helper) -> helper.readString(b), MAX_OPTIONS),
                        h.readOptional(buf, null, h::readString));
            }
            default: {
                throw new IllegalArgumentException("Unknown pack setting type " + type);
            }
        }
    }

    private static void checkOptionCount(int count) {
        if (count < 2 || count > MAX_OPTIONS) {
            throw new IllegalArgumentException("Invalid pack setting option count " + count);
        }
    }

    private void writeOptions(ByteBuf buf, BedrockCodecHelper helper, List<Option> options) {
        checkOptionCount(options.size());
        helper.writeArray(buf, options, (b, h, option) -> {
            h.writeString(b, option.getName());
            h.writeString(b, option.getText());
        });
    }

    private List<Option> readOptions(ByteBuf buf, BedrockCodecHelper helper) {
        List<Option> options = helper.readList(buf, (b, h) -> new Option(h.readString(b), h.readString(b)), MAX_OPTIONS);
        checkOptionCount(options.size());
        return options;
    }
}
