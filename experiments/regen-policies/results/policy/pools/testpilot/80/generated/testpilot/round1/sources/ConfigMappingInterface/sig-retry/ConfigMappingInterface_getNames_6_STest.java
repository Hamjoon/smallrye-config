package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link ConfigMappingInterface#getNames()}.
 */
public class ConfigMappingInterface_getNames_6_STest {

    // A simple config‑mapping class with no configuration properties.
    // ConfigMappingInterface is a concrete class (not an interface), so we extend it.
    @ConfigMapping(prefix = "empty")
    static class EmptyMapping extends ConfigMappingInterface {
        // No methods – the mapping is empty.
    }

    @Test
    public void testGetNames() {
        // Create a mock of the mapping that calls real default methods.
        EmptyMapping mapping = Mockito.mock(EmptyMapping.class, Mockito.CALLS_REAL_METHODS);

        // Invoke the method under test.
        Map<String, Map<String, Set<String>>> names = mapping.getNames();

        // Verify that the result is a non‑null, empty map.
        assertNotNull("The returned map must not be null", names);
        assertTrue("The returned map must be empty for a mapping with no properties", names.isEmpty());
    }
}
