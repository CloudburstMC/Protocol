package org.cloudburstmc.protocol.bedrock.test;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.cloudburstmc.protocol.bedrock.data.PlayerPermission;
import org.cloudburstmc.protocol.bedrock.data.RandomDistributionType;
import org.cloudburstmc.protocol.bedrock.data.biome.BiomeCoordinateData;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerSlotType;
import org.cloudburstmc.protocol.bedrock.data.inventory.FullContainerName;
import org.cloudburstmc.protocol.bedrock.packet.AddPlayerPacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdateAbilitiesPacket;
import org.cloudburstmc.protocol.common.util.EnumValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EnumValueJsonTest {
    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void biomeCoordinatesKeepTheirTypedDistribution() throws Exception {
        BiomeCoordinateData data = new BiomeCoordinateData(null, "0", null, "1", 0, 1, RandomDistributionType.UNIFORM);
        JsonNode json = mapper.readTree(mapper.writeValueAsString(data));
        assertEquals("UNIFORM", json.get("distribution").asText());
        assertFalse(json.has("distributionValue"));
    }

    @Test
    void containersExposeOnlyTheLegacyProperties() throws Exception {
        FullContainerName known = new FullContainerName(ContainerSlotType.HOTBAR, 7);
        FullContainerName unknown = FullContainerName.of(EnumValue.unknown(254), null);
        FullContainerName absent = new FullContainerName(null, null);
        assertEquals(mapper.readTree("{\"container\":\"HOTBAR\",\"dynamicId\":7}"), mapper.valueToTree(known));
        assertEquals(mapper.readTree("{\"container\":null,\"dynamicId\":null}"), mapper.valueToTree(unknown));
        assertEquals(mapper.valueToTree(absent), mapper.valueToTree(unknown));
        assertEquals(254, unknown.getContainerValue().getUnknownId());
    }

    @Test
    void abilityHoldersKeepTypedPermissions() throws Exception {
        UpdateAbilitiesPacket abilities = mapper.readValue("{\"playerPermission\":\"MEMBER\"}", UpdateAbilitiesPacket.class);
        assertEquals(PlayerPermission.MEMBER, abilities.getPlayerPermissionValue().requireKnown());
        JsonNode json = mapper.valueToTree(abilities);
        assertEquals("MEMBER", json.get("playerPermission").asText());
        assertFalse(json.has("playerPermissionValue"));
        JsonNode player = mapper.valueToTree(new AddPlayerPacket());
        assertFalse(player.has("commandPermissionValue"));
        assertFalse(player.has("playerPermissionValue"));
    }
}
