package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config._private.ConfigMessages;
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
        // Create the ConfigMappingInterface instance for the test interface.
        // The constructor used by SmallRye‑Config is public and takes the
        // mapping class and a naming strategy.  The default naming strategy
        // (KEBAB_CASE) is sufficient for this test.
        ConfigMappingInterface cmi = new ConfigMappingInterface(
                MyConfig.class,
                ConfigMapping.NamingStrategy.KEBAB_CASE);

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
