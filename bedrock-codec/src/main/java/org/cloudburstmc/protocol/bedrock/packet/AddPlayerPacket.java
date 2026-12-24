package org.cloudburstmc.protocol.bedrock.packet;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.data.*;
import org.cloudburstmc.protocol.bedrock.data.command.CommandPermission;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataMap;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityLinkData;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityProperties;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.cloudburstmc.protocol.common.PacketSignal;

import java.util.List;
import java.util.UUID;

@Data
@EqualsAndHashCode(doNotUseGetters = true)
@ToString(doNotUseGetters = true)
public class AddPlayerPacket implements BedrockPacket, PlayerAbilityHolder {
    /** Raw IDs for unknown enum values since v2272. Known values use the typed fields. */
    @Nullable
    private Integer unknownPlayerPermissionId;
    @Nullable
    private Integer unknownCommandPermissionId;

    private EntityDataMap metadata = new EntityDataMap();
    private List<EntityLinkData> entityLinks = new ObjectArrayList<>();
    private UUID uuid;
    private String username;
    private long uniqueEntityId;
    private long runtimeEntityId;
    private String platformChatId;
    private Vector3f position;
    private Vector3f motion;
    private Vector3f rotation;
    private ItemData hand;
    private AdventureSettingsPacket adventureSettings = new AdventureSettingsPacket();
    private String deviceId;
    private BuildPlatform buildPlatform = BuildPlatform.UNKNOWN;
    private GameType gameType;

    /**
     * @since v534
     */
    private List<AbilityLayer> abilityLayers = new ObjectArrayList<>();
    /**
     * @since v557
     */
    private final EntityProperties properties = new EntityProperties();
    /**
     * @since v2225
     */
    @Nullable
    private PassengerOfBlockArguments passengerOfBlockArguments;

    public void setAdventureSettings(AdventureSettingsPacket adventureSettings) {
        this.adventureSettings = adventureSettings;
        this.unknownPlayerPermissionId = null;
        this.unknownCommandPermissionId = null;
    }

    public void setUniqueEntityId(long uniqueEntityId) {
        this.uniqueEntityId = uniqueEntityId;
        this.adventureSettings.setUniqueEntityId(uniqueEntityId);
    }

    @Override
    @Nullable
    public PlayerPermission getPlayerPermission() {
        return this.adventureSettings.getPlayerPermission();
    }

    @Override
    public void setPlayerPermission(@Nullable PlayerPermission playerPermission) {
        this.unknownPlayerPermissionId = null;
        this.adventureSettings.setPlayerPermission(playerPermission);
    }

    @Override
    @Nullable
    public CommandPermission getCommandPermission() {
        return this.adventureSettings.getCommandPermission();
    }

    @Override
    public void setCommandPermission(@Nullable CommandPermission commandPermission) {
        this.unknownCommandPermissionId = null;
        this.adventureSettings.setCommandPermission(commandPermission);
    }

    @Override
    public void setUnknownPlayerPermissionId(@Nullable Integer id) {
        if (id != null) {
            this.adventureSettings.setPlayerPermission(null);
        }
        this.unknownPlayerPermissionId = id;
    }

    @Override
    public void setUnknownCommandPermissionId(@Nullable Integer id) {
        if (id != null) {
            this.adventureSettings.setCommandPermission(null);
        }
        this.unknownCommandPermissionId = id;
    }

    @Override
    public final PacketSignal handle(BedrockPacketHandler handler) {
        return handler.handle(this);
    }

    public BedrockPacketType getPacketType() {
        return BedrockPacketType.ADD_PLAYER;
    }

    @Override
    public AddPlayerPacket clone() {
        try {
            return (AddPlayerPacket) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }
}

