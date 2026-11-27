package org.cloudburstmc.protocol.bedrock.codec.v2259.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v898.serializer.ResourcePackStackSerializer_v898;
import org.cloudburstmc.protocol.bedrock.data.editor.EditorPackType;
import org.cloudburstmc.protocol.bedrock.packet.ResourcePackStackPacket;

public class ResourcePackStackSerializer_v2259 extends ResourcePackStackSerializer_v898 {

    public static final ResourcePackStackSerializer_v2259 INSTANCE = new ResourcePackStackSerializer_v2259();

    @Override
    public void serialize(ByteBuf buffer, BedrockCodecHelper helper, ResourcePackStackPacket packet) {
        buffer.writeBoolean(packet.isForcedToAccept());
        helper.writeArray(buffer, packet.getResourcePacks(), this::writeEntry);
        helper.writeString(buffer, packet.getGameVersion());
        helper.writeExperiments(buffer, packet.getExperiments());
        buffer.writeBoolean(packet.isExperimentsPreviouslyToggled());
        int editorPackTypes = 0;
        for (EditorPackType type : packet.getEditorPackTypes()) {
            editorPackTypes |= 1 << type.ordinal();
        }
        buffer.writeByte(editorPackTypes);
    }

    @Override
    public void deserialize(ByteBuf buffer, BedrockCodecHelper helper, ResourcePackStackPacket packet) {
        packet.setForcedToAccept(buffer.readBoolean());
        helper.readArray(buffer, packet.getResourcePacks(), this::readEntry);
        packet.setGameVersion(helper.readString(buffer));
        helper.readExperiments(buffer, packet.getExperiments());
        packet.setExperimentsPreviouslyToggled(buffer.readBoolean());
        int editorPackTypes = buffer.readUnsignedByte();
        for (EditorPackType type : EditorPackType.values()) {
            if ((editorPackTypes & (1 << type.ordinal())) != 0) {
                packet.getEditorPackTypes().add(type);
            }
        }
    }
}
