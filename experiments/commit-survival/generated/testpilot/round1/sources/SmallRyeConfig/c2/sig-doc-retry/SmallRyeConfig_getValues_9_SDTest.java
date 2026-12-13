package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_9_SDTest {

    @Test
    public void testGetValues() {
        // -----------------------------------------------------------------
        // 1️⃣ Build a tiny ConfigSource that contains a map‑like property:
        //    my.map.key1 = 10
        //    my.map.key2 = 20
        // -----------------------------------------------------------------
        ConfigSource testSource = new ConfigSource() {
            private final Map<String, String> props = new HashMap<>();

            {
                props.put("my.map.key1", "10");
                props.put("my.map.key2", "20");
            }

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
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
        // 2️⃣ Build the SmallRyeConfig using the above source.
        // -----------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // -----------------------------------------------------------------
        // 3️⃣ Retrieve the sub‑properties as a Map<String,Integer>.
        //    - keyConverter  : String (default)
        //    - valueConverter: Integer
        //    - mapFactory    : HashMap sized to the number of entries
        // -----------------------------------------------------------------
        IntFunction<Map<String, Integer>> mapFactory = size -> new HashMap<>(size);
        Map<String, Integer> result = config.getValues(
                "my.map",
                Converters.STRING,
                Converters.INTEGER,
                mapFactory);

        // -----------------------------------------------------------------
        // 4️⃣ Verify the map content.
        // -----------------------------------------------------------------
        assertNotNull("Resulting map must not be null", result);
        assertEquals("Map should contain exactly two entries", 2, result.size());
        assertEquals(Integer.valueOf(10), result.get("key1"));
        assertEquals(Integer.valueOf(20), result.get("key2"));

        // -----------------------------------------------------------------
        // 5️⃣ Verify the contract when the prefix does not exist – the method
        //    must return null (not an empty map) according to the Javadoc.
        // -----------------------------------------------------------------
        Map<String, Integer> missing = config.getValues(
                "non.existing",
                Converters.STRING,
                Converters.INTEGER,
                mapFactory);
        assertNull("When no direct sub‑properties exist, getValues must return null", missing);
    }
}
