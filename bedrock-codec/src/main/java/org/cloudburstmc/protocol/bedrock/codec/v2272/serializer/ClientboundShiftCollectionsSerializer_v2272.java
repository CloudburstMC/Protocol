package org.cloudburstmc.protocol.bedrock.codec.v2272.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.BedrockPacketSerializer;
import org.cloudburstmc.protocol.bedrock.data.ShiftCollection;
import org.cloudburstmc.protocol.bedrock.packet.ClientboundShiftCollectionsPacket;

public class ClientboundShiftCollectionsSerializer_v2272 implements BedrockPacketSerializer<ClientboundShiftCollectionsPacket> {
    public static final ClientboundShiftCollectionsSerializer_v2272 INSTANCE = new ClientboundShiftCollectionsSerializer_v2272();

    @Override
    public void serialize(ByteBuf buffer, BedrockCodecHelper helper, ClientboundShiftCollectionsPacket packet) {
        helper.writeArray(buffer, packet.getCollections(), (buf, h, collection) -> {
            h.writeString(buf, collection.getCollectionName());
            h.writeArray(buf, collection.getSteps(), h::writeString);
        });
    }

    @Override
    public void deserialize(ByteBuf buffer, BedrockCodecHelper helper, ClientboundShiftCollectionsPacket packet) {
        helper.readArray(buffer, packet.getCollections(), (buf, h) ->
                new ShiftCollection(h.readString(buf), h.readStringList(buf)));
    }
}
