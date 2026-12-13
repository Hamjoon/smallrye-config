package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Property;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;

import static org.junit.Assert.*;

public class ConfigMappingInterface_getProperties_17_SBTest {

    @Test
    public void testGetProperties() {
        // Create a mock ConfigMappingInterface that returns a known naming strategy
        ConfigMappingInterface configMapping = Mockito.mock(ConfigMappingInterface.class);
        Mockito.when(configMapping.getNamingStrategy())
               .thenReturn(ConfigMapping.NamingStrategy.KEBAB_CASE);

        // Invoke the static method under test
        Map<Class<?>, Map<String, Map<String, Property>>> result =
                ConfigMappingInterface.getProperties(configMapping);

        // The result must contain an entry for the mock's runtime class
        assertNotNull("Result map must not be null", result);
        assertTrue("Result map must contain the mock class as a key",
                result.containsKey(configMapping.getClass()));

        // Because the mock does not declare any configuration properties,
        // the inner map (group → properties) should be empty
        Map<String, Map<String, Property>> groups = result.get(configMapping.getClass());
        assertNotNull("Group map must not be null", groups);
        assertTrue("Group map must be empty for a mock without properties", groups.isEmpty());
    }
}
