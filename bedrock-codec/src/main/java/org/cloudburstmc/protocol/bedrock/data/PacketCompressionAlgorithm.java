package org.cloudburstmc.protocol.bedrock.data;

public enum PacketCompressionAlgorithm implements CompressionAlgorithm {
    ZLIB,
    SNAPPY,
    NONE,
    /**
     * Experimental. Interoperability with a Bedrock peer has not yet been verified.
     *
     * @since v2272
     */
    ZSTD
}