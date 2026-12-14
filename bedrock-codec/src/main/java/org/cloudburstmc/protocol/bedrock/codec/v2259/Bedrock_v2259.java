package org.cloudburstmc.protocol.bedrock.codec.v2259;

import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.EntityDataTypeMap;
import org.cloudburstmc.protocol.bedrock.codec.v1001.serializer.LevelSoundEventSerializer_v1001;
import org.cloudburstmc.protocol.bedrock.codec.v2225.Bedrock_v2225;
import org.cloudburstmc.protocol.bedrock.codec.v2259.serializer.*;
import org.cloudburstmc.protocol.bedrock.data.PacketRecipient;
import org.cloudburstmc.protocol.bedrock.data.SoundEvent;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataFormat;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerSlotType;
import org.cloudburstmc.protocol.bedrock.packet.*;
import org.cloudburstmc.protocol.bedrock.transformer.FlagTransformer;
import org.cloudburstmc.protocol.common.util.TypeMap;

public class Bedrock_v2259 extends Bedrock_v2225 {

    protected static final TypeMap<EntityFlag> ENTITY_FLAGS = Bedrock_v2225.ENTITY_FLAGS
            .toBuilder()
            .insert(131, EntityFlag.USING_OFFHAND_ITEM)
            .insert(132, EntityFlag.HIDE_ARMOR)
            .build();

    protected static final EntityDataTypeMap ENTITY_DATA = Bedrock_v2225.ENTITY_DATA
            .toBuilder()
            .update(EntityDataTypes.FLAGS, new FlagTransformer(ENTITY_FLAGS, 0))
            .update(EntityDataTypes.FLAGS_2, new FlagTransformer(ENTITY_FLAGS, 1))
            .update(EntityDataTypes.FLAGS_3, new FlagTransformer(ENTITY_FLAGS, 2))
            .insert(EntityDataTypes.UNKNOWN_142, 142, EntityDataFormat.BYTE)
            .build();

    protected static final TypeMap<ContainerSlotType> CONTAINER_SLOT_TYPES = Bedrock_v2225.CONTAINER_SLOT_TYPES
            .toBuilder()
            .insert(71, ContainerSlotType.VIRTUAL_CONTAINER)
            .build();

    protected static final TypeMap<SoundEvent> SOUND_EVENTS = Bedrock_v2225.SOUND_EVENTS
            .toBuilder()
            .replace(614, SoundEvent.CONVERT_TO_FROSTBITE)
            .replace(615, SoundEvent.CONVERT_TO_ZOMBIE)
            .insert(616, SoundEvent.CRACK)
            .insert(617, SoundEvent.ICE_BALL_THROW)
            .insert(618, SoundEvent.RECORD_FLURRY)
            .insert(619, SoundEvent.IMITATE_FROSTBITE)
            .insert(620, SoundEvent.UNDEFINED)
            .build();

    public static final BedrockCodec CODEC = Bedrock_v2225.CODEC.toBuilder()
            .protocolVersion(2259)
            .minecraftVersion("1.26.70")
            .helper(() -> new BedrockCodecHelper_v2259(ENTITY_DATA, GAME_RULE_TYPES, ITEM_STACK_REQUEST_TYPES, CONTAINER_SLOT_TYPES, PLAYER_ABILITIES, TEXT_PROCESSING_ORIGINS))
            .updateSerializer(LevelSoundEventPacket.class, new LevelSoundEventSerializer_v1001(SOUND_EVENTS))
            .updateSerializer(ClientboundAttributeLayerSyncPacket.class, ClientboundAttributeLayerSyncSerializer_v2259.INSTANCE)
            .updateSerializer(ClientboundDataStorePacket.class, ClientboundDataStoreSerializer_v2259.INSTANCE)
            .updateSerializer(ClientboundPlayAudioContentPacket.class, ClientboundPlayAudioContentSerializer_v2259.INSTANCE)
            .updateSerializer(CommandBlockUpdatePacket.class, CommandBlockUpdateSerializer_v2259.INSTANCE)
            .updateSerializer(CommandOutputPacket.class, CommandOutputSerializer_v2259.INSTANCE)
            .updateSerializer(NetworkSettingsPacket.class, NetworkSettingsSerializer_v2259.INSTANCE)
            .updateSerializer(PlaySoundPacket.class, PlaySoundSerializer_v2259.INSTANCE)
            .updateSerializer(ResourcePackStackPacket.class, ResourcePackStackSerializer_v2259.INSTANCE)
            .updateSerializer(ServerboundDataStorePacket.class, ServerboundDataStoreSerializer_v2259.INSTANCE)
            .updateSerializer(StartGamePacket.class, StartGameSerializer_v2259.INSTANCE)
            .updateSerializer(StructureBlockUpdatePacket.class, StructureBlockUpdateSerializer_v2259.INSTANCE)
            .updateSerializer(TextPacket.class, TextSerializer_v2259.INSTANCE)
            .updateSerializer(TransferPacket.class, TransferSerializer_v2259.INSTANCE)
            .deregisterPacket(AddVolumeEntityPacket.class)
            .deregisterPacket(RemoveVolumeEntityPacket.class)
            .registerPacket(ChatPacket::new, ChatSerializer_v2259.INSTANCE, 361, PacketRecipient.BOTH)
            .registerPacket(ServerboundRequestOnlineMusicPlaybackPacket::new, ServerboundRequestOnlineMusicPlaybackSerializer_v2259.INSTANCE, 362, PacketRecipient.SERVER)
            .registerPacket(ClientboundOnlineMusicPlaybackResponsePacket::new, ClientboundOnlineMusicPlaybackResponseSerializer_v2259.INSTANCE, 363, PacketRecipient.CLIENT)
            .registerPacket(PlayerToggleArmorVisibilityRequestPacket::new, PlayerToggleArmorVisibilityRequestSerializer_v2259.INSTANCE, 364, PacketRecipient.SERVER)
            .registerPacket(ClientboundMusicPlaybackFailurePacket::new, ClientboundMusicPlaybackFailureSerializer_v2259.INSTANCE, 365, PacketRecipient.CLIENT)
            .registerPacket(VirtualContainerOpenPacket::new, VirtualContainerOpenSerializer_v2259.INSTANCE, 366, PacketRecipient.CLIENT)
            .registerPacket(VirtualContainerClosePacket::new, VirtualContainerCloseSerializer_v2259.INSTANCE, 367, PacketRecipient.BOTH)
            .build();
}
