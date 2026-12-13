package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;   // <-- corrected import
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;

/**
 * Tests for {@link SmallRyeConfig#getPropertyNames()}.
 */
public class SmallRyeConfig_getPropertyNames_37_SBDTest {

    @Test
    public void testGetPropertyNames() {
        // Prepare a custom ConfigSource with a known set of properties
        ConfigSource testSource = new ConfigSource() {
            private final Map<String, String> props;

            {
                Map<String, String> m = new HashMap<>();
                m.put("my.custom.key1", "value1");
                m.put("my.custom.key2", "value2");
                props = Collections.unmodifiableMap(m);
            }

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

            @Override
            public String getName() {
                return "testSource";
            }

            @Override
            public int getOrdinal() {
                // High ordinal to ensure it is considered
                return 500;
            }
        };

        // Build the configuration including the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // Retrieve the property names from the config
        Iterable<String> namesIterable = config.getPropertyNames();

        // Convert to a List for easier assertions
        List<String> names = new ArrayList<>();
        for (String name : namesIterable) {
            names.add(name);
        }

        // Basic sanity checks
        assertNotNull("Property names iterable must not be null", namesIterable);
        assertFalse("Property names collection must not be empty", names.isEmpty());

        // Verify that our custom keys are present
        assertThat("Property names should contain the custom keys",
                names, hasItems("my.custom.key1", "my.custom.key2"));

        // Verify that the collection does not contain an unexpected key
        assertThat("Property names should not contain unknown keys",
                names, not(hasItem("non.existent.key")));
    }
}
