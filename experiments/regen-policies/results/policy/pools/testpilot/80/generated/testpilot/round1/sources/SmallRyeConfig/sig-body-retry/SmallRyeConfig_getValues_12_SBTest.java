package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_12_SBTest {

    @Test
    public void testGetValues() {
        // -----------------------------------------------------------------
        // 1. Prepare an in‑memory ConfigSource that contains a map of collections
        // -----------------------------------------------------------------
        Map<String, String> props = new HashMap<>();
        // map key "key1" -> collection ["a","b"]
        props.put("my.map.key1[0]", "a");
        props.put("my.map.key1[1]", "b");
        // map key "key2" -> collection ["c"]
        props.put("my.map.key2[0]", "c");

        ConfigSource source = new ConfigSource() {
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
                // high ordinal to make sure it wins over defaults
                return 500;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // -----------------------------------------------------------------
        // 2. Build the SmallRyeConfig instance using the source above
        // -----------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSources(source)   // use the plural form that exists in the current API
                .build();

        // -----------------------------------------------------------------
        // 3. Define the converters and factories required by getValues(...)
        // -----------------------------------------------------------------
        Converter<String> keyConverter = s -> s;      // identity conversion for keys
        Converter<String> valueConverter = s -> s;    // identity conversion for values

        IntFunction<Map<String, List<String>>> mapFactory = size -> new HashMap<>(size);
        IntFunction<List<String>> collectionFactory = size -> new ArrayList<>(size);

        // -----------------------------------------------------------------
        // 4. Invoke the method under test
        // -----------------------------------------------------------------
        Map<String, List<String>> result = config.getValues(
                "my.map",
                keyConverter,
                valueConverter,
                mapFactory,
                collectionFactory);

        // -----------------------------------------------------------------
        // 5. Verify the returned map and its collections
        // -----------------------------------------------------------------
        assertNotNull("Result map must not be null", result);
        assertEquals("Map should contain exactly two keys", 2, result.size());

        List<String> key1Values = result.get("key1");
        assertNotNull("Values for key1 must be present", key1Values);
        assertEquals("key1 should have two elements", 2, key1Values.size());
        assertEquals("First element of key1", "a", key1Values.get(0));
        assertEquals("Second element of key1", "b", key1Values.get(1));

        List<String> key2Values = result.get("key2");
        assertNotNull("Values for key2 must be present", key2Values);
        assertEquals("key2 should have one element", 1, key2Values.size());
        assertEquals("Only element of key2", "c", key2Values.get(0));
    }
}
