package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;

/**
 * Tests for {@link SmallRyeConfig#getMapIndexedKeys(String)}.
 */
public class SmallRyeConfig_getMapIndexedKeys_14_STest {

    @Test
    public void testGetMapIndexedKeys() {
        // Set up indexed properties via system properties (they are picked up by the default sources)
        System.setProperty("my.map[0].key", "value0");
        System.setProperty("my.map[0].value", "ignored0");
        System.setProperty("my.map[1].key", "value1");
        System.setProperty("my.map[1].value", "ignored1");

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()   // includes system properties
                .build();

        try {
            Map<String, String> indexed = config.getMapIndexedKeys("my.map");

            // The method must never return null
            assertNotNull("Returned map must not be null", indexed);

            // It should contain the indexes we defined
            assertThat("Indexes present in the map", indexed.keySet(),
                    Matchers.containsInAnyOrder("0", "1"));

            // The value for each index should be the key defined for that index
            assertEquals("value0", indexed.get("0"));
            assertEquals("value1", indexed.get("1"));
        } finally {
            // Clean up the system properties so they do not affect other tests
            System.clearProperty("my.map[0].key");
            System.clearProperty("my.map[0].value");
            System.clearProperty("my.map[1].key");
            System.clearProperty("my.map[1].value");
        }
    }
}
