package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_9_STest {

    @Test
    public void testGetValues() {
        // Set up system properties that will be picked up by the default config sources
        System.setProperty("my.map.one", "1");
        System.setProperty("my.map.two", "2");

        try {
            // Build a SmallRyeConfig that includes the default sources (system properties)
            SmallRyeConfig config = new SmallRyeConfigBuilder()
                    .addDefaultSources()          // includes system properties
                    .addDiscoveredSources()       // discover any additional sources (not needed here)
                    .addDiscoveredConverters()    // discover converters (String → Integer is built‑in)
                    .build();

            // Retrieve the map using String keys and Integer values
            Map<String, Integer> values = config.getValues(
                    "my.map",
                    Converters.STRING,   // key converter
                    Converters.INTEGER   // value converter
            );

            // Verify the map content
            assertNotNull("Returned map should not be null", values);
            assertEquals("Map should contain exactly 2 entries", 2, values.size());
            assertTrue("Map should contain key 'one'", values.containsKey("one"));
            assertTrue("Map should contain key 'two'", values.containsKey("two"));
            assertEquals("Value for key 'one' should be 1", Integer.valueOf(1), values.get("one"));
            assertEquals("Value for key 'two' should be 2", Integer.valueOf(2), values.get("two"));
        } finally {
            // Clean up the system properties to avoid side effects on other tests
            System.clearProperty("my.map.one");
            System.clearProperty("my.map.two");
        }
    }
}
