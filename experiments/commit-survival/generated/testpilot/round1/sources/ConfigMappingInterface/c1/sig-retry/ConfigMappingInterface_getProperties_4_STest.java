package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Property;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Tests for {@link ConfigMappingInterface#getProperties()}.
 */
public class ConfigMappingInterface_getProperties_4_STest {

    // A simple config‑mapping interface used for the test.
    @ConfigMapping(prefix = "test")
    interface TestConfig {
        String myValue();          // should become "my-value"
        int anotherValue();        // should become "another-value"
    }

    @Test
    public void testGetProperties() throws Exception {
        // Build the ConfigMappingInterface using the KEBAB_CASE naming strategy.
        // The public API provides a static factory method for this purpose.
        ConfigMappingInterface cmi = ConfigMappingInterface.get(
                TestConfig.class,
                ConfigMapping.NamingStrategy.KEBAB_CASE);

        // Retrieve the properties
        Property[] properties = cmi.getProperties();

        // We expect exactly two properties
        assertEquals("Unexpected number of properties", 2, properties.length);

        // Extract the property names via the public 'name()' accessor (if present)
        List<String> names = Arrays.stream(properties)
                .map(p -> {
                    try {
                        // Most implementations expose a name() method; fall back to a field if needed
                        return (String) p.getClass().getMethod("name").invoke(p);
                    } catch (Exception e) {
                        // As a safety net, try to read a public field called 'name'
                        try {
                            return (String) p.getClass().getField("name").get(p);
                        } catch (Exception ex) {
                            throw new RuntimeException("Unable to obtain property name", ex);
                        }
                    }
                })
                .collect(Collectors.toList());

        // Verify that the naming strategy has been applied correctly
        assertThat("Property names do not match expected kebab‑case conversion",
                names, Matchers.containsInAnyOrder("my-value", "another-value"));
    }
}
