package org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action;

import lombok.Value;

@Value
public class ItemStackRequestCraftDiscPressAction implements ItemStackRequestAction {

    String trackSoundEventId;
    int numCrafts;

    @Override
    public ItemStackRequestActionType getType() {
        return ItemStackRequestActionType.CRAFT_DISC_PRESS;
    }
}
