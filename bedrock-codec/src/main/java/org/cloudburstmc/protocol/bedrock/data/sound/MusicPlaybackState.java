package org.cloudburstmc.protocol.bedrock.data.sound;

import lombok.Getter;

public enum MusicPlaybackState {
    LOCAL("local"),
    ONLINE("online"),
    NOT_FOUND("notfound"),
    PENDING("pending");

    @Getter
    private final String name;

    MusicPlaybackState(String name) {
        this.name = name;
    }

    public static MusicPlaybackState fromName(String name) {
        for (MusicPlaybackState state : values()) {
            if (state.name.equals(name)) {
                return state;
            }
        }
        throw new IllegalArgumentException("Unknown MusicPlaybackState: " + name);
    }
}
