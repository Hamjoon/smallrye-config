package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class ConfigMappings_mappedProperties_7_SBTest {

    // Simple ConfigMapping interface used for the test
    @ConfigMapping(prefix = "my.prefix")
    interface TestConfig {
        String hello();

        int number();
    }

    @Test
    public void testMappedProperties() {
        // Build the ConfigClassWithPrefix instance required by the method under test
        ConfigMappings.ConfigClassWithPrefix configClass =
                new ConfigMappings.ConfigClassWithPrefix(TestConfig.class, "my.prefix");

        // Input set containing a mix of matching, non‑matching and unknown properties
        Set<String> input = new HashSet<>(Arrays.asList(
                "my.prefix.hello",      // defined in the mapping
                "my.prefix.number",    // defined in the mapping
                "my.prefix.unused",     // matches the prefix but not defined in the mapping
                "other.prefix.value"   // completely unrelated property
        ));

        // Call the method under test
        Set<String> result = ConfigMappings.mappedProperties(configClass, input);

        // Expected result: only the properties that are actually defined in the mapping
        Set<String> expected = new HashSet<>(Arrays.asList(
                "my.prefix.hello",
                "my.prefix.number"
        ));

        assertEquals("The mappedProperties method should return only the properties defined in the ConfigMapping interface",
                expected, result);
    }
}
