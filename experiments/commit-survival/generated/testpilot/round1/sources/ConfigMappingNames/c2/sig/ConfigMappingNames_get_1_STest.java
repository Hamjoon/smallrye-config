package io.smallrye.config;

import io.smallrye.config.ConfigMappingNames;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConfigMappingNames#get(String, String)}.
 */
public class ConfigMappingNames_get_1_STest {

    @Test
    public void testGet() {
        // Given a mapping name and a property name in camel case
        String mapping = "my.mapping";
        String name = "myName";

        // When we ask ConfigMappingNames for the possible property names
        Set<String> result = ConfigMappingNames.get(mapping, name);

        // Then the result must not be null and must contain at least the direct concatenation
        assertNotNull("Resulting set must not be null", result);
        assertFalse("Resulting set must not be empty", result.isEmpty());

        // The direct form "my.mapping.myName" must be present
        String directForm = mapping + "." + name;
        assertThat("Result must contain the direct form", result, Matchers.hasItem(directForm));

        // The kebab‑case form "my.mapping.my-name" must also be present
        String kebab = name.replaceAll("([a-z])([A-Z])", "$1-$2").toLowerCase();
        String kebabForm = mapping + "." + kebab;
        assertThat("Result must contain the kebab‑case form", result, Matchers.hasItem(kebabForm));
    }
}
