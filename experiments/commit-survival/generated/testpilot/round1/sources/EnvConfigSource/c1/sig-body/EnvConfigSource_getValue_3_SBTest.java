package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.lang.reflect.Field;

/**
 * Tests the {@link EnvConfigSource#getValue(String)} method.
 * The test creates an {@code EnvConfigSource} instance, injects a
 * controlled {@code Map<String,String>} into its private {@code envVars}
 * field via reflection and verifies that {@code getValue} returns the
 * expected values for present and absent keys.
 */
public class EnvConfigSource_getValue_3_SBTest {

    @Test
    public void testGetValue() throws Exception {
        // Arrange: create a fresh EnvConfigSource instance
        EnvConfigSource source = new EnvConfigSource();

        // Prepare a map that mimics environment variables
        Map<String, String> fakeEnv = new HashMap<>();
        fakeEnv.put("APP_PORT", "8080");
        fakeEnv.put("APP_HOST", "localhost");

        // Inject the map into the private 'envVars' field
        Field envField = EnvConfigSource.class.getDeclaredField("envVars");
        envField.setAccessible(true);
        envField.set(source, fakeEnv);

        // Act & Assert: existing key
        String port = source.getValue("APP_PORT");
        assertEquals("8080", port);

        // Act & Assert: another existing key
        String host = source.getValue("APP_HOST");
        assertEquals("localhost", host);

        // Act & Assert: missing key should return null
        String missing = source.getValue("NON_EXISTENT");
        assertNull(missing);
    }
}
