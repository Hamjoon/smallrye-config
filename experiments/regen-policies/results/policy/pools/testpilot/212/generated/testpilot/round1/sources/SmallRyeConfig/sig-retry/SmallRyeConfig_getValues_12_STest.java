package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_12_STest {

    @Test
    public void testGetValues() {
        // -----------------------------------------------------------------
        // 1. Prepare a simple ConfigSource with map‑style properties
        // -----------------------------------------------------------------
        Map<String, String> props = new HashMap<>();
        // property name is "test.map.<key>"
        props.put("test.map.key1", "a,b"); // two values for key1
        props.put("test.map.key2", "c");   // one value for key2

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
                return 100;
            }
        };

        // -----------------------------------------------------------------
        // 2. Build a SmallRyeConfig instance that uses the source above
        // -----------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // -----------------------------------------------------------------
        // 3. Define the converters and factories required by getValues(...)
        // -----------------------------------------------------------------
        Converter<String> stringConverter = value -> value; // identity converter

        IntFunction<Map<String, Collection<String>>> mapFactory = size -> new HashMap<>(size);
        IntFunction<Collection<String>> collectionFactory = size -> new ArrayList<>(size);

        // -----------------------------------------------------------------
        // 4. Invoke the method under test
        // -----------------------------------------------------------------
        Map<String, Collection<String>> result = config.getValues(
                "test.map",
                stringConverter,
                stringConverter,
                mapFactory,
                collectionFactory);

        // -----------------------------------------------------------------
        // 5. Verify the result
        // -----------------------------------------------------------------
        assertNotNull("Result map must not be null", result);
        assertEquals("Map should contain exactly two keys", 2, result.size());

        // Verify key1
        Collection<String> key1Values = result.get("key1");
        assertNotNull("Values for key1 must not be null", key1Values);
        assertEquals("key1 should have two values", 2, key1Values.size());
        assertTrue("key1 should contain 'a'", key1Values.contains("a"));
        assertTrue("key1 should contain 'b'", key1Values.contains("b"));

        // Verify key2
        Collection<String> key2Values = result.get("key2");
        assertNotNull("Values for key2 must not be null", key2Values);
        assertEquals("key2 should have one value", 1, key2Values.size());
        assertTrue("key2 should contain 'c'", key2Values.contains("c"));
    }
}
