package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingProperty;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import org.mockito.Mockito;

/**
 * Tests the default {@code getNested()} implementation of {@link ConfigMappingInterface}.
 */
public class ConfigMappingInterface_getNested_11_SBTest {

    @Test
    public void testGetNested() {
        // ----- create a nested ConfigMappingInterface mock -----
        ConfigMappingInterface nested = Mockito.mock(ConfigMappingInterface.class, Mockito.CALLS_REAL_METHODS);

        // ----- create a ConfigMappingProperty that points to the nested interface -----
        ConfigMappingProperty nestedProp = Mockito.mock(ConfigMappingProperty.class);
        Mockito.when(nestedProp.getNested()).thenReturn(nested);

        // ----- create another property that also points to the same nested interface
        // (to verify that duplicates are eliminated)
        ConfigMappingProperty duplicateProp = Mockito.mock(ConfigMappingProperty.class);
        Mockito.when(duplicateProp.getNested()).thenReturn(nested);

        // ----- create a property that has no nested interface (should be ignored) -----
        ConfigMappingProperty leafProp = Mockito.mock(ConfigMappingProperty.class);
        Mockito.when(leafProp.getNested()).thenReturn(null);

        // ----- assemble the properties map for the main interface -----
        Map<String, ConfigMappingProperty> properties = new LinkedHashMap<>();
        properties.put("nested", nestedProp);
        properties.put("duplicate", duplicateProp);
        properties.put("leaf", leafProp);

        // ----- create the main ConfigMappingInterface mock that returns the above map -----
        ConfigMappingInterface main = Mockito.mock(ConfigMappingInterface.class, Mockito.CALLS_REAL_METHODS);
        Mockito.when(main.getProperties()).thenReturn(properties);

        // ----- invoke the method under test -----
        List<ConfigMappingInterface> result = main.getNested();

        // ----- verify the result -----
        assertNotNull("Result must not be null", result);
        assertEquals("Exactly one distinct nested interface should be returned", 1, result.size());
        assertTrue("Result must contain the expected nested interface", result.contains(nested));
    }
}
