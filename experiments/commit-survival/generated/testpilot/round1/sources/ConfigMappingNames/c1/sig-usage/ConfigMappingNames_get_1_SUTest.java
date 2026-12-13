package io.smallrye.config;

import io.smallrye.config.ConfigMappingNames;
import io.smallrye.config.PropertyName;
import org.junit.Test;

import java.util.Set;

import static org.junit.Assert.*;

public class ConfigMappingNames_get_1_SUTest {

    @Test
    public void testGet() {
        // Given a mapping name and a property name in camel case
        String mapping = "my.mapping";
        String name = "myName";

        // When we ask ConfigMappingNames for the possible property names
        Set<PropertyName> result = ConfigMappingNames.get(mapping, name);

        // Then the result must not be null
        assertNotNull("Resulting set should not be null", result);
        // And it should contain exactly two entries:
        // 1. The original name as supplied
        // 2. The kebab‑case version of the name (my-name)
        assertEquals("Resulting set should contain exactly two property names", 2, result.size());

        // Build the expected PropertyName instances
        PropertyName original = PropertyName.of(mapping + "." + name);
        PropertyName kebab = PropertyName.of(mapping + "." + "my-name");

        // Verify both expected names are present
        assertTrue("Result should contain the original property name", result.contains(original));
        assertTrue("Result should contain the kebab‑case property name", result.contains(kebab));
    }
}
