package org.cloudburstmc.protocol.bedrock.packet;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.inventory.InventoryLayout;
import org.cloudburstmc.protocol.bedrock.data.inventory.InventoryTabLeft;
import org.cloudburstmc.protocol.bedrock.data.inventory.InventoryTabRight;
import org.cloudburstmc.protocol.common.PacketSignal;
import org.cloudburstmc.protocol.common.util.EnumValue;

@Data
@EqualsAndHashCode(doNotUseGetters = true)
@ToString(doNotUseGetters = true)
public class SetPlayerInventoryOptionsPacket implements BedrockPacket {
    @Nullable
    private EnumValue<InventoryTabLeft> leftTabValue;
    @Nullable
    private EnumValue<InventoryTabRight> rightTabValue;
    private boolean filtering;
    @Nullable
    private EnumValue<InventoryLayout> layoutValue;
    @Nullable
    private EnumValue<InventoryLayout> craftingLayoutValue;

    @Nullable
    public InventoryTabLeft getLeftTab() {
        return EnumValue.unwrap(leftTabValue);
    }

    public void setLeftTab(@Nullable InventoryTabLeft leftTab) {
        this.leftTabValue = EnumValue.ofNullable(leftTab);
    }

    @Nullable
    public InventoryTabRight getRightTab() {
        return EnumValue.unwrap(rightTabValue);
    }

    public void setRightTab(@Nullable InventoryTabRight rightTab) {
        this.rightTabValue = EnumValue.ofNullable(rightTab);
    }

    @Nullable
    public InventoryLayout getLayout() {
        return EnumValue.unwrap(layoutValue);
    }

    public void setLayout(@Nullable InventoryLayout layout) {
        this.layoutValue = EnumValue.ofNullable(layout);
    }

    @Nullable
    public InventoryLayout getCraftingLayout() {
        return EnumValue.unwrap(craftingLayoutValue);
    }

    public void setCraftingLayout(@Nullable InventoryLayout craftingLayout) {
        this.craftingLayoutValue = EnumValue.ofNullable(craftingLayout);
    }

    @Override
    public PacketSignal handle(BedrockPacketHandler handler) {
        return handler.handle(this);
    }

    @Override
    public BedrockPacketType getPacketType() {
        return BedrockPacketType.SET_PLAYER_INVENTORY_OPTIONS;
    }

    @Override
    public SetPlayerInventoryOptionsPacket clone() {
        try {
            return (SetPlayerInventoryOptionsPacket) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }
}

