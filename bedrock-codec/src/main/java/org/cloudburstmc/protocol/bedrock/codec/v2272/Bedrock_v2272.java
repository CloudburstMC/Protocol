package org.cloudburstmc.protocol.bedrock.codec.v2272;

import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.v2259.Bedrock_v2259;
import org.cloudburstmc.protocol.bedrock.codec.v2272.serializer.*;
import org.cloudburstmc.protocol.bedrock.data.GameType;
import org.cloudburstmc.protocol.bedrock.data.PacketRecipient;
import org.cloudburstmc.protocol.bedrock.data.inventory.InventoryLayout;
import org.cloudburstmc.protocol.bedrock.data.inventory.InventoryTabLeft;
import org.cloudburstmc.protocol.bedrock.data.inventory.InventoryTabRight;
import org.cloudburstmc.protocol.bedrock.packet.*;
import org.cloudburstmc.protocol.common.util.TypeMap;

public class Bedrock_v2272 extends Bedrock_v2259 {

    protected static final TypeMap<InventoryTabLeft> LEFT_TABS = TypeMap.fromEnum(InventoryTabLeft.class, 6);
    protected static final TypeMap<InventoryTabRight> RIGHT_TABS = TypeMap.fromEnum(InventoryTabRight.class, 3);
    protected static final TypeMap<InventoryLayout> LAYOUTS = TypeMap.fromEnum(InventoryLayout.class, 3);

    protected static final TypeMap<GameType> GAME_TYPES = TypeMap.builder(GameType.class)
            .insert(0, GameType.SURVIVAL)
            .insert(1, GameType.CREATIVE)
            .insert(2, GameType.ADVENTURE)
            .insert(5, GameType.DEFAULT)
            .insert(6, GameType.SPECTATOR)
            .build();

    public static final BedrockCodec CODEC = Bedrock_v2259.CODEC.toBuilder()
            .protocolVersion(2272)
            .minecraftVersion("1.27.0.22")
            .helper(() -> new BedrockCodecHelper_v2272(ENTITY_DATA, GAME_RULE_TYPES, ITEM_STACK_REQUEST_TYPES, CONTAINER_SLOT_TYPES, PLAYER_ABILITIES, TEXT_PROCESSING_ORIGINS))
            .updateSerializer(BiomeDefinitionListPacket.class, BiomeDefinitionListSerializer_v2272.INSTANCE)
            .updateSerializer(MapInfoRequestPacket.class, MapInfoRequestSerializer_v2272.INSTANCE)
            .updateSerializer(SetPlayerInventoryOptionsPacket.class, new SetPlayerInventoryOptionsSerializer_v2272(LEFT_TABS, RIGHT_TABS, LAYOUTS))
            .updateSerializer(UpdatePlayerGameTypePacket.class, new UpdatePlayerGameTypeSerializer_v2272(GAME_TYPES))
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
