package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link SmallRyeConfig#getValues(String, Converter, Converter, java.util.function.IntFunction)}.
 */
public class SmallRyeConfig_getValues_10_SBDTest {

    @Test
    public void testGetValues() {
        // Prepare an in‑memory config source with two direct sub‑properties
        Map<String, String> props = new HashMap<>();
        props.put("my.map.key1", "value1");
        props.put("my.map.key2", "value2");

        ConfigSource source = new ConfigSource() {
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

        // Build the configuration
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSources(source)
                .build();

        // Retrieve the map using String converters for both keys and values
        Map<String, String> result = config.getValues(
                "my.map",
                Converters.STRING_CONVERTER,
                Converters.STRING_CONVERTER,
                HashMap::new);

        // Verify the map content
        assertEquals("Map should contain two entries", 2, result.size());
        assertThat(result, Matchers.hasEntry("key1", "value1"));
        assertThat(result, Matchers.hasEntry("key2", "value2"));
    }
}
