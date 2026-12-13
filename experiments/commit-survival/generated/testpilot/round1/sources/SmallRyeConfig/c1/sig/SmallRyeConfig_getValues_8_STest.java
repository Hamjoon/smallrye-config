package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

public class SmallRyeConfig_getValues_8_STest {

    @Test
    public void testGetValues() {
        // set up system properties that will be read by the default config source
        System.setProperty("my.map.keyA", "123");
        System.setProperty("my.map.keyB", "456");
        try {
            SmallRyeConfig config = new SmallRyeConfigBuilder()
                    .addDefaultSources()   // includes system properties
                    .build();

            // retrieve a map of String -> Integer using the appropriate converters
            Map<String, Integer> result = config.getValues(
                    "my.map",
                    Converters::toString,
                    Converters::toInteger);

            assertEquals("Map should contain two entries", 2, result.size());
            assertEquals(Integer.valueOf(123), result.get("keyA"));
            assertEquals(Integer.valueOf(456), result.get("keyB"));

            // requesting a non‑existent prefix must yield an empty map
            Map<String, String> empty = config.getValues(
                    "non.existing",
                    Converters::toString,
                    Converters::toString);
            assertTrue("Result should be empty for unknown prefix", empty.isEmpty());
        } finally {
            // clean up the system properties so they do not affect other tests
            System.clearProperty("my.map.keyA");
            System.clearProperty("my.map.keyB");
        }
    }
}
