package org.cloudburstmc.protocol.bedrock.codec.v2272;

import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.v2259.Bedrock_v2259;
import org.cloudburstmc.protocol.bedrock.codec.v2272.serializer.*;
import org.cloudburstmc.protocol.bedrock.data.PacketRecipient;
import org.cloudburstmc.protocol.bedrock.packet.*;

public class Bedrock_v2272 extends Bedrock_v2259 {
    public static final BedrockCodec CODEC = Bedrock_v2259.CODEC.toBuilder()
            .protocolVersion(2272)
            .minecraftVersion("1.27.0.22")
            .helper(() -> new BedrockCodecHelper_v2272(ENTITY_DATA, GAME_RULE_TYPES, ITEM_STACK_REQUEST_TYPES, CONTAINER_SLOT_TYPES, PLAYER_ABILITIES, TEXT_PROCESSING_ORIGINS))
            .updateSerializer(BiomeDefinitionListPacket.class, BiomeDefinitionListSerializer_v2272.INSTANCE)
            .updateSerializer(MapInfoRequestPacket.class, MapInfoRequestSerializer_v2272.INSTANCE)
            .updateSerializer(SetPlayerInventoryOptionsPacket.class, SetPlayerInventoryOptionsSerializer_v2272.INSTANCE)
            .updateSerializer(UpdatePlayerGameTypePacket.class, UpdatePlayerGameTypeSerializer_v2272.INSTANCE)
            .updateSerializer(StartGamePacket.class, StartGameSerializer_v2272.INSTANCE)
            .updateSerializer(NetworkSettingsPacket.class, NetworkSettingsSerializer_v2272.INSTANCE)
            .updateSerializer(ServerboundDiagnosticsPacket.class, ServerboundDiagnosticsSerializer_v2272.INSTANCE)
            .updateSerializer(ClientboundPlayAudioContentPacket.class, ClientboundPlayAudioContentSerializer_v2272.INSTANCE)
            .updateSerializer(ClientboundTextureShiftPacket.class, ClientboundTextureShiftSerializer_v2272.INSTANCE)
            .updateSerializer(ClientboundAttributeLayerSyncPacket.class, ClientboundAttributeLayerSyncSerializer_v2272.INSTANCE)
            .deregisterPacket(MotionPredictionHintsPacket.class)
            .registerPacket(ClientboundPackSettingsRemotePackCatalogPacket::new, ClientboundPackSettingsRemotePackCatalogSerializer_v2272.INSTANCE, 368, PacketRecipient.CLIENT)
            .registerPacket(ClientboundShiftCollectionsPacket::new, ClientboundShiftCollectionsSerializer_v2272.INSTANCE, 369, PacketRecipient.CLIENT)
            .build();
}
