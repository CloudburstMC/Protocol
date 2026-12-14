package org.cloudburstmc.protocol.bedrock.util;

import org.cloudburstmc.protocol.bedrock.data.auth.AuthType;
import org.jose4j.lang.JoseException;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class EncryptionUtilsMojangAuthTest {

    @Test
    public void failedMojangAuthLoadDoesNotBreakTheClass() {
        String previousHost = System.getProperty("https.proxyHost");
        String previousPort = System.getProperty("https.proxyPort");
        // Route HTTPS through a closed local port so every fetch fails without depending on the network
        System.setProperty("https.proxyHost", "127.0.0.1");
        System.setProperty("https.proxyPort", "1");
        try {
            assertThrows(IOException.class, EncryptionUtils::loadMojangAuth);
            assertFalse(EncryptionUtils.isMojangAuthLoaded());

            // The class itself must stay usable after a failed load
            assertNotNull(EncryptionUtils.createKeyPair());
            assertNotNull(EncryptionUtils.getMojangPublicKey());

            // Token validation reports the failure instead of throwing NoClassDefFoundError
            assertThrows(JoseException.class, () -> EncryptionUtils.validateToken(AuthType.FULL, "token"));

            // A failed load is not cached: an explicit load tries again
            assertThrows(IOException.class, EncryptionUtils::loadMojangAuth);
        } finally {
            restore("https.proxyHost", previousHost);
            restore("https.proxyPort", previousPort);
        }
    }

    @Test
    public void malformedDiscoveryDataIsReportedAsIOException() throws IOException {
        Map<String, Object> prod = new HashMap<>();
        prod.put("serviceUri", "https://example.invalid");
        Map<String, Object> discoveryData = nest(nest(nest(prod, "prod"), "auth"), "serviceEnvironments");
        Map<String, Object> wrapped = nest(discoveryData, "result");
        assertEquals("https://example.invalid", EncryptionUtils.getServiceUri(wrapped));

        Map<String, Object> notAnObject = new HashMap<>();
        notAnObject.put("result", "not an object");
        assertThrows(IOException.class, () -> EncryptionUtils.getServiceUri(notAnObject));
        assertThrows(IOException.class, () -> EncryptionUtils.getServiceUri(new HashMap<>()));
    }

    private static Map<String, Object> nest(Map<String, Object> value, String key) {
        Map<String, Object> map = new HashMap<>();
        map.put(key, value);
        return map;
    }

    private static void restore(String key, String value) {
        if (value == null) {
            System.clearProperty(key);
        } else {
            System.setProperty(key, value);
        }
    }
}
