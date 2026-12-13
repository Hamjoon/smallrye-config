package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;   // <-- corrected import
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.util.Collections;

/**
 * Tests for {@link SmallRyeConfig#getValues(String, Class, Class)}.
 */
public class SmallRyeConfig_getValues_7_STest {

    /**
     * Verifies that {@code getValues} correctly builds a map from configuration
     * properties using the supplied key and value types, applying the appropriate
     * converters.
     */
    @Test
    public void testGetValues() {
        // --------------------------------------------------------------------
        // 1. Prepare a simple ConfigSource that contains map‑style entries.
        // --------------------------------------------------------------------
        Map<String, String> raw = new HashMap<>();
        raw.put("my.map.first", "10");
        raw.put("my.map.second", "20");
        raw.put("my.map.third", "30");

        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(raw);
            }

            @Override
            public String getValue(String name) {
                return raw.get(name);
            }

            @Override
            public String getName() {
                return "test-map-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }
        };

        // --------------------------------------------------------------------
        // 2. Build a SmallRyeConfig instance that uses the above source.
        // --------------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .addDiscoveredConverters() // enable default converters (e.g., String → Integer)
                .build();

        // --------------------------------------------------------------------
        // 3. Invoke getValues and verify the resulting map.
        // --------------------------------------------------------------------
        Map<String, Integer> result = config.getValues("my.map", String.class, Integer.class);

        // The map should contain exactly the three entries defined above,
        // with values converted from String to Integer.
        assertEquals("Map size should be 3", 3, result.size());
        assertEquals(Integer.valueOf(10), result.get("first"));
        assertEquals(Integer.valueOf(20), result.get("second"));
        assertEquals(Integer.valueOf(30), result.get("third"));

        // Ensure the map is immutable as documented by SmallRyeConfig.
        try {
            result.put("newKey", 40);
            fail("Returned map should be immutable");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
