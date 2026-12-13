package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigSource;   // <-- corrected import
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfig_getValues_8_STest {

    @Test
    public void testGetValues() {
        // -----------------------------------------------------------------
        // Prepare a ConfigSource that contains a simple map‑like configuration
        // -----------------------------------------------------------------
        Map<String, String> props = new HashMap<>();
        props.put("my.map.first", "10");
        props.put("my.map.second", "20");
        // a property that does NOT belong to the map – should be ignored
        props.put("my.other", "ignored");

        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(props);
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
                // high ordinal to make sure it wins over defaults
                return 500;
            }
        };

        // ---------------------------------------------------------------
        // Build a SmallRyeConfig that uses the above ConfigSource only
        // ---------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()          // still add defaults – they are harmless
                .addDefaultInterceptors()     // same for interceptors
                .addConfigSource(source)      // our test source
                .build();

        // ---------------------------------------------------------------
        // Invoke getValues with a String key converter and an Integer value converter
        // ---------------------------------------------------------------
        Map<String, Integer> result = config.getValues(
                "my.map",
                Converters.newConverter(String.class),
                Converters.newConverter(Integer.class));

        // ---------------------------------------------------------------
        // Verify the map content
        // ---------------------------------------------------------------
        assertNotNull("Result map must not be null", result);
        assertThat(result.entrySet(), hasSize(2));
        assertThat(result, hasEntry("first", 10));
        assertThat(result, hasEntry("second", 20));

        // ---------------------------------------------------------------
        // Verify that a non‑existent prefix yields an empty map (not null)
        // ---------------------------------------------------------------
        Map<String, Integer> empty = config.getValues(
                "non.existent",
                Converters.newConverter(String.class),
                Converters.newConverter(Integer.class));
        assertNotNull("Empty result must not be null", empty);
        assertTrue("Empty result should be empty", empty.isEmpty());
    }
}
