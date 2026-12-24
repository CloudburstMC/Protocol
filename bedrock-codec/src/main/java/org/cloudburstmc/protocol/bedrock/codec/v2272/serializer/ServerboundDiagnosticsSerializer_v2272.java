package org.cloudburstmc.protocol.bedrock.codec.v2272.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v924.serializer.ServerboundDiagnosticsSerializer_v924;
import org.cloudburstmc.protocol.bedrock.codec.v2225.serializer.ServerboundDiagnosticsSerializer_v2225;
import org.cloudburstmc.protocol.bedrock.data.diagnostics.*;
import org.cloudburstmc.protocol.bedrock.packet.ServerboundDiagnosticsPacket;

public class ServerboundDiagnosticsSerializer_v2272 extends ServerboundDiagnosticsSerializer_v2225 {
    public static final ServerboundDiagnosticsSerializer_v2272 INSTANCE = new ServerboundDiagnosticsSerializer_v2272();

    @Override
    public void deserialize(ByteBuf buffer, BedrockCodecHelper helper, ServerboundDiagnosticsPacket packet) {
        // The new summaries preserve the field order but constrain the lists and strings.
        ServerboundDiagnosticsSerializer_v924.INSTANCE.deserialize(buffer, helper, packet);
        helper.readArray(buffer, packet.getEntityDiagnostics(), (buf, h) ->
                new EntityDiagnosticTimingInfo(h.readStringMaxLen(buf, 512), h.readStringMaxLen(buf, 512),
                        buf.readLongLE(), buf.readByte(), h.readOptional(buf, null, h::readVector3f),
                        h.readOptional(buf, null, b -> h.readStringMaxLen(b, 512))), 16384);
        helper.readArray(buffer, packet.getSystemDiagnostics(), (buf, h) ->
                new SystemDiagnosticTimingInfo(h.readStringMaxLen(buf, 512), buf.readLongLE(),
                        buf.readLongLE(), buf.readByte()), 8192);
        if (buffer.readBoolean()) {
            helper.readArray(buffer, packet.getSystemCategories(), (buf, h) ->
                    new SystemCategory(h.readStringMaxLen(buf, 512), buf.readLongLE()), 1024);
        }
        helper.readArray(buffer, packet.getWhiskerScopes(), (buf, h) ->
                new WhiskerScopeDataSummary(h.readStringMaxLen(buf, 512), h.readStringMaxLen(buf, 8),
                        buf.readLongLE(), buf.readLongLE(), buf.readLongLE()), 33);
    }
}
