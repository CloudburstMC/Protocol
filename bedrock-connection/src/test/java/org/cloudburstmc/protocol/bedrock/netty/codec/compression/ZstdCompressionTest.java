package org.cloudburstmc.protocol.bedrock.netty.codec.compression;

import com.github.luben.zstd.ZstdOutputStreamNoFinalizer;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import io.netty.channel.embedded.EmbeddedChannel;
import org.cloudburstmc.protocol.bedrock.data.PacketCompressionAlgorithm;
import org.cloudburstmc.protocol.bedrock.netty.BedrockBatchWrapper;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class ZstdCompressionTest {
    private final SimpleCompressionStrategy strategy = new SimpleCompressionStrategy(new ZstdCompression());

    @Test
    void historyBelongsToEachChannelAndSkipsRawBatches() {
        EmbeddedChannel first = new EmbeddedChannel(new CompressionCodec(strategy, true));
        EmbeddedChannel second = new EmbeddedChannel(new CompressionCodec(strategy, true));
        byte[] data = new byte[16384];
        new Random(42).nextBytes(data);
        try {
            byte[] start = exchange(first, data);
            assertEquals(2, start[0]);
            assertArrayEquals(start, exchange(second, data));
            receive(first, new byte[]{-1, 42}, new byte[]{42});
            byte[] next = exchange(first, data);
            assertTrue(next.length < 100);
            assertArrayEquals(next, exchange(second, data));
            exchange(first, new byte[512 * 1024]);
        } finally {
            first.finishAndReleaseAll();
            second.finishAndReleaseAll();
        }
    }

    private byte[] exchange(EmbeddedChannel channel, byte[] data) {
        channel.writeOutbound(BedrockBatchWrapper.newInstance(null, Unpooled.wrappedBuffer(data)));
        BedrockBatchWrapper encoded = channel.readOutbound();
        try {
            byte[] compressed = ByteBufUtil.getBytes(encoded.getCompressed());
            receive(channel, compressed, data);
            return compressed;
        } finally {
            encoded.release();
        }
    }

    private void receive(EmbeddedChannel channel, byte[] compressed, byte[] expected) {
        channel.writeInbound(BedrockBatchWrapper.newInstance(Unpooled.wrappedBuffer(compressed), null));
        BedrockBatchWrapper decoded = channel.readInbound();
        try {
            assertArrayEquals(expected, ByteBufUtil.getBytes(decoded.getUncompressed()));
        } finally {
            decoded.release();
        }
    }

    @Test
    void forwardingUsesTheOutboundHistoryAndPreservesRawBatches() {
        EmbeddedChannel source = new EmbeddedChannel(new CompressionCodec(strategy, true));
        EmbeddedChannel target = new EmbeddedChannel(new CompressionCodec(strategy, true));
        byte[] data = new byte[16384];
        new Random(42).nextBytes(data);
        try {
            exchange(source, data);
            source.writeOutbound(BedrockBatchWrapper.newInstance(null, Unpooled.wrappedBuffer(data)));
            BedrockBatchWrapper second = source.readOutbound();
            source.writeInbound(second);
            target.writeOutbound((BedrockBatchWrapper) source.readInbound());
            BedrockBatchWrapper forwarded = target.readOutbound();
            try {
                receive(target, ByteBufUtil.getBytes(forwarded.getCompressed()), data);
            } finally {
                forwarded.release();
            }

            byte[] raw = {(byte) 0xff, 42};
            source.writeInbound(BedrockBatchWrapper.newInstance(Unpooled.wrappedBuffer(raw), null));
            target.writeOutbound((BedrockBatchWrapper) source.readInbound());
            BedrockBatchWrapper unchanged = target.readOutbound();
            try {
                assertArrayEquals(raw, ByteBufUtil.getBytes(unchanged.getCompressed()));
            } finally {
                unchanged.release();
            }
            assertTrue(exchange(target, data).length < 100);
        } finally {
            source.finishAndReleaseAll();
            target.finishAndReleaseAll();
        }
    }

    @Test
    void rejectsLargerWindowsAndUnnegotiatedZstd() throws Exception {
        SimpleCompressionStrategy plain = new SimpleCompressionStrategy(new NoopCompression());
        assertThrows(IllegalArgumentException.class, () -> plain.getCompression(PacketCompressionAlgorithm.ZSTD));
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ZstdOutputStreamNoFinalizer encoder = new ZstdOutputStreamNoFinalizer(bytes)) {
            encoder.setWindowLog(16);
            encoder.write(new byte[65536]);
            encoder.flush();
        }
        EmbeddedChannel channel = new EmbeddedChannel(new CompressionCodec(strategy, true));
        ByteBuf input = Unpooled.wrappedBuffer(bytes.toByteArray());
        try {
            assertThrows(IOException.class, () -> strategy.getDefaultCompression().decode(channel.pipeline().firstContext(), input));
        } finally {
            input.release();
            channel.finishAndReleaseAll();
        }
    }
}
