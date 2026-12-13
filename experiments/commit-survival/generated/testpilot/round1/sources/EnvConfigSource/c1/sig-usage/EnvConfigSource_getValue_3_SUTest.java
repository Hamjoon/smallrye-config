package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.lang.reflect.Field;

/**
 * Tests the {@link EnvConfigSource#getValue(String)} method.
 *
 * <p>The {@code EnvConfigSource} converts a property name to the corresponding
 * environment variable name by upper‑casing the name and replacing {@code '.'}
 * and {@code '-'} with {@code '_'}.  This test injects a synthetic environment
 * map via reflection so that the behaviour can be verified without relying on
 * the real process environment.</p>
 */
public class EnvConfigSource_getValue_3_SUTest {

    @Test
    public void testGetValue() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a synthetic environment map and inject it into the SUT
        // --------------------------------------------------------------------
        Map<String, String> fakeEnv = new HashMap<>();
        fakeEnv.put("MY_VAR", "value1");
        fakeEnv.put("ANOTHER_VAR", "value2");

        // The default constructor reads System.getenv(); we will replace that map.
        EnvConfigSource envSource = new EnvConfigSource();

        // Use reflection to replace the private 'environment' field (the actual name
        // in SmallRye Config is 'environment', but we guard against a possible
        // different name by searching for a Map field).
        Field envField = null;
        for (Field f : EnvConfigSource.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                envField = f;
                break;
            }
        }
        assertNotNull("Could not locate the environment map field in EnvConfigSource", envField);
        envField.setAccessible(true);
        envField.set(envSource, fakeEnv);

        // --------------------------------------------------------------
        // Act & Assert – verify correct conversion of property names
        // --------------------------------------------------------------
        // Property name with dot should map to MY_VAR
        assertEquals("value1", envSource.getValue("my.var"));
        // Property name with dash should map to ANOTHER_VAR
        assertEquals("value2", envSource.getValue("another-var"));
        // Direct uppercase name (no conversion needed)
        assertEquals("value1", envSource.getValue("MY_VAR"));
        // Unknown property should return null
        assertNull(envSource.getValue("non.existent"));
    }
}
