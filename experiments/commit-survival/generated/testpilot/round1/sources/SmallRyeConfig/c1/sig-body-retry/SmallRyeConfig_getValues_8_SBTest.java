package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigSource;   // <-- corrected import
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link SmallRyeConfig#getValues(String, io.smallrye.config.Converter, io.smallrye.config.Converter)}.
 */
public class SmallRyeConfig_getValues_8_SBTest {

    @Test
    public void testGetValues() {
        // Prepare a simple ConfigSource with map‑style properties
        final Map<String, String> props = new HashMap<>();
        props.put("my.map.one", "1");
        props.put("my.map.two", "2");
        props.put("my.map.three", "3");
        // a property that does not belong to the map – should be ignored
        props.put("my.other", "ignore");

        ConfigSource testSource = new ConfigSource() {
            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String key) {
                return props.get(key);
            }

            @Override
            public String getName() {
                return "testSource";
            }
        };

        // Build the SmallRyeConfig instance using the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // Retrieve the map using String keys and Integer values
        Map<String, Integer> result = config.getValues(
                "my.map",
                Converters::newStringConverter,
                Converters::newIntegerConverter);

        // Verify the map content
        assertNotNull("Resulting map must not be null", result);
        assertEquals("Map should contain three entries", 3, result.size());
        assertThat(result, Matchers.hasEntry("one", 1));
        assertThat(result, Matchers.hasEntry("two", 2));
        assertThat(result, Matchers.hasEntry("three", 3));

        // Verify that a non‑existent prefix yields an empty map
        Map<String, Integer> empty = config.getValues(
                "non.existent",
                Converters::newStringConverter,
                Converters::newIntegerConverter);
        assertNotNull("Empty map must not be null", empty);
        assertTrue("Empty map should be empty", empty.isEmpty());
    }
}
