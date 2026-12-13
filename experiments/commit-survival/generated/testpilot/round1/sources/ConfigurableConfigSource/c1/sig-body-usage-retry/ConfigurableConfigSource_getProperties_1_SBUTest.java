package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;

/**
 * Tests for {@link ConfigurableConfigSource#getProperties()}.
 */
public class ConfigurableConfigSource_getProperties_1_SBUTest {

    @Test
    public void testGetProperties() {
        // Create a minimal concrete ConfigurableConfigSource implementation.
        ConfigurableConfigSource source = new ConfigurableConfigSource(
                // a dummy ConfigSourceFactory – the implementation is irrelevant for this test
                new ConfigSourceFactory() {
                    @Override
                    public ConfigSource getConfigSource(ConfigSourceContext context) {
                        return null;
                    }
                }) {
            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }
        };

        // First call – should return an empty mutable map.
        Map<String, String> first = source.getProperties();
        assertNotNull("Properties map must not be null", first);
        assertTrue("First map should be empty", first.isEmpty());

        // Mutate the first map.
        first.put("key", "value");
        assertEquals("First map should contain the added entry", "value", first.get("key"));
        assertEquals("First map size should be 1 after mutation", 1, first.size());

        // Second call – should return a *new* map that does NOT contain the previous mutation.
        Map<String, String> second = source.getProperties();
        assertNotNull("Second properties map must not be null", second);
        assertTrue("Second map should be empty (independent of first)", second.isEmpty());
        assertNotSame("Each call must return a distinct map instance", first, second);
    }
}
