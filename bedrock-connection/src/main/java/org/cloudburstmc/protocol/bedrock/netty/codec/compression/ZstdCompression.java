package org.cloudburstmc.protocol.bedrock.netty.codec.compression;

import com.github.luben.zstd.EndDirective;
import com.github.luben.zstd.Zstd;
import com.github.luben.zstd.ZstdCompressCtx;
import com.github.luben.zstd.ZstdInputStreamNoFinalizer;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufInputStream;
import io.netty.channel.ChannelHandlerContext;
import io.netty.util.Attribute;
import io.netty.util.AttributeKey;
import lombok.Getter;
import lombok.Setter;
import org.cloudburstmc.protocol.bedrock.data.PacketCompressionAlgorithm;

import java.io.FilterInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;

/**
 * Experimental Zstd support. Interoperability with a Bedrock peer has not yet been verified.
 * <p>
 * Each direction uses a single 32 KiB window for the lifetime of the connection.
 * Only flush between batches. Ending the frame would discard the shared history.
 * @see <a href="https://github.com/Mojang/bedrock-protocol-docs/blob/v1.27.0-preview.22/developer_notes/us_1734793.md">Bedrock Zstd requirements</a>
 */
public final class ZstdCompression implements BatchCompression {
    // Bedrock v2272 caps the window at 32 KiB. Zstd takes the base-2 logarithm in bytes.
    private static final int WINDOW_LOG = 15;
    private static final int MAX_DECOMPRESSED_BYTES = Integer.getInteger("bedrock.maxDecompressedBytes", 10 * 1024 * 1024);
    private static final AttributeKey<ZstdCompressCtx> ENCODER = AttributeKey.valueOf(ZstdCompression.class, "encoder");
    private static final AttributeKey<Decoder> DECODER = AttributeKey.valueOf(ZstdCompression.class, "decoder");

    @Getter
    @Setter
    private int level = 3; // Zstd default. Defer native initialization until a peer negotiates Zstd.

    @Override
    public ByteBuf encode(ChannelHandlerContext ctx, ByteBuf msg) {
        Attribute<ZstdCompressCtx> attr = ctx.channel().attr(ENCODER);
        ZstdCompressCtx encoder = attr.get();
        if (encoder == null) {
            ZstdCompressCtx created = new ZstdCompressCtx();
            ctx.channel().closeFuture().addListener(future -> created.close());
            encoder = created.setLevel(level).setWindowLog(WINDOW_LOG);
            attr.set(encoder);
        }

        ByteBuffer src = msg.nioBuffer();
        ByteBuf out = ctx.alloc().ioBuffer((int) Zstd.compressBound(msg.readableBytes()));
        try {
            boolean flushed;
            do {
                out.ensureWritable(1);
                ByteBuffer dst = out.nioBuffer(out.writerIndex(), out.writableBytes());
                flushed = encoder.compressByteBufferStream(dst, src, EndDirective.FLUSH);
                out.writerIndex(out.writerIndex() + dst.position());
            } while (!flushed || src.hasRemaining());
            return out.retain();
        } finally {
            out.release();
        }
    }

    @Override
    public ByteBuf decode(ChannelHandlerContext ctx, ByteBuf msg) throws IOException {
        Attribute<Decoder> attr = ctx.channel().attr(DECODER);
        Decoder decoder = attr.get();
        if (decoder == null) {
            Decoder created = new Decoder();
            ctx.channel().closeFuture().addListener(future -> created.stream.close());
            decoder = created;
            attr.set(decoder);
        }
        return decoder.decode(ctx, msg);
    }

    @Override
    public PacketCompressionAlgorithm getAlgorithm() {
        return PacketCompressionAlgorithm.ZSTD;
    }

    // Give the continuous decoder one batch at a time. EOF on this input means
    // the batch was drained. The Zstd stream stays open until the channel closes.
    private static final class Decoder extends FilterInputStream {
        private final ZstdInputStreamNoFinalizer stream;
        private final byte[] scratch = new byte[8 * 1024];

        Decoder() throws IOException {
            super(null);
            stream = new ZstdInputStreamNoFinalizer(this).setLongMax(WINDOW_LOG).setContinuous(true);
        }

        @Override
        public void close() {
            // The caller owns the individual batch buffers.
        }

        ByteBuf decode(ChannelHandlerContext ctx, ByteBuf msg) throws IOException {
            ByteBuf out = ctx.alloc().ioBuffer();
            try {
                in = new ByteBufInputStream(msg.slice());
                int count = stream.read(scratch);
                while (count != -1) {
                    if (count > MAX_DECOMPRESSED_BYTES - out.readableBytes()) {
                        throw new IOException("Zstd batch exceeds decompression limit");
                    }
                    out.writeBytes(scratch, 0, count);
                    count = stream.read(scratch);
                }
                return out.retain();
            } finally {
                in = null;
                out.release();
            }
        }
    }
}
