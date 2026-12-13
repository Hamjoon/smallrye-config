package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link SmallRyeConfig#getValues(String, io.smallrye.config.Converter, io.smallrye.config.Converter)}.
 */
public class SmallRyeConfig_getValues_9_STest {

    @Test
    public void testGetValues() {
        // Prepare a simple map‑based config source
        Map<String, String> props = new HashMap<>();
        props.put("my.map.key1", "value1");
        props.put("my.map.key2", "value2");

        ConfigSource mapSource = new ConfigSource() {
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

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(mapSource)
                .build();

        // Retrieve the map using String converters for both key and value
        Map<String, String> result = config.getValues("my.map", Converters::toString, Converters::toString);

        // Verify the map content
        assertEquals("Map should contain two entries", 2, result.size());
        assertThat(result, Matchers.hasEntry("key1", "value1"));
        assertThat(result, Matchers.hasEntry("key2", "value2"));

        // A non‑existent prefix must yield an empty map
        Map<String, String> empty = config.getValues("non.existent", Converters::toString, Converters::toString);
        assertTrue("Result should be empty for an unknown prefix", empty.isEmpty());
    }
}
