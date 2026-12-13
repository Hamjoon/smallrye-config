package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;

/**
 * Tests for {@link ConfigMappingInterface#getProperties(ConfigMappingInterface)}.
 */
public class ConfigMappingInterface_getProperties_19_SUTest {

    // A minimal ConfigMappingInterface implementation used for the test.
    @ConfigMapping(prefix = "dummy")
    static interface DummyConfig extends ConfigMappingInterface {
        // No methods – the purpose is only to provide a concrete class for reflection.
    }

    @Test
    public void testGetProperties() {
        // Create an instance of the dummy config‑mapping interface.
        DummyConfig config = new DummyConfig() {
            // anonymous implementation – nothing to add
        };

        // Invoke the method under test.
        Map<Class<?>, Map<String, Map<String, ConfigMappingInterface.Property>>> result =
                ConfigMappingInterface.getProperties(config);

        // Basic sanity checks – the method must not return null.
        assertNotNull("Result map must not be null", result);

        // The map should contain an entry for the DummyConfig class (or its proxy class).
        // Because the implementation may return the concrete class of the proxy,
        // we check that at least one key is assignable from DummyConfig.
        boolean containsDummy = result.keySet().stream()
                .anyMatch(k -> DummyConfig.class.isAssignableFrom(k));
        assertTrue("Result map should contain a key assignable from DummyConfig", containsDummy);

        // The inner map for the DummyConfig entry should be non‑null (it may be empty).
        Class<?> keyClass = result.keySet().stream()
                .filter(k -> DummyConfig.class.isAssignableFrom(k))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Unable to locate DummyConfig key"));
        Map<String, Map<String, ConfigMappingInterface.Property>> inner = result.get(keyClass);
        assertNotNull("Inner map for DummyConfig must not be null", inner);

        // As DummyConfig defines no properties, the inner map is expected to be empty.
        assertThat("Inner map should be empty for a config mapping with no properties",
                inner.entrySet(), Matchers.empty());
    }
}
