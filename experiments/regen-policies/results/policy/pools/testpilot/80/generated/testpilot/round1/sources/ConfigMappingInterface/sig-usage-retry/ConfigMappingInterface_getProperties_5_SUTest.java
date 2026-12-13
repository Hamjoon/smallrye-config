package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Property;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests the default {@code getProperties()} implementation of {@link ConfigMappingInterface}.
 */
public class ConfigMappingInterface_getProperties_5_SUTest {

    // A simple config‑mapping class used for the test.
    @ConfigMapping(prefix = "my")
    public static class TestMapping extends ConfigMappingInterface {
        @Override
        public String name() {
            return null; // value is irrelevant for this test
        }

        @Override
        public int port() {
            return 0; // value is irrelevant for this test
        }
    }

    @Test
    public void testGetProperties() {
        // Create a mock that calls real default methods (including getProperties()).
        TestMapping mapping = Mockito.mock(TestMapping.class, Mockito.CALLS_REAL_METHODS);

        // Invoke the method under test.
        Property[] properties = mapping.getProperties();

        // Basic sanity checks.
        assertNotNull("Properties array must not be null", properties);
        assertThat("Exactly two properties should be discovered", properties.length, is(2));

        // Extract the property names for easier assertions.
        String[] names = new String[properties.length];
        for (int i = 0; i < properties.length; i++) {
            names[i] = properties[i].name();   // Property exposes the name via `name()`
        }

        // The default naming strategy (KEBAB_CASE) should produce "my.name" and "my.port".
        assertThat("Property names should contain the expected entries",
                names, arrayContainingInAnyOrder("my.name", "my.port"));
    }
}
