package org.cloudburstmc.protocol.bedrock.codec.v2259.serializer;

import org.cloudburstmc.protocol.bedrock.codec.v2225.serializer.ClientboundPlayAudioContentSerializer_v2225;

public class ClientboundPlayAudioContentSerializer_v2259 extends ClientboundPlayAudioContentSerializer_v2225 {

    public static final ClientboundPlayAudioContentSerializer_v2259 INSTANCE = new ClientboundPlayAudioContentSerializer_v2259();

    @Override
    protected PlaySoundSerializer_v2259 getPlaySoundSerializer() {
        return PlaySoundSerializer_v2259.INSTANCE;
    }
}
