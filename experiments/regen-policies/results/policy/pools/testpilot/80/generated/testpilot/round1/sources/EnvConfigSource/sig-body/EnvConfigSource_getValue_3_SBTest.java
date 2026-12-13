package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.lang.reflect.Field;

/**
 * Tests the {@link EnvConfigSource#getValue(String)} method.
 * The test creates an {@link EnvConfigSource} instance and injects a
 * controlled {@code envVars} map via reflection so that the behaviour
 * can be verified without depending on the real process environment.
 */
public class EnvConfigSource_getValue_3_SBTest {

    @Test
    public void testGetValue() throws Exception {
        // Arrange: create a map that mimics environment variables
        Map<String, String> fakeEnv = new HashMap<>();
        fakeEnv.put("EXISTING_KEY", "expectedValue");
        fakeEnv.put("ANOTHER_KEY", "anotherValue");

        // Create the EnvConfigSource instance (uses the default constructor)
        EnvConfigSource source = new EnvConfigSource();

        // Inject the fake map into the private 'envVars' field
        Field envField = EnvConfigSource.class.getDeclaredField("envVars");
        envField.setAccessible(true);
        envField.set(source, fakeEnv);

        // Act & Assert: existing key returns the correct value
        assertEquals("expectedValue", source.getValue("EXISTING_KEY"));

        // Act & Assert: another existing key returns its value
        assertEquals("anotherValue", source.getValue("ANOTHER_KEY"));

        // Act & Assert: unknown key returns null
        assertNull(source.getValue("MISSING_KEY"));
    }
}
