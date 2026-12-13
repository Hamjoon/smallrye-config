package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappings.ConfigClass;
import io.smallrye.config.ConfigMappings.ConfigClassWithPrefix;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class ConfigMappings_getNames_4_STest {

    @Test
    public void testGetNames() {
        // Mock the inner ConfigClass that would normally contain the mapping properties
        ConfigClass mockConfigClass = Mockito.mock(ConfigClass.class);
        // The ConfigClass is expected to return an empty list of properties for this test
        Mockito.when(mockConfigClass.getProperties()).thenReturn(Collections.emptyList());

        // Mock the wrapper that carries the ConfigClass together with its prefix
        ConfigClassWithPrefix mockClassWithPrefix = Mockito.mock(ConfigClassWithPrefix.class);
        Mockito.when(mockClassWithPrefix.getConfigClass()).thenReturn(mockConfigClass);
        Mockito.when(mockClassWithPrefix.getPrefix()).thenReturn("test.prefix");

        // Invoke the method under test
        Map<String, Map<String, java.util.Set<String>>> result = ConfigMappings.getNames(mockClassWithPrefix);

        // Verify that the result is a non‑null, empty map (no configuration properties were supplied)
        assertNotNull("Result map should not be null", result);
        assertTrue("Result map should be empty when there are no properties", result.isEmpty());
    }
}
