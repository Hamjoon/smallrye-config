package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link ConfigMappingInterface#getNames()}.
 */
public class ConfigMappingInterface_getNames_7_STest {

    // A simple config‑mapping interface used for the test.
    @ConfigMapping(prefix = "my")
    interface MyConfig {
        String hello();

        int count();
    }

    @Test
    public void testGetNames() {
        /*
         * The public constructor of {@link ConfigMappingInterface} expects three
         * arguments:
         *
         *   1. The mapping interface class.
         *   2. An array of parent {@code ConfigMappingInterface}s (empty for a
         *      top‑level mapping).
         *   3. An array of {@code ConfigMappingInterface.Property} objects
         *      representing additional properties (empty for this simple test).
         *
         * The naming strategy is derived from the {@code @ConfigMapping}
         * annotation; the default is {@code KEBAB_CASE}, which matches the
         * expectations of this test.
         */
        ConfigMappingInterface cmi = new ConfigMappingInterface(
                MyConfig.class,
                new ConfigMappingInterface[0],
                new ConfigMappingInterface.Property[0]);

        // Retrieve the names map.
        Map<String, Map<String, Set<String>>> names = cmi.getNames();

        // The map must not be null and must contain exactly one root entry
        // (the prefix defined on the interface).
        assertNotNull("Names map must not be null", names);
        assertEquals("There must be exactly one root prefix", 1, names.size());

        // The root key must be the prefix defined on the interface.
        assertTrue("Root prefix 'my' must be present", names.containsKey("my"));

        // The inner map contains the method names and the corresponding
        // configuration property names.
        Map<String, Set<String>> inner = names.get("my");
        assertNotNull("Inner map for prefix 'my' must not be null", inner);
        assertEquals("There must be two methods mapped", 2, inner.size());

        // Verify the mapping for the 'hello' method.
        assertTrue("Method 'hello' must be present", inner.containsKey("hello"));
        Set<String> helloNames = inner.get("hello");
        assertNotNull("Names set for 'hello' must not be null", helloNames);
        assertEquals("Exactly one config name for 'hello'", 1, helloNames.size());
        assertTrue("Config name for 'hello' must be 'my.hello'",
                helloNames.contains("my.hello"));

        // Verify the mapping for the 'count' method.
        assertTrue("Method 'count' must be present", inner.containsKey("count"));
        Set<String> countNames = inner.get("count");
        assertNotNull("Names set for 'count' must not be null", countNames);
        assertEquals("Exactly one config name for 'count'", 1, countNames.size());
        assertTrue("Config name for 'count' must be 'my.count'",
                countNames.contains("my.count"));
    }
}
