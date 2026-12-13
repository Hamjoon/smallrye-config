package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingInterface#getNames(ConfigMappingInterface)}.
 */
public class ConfigMappingInterface_getNames_16_STest {

    @Test
    public void testGetNames() {
        // Create a mock ConfigMappingInterface that reports no mapping methods
        ConfigMappingInterface configMapping = Mockito.mock(ConfigMappingInterface.class);
        Mockito.when(configMapping.getMethods()).thenReturn(Collections.emptyList());

        // Invoke the static method under test
        Map<String, Map<String, Set<String>>> names = ConfigMappingInterface.getNames(configMapping);

        // Verify that the result is a non‑null, empty map
        assertNotNull("The returned map must not be null", names);
        assertTrue("The returned map must be empty when there are no mapping methods", names.isEmpty());
    }
}
