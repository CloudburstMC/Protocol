package org.cloudburstmc.protocol.bedrock.codec.v2272.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v2225.serializer.ServerboundDiagnosticsSerializer_v2225;
import org.cloudburstmc.protocol.bedrock.data.diagnostics.*;
import org.cloudburstmc.protocol.bedrock.packet.ServerboundDiagnosticsPacket;

import java.util.List;

public class ServerboundDiagnosticsSerializer_v2272 extends ServerboundDiagnosticsSerializer_v2225 {
    public static final ServerboundDiagnosticsSerializer_v2272 INSTANCE = new ServerboundDiagnosticsSerializer_v2272();

    private static int limit(int configured, int protocol) {
        return configured > 0 ? Math.min(configured, protocol) : protocol;
    }

    private static int listLimit(BedrockCodecHelper helper, int protocol) {
        return limit(helper.getEncodingSettings().maxListSize(), protocol);
    }

    private static String readString(ByteBuf buffer, BedrockCodecHelper helper, int protocol) {
        return helper.readStringMaxLen(buffer, limit(helper.getEncodingSettings().maxStringLength(), protocol));
    }

    @Override
    protected int getMemoryCategoryLimit(BedrockCodecHelper helper) {
        return listLimit(helper, super.getMemoryCategoryLimit(helper));
    }

    @Override
    protected void readDiagnosticTimings(ByteBuf buffer, BedrockCodecHelper helper, ServerboundDiagnosticsPacket packet) {
        helper.readArray(buffer, packet.getEntityDiagnostics(), this::readEntityDiagnosticTimingInfo, listLimit(helper, 16384));
        helper.readArray(buffer, packet.getSystemDiagnostics(), (buf, h) ->
                new SystemDiagnosticTimingInfo(
                        readString(buf, h, 512),
                        buf.readLongLE(),
                        buf.readLongLE(),
                        buf.readByte()), listLimit(helper, 8192));
    }

    @Override
    protected void readWhiskerScopes(ByteBuf buffer, BedrockCodecHelper helper, List<WhiskerScopeDataSummary> scopes) {
        helper.readArray(buffer, scopes, (buf, h) ->
                new WhiskerScopeDataSummary(
                        readString(buf, h, 512),
                        readString(buf, h, 8),
                        buf.readLongLE(),
                        buf.readLongLE(),
                        buf.readLongLE()), listLimit(helper, 33));
    }

    @Override
    protected EntityDiagnosticTimingInfo readEntityDiagnosticTimingInfo(ByteBuf buf, BedrockCodecHelper helper) {
        return new EntityDiagnosticTimingInfo(
                readString(buf, helper, 512),
                readString(buf, helper, 512),
                buf.readLongLE(),
                buf.readByte(),
                helper.readOptional(buf, null, helper::readVector3f),
                helper.readOptional(buf, null, b -> readString(b, helper, 512)));
    }

    @Override
    protected void readSystemCategories(ByteBuf buffer, BedrockCodecHelper helper, List<SystemCategory> categories) {
        if (buffer.readBoolean()) {
            helper.readArray(buffer, categories, (buf, h) ->
                    new SystemCategory(
                            readString(buf, h, 512),
                            buf.readLongLE()), listLimit(helper, 1024));
        }
    }
}
