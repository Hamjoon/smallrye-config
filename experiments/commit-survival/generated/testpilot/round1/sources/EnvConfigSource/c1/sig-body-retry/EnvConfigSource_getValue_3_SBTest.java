package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests the {@link EnvConfigSource#getValue(String)} method.
 * <p>
 * The original test tried to replace the {@code envVars} field with a {@code HashMap},
 * but that field is {@code final} and its type is {@code EnvConfigSource.EnvVars},
 * not {@code Map}.  The fix injects the test data by locating the internal {@code Map}
 * that {@code EnvVars} delegates to and populating it via reflection.  This keeps the
 * original {@code EnvVars} instance (so the final field contract is respected) while
 * still allowing us to control the environment values used by the test.
 */
public class EnvConfigSource_getValue_3_SBTest {

    @Test
    public void testGetValue() throws Exception {
        // -----------------------------------------------------------------
        // Arrange: create a fresh EnvConfigSource instance
        // -----------------------------------------------------------------
        EnvConfigSource source = new EnvConfigSource();

        // -----------------------------------------------------------------
        // Prepare a map that mimics environment variables
        // -----------------------------------------------------------------
        Map<String, String> fakeEnv = new HashMap<>();
        fakeEnv.put("APP_PORT", "8080");
        fakeEnv.put("APP_HOST", "localhost");

        // -----------------------------------------------------------------
        // Inject the map into the private 'envVars' field.
        // The field is final and of type EnvConfigSource.EnvVars, so we
        // cannot replace it.  Instead we locate the internal Map that the
        // EnvVars instance delegates to and populate it.
        // -----------------------------------------------------------------
        // 1. Get the EnvVars instance stored in the source
        Field envVarsField = EnvConfigSource.class.getDeclaredField("envVars");
        envVarsField.setAccessible(true);
        Object envVarsInstance = envVarsField.get(source);

        // 2. Find the first field of type Map inside the EnvVars instance
        Field internalMapField = null;
        for (Field f : envVarsInstance.getClass().getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                internalMapField = f;
                break;
            }
        }
        if (internalMapField == null) {
            throw new IllegalStateException("Unable to locate internal Map inside EnvConfigSource.EnvVars");
        }
        internalMapField.setAccessible(true);

        // 3. Replace the contents of that map with our fake data
        @SuppressWarnings("unchecked")
        Map<String, String> internalMap = (Map<String, String>) internalMapField.get(envVarsInstance);
        internalMap.clear();
        internalMap.putAll(fakeEnv);

        // -----------------------------------------------------------------
        // Act & Assert: existing key
        // -----------------------------------------------------------------
        String port = source.getValue("APP_PORT");
        assertEquals("8080", port);

        // -----------------------------------------------------------------
        // Act & Assert: another existing key
        // -----------------------------------------------------------------
        String host = source.getValue("APP_HOST");
        assertEquals("localhost", host);

        // -----------------------------------------------------------------
        // Act & Assert: missing key should return null
        // -----------------------------------------------------------------
        String missing = source.getValue("NON_EXISTENT");
        assertNull(missing);
    }
}
