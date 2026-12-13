package io.smallrye.config;

import io.smallrye.config.ConfigMappingNames;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;

/**
 * Tests for {@link ConfigMappingNames#hasAnyName(String, String, String, Iterable)}.
 */
public class ConfigMappingNames_hasAnyName_2_STest {

    @Test
    public void testHasAnyName() {
        // Create an instance of ConfigMappingNames because the method is non‑static.
        ConfigMappingNames mappingNames = new ConfigMappingNames();

        // Positive case – the iterable contains a name that matches the composed
        // mapping/rootPath/path combination.
        boolean positive = mappingNames.hasAnyName(
                "my.mapping",          // mapping
                "root",                // rootPath
                "sub",                 // path
                Arrays.asList("my.mapping.root.sub", "some.other.name"));
        assertTrue("Expected true when a matching name is present", positive);

        // Negative case – none of the supplied names match the composed name.
        boolean negative = mappingNames.hasAnyName(
                "my.mapping",
                "root",
                "sub",
                Collections.singletonList("unrelated.name"));
        assertFalse("Expected false when no matching name is present", negative);
    }
}
