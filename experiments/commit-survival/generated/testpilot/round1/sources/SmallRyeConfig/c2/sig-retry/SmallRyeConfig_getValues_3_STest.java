package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link SmallRyeConfig#getValues(String, Converter, java.util.function.IntFunction)}.
 */
public class SmallRyeConfig_getValues_3_STest {

    @Test
    public void testGetValues() {
        final String key = "test.values";
        // set a comma‑separated property; SmallRyeConfig#getValues should split on commas and trim whitespace
        System.setProperty(key, "one, two,three");
        try {
            SmallRyeConfig config = new SmallRyeConfigBuilder()
                    .addDefaultSources()      // picks up the system properties we just set
                    .addDiscoveredSources()
                    .build();

            // Retrieve the values as a List<String>
            List<String> strings = config.getValues(key,
                    Converters::stringConverter,   // <-- fixed method reference
                    ArrayList::new);

            assertEquals("Expected three elements after splitting", 3, strings.size());
            assertEquals("one", strings.get(0));
            assertEquals("two", strings.get(1));
            assertEquals("three", strings.get(2));

            // When the key does not exist, an empty collection should be returned (not null)
            List<Integer> empty = config.getValues("non.existent.key",
                    Converters::integerConverter, // <-- fixed method reference
                    ArrayList::new);
            assertNotNull("Result should never be null", empty);
            assertTrue("Result should be empty for a missing key", empty.isEmpty());
        } finally {
            System.clearProperty(key);
        }
    }
}
