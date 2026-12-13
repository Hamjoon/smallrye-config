package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_11_STest {

    @Test
    public void testGetValues() {
        // -----------------------------------------------------------------
        // 1. Prepare a ConfigSource that contains a map‑of‑collections style data
        // -----------------------------------------------------------------
        Map<String, String> props = new HashMap<>();
        props.put("my.map.a[0]", "1");
        props.put("my.map.a[1]", "2");
        props.put("my.map.b[0]", "3");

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

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // -----------------------------------------------------------------
        // 2. Build a SmallRyeConfig instance that uses the above source
        // -----------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)          // use the available API to add a source
                .build();

        // -----------------------------------------------------------------
        // 3. Define converters, map factory and collection factory
        // -----------------------------------------------------------------
        Converter<String> keyConverter = s -> s;                     // identity for keys
        Converter<Integer> valueConverter = Integer::valueOf;       // String → Integer

        IntFunction<Map<String, Collection<Integer>>> mapFactory = size -> new HashMap<>(size);
        IntFunction<Collection<Integer>> collectionFactory = size -> new ArrayList<>(size);

        // -----------------------------------------------------------------
        // 4. Invoke getValues
        // -----------------------------------------------------------------
        Map<String, Collection<Integer>> result = config.getValues(
                "my.map",
                keyConverter,
                valueConverter,
                mapFactory,
                collectionFactory);

        // -----------------------------------------------------------------
        // 5. Verify the result
        // -----------------------------------------------------------------
        assertNotNull("Result map must not be null", result);
        assertEquals("Map should contain exactly two keys", 2, result.size());

        // key "a"
        Collection<Integer> aValues = result.get("a");
        assertNotNull("Values for key 'a' must be present", aValues);
        assertTrue("Values for 'a' should be a List", aValues instanceof java.util.List);
        assertEquals("Key 'a' should have two elements", 2, aValues.size());
        assertThat(aValues, org.hamcrest.Matchers.contains(1, 2));

        // key "b"
        Collection<Integer> bValues = result.get("b");
        assertNotNull("Values for key 'b' must be present", bValues);
        assertEquals("Key 'b' should have one element", 1, bValues.size());
        assertThat(bValues, org.hamcrest.Matchers.contains(3));
    }
}
