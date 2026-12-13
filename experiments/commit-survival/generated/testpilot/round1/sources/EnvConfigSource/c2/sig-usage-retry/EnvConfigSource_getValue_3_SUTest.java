package io.smallrye.config;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests the {@link EnvConfigSource#getValue(String)} method.
 *
 * The {@code EnvConfigSource} maps a configuration property name to an environment variable name by
 * converting the name to upper‑case and replacing {@code '.'} and {@code '-'} with {@code '_'}. This
 * test verifies that the mapping works as expected and that {@code null} is returned for unknown
 * properties.
 */
public class EnvConfigSource_getValue_3_SUTest {

    @Test
    public void testGetValue() throws Exception {
        // Prepare a fake environment map
        Map<String, String> fakeEnv = new HashMap<>();
        fakeEnv.put("TEST_FOO_BAR", "bazValue");
        fakeEnv.put("ANOTHER_PROP", "anotherValue");

        // Create the EnvConfigSource with a dummy ordinal (the constructor expects an int)
        EnvConfigSource envSource = new EnvConfigSource(100);

        // Inject the fake environment map via reflection (EnvConfigSource stores the map in a
        // private field called "env")
        Field envField = EnvConfigSource.class.getDeclaredField("env");
        envField.setAccessible(true);
        envField.set(envSource, fakeEnv);

        // Property names are converted to upper‑case and '.' / '-' become '_' .
        assertEquals("bazValue", envSource.getValue("test.foo.bar"));
        assertEquals("anotherValue", envSource.getValue("another-prop"));

        // Unknown property should yield null
        assertNull(envSource.getValue("non.existent"));
    }
}
