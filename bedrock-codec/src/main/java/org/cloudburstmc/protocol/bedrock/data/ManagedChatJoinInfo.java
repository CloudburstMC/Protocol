package org.cloudburstmc.protocol.bedrock.data;

import lombok.Value;
import lombok.AllArgsConstructor;

@Value
@AllArgsConstructor
public class ManagedChatJoinInfo {

    boolean managedChat;
    /** @since v2272 */
    boolean globalChatEnabled;

    public ManagedChatJoinInfo(boolean managedChat) {
        this(managedChat, false);
    }
}
