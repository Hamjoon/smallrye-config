package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Set;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappings#getNames(ConfigMappings.ConfigClassWithPrefix)}.
 */
public class ConfigMappings_getNames_4_STest {

    /**
     * Verify that {@code getNames} returns a non‑null, empty map when the supplied
     * {@link ConfigMappings.ConfigClassWithPrefix} refers to a configuration class
     * that does not declare any mapping properties.
     */
    @Test
    public void testGetNames() {
        // ----------------------------------------------------------------------
        // 1. Create a dummy configuration interface with no mapping methods.
        // ----------------------------------------------------------------------
        interface EmptyConfig {
            // No methods – represents a mapping with no properties.
        }

        // ----------------------------------------------------------------------
        // 2. Mock a ConfigClassWithPrefix instance.
        //    The real class is a static inner class of ConfigMappings; we only
        //    need to stub the three accessor methods that {@code getNames}
        //    consults: configClass(), prefix() and namingStrategy().
        // ----------------------------------------------------------------------
        ConfigMappings.ConfigClassWithPrefix mockClassWithPrefix = Mockito.mock(
                ConfigMappings.ConfigClassWithPrefix.class);

        // In recent versions ConfigClassWithPrefix is a record, therefore the
        // accessor methods are named exactly as the component names.
        Mockito.when(mockClassWithPrefix.configClass())
               .thenReturn(EmptyConfig.class);
        Mockito.when(mockClassWithPrefix.prefix())
               .thenReturn("empty");
        Mockito.when(mockClassWithPrefix.namingStrategy())
               .thenReturn(NamingStrategy.KEBAB_CASE);

        // ----------------------------------------------------------------------
        // 3. Invoke the method under test.
        // ----------------------------------------------------------------------
        Map<String, Map<String, Set<String>>> result = ConfigMappings.getNames(mockClassWithPrefix);

        // ----------------------------------------------------------------------
        // 4. Verify the contract:
        //    – the result must never be null,
        //    – for a configuration class without properties the map must be empty.
        // ----------------------------------------------------------------------
        assertNotNull("Resulting map must not be null", result);
        assertTrue("Resulting map must be empty for a config class with no properties", result.isEmpty());
    }
}
