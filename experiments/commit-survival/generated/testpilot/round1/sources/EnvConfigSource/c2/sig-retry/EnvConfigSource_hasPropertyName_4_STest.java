package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link EnvConfigSource#hasPropertyName(String)}.
 *
 * The {@code EnvConfigSource} converts configuration property names to the
 * corresponding environment variable name by:
 * <ul>
 *   <li>replacing {@code '.'} with {@code '_'}</li>
 *   <li>converting the result to upper‑case</li>
 * </ul>
 * This test verifies that the conversion is applied correctly.
 */
public class EnvConfigSource_hasPropertyName_4_STest {

    @Test
    public void testHasPropertyName() {
        // Prepare a fake environment map
        Map<String, String> fakeEnv = new HashMap<>();
        fakeEnv.put("MY_PROP", "someValue");
        fakeEnv.put("ANOTHER_PROP", "otherValue");

        // Create an EnvConfigSource with a dummy ordinal and override the
        // getProperties() method so that it returns our fake environment map.
        EnvConfigSource source = new EnvConfigSource(100) {
            @Override
            public Map<String, String> getProperties() {
                return fakeEnv;
            }
        };

        // The property name "my.prop" should be recognised (converted to "MY_PROP")
        assertTrue("Expected property name 'my.prop' to be found",
                source.hasPropertyName("my.prop"));

        // The property name "another.prop" does NOT exist in the fake environment
        assertFalse("Expected property name 'another.prop' to be missing",
                source.hasPropertyName("another.prop"));

        // Directly using the upper‑case environment name should also be recognised,
        // because the conversion algorithm leaves it unchanged.
        assertTrue("Expected property name 'MY_PROP' to be found",
                source.hasPropertyName("MY_PROP"));
    }
}
