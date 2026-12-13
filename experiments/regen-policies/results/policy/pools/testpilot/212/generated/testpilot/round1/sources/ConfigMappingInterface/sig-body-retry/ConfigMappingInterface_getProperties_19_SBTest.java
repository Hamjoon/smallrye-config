package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class ConfigMappingInterface_getProperties_19_SBTest {

    /**
     * A minimal configuration‑mapping interface. It does not declare any
     * configuration properties – this is enough to exercise the
     * {@code ConfigMappingInterface.getProperties} static method without
     * triggering the {@code NullPointerException} that occurs when a Mockito
     * mock is used.
     */
    @ConfigMapping(prefix = "dummy")
    interface DummyMapping extends ConfigMappingInterface {
        // No configuration properties
    }

    /**
     * A concrete class that implements the dummy mapping interface.  The class
     * does not need to provide any behaviour – the static method works purely
     * with reflection on the interface type.
     */
    static class DummyMappingImpl implements DummyMapping {
        // No additional code required
    }

    @Test
    public void testGetProperties() {
        // Create a real instance of the dummy mapping implementation
        DummyMapping mapping = new DummyMappingImpl();

        // Invoke the static method under test
        Map<Class<?>, Map<String, Map<String, ConfigMappingInterface.Property>>> result =
                ConfigMappingInterface.getProperties(mapping);

        // Basic sanity checks
        assertNotNull("Result map must not be null", result);

        // The map should contain an entry for the mapping interface (not the impl class)
        assertTrue("Result must contain the DummyMapping interface as a key",
                result.containsKey(DummyMapping.class));

        // The inner map for that interface should be present (even if empty)
        Map<String, Map<String, ConfigMappingInterface.Property>> groupMap = result.get(DummyMapping.class);
        assertNotNull("Inner group map must not be null", groupMap);

        // Because the dummy mapping does not declare any configuration properties,
        // the group map should be empty
        assertTrue("Group map should be empty for a mapping without properties", groupMap.isEmpty());
    }
}
