package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.junit.Test;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_10_SDTest {

    @Test
    public void testGetValues() {
        // Set up system properties that will be read by the default config source
        System.setProperty("my.map.key1", "10");
        System.setProperty("my.map.key2", "20");
        try {
            // Build a SmallRyeConfig that includes the system properties source
            SmallRyeConfig config = new SmallRyeConfigBuilder()
                    .addDefaultSources()          // includes system properties
                    .addDiscoveredSources()
                    .addDiscoveredConverters()
                    .build();

            // Use a LinkedHashMap factory to preserve insertion order
            IntFunction<Map<String, Integer>> mapFactory = LinkedHashMap::new;

            // Retrieve the map of sub‑properties
            Map<String, Integer> values = config.getValues(
                    "my.map",
                    Converters.STRING_CONVERTER,   // keys are strings
                    Converters.INTEGER_CONVERTER, // values are integers
                    mapFactory);

            // Verify the map is not null and contains the expected entries
            assertNotNull("Returned map should not be null", values);
            assertEquals("Map should contain exactly 2 entries", 2, values.size());

            // Verify conversion of values
            assertEquals(Integer.valueOf(10), values.get("key1"));
            assertEquals(Integer.valueOf(20), values.get("key2"));

            // Verify that the map factory was honoured (LinkedHashMap preserves order)
            assertTrue("Map should be an instance of LinkedHashMap", values instanceof LinkedHashMap);
            // The iteration order should be key1 then key2 (the order we set the properties)
            String[] expectedOrder = {"key1", "key2"};
            int idx = 0;
            for (String key : values.keySet()) {
                assertEquals("Key order should be preserved", expectedOrder[idx++], key);
            }
        } finally {
            // Clean up the system properties to avoid side effects on other tests
            System.clearProperty("my.map.key1");
            System.clearProperty("my.map.key2");
        }
    }
}
