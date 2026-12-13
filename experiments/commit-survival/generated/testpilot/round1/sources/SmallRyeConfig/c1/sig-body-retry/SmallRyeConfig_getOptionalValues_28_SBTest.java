package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.IntFunction;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfig_getOptionalValues_28_SBTest {

    @Test
    public void testGetOptionalValues() {
        // Create a simple ConfigSource that provides map‑style properties
        ConfigSource source = new ConfigSource() {
            private final Map<String, String> props = Collections.unmodifiableMap(
                    Map.of(
                            "my.map.key1", "a,b",
                            "my.map.key2", "c"
                    ));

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
                return "TestSource";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig with the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Use the method under test
        IntFunction<List<String>> collectionFactory = ArrayList::new;
        Optional<Map<String, List<String>>> optional = config.getOptionalValues(
                "my.map",
                String.class,
                String.class,
                collectionFactory);

        // Verify that the optional is present and contains the expected map
        assertTrue("Optional should be present", optional.isPresent());
        Map<String, List<String>> resultMap = optional.get();

        // Expected size
        assertEquals("Map should contain two keys", 2, resultMap.size());

        // Verify values for each key
        assertThat("Values for key1", resultMap.get("key1"), contains("a", "b"));
        assertThat("Values for key2", resultMap.get("key2"), contains("c"));

        // Also verify that a non‑existent prefix yields Optional.empty()
        Optional<Map<String, List<String>>> missing = config.getOptionalValues(
                "non.existent",
                String.class,
                String.class,
                collectionFactory);
        assertFalse("Optional should be empty for missing prefix", missing.isPresent());
    }
}
