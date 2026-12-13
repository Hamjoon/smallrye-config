package io.smallrye.config;

import io.smallrye.config.ConfigMappingNames;
import io.smallrye.config.ConfigMappingNames.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;

public class ConfigMappingNames_get_1_STest {

    @Test
    public void testGet() {
        // Given a mapping name and a property name in camel case
        String mapping = "my.mapping";
        String name = "myProperty";

        // When we ask ConfigMappingNames for the possible property names
        Set<PropertyName> result = ConfigMappingNames.get(mapping, name);

        // Then the result must not be null and must contain at least one entry
        assertNotNull("Resulting set must not be null", result);
        assertFalse("Resulting set must not be empty", result.isEmpty());

        // The set should contain the original dot‑separated form
        boolean containsOriginal = result.stream()
                .anyMatch(p -> p.toString().equals("my.mapping.myProperty"));
        assertTrue("Should contain the original property name", containsOriginal);

        // The set should also contain the kebab‑case form (camel case converted to hyphens)
        boolean containsKebab = result.stream()
                .anyMatch(p -> p.toString().equals("my.mapping.my-property"));
        assertTrue("Should contain the kebab‑case property name", containsKebab);
    }
}
