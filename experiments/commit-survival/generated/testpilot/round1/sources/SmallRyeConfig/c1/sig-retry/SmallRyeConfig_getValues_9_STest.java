package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_9_STest {

    @Test
    public void testGetValues() {
        // -----------------------------------------------------------------
        // Prepare a ConfigSource with a simple map‑style configuration:
        //   my.map.one = 1
        //   my.map.two = 2
        // -----------------------------------------------------------------
        ConfigSource source = new ConfigSource() {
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
            public String getValue(String key) {
                return props.get(key);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            // Required by ConfigSource in newer MP Config versions
            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // -----------------------------------------------------------------
        // Build the SmallRyeConfig instance using the source above.
        // -----------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // -----------------------------------------------------------------
        // Use a custom mapFactory that returns a LinkedHashMap so we can
        // verify that the factory is actually used (order preservation).
        // -----------------------------------------------------------------
        IntFunction<Map<String, Integer>> mapFactory = size -> new LinkedHashMap<>(size);

        // -----------------------------------------------------------------
        // Retrieve the map using the getValues API.
        // -----------------------------------------------------------------
        Map<String, Integer> result = config.getValues(
                "my.map",
                Converters.string(),   // key converter (String → String)
                Converters.integer(),  // value converter (String → Integer)
                mapFactory);

        // -----------------------------------------------------------------
        // Assertions
        // -----------------------------------------------------------------
        assertNotNull("Resulting map must not be null", result);
        assertEquals("Map should contain exactly two entries", 2, result.size());

        // Verify that the map is a LinkedHashMap (the factory was used)
        assertTrue("Map should be an instance of LinkedHashMap", result instanceof LinkedHashMap);

        // Verify content
        assertEquals(Integer.valueOf(1), result.get("one"));
        assertEquals(Integer.valueOf(2), result.get("two"));

        // Verify iteration order matches insertion order (LinkedHashMap preserves it)
        String[] expectedOrder = {"one", "two"};
        int idx = 0;
        for (String key : result.keySet()) {
            assertEquals("Key order should follow insertion order", expectedOrder[idx++], key);
        }
    }
}
