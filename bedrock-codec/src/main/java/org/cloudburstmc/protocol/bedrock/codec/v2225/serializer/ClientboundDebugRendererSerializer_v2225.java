package org.cloudburstmc.protocol.bedrock.codec.v2225.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v671.serializer.ClientboundDebugRendererSerializer_v671;
import org.cloudburstmc.protocol.bedrock.data.ClientboundDebugRendererType;
import org.cloudburstmc.protocol.bedrock.packet.ClientboundDebugRendererPacket;

import java.util.Arrays;
import java.util.List;

public class ClientboundDebugRendererSerializer_v2225 extends ClientboundDebugRendererSerializer_v671 {

    public static final ClientboundDebugRendererSerializer_v2225 INSTANCE = new ClientboundDebugRendererSerializer_v2225();

    private static final List<String> TYPES = Arrays.asList("invalid", "cleardebugmarkers", "adddebugmarkercube");

    @Override
    public void serialize(ByteBuf buffer, BedrockCodecHelper helper, ClientboundDebugRendererPacket packet) {
        helper.writeString(buffer, TYPES.get(packet.getDebugMarkerType().ordinal()));
        boolean marker = packet.getDebugMarkerType() == ClientboundDebugRendererType.ADD_DEBUG_MARKER_CUBE;
        buffer.writeBoolean(marker);
        if (marker) {
            helper.writeString(buffer, packet.getMarkerText());
            helper.writeVector3f(buffer, packet.getMarkerPosition());
            buffer.writeIntLE(toColorByte(packet.getMarkerColorAlpha()) << 24 | toColorByte(packet.getMarkerColorRed()) << 16
                    | toColorByte(packet.getMarkerColorGreen()) << 8 | toColorByte(packet.getMarkerColorBlue()));
            buffer.writeLongLE(packet.getMarkerDuration());
        }
    }

    @Override
    public void deserialize(ByteBuf buffer, BedrockCodecHelper helper, ClientboundDebugRendererPacket packet) {
        packet.setDebugMarkerType(ClientboundDebugRendererType.values()[TYPES.indexOf(helper.readString(buffer))]);
        if (buffer.readBoolean()) {
            packet.setMarkerText(helper.readString(buffer));
            packet.setMarkerPosition(helper.readVector3f(buffer));
            int color = buffer.readIntLE();
            packet.setMarkerColorAlpha((color >>> 24) / 255f);
            packet.setMarkerColorRed((color >> 16 & 0xff) / 255f);
            packet.setMarkerColorGreen((color >> 8 & 0xff) / 255f);
            packet.setMarkerColorBlue((color & 0xff) / 255f);
            packet.setMarkerDuration(buffer.readLongLE());
        }
    }

    private static int toColorByte(float value) {
        return Math.round(Math.max(0f, Math.min(1f, value)) * 255f);
    }
}
