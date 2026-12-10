package org.cloudburstmc.protocol.bedrock.test;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.BedrockPacketSerializer;
import org.cloudburstmc.protocol.bedrock.codec.v2259.Bedrock_v2259;
import org.cloudburstmc.protocol.bedrock.codec.v594.Bedrock_v594;
import org.cloudburstmc.protocol.bedrock.data.EncodingSettings;
import org.cloudburstmc.protocol.bedrock.data.command.*;
import org.cloudburstmc.protocol.bedrock.packet.AvailableCommandsPacket;
import org.cloudburstmc.protocol.common.util.VarInts;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.zip.GZIPInputStream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AvailableCommandsSerializationTest {

    private static final BedrockCodec LATEST = Bedrock_v2259.CODEC;

    /**
     * The packet BDS 1.26.70 sends an operator, captured without the packet id.
     */
    private static byte[] bdsPacket() throws IOException {
        try (InputStream in = new GZIPInputStream(AvailableCommandsSerializationTest.class
                .getResourceAsStream("/available_commands_bds_1.26.70.bin.gz"))) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] chunk = new byte[8192];
            for (int read; (read = in.read(chunk)) != -1; ) {
                out.write(chunk, 0, read);
            }
            return out.toByteArray();
        }
    }

    private static BedrockCodec codec(int version) {
        return version == 594 ? Bedrock_v594.CODEC : LATEST;
    }

    private static BedrockPacketSerializer<AvailableCommandsPacket> serializer(BedrockCodec codec) {
        return codec.getPacketDefinition(AvailableCommandsPacket.class).getSerializer();
    }

    private static BedrockCodecHelper helper(BedrockCodec codec) {
        BedrockCodecHelper helper = codec.createHelper();
        // The BDS packet has more entries than the default list limits allow
        helper.setEncodingSettings(EncodingSettings.UNLIMITED);
        return helper;
    }

    private static AvailableCommandsPacket decode(BedrockCodec codec, byte[] bytes) {
        ByteBuf buffer = Unpooled.wrappedBuffer(bytes);
        try {
            AvailableCommandsPacket packet = new AvailableCommandsPacket();
            serializer(codec).deserialize(buffer, helper(codec), packet);
            assertEquals(0, buffer.readableBytes(), "bytes left after decoding");
            return packet;
        } finally {
            buffer.release();
        }
    }

    private static byte[] encode(BedrockCodec codec, AvailableCommandsPacket packet) {
        ByteBuf buffer = Unpooled.buffer();
        try {
            serializer(codec).serialize(buffer, helper(codec), packet);
            return ByteBufUtil.getBytes(buffer);
        } finally {
            buffer.release();
        }
    }

    private static CommandData command(AvailableCommandsPacket packet, String name) {
        return packet.getCommands().stream()
                .filter(command -> command.getName().equals(name))
                .findFirst().orElseThrow(AssertionError::new);
    }

    private static CommandParamData enumParam(String name, CommandEnumData enumData) {
        CommandParamData param = new CommandParamData();
        param.setName(name);
        param.setEnumData(enumData);
        return param;
    }

    private static CommandEnumData hardEnum(String name, String... values) {
        Map<String, Set<CommandEnumConstraint>> map = new LinkedHashMap<>();
        for (String value : values) {
            map.put(value, Collections.emptySet());
        }
        return new CommandEnumData(name, map, false);
    }

    @Test
    void bdsPacketSurvivesReencoding() throws IOException {
        AvailableCommandsPacket packet = decode(LATEST, bdsPacket());
        assertFalse(command(packet, "execute").getSubcommands().isEmpty(), "BDS chains /execute subcommands");
        assertTrue(command(packet, "op").getFlags().contains(CommandData.Flag.ALLOWED_FOR_TEACHER));

        AvailableCommandsPacket again = decode(LATEST, encode(LATEST, packet));
        assertEquals(packet.getCommands(), again.getCommands());
        // BDS sends enums (like CommandName) and values that no command references
        assertEquals(packet.getEnumValues(), again.getEnumValues());
        assertEquals(packet.getEnums(), again.getEnums());
        assertEquals(packet.getSoftEnums(), again.getSoftEnums());
    }

    /** A chained subcommand pairs a keyword with the enum of the overload it starts, as BDS sends /execute. */
    @ParameterizedTest
    @ValueSource(ints = {594, 2259})
    void chainedSubcommandsReferenceAnEnum(int version) {
        BedrockCodec codec = codec(version);
        CommandEnumData optionAs = hardEnum("Option_As", "as");
        CommandEnumData optionAt = hardEnum("Option_At", "at");
        ChainedSubCommandData chained = new ChainedSubCommandData("ExecuteChainedOption_0");
        chained.getValues().add(new ChainedSubCommandData.Value("as", optionAs));
        chained.getValues().add(new ChainedSubCommandData.Value("at", optionAt));

        AvailableCommandsPacket packet = new AvailableCommandsPacket();
        packet.getCommands().add(new CommandData("execute", "", Collections.emptySet(), CommandPermission.ANY, null, Collections.singletonList(chained), new CommandOverloadData[]{
                new CommandOverloadData(true, new CommandParamData[]{enumParam("subcommand", optionAs)}),
                new CommandOverloadData(true, new CommandParamData[]{enumParam("subcommand", optionAt)})
        }));

        byte[] bytes = encode(codec, packet);
        AvailableCommandsPacket decoded = decode(codec, bytes);

        assertEquals(chained, decoded.getCommands().get(0).getSubcommands().get(0));
        assertArrayEquals(bytes, encode(codec, decoded));
    }

    @Test
    void flagsAboveAsyncSurvive() {
        Set<CommandData.Flag> flags = EnumSet.of(CommandData.Flag.NOT_CHEAT, CommandData.Flag.EDITOR, CommandData.Flag.ALLOWED_FOR_TEACHER);
        AvailableCommandsPacket packet = new AvailableCommandsPacket();
        packet.getCommands().add(new CommandData("op", "", flags, CommandPermission.ANY, null, Collections.emptyList(), new CommandOverloadData[0]));

        assertEquals(flags, decode(LATEST, encode(LATEST, packet)).getCommands().get(0).getFlags());
    }

    /** Enums, values and soft enums no command references are kept, and so are constraints on alias enums. */
    @ParameterizedTest
    @ValueSource(ints = {594, 2259})
    void unreferencedEntriesAndAliasConstraintsSurvive(int version) {
        BedrockCodec codec = codec(version);
        CommandEnumData aliases = new CommandEnumData("cmdAliases", Collections.singletonMap("cmd", EnumSet.of(CommandEnumConstraint.CHEATS_ENABLED)), false);
        CommandEnumData unused = new CommandEnumData("Unused", Collections.singletonMap("x", EnumSet.of(CommandEnumConstraint.OPERATOR_PERMISSIONS)), false);
        CommandEnumData unusedSoft = new CommandEnumData("UnusedSoft", Collections.singletonMap("Y", Collections.emptySet()), true);

        AvailableCommandsPacket packet = new AvailableCommandsPacket();
        packet.getEnumValues().add("orphan");
        packet.getEnums().add(unused);
        packet.getSoftEnums().add(unusedSoft);
        packet.getCommands().add(new CommandData("cmd", "", Collections.emptySet(), CommandPermission.ANY, aliases, Collections.emptyList(), new CommandOverloadData[0]));

        byte[] bytes = encode(codec, packet);
        AvailableCommandsPacket decoded = decode(codec, bytes);

        assertTrue(decoded.getEnumValues().contains("orphan"));
        assertTrue(decoded.getEnums().contains(unused));
        assertTrue(decoded.getSoftEnums().contains(unusedSoft));
        assertEquals(aliases, decoded.getCommands().get(0).getAliases());
        assertArrayEquals(bytes, encode(codec, decoded));
    }

    /**
     * Two plugins may each send an enum with the same name but other values. They are separate entries on the
     * wire (the client merges same-named enums), and each parameter must keep its own.
     */
    @Test
    void sameNamedEnumsStaySeparate() {
        CommandEnumData first = hardEnum("Mode", "on", "off");
        CommandEnumData second = hardEnum("Mode", "fast", "slow");
        AvailableCommandsPacket packet = new AvailableCommandsPacket();
        packet.getCommands().add(new CommandData("a", "", Collections.emptySet(), CommandPermission.ANY, null, Collections.emptyList(),
                new CommandOverloadData[]{new CommandOverloadData(false, new CommandParamData[]{enumParam("mode", first)})}));
        packet.getCommands().add(new CommandData("b", "", Collections.emptySet(), CommandPermission.ANY, null, Collections.emptyList(),
                new CommandOverloadData[]{new CommandOverloadData(false, new CommandParamData[]{enumParam("mode", second)})}));

        AvailableCommandsPacket decoded = decode(LATEST, encode(LATEST, packet));
        assertEquals(first, command(decoded, "a").getOverloads()[0].getOverloads()[0].getEnumData());
        assertEquals(second, command(decoded, "b").getOverloads()[0].getOverloads()[0].getEnumData());
    }

    /**
     * Another encoder may repeat a value or an identical enum. The client resolves indices by position,
     * so a repeated entry must not shift the indices after it.
     */
    @Test
    void repeatedTableEntriesKeepIndices() {
        BedrockCodecHelper helper = helper(LATEST);
        ByteBuf buffer = Unpooled.buffer();
        try {
            helper.writeArray(buffer, Arrays.asList("a", "a", "b"), helper::writeString); // enum values
            VarInts.writeUnsignedInt(buffer, 0); // chained subcommand values
            VarInts.writeUnsignedInt(buffer, 0); // postfixes
            VarInts.writeUnsignedInt(buffer, 3); // enums: E, E, F
            for (int[] e : new int[][]{{'E', 0}, {'E', 0}, {'F', 2}}) {
                helper.writeString(buffer, String.valueOf((char) e[0]));
                VarInts.writeUnsignedInt(buffer, 1);
                buffer.writeIntLE(e[1]);
            }
            VarInts.writeUnsignedInt(buffer, 0); // chained subcommand data
            VarInts.writeUnsignedInt(buffer, 1); // commands
            helper.writeString(buffer, "cmd");
            helper.writeString(buffer, "");
            buffer.writeShortLE(0);
            helper.writeString(buffer, "any");
            buffer.writeIntLE(-1); // no aliases
            VarInts.writeUnsignedInt(buffer, 0); // chained subcommand indices
            VarInts.writeUnsignedInt(buffer, 1); // overloads
            buffer.writeBoolean(false);
            VarInts.writeUnsignedInt(buffer, 1); // parameters
            helper.writeString(buffer, "p");
            buffer.writeIntLE(2 | 0x200000 | 0x100000); // enum F
            buffer.writeBoolean(false);
            buffer.writeByte(0);
            VarInts.writeUnsignedInt(buffer, 0); // soft enums
            VarInts.writeUnsignedInt(buffer, 0); // constraints

            CommandEnumData enumData = decode(LATEST, ByteBufUtil.getBytes(buffer)).getCommands().get(0)
                    .getOverloads()[0].getOverloads()[0].getEnumData();
            assertEquals(hardEnum("F", "b"), enumData);
        } finally {
            buffer.release();
        }
    }
}
