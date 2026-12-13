package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_8_SBDTest {

    @Test
    public void testGetValues() {
        // Prepare an in‑memory ConfigSource with a couple of sub‑properties
        ConfigSource testSource = new ConfigSource() {
            private final Map<String, String> props = new HashMap<>();

            {
                props.put("my.map.one", "1");
                props.put("my.map.two", "2");
            }

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String name) {
                return props.get(name);
            }

            @Override
            public String getName() {
                return "testSource";
            }

            @Override
            public int getOrdinal() {
                // High enough to win over default sources
                return 500;
            }
        };

        // Build the SmallRyeConfig instance using the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSources(testSource)
                .build();

        // Retrieve the map of sub‑properties, converting keys to String and values to Integer
        Map<String, Integer> result = config.getValues("my.map", String.class, Integer.class);

        // Verify the map content
        assertNotNull("Resulting map must not be null", result);
        assertEquals("Map should contain exactly two entries", 2, result.size());
        assertTrue("Map should contain key 'one'", result.containsKey("one"));
        assertTrue("Map should contain key 'two'", result.containsKey("two"));
        assertEquals(Integer.valueOf(1), result.get("one"));
        assertEquals(Integer.valueOf(2), result.get("two"));
    }
}
