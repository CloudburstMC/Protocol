package org.cloudburstmc.protocol.bedrock.codec.v2272.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v544.serializer.MapInfoRequestSerializer_v544;
import org.cloudburstmc.protocol.bedrock.data.map.MapPixel;
import org.cloudburstmc.protocol.bedrock.packet.MapInfoRequestPacket;

public class MapInfoRequestSerializer_v2272 extends MapInfoRequestSerializer_v544 {
    public static final MapInfoRequestSerializer_v2272 INSTANCE = new MapInfoRequestSerializer_v2272();

    @Override
    public void serialize(ByteBuf buffer, BedrockCodecHelper helper, MapInfoRequestPacket packet) {
        validatePixels(packet);
        super.serialize(buffer, helper, packet);
    }

    @Override
    public void deserialize(ByteBuf buffer, BedrockCodecHelper helper, MapInfoRequestPacket packet) {
        super.deserialize(buffer, helper, packet);
        validatePixels(packet);
    }

    private void validatePixels(MapInfoRequestPacket packet) {
        for (MapPixel pixel : packet.getPixels()) {
            if (pixel.getIndex() < 0 || pixel.getIndex() >= 128 * 128) {
                throw new IllegalArgumentException("Invalid map pixel index " + pixel.getIndex());
            }
        }
    }
}
