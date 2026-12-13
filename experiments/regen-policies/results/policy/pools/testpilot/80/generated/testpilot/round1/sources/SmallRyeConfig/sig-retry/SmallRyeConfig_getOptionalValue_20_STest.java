package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValue_20_STest {

    @Test
    public void testGetOptionalValue() {
        // Create a simple ConfigSource that provides a single property
        ConfigSource testSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.singletonMap("my.prop", "123");
            }

            @Override
            public String getValue(String propertyName) {
                return "my.prop".equals(propertyName) ? "123" : null;
            }

            @Override
            public String getName() {
                return "testSource";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                // Return the set of property names this source provides
                return Collections.singleton("my.prop");
            }
        };

        // Build the SmallRyeConfig with the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // 1. Existing property – should return an Optional containing the converted value
        Optional<Integer> present = config.getOptionalValue("my.prop", Integer.class);
        assertTrue("Optional should be present for existing key", present.isPresent());
        assertEquals("Converted value should match the property value", Integer.valueOf(123), present.get());

        // 2. Missing property – should return an empty Optional
        Optional<String> missing = config.getOptionalValue("non.existent", String.class);
        assertFalse("Optional should be empty for missing key", missing.isPresent());

        // 3. Verify that the type conversion works for a different target type (String)
        Optional<String> asString = config.getOptionalValue("my.prop", String.class);
        assertTrue(asString.isPresent());
        assertEquals("123", asString.get());
    }
}
