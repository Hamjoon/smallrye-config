package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import static org.junit.Assert.*;

import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.Collection;
import java.util.function.IntFunction;

public class SmallRyeConfig_getValues_11_STest {

    @Test
    public void testGetValues() {
        // Prepare a simple ConfigSource with indexed map entries
        Map<String, String> props = new HashMap<>();
        props.put("my.map.key1[0]", "a");
        props.put("my.map.key1[1]", "b");
        props.put("my.map.key2[0]", "c");

        ConfigSource source = new ConfigSource() {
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
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }
        };

        // Build the SmallRyeConfig instance
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Define converters and factories
        Converter<String> keyConverter = Converters.toString();
        Converter<String> valueConverter = Converters.toString();

        IntFunction<Map<String, Collection<String>>> mapFactory = size -> new HashMap<>(size);
        IntFunction<Collection<String>> collectionFactory = size -> new ArrayList<>(size);

        // Invoke the method under test
        Map<String, Collection<String>> result = config.getValues(
                "my.map",
                keyConverter,
                valueConverter,
                mapFactory,
                collectionFactory);

        // Verify the map structure
        assertNotNull(result);
        assertEquals(2, result.size());

        // key1 should have two values: "a" and "b"
        Collection<String> key1Values = result.get("key1");
        assertNotNull(key1Values);
        assertEquals(2, key1Values.size());
        assertTrue(key1Values.contains("a"));
        assertTrue(key1Values.contains("b"));

        // key2 should have a single value: "c"
        Collection<String> key2Values = result.get("key2");
        assertNotNull(key2Values);
        assertEquals(1, key2Values.size());
        assertTrue(key2Values.contains("c"));
    }
}
