package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Map;

public class ConfigurableConfigSource_getProperties_1_SBTest {

    @Test
    public void testGetProperties() {
        // Create a mock that calls real default methods
        ConfigurableConfigSource source = Mockito.mock(ConfigurableConfigSource.class, Mockito.CALLS_REAL_METHODS);

        // First call – should return a non‑null, empty map
        Map<String, String> first = source.getProperties();
        assertNotNull("The returned map must not be null", first);
        assertTrue("The map should be empty on first call", first.isEmpty());

        // The map should be mutable – add an entry and verify it is present
        first.put("key", "value");
        assertEquals("The map should contain the inserted entry", "value", first.get("key"));
        assertEquals("Map size should be 1 after insertion", 1, first.size());

        // A second call should return a *new* map instance, not the same one
        Map<String, String> second = source.getProperties();
        assertNotNull("The second returned map must not be null", second);
        assertNotSame("Each call to getProperties() should return a new map instance", first, second);
        assertTrue("The second map should be empty", second.isEmpty());

        // Ensure modifications to the second map do not affect the first map
        second.put("another", "entry");
        assertTrue("First map should not contain entry added to second map", !first.containsKey("another"));
        assertEquals("Second map should contain its own entry", "entry", second.get("another"));
    }
}
