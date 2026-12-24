package org.cloudburstmc.protocol.bedrock.packet;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.cloudburstmc.protocol.bedrock.data.RemotePackSettingsPack;
import org.cloudburstmc.protocol.common.PacketSignal;

import java.util.ArrayList;
import java.util.List;

/**
 * @since v2272
 */
@Data
@EqualsAndHashCode(doNotUseGetters = true)
@ToString(doNotUseGetters = true)
public class ClientboundPackSettingsRemotePackCatalogPacket implements BedrockPacket {
    private final List<RemotePackSettingsPack> packs = new ArrayList<>(0);

    @Override
    public final PacketSignal handle(BedrockPacketHandler handler) {
        return handler.handle(this);
    }

    @Override
    public BedrockPacketType getPacketType() {
        return BedrockPacketType.CLIENTBOUND_PACK_SETTINGS_REMOTE_PACK_CATALOG;
    }

    @Override
    public ClientboundPackSettingsRemotePackCatalogPacket clone() {
        try {
            return (ClientboundPackSettingsRemotePackCatalogPacket) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }
}
