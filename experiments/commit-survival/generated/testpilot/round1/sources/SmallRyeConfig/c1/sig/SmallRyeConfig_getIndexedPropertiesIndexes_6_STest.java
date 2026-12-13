package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Tests for {@link SmallRyeConfig#getIndexedPropertiesIndexes(String)}.
 */
public class SmallRyeConfig_getIndexedPropertiesIndexes_6_STest {

    @Test
    public void testGetIndexedPropertiesIndexes() {
        // Set up indexed properties via system properties (the simplest ConfigSource)
        System.setProperty("my.prop[0].value", "zero");
        System.setProperty("my.prop[1].value", "one");
        System.setProperty("my.prop[2].value", "two");
        // A non‑indexed property to ensure it does not affect the result
        System.setProperty("my.prop.value", "plain");

        SmallRyeConfig config = null;
        try {
            config = new SmallRyeConfigBuilder()
                    .addDefaultSources()          // picks up the system properties source
                    .addDiscoveredSources()       // not strictly required but mirrors typical usage
                    .addDiscoveredConverters()
                    .build();

            // Verify that the indexes for the indexed property are correctly detected
            List<Integer> indexes = config.getIndexedPropertiesIndexes("my.prop");
            assertNotNull("Indexes list should not be null", indexes);
            assertEquals("There should be three indexes", 3, indexes.size());
            assertTrue("Indexes should contain 0", indexes.contains(0));
            assertTrue("Indexes should contain 1", indexes.contains(1));
            assertTrue("Indexes should contain 2", indexes.contains(2));

            // The order of indexes is defined by the implementation (ascending); verify that
            assertEquals("Indexes should be in ascending order", Integer.valueOf(0), indexes.get(0));
            assertEquals("Indexes should be in ascending order", Integer.valueOf(1), indexes.get(1));
            assertEquals("Indexes should be in ascending order", Integer.valueOf(2), indexes.get(2));

            // Asking for a property that has no indexed entries should return an empty list
            List<Integer> empty = config.getIndexedPropertiesIndexes("non.existent");
            assertNotNull("Empty list should not be null", empty);
            assertTrue("Empty list should be empty", empty.isEmpty());

        } finally {
            // Clean up the system properties we added for the test
            System.clearProperty("my.prop[0].value");
            System.clearProperty("my.prop[1].value");
            System.clearProperty("my.prop[2].value");
            System.clearProperty("my.prop.value");
            // Close the config if it implements Closeable (SmallRyeConfig does)
            if (config != null) {
                try {
                    config.close();
                } catch (Exception ignored) {
                }
            }
        }
    }
}
