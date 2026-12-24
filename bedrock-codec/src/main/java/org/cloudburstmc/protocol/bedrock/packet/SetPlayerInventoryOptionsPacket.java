package org.cloudburstmc.protocol.bedrock.packet;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.inventory.InventoryLayout;
import org.cloudburstmc.protocol.bedrock.data.inventory.InventoryTabLeft;
import org.cloudburstmc.protocol.bedrock.data.inventory.InventoryTabRight;
import org.cloudburstmc.protocol.common.PacketSignal;

@Data
@EqualsAndHashCode(doNotUseGetters = true)
@ToString(doNotUseGetters = true)
public class SetPlayerInventoryOptionsPacket implements BedrockPacket {
    /** Raw IDs for unknown enum values since v2272. Known values use the typed fields. */
    @Nullable
    private Integer unknownLeftTabId;
    @Nullable
    private Integer unknownRightTabId;
    @Nullable
    private Integer unknownLayoutId;
    @Nullable
    private Integer unknownCraftingLayoutId;

    @Nullable
    private InventoryTabLeft leftTab;
    @Nullable
    private InventoryTabRight rightTab;
    private boolean filtering;
    @Nullable
    private InventoryLayout layout;
    @Nullable
    private InventoryLayout craftingLayout;

    public void setLeftTab(@Nullable InventoryTabLeft leftTab) {
        this.leftTab = leftTab;
        this.unknownLeftTabId = null;
    }

    public void setUnknownLeftTabId(@Nullable Integer id) {
        if (id != null) {
            this.leftTab = null;
        }
        this.unknownLeftTabId = id;
    }

    public boolean isLeftTabKnown() {
        return leftTab != null;
    }

    public void setRightTab(@Nullable InventoryTabRight rightTab) {
        this.rightTab = rightTab;
        this.unknownRightTabId = null;
    }

    public void setUnknownRightTabId(@Nullable Integer id) {
        if (id != null) {
            this.rightTab = null;
        }
        this.unknownRightTabId = id;
    }

    public boolean isRightTabKnown() {
        return rightTab != null;
    }

    public void setLayout(@Nullable InventoryLayout layout) {
        this.layout = layout;
        this.unknownLayoutId = null;
    }

    public void setUnknownLayoutId(@Nullable Integer id) {
        if (id != null) {
            this.layout = null;
        }
        this.unknownLayoutId = id;
    }

    public boolean isLayoutKnown() {
        return layout != null;
    }

    public void setCraftingLayout(@Nullable InventoryLayout craftingLayout) {
        this.craftingLayout = craftingLayout;
        this.unknownCraftingLayoutId = null;
    }

    public void setUnknownCraftingLayoutId(@Nullable Integer id) {
        if (id != null) {
            this.craftingLayout = null;
        }
        this.unknownCraftingLayoutId = id;
    }

    public boolean isCraftingLayoutKnown() {
        return craftingLayout != null;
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

