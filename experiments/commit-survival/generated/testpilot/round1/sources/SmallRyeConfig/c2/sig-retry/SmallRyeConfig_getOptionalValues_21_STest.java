package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource; // Fixed import
import java.util.Optional;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SmallRyeConfig#getOptionalValues(String, Class)}.
 */
public class SmallRyeConfig_getOptionalValues_21_STest {

    @Test
    public void testGetOptionalValues() {
        // Prepare a simple ConfigSource that provides a comma‑separated list.
        ConfigSource source = new ConfigSource() {
            private final Map<String, String> props = new HashMap<>();

            {
                props.put("my.list", "a,b,c");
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
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }
        };

        // Build the configuration using the custom source.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // 1. Property exists – should return a populated Optional<List<String>>.
        Optional<List<String>> optionalValues = config.getOptionalValues("my.list", String.class);
        assertTrue("Optional should be present for existing property", optionalValues.isPresent());
        List<String> values = optionalValues.get();
        assertEquals("List size should match number of comma‑separated entries", 3, values.size());
        assertThat("List content should be split correctly", values, Matchers.contains("a", "b", "c"));

        // 2. Property does not exist – should return Optional.empty().
        Optional<List<String>> missing = config.getOptionalValues("missing.property", String.class);
        assertFalse("Optional should be empty for missing property", missing.isPresent());
    }
}
