package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;   // corrected import
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link SmallRyeConfig#getValues(String, Class, Class)}.
 */
public class SmallRyeConfig_getValues_8_SDTest {

    @Test
    public void testGetValues() {
        // Prepare a simple ConfigSource with a map of properties
        Map<String, String> props = new HashMap<>();
        props.put("my.map.one", "1");
        props.put("my.map.two", "2");

        ConfigSource testSource = new ConfigSource() {
            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String name) {
                return props.get(name);
            }
        };

        // Build the SmallRyeConfig using the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(testSource)
                .build();

        // Retrieve the sub‑properties as a Map<String,Integer>
        Map<String, Integer> result = config.getValues("my.map", String.class, Integer.class);

        // Verify the map content
        assertNotNull("Resulting map must not be null", result);
        assertEquals("Map should contain exactly 2 entries", 2, result.size());
        assertEquals("Key 'one' should map to Integer 1", Integer.valueOf(1), result.get("one"));
        assertEquals("Key 'two' should map to Integer 2", Integer.valueOf(2), result.get("two"));
    }
}
